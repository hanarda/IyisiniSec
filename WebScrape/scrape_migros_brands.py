from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.chrome.options import Options
from selenium.common.exceptions import TimeoutException, StaleElementReferenceException, NoSuchElementException, ElementClickInterceptedException
import pandas as pd
import time
import json
import re

# ---------- AYARLAR ----------
chrome_options = Options()
# chrome_options.add_argument("--headless")  # istersen aktif et
chrome_options.add_argument("--no-sandbox")
chrome_options.add_argument("--disable-dev-shm-usage")
chrome_options.add_argument("--start-maximized")

driver = webdriver.Chrome(options=chrome_options)
wait = WebDriverWait(driver, 12)

TARGET_URL = "https://www.migros.com.tr/cikolatali-gofret-c-27db?markalar=447,518,329,434,591,5584,1792,5637,1795,458,598&sirala=onerilenler"

# ---------- YARDIMCI FONKSİYONLAR ----------
def safe_find(el, by, selector, timeout=6):
    try:
        return WebDriverWait(el, timeout).until(EC.presence_of_element_located((by, selector)))
    except Exception:
        return None

def click_element(el):
    try:
        el.click()
        return True
    except (ElementClickInterceptedException, StaleElementReferenceException):
        try:
            driver.execute_script("arguments[0].click();", el)
            return True
        except Exception:
            return False

def parse_float(value):
    try:
        # "1.2 g" -> 1.2
        # "1,2" -> 1.2
        clean = value.replace(',', '.').strip()
        # Remove non-numeric chars except dot
        clean = re.sub(r'[^\d.]', '', clean)
        return float(clean)
    except:
        return 0.0

def parse_ingredients(text):
    if not text:
        return []
    
    # Remove "İçindekiler" prefix if exists
    text = re.sub(r'^İçindekiler\s*\n?', '', text, flags=re.IGNORECASE).strip()
    
    # Simple split by comma, respecting parentheses would be better but simple split for now
    # A better regex to split by comma outside parentheses:
    parts = re.split(r',\s*(?![^()]*\))', text)
    
    ingredients = []
    for part in parts:
        name = part.strip()
        if name:
            ingredients.append({
                "Name": name,
                "Percentage": None,
                "ECode": None,
                "SubIngredients": []
            })
    return ingredients

def extract_weight_and_clean_name(name):
    if not name:
        return name, ""
    
    # Common weight patterns: 400g, 400 gr, 1L, 1 L, 500ml, 500 ml, 2x400gr, etc.
    # We want to match numbers followed by units at the end of the string or separated by space
    # Unicode-aware for 'İ' and other Turkish chars might be needed, but \w or specific chars are safer
    weight_pattern = r'((?:\d+\s*[xX]\s*)?\d+(?:[.,]\d+)?\s*(?:gr|g|kg|ml|cl|lt|l))\b'
    
    match = re.search(weight_pattern, name, re.IGNORECASE)
    if match:
        weight = match.group(1).strip()
        # Remove weight from name and clean up trailing spaces/dashes
        cleaned_name = re.sub(weight_pattern, '', name, flags=re.IGNORECASE).strip()
        cleaned_name = re.sub(r'[-\s]+$', '', cleaned_name).strip()
        return cleaned_name, weight
    
    return name, ""

def map_nutrition(raw_dict):
    # Default DTO structure
    dto = {
        "ServingSize": "100 g", # Varsayılan
        "PerPortion": False,
        "Calories": 0.0,
        "Fat": 0.0,
        "SaturatedFat": 0.0,
        "TransFat": 0.0,
        "Carbohydrate": 0.0,
        "Sugars": 0.0,
        "Fibre": 0.0,
        "Protein": 0.0,
        "ExtraFields": {}
    }
    
    if not raw_dict:
        return dto

    # Mapping rules (Turkish -> DTO field)
    mapping = {
        "Enerji (kcal)": "Calories",
        "Yağ (g)": "Fat",
        "Doymuş yağ (g)": "SaturatedFat",
        "Trans yağ (g)": "TransFat",
        "Karbonhidrat (g)": "Carbohydrate",
        "Şeker (g)": "Sugars",
        "Lif (g)": "Fibre",
        "Protein (g)": "Protein"
    }

    for k, v in raw_dict.items():
        val = parse_float(v)
        mapped_key = mapping.get(k)
        
        if mapped_key:
            dto[mapped_key] = val
        else:
            # Add to ExtraFields (e.g. Tuz, Enerji kJ)
            dto["ExtraFields"][k] = val

    return dto

# ---------- ÜRÜN LİNKLERİNİ ÇEK ----------
def get_product_links(start_url, max_pages=10, max_products=500):
    driver.get(start_url)
    time.sleep(3)
    
    links = set()
    
    try:
        # Ürün kart container
        product_cards_container = safe_find(driver, By.CSS_SELECTOR, "div.mdc-layout-grid__inner.product-cards.list", timeout=10)
        if not product_cards_container:
            print("Ürün kart container bulunamadı.")
            return list(links)

        def extract_links():
            elements = product_cards_container.find_elements(By.CSS_SELECTOR, "a.mat-caption.text-color-black.product-name")
            return [a.get_attribute("href") for a in elements if a.get_attribute("href")]

        # İlk sayfa
        current_links = extract_links()
        links.update(current_links)
        print(f"Sayfa 1: {len(current_links)} link bulundu. Toplam: {len(links)}")

        page = 1
        while page < max_pages and len(links) < max_products:
            # Next butonu
            next_button = None
            next_selectors = [
                "#pagination-button-next",
                "button.mdc-button.mdc-button--unelevated.mat-mdc-unelevated-button.mat-mdc-button-base.button--nonselected.mat-accent"
            ]
            for sel in next_selectors:
                try:
                    btn = driver.find_element(By.CSS_SELECTOR, sel)
                    if btn and btn.is_enabled():
                        next_button = btn
                        break
                except NoSuchElementException:
                    continue
            
            if not next_button:
                print("Sonraki sayfa butonu bulunamadı veya pasif.")
                break
                
            print(f"Sayfa {page + 1} geçiliyor...")
            click_element(next_button)
            time.sleep(4) # Sayfa yüklenmesi için bekle
            
            # Container'ı güncelle
            product_cards_container = safe_find(driver, By.CSS_SELECTOR, "div.mdc-layout-grid__inner.product-cards.list", timeout=10) or product_cards_container
            if not product_cards_container:
                break
                
            new_links = extract_links()
            added = len(new_links) - len(links.intersection(new_links))
            links.update(new_links)
            print(f"Sayfa {page + 1}: {len(new_links)} link, {added} yeni. Toplam: {len(links)}")
            
            if added == 0:
                print("Yeni link gelmedi, döngü kırılıyor.")
                break
                
            page += 1
            
    except Exception as e:
        print("Link toplama hatası:", e)
        
    return list(links)[:max_products]

# ---------- ÜRÜN DETAYI ÇEK ----------
def scrape_product_details(product_url):
    driver.get(product_url)
    time.sleep(1.5)
    
    # Default values
    barcode = None
    product_name = None
    price = None
    brand_id = None
    category_id = None
    ingredients_json = "null"
    nutrition_json = "null"
    
    # 1. Barcode (JSON-LD veya Script içinden deneme)
    raw_barcode = None
    try:
        scripts = driver.find_elements(By.XPATH, "//script[@type='application/ld+json']")
        for script in scripts:
            try:
                content = script.get_attribute("innerHTML")
                data = json.loads(content)
                # Bazen liste olabilir
                if isinstance(data, list):
                    for item in data:
                        if item.get("@type") == "Product":
                            raw_barcode = item.get("gtin13") or item.get("gtin") or item.get("sku")
                            break
                elif isinstance(data, dict):
                    if data.get("@type") == "Product":
                        raw_barcode = data.get("gtin13") or data.get("gtin") or data.get("sku")
                
                if raw_barcode:
                    raw_barcode = str(raw_barcode).strip()
                    break
            except:
                pass
    except Exception:
        pass

    # 2. Product Name & Price
    extracted_weight = ""
    try:
        name_price = safe_find(driver, By.CSS_SELECTOR, "div.product-details div.name-price-wrapper", timeout=5)
        if name_price:
            # Name
            try:
                h3 = name_price.find_element(By.CSS_SELECTOR, "h3")
                raw_name = h3.text.strip()
                product_name, extracted_weight = extract_weight_and_clean_name(raw_name)
            except: pass
            
            # Price
            try:
                price_span = name_price.find_element(By.CSS_SELECTOR, "div.price-container div.price.subtitle-1 span")
                raw_price = price_span.text.strip()
                # "125,90 TL" -> 125.90
                clean_price = raw_price.replace("TL", "").replace(" ", "").replace(",", ".")
                price = float(clean_price)
            except: pass
    except: pass

    # Format Barcode as List of Objects
    barcode_list = []
    if raw_barcode:
        barcode_list.append({
            "barcode": raw_barcode,
            "weights": extracted_weight
        })
    barcode = json.dumps(barcode_list, ensure_ascii=False)

    # 3. Ingredients & Nutrition (Tabs)
    try:
        tabs_container = safe_find(driver, By.CSS_SELECTOR, "div.mat-mdc-tab-labels")
        if tabs_container:
            tab_spans = tabs_container.find_elements(By.CSS_SELECTOR, "span.mdc-tab__text-label")
            
            # Önce hepsini gez, tıklama sırası önemli olabilir
            for span in tab_spans:
                text = span.text.strip()
                
                # Besin Değerleri
                if "Besin Değerleri" in text:
                    try:
                        click_element(span)
                        time.sleep(0.5)
                        nutrition_table_body = safe_find(driver, By.CSS_SELECTOR, "div.desktop-only.nutrition-wrapper table.mdc-data-table__table tbody", timeout=3)
                        if nutrition_table_body:
                            rows = nutrition_table_body.find_elements(By.CSS_SELECTOR, "tr.mdc-data-table__row")
                            nutr_dict = {}
                            for r in rows:
                                tds = r.find_elements(By.TAG_NAME, "td")
                                if len(tds) >= 2:
                                    k = tds[0].text.strip()
                                    v = tds[1].text.strip()
                                    if k:
                                        nutr_dict[k] = v
                            
                            # Map to DTO format
                            nutr_dto = map_nutrition(nutr_dict)
                            nutrition_json = json.dumps(nutr_dto, ensure_ascii=False)
                    except: pass
                
                # Ürün Bilgileri (İçindekiler)
                elif "Ürün Bilgileri" in text or "Ürün Bilgisi" in text:
                    try:
                        click_element(span)
                        time.sleep(0.5)
                        desc_p = safe_find(driver, By.CSS_SELECTOR, "div.product-description.desktop-only p", timeout=3)
                        if desc_p:
                            ing_text = desc_p.text.strip()
                            if ing_text:
                                # Parse to List<IngredientDto>
                                ing_list = parse_ingredients(ing_text)
                                ingredients_json = json.dumps(ing_list, ensure_ascii=False)
                    except: pass
                    
    except Exception:
        pass

    return {
        "ProductName": product_name,
        "Price": price,
        "BrandId": brand_id,
        "CategoryId": category_id,
        "Ingredients": ingredients_json,
        "NutritionFacts": nutrition_json
    }

# ---------- MAIN ----------
def main():
    print(f"Hedef URL: {TARGET_URL}")
    links = get_product_links(TARGET_URL)
    print(f"Toplam {len(links)} ürün işlenecek.")
    
    results = []
    for i, link in enumerate(links, 1):
        print(f"[{i}/{len(links)}] İşleniyor: {link}")
        try:
            data = scrape_product_details(link)
            results.append(data)
        except Exception as e:
            print(f"Hata: {e}")
        
    if results:
        df = pd.DataFrame(results)
        # Sütun sırasını garantiye al
        cols = ["ProductName", "Price", "BrandId", "CategoryId", "Ingredients", "NutritionFacts"]
        # Eksik sütun varsa ekle (gerçi dict'ten gelir ama garanti olsun)
        for c in cols:
            if c not in df.columns:
                df[c] = None
        
        df = df[cols]
        output_file = "newmigros_filtered_products.csv"
        import csv
        df.to_csv(output_file, index=False, encoding="utf-8-sig", quoting=csv.QUOTE_MINIMAL)
        print(f"İşlem tamamlandı. {len(results)} ürün {output_file} dosyasına kaydedildi.")
    else:
        print("Hiç veri çekilemedi.")

    driver.quit()

if __name__ == "__main__":
    main()

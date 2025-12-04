from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.chrome.options import Options
from selenium.webdriver.common.action_chains import ActionChains
from selenium.common.exceptions import TimeoutException, NoSuchElementException, StaleElementReferenceException
import pandas as pd
import time

# Chrome seçenekleri
chrome_options = Options()
# chrome_options.add_argument("--headless")
chrome_options.add_argument("--no-sandbox")
chrome_options.add_argument("--disable-dev-shm-usage")
chrome_options.add_argument("--disable-blink-features=AutomationControlled")
chrome_options.add_experimental_option("excludeSwitches", ["enable-automation"])
chrome_options.add_experimental_option('useAutomationExtension', False)
chrome_options.add_argument("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")

# Driver'ı başlat
driver = webdriver.Chrome(options=chrome_options)
driver.execute_cdp_cmd('Network.setUserAgentOverride', {"userAgent": 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36'})
wait = WebDriverWait(driver, 20)

# Kategoriler
categories = {
    "Tereyağı": "https://www.migros.com.tr/tereyagi-c-413"
}

# HARİÇ TUTULACAK MARKALAR
EXCLUDED_BRANDS = ["reyondan", "money", "money i̇ndirimli", "money indirimli"]

def scroll_into_view(element):
    """Elementi görünür alana kaydır"""
    driver.execute_script("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element)
    time.sleep(0.5)

def safe_click(element):
    """Güvenli tıklama - JavaScript ile fallback"""
    try:
        scroll_into_view(element)
        element.click()
    except:
        driver.execute_script("arguments[0].click();", element)

def is_excluded_brand(brand_name):
    """Marka adının hariç tutulması gereken bir marka olup olmadığını kontrol et"""
    brand_lower = brand_name.lower().strip()
    for excluded in EXCLUDED_BRANDS:
        if excluded in brand_lower:
            return True
    return False

def apply_markalar_filter(category_url):
    """Markalar filtresini uygula: Reyondan ve Money hariç diğerlerini seç"""
    driver.get(category_url)
    time.sleep(6)
    
    try:
        # Markalar bölümünü bul
        filter_sections = driver.find_elements(By.CSS_SELECTOR, "div[class*='filter']")
        markalar_section = None
        
        for section in filter_sections:
            try:
                section_text = section.text.lower()
                if "marka" in section_text:
                    markalar_section = section
                    print("✓ Markalar bölümü bulundu.")
                    break
            except:
                continue

        if not markalar_section:
            print("✗ Markalar filtresi bulunamadı!")
            return driver.current_url

        scroll_into_view(markalar_section)
        time.sleep(2)

        # Marka checkbox'larını içeren form field'ları bul
        brand_items = markalar_section.find_elements(By.CSS_SELECTOR, ".mdc-form-field")
        print(f"✓ {len(brand_items)} marka bulundu.")

        selected_count = 0
        excluded_count = 0

        for idx, item in enumerate(brand_items):
            try:
                # Checkbox bul
                checkbox = item.find_element(By.CSS_SELECTOR, "input[type='checkbox']")
                
                # Label text bul
                label_text = ""
                try:
                    # Önce span içindeki texti dene
                    label_span = item.find_element(By.CSS_SELECTOR, "span.mat-subtitle-2")
                    label_text = label_span.text.strip()
                except:
                    # Alternatif: item'in tüm textini al
                    label_text = item.text.strip()
                
                # Sayıları temizle: "Fora (25)" -> "Fora"
                label_text = label_text.split('(')[0].strip()
                
                if not label_text:
                    continue

                # Hariç tutulacak marka mı kontrol et
                is_excluded = is_excluded_brand(label_text)
                is_checked = checkbox.is_selected()

                if is_excluded:
                    # Hariç tutulan marka: SEÇİLMEMELİ
                    if is_checked:
                        safe_click(item)
                        time.sleep(0.3)
                        print(f"  ✗ {label_text} → SEÇİM KALDIRILDI (hariç tutuldu)")
                        excluded_count += 1
                    else:
                        print(f"  → {label_text} (zaten seçili değil - hariç tutuldu)")
                        excluded_count += 1
                else:
                    # Normal marka: SEÇİLMELİ
                    if not is_checked:
                        safe_click(item)
                        time.sleep(0.3)
                        print(f"  ✓ {label_text} → SEÇİLDİ")
                        selected_count += 1
                    else:
                        print(f"  → {label_text} (zaten seçili)")
                        selected_count += 1

            except StaleElementReferenceException:
                print(f"  ⚠ Item {idx+1}: Stale element, atlanıyor")
                continue
            except Exception as e:
                print(f"  ⚠ Item {idx+1}: Hata - {str(e)[:80]}")
                continue

        print(f"\n📊 Özet: {selected_count} marka seçildi, {excluded_count} marka hariç tutuldu\n")

        # Uygula butonu - daha geniş arama
        print("→ Filtreleri uygulanıyor...")
        time.sleep(2)
        
        # Scroll down biraz - butonu görünür yap
        driver.execute_script("window.scrollBy(0, 300);")
        time.sleep(1)
        
        # Uygula butonunu bul - çoklu strateji
        apply_button = None
        
        # Strateji 1: Text içeriğine göre
        try:
            buttons = driver.find_elements(By.TAG_NAME, "button")
            for btn in buttons:
                if "uygula" in btn.text.lower():
                    apply_button = btn
                    print("  ✓ Uygula butonu bulundu (text arama)")
                    break
        except:
            pass
        
        # Strateji 2: Class'a göre
        if not apply_button:
            try:
                apply_button = driver.find_element(By.CSS_SELECTOR, "button[class*='apply'], button[class*='submit'], button[class*='filter-apply']")
                print("  ✓ Uygula butonu bulundu (class arama)")
            except:
                pass
        
        # Strateji 3: Sayfanın altındaki tüm primary butonlar
        if not apply_button:
            try:
                primary_buttons = driver.find_elements(By.CSS_SELECTOR, "button.mat-primary, button[color='primary']")
                if primary_buttons:
                    apply_button = primary_buttons[-1]  # En alttaki butonu al
                    print("  ✓ Uygula butonu bulundu (primary button)")
            except:
                pass

        if apply_button:
            safe_click(apply_button)
            time.sleep(6)  # Sayfanın yenilenmesi için daha uzun bekle
            print("✓ Markalar filtresi uygulandı.\n")
        else:
            print("⚠ Uygula butonu bulunamadı! Manuel olarak URL'yi kullanıyorum...\n")
            # Alternatif: Sayfayı yenile ve filtrelerin otomatik uygulanmasını bekle
            time.sleep(5)

    except Exception as e:
        print(f"✗ Markalar filter genel hatası: {e}\n")

    return driver.current_url

def get_product_links(category_url, category_name):
    """Kategori sayfasından ürün linklerini al"""
    url = apply_markalar_filter(category_url)
    time.sleep(5)

    links = []
    
    try:
        # Ürün linklerini bul
        link_elements = driver.find_elements(By.CSS_SELECTOR, "a.product-name, a[href*='/urun/']")
        
        for link_elem in link_elements:
            try:
                href = link_elem.get_attribute("href")
                if href and "/urun/" in href and href not in links:
                    links.append(href)
            except:
                continue
        
        print(f"✓ İlk sayfada {len(links)} ürün bulundu.")
                
    except Exception as e:
        print(f"✗ Ürün linklerini alma hatası: {e}")
        return []

    # Sayfalama
    page = 1
    while len(links) < 200 and page < 6:
        try:
            # Next button
            next_button = driver.find_element(By.CSS_SELECTOR, "button[aria-label*='Sonraki']:not([disabled]), .pagination-next:not(.disabled)")
            
            safe_click(next_button)
            time.sleep(4)
            
            # Yeni linkleri ekle
            new_links = driver.find_elements(By.CSS_SELECTOR, "a[href*='/urun/']")
            new_count = 0
            for link_elem in new_links:
                try:
                    href = link_elem.get_attribute("href")
                    if href and href not in links:
                        links.append(href)
                        new_count += 1
                except:
                    continue
            
            print(f"  → Sayfa {page+1}: +{new_count} yeni ürün (Toplam: {len(links)})")
            page += 1
            
        except:
            print(f"  → Sayfalama bitti (Toplam sayfa: {page})")
            break

    final_links = links[:200]
    print(f"\n✓ TOPLAM {len(final_links)} ÜRÜN LİNKİ ALINDI\n")
    return final_links

def scrape_product_details(product_url, category_name):
    """Ürün detay sayfasından bilgileri al"""
    driver.get(product_url)
    time.sleep(4)

    data = {"Kategori": category_name, "URL": product_url}

    # İsim
    try:
        name_element = wait.until(EC.presence_of_element_located((By.CSS_SELECTOR, "h1")))
        data["İsim"] = name_element.text.strip()
    except:
        data["İsim"] = "N/A"

    # Fiyat
    try:
        price_element = driver.find_element(By.CSS_SELECTOR, ".price span, span[class*='price']")
        data["Fiyat"] = price_element.text.strip()
    except:
        data["Fiyat"] = "N/A"

    # Marka
    try:
        data["Marka"] = data["İsim"].split()[0] if data["İsim"] != "N/A" else "N/A"
    except:
        data["Marka"] = "N/A"

    # Resim
    try:
        img_element = driver.find_element(By.CSS_SELECTOR, ".product-images img, img[class*='product']")
        data["Resim"] = img_element.get_attribute("src")
    except:
        data["Resim"] = "N/A"

    # Breadcrumbs
    try:
        breadcrumbs = driver.find_elements(By.CSS_SELECTOR, ".breadcrumb a")
        data["Üst Kategori"] = breadcrumbs[1].text if len(breadcrumbs) > 1 else category_name
        data["Alt Kategori"] = breadcrumbs[-2].text if len(breadcrumbs) > 2 else "N/A"
    except:
        data["Üst Kategori"] = category_name
        data["Alt Kategori"] = "N/A"

    # İçindekiler
    try:
        tabs = driver.find_elements(By.CSS_SELECTOR, "button[role='tab']")
        for tab in tabs:
            if "içindekiler" in tab.text.lower():
                safe_click(tab)
                time.sleep(2)
                content = driver.find_element(By.CSS_SELECTOR, ".product-description p, .tab-content p")
                data["İçindekiler"] = content.text.strip()
                break
        if "İçindekiler" not in data:
            data["İçindekiler"] = "N/A"
    except:
        data["İçindekiler"] = "N/A"

    # Besin Değerleri
    try:
        tabs = driver.find_elements(By.CSS_SELECTOR, "button[role='tab']")
        for tab in tabs:
            if "besin" in tab.text.lower():
                safe_click(tab)
                time.sleep(2)
                trs = driver.find_elements(By.CSS_SELECTOR, "table tbody tr")
                nutrition_text = ""
                for tr in trs:
                    cells = tr.find_elements(By.TAG_NAME, "td")
                    if len(cells) >= 2:
                        nutrition_text += f"{cells[0].text}: {cells[1].text}\n"
                data["Besin Değerleri"] = nutrition_text.strip() if nutrition_text else "N/A"
                break
        if "Besin Değerleri" not in data:
            data["Besin Değerleri"] = "N/A"
    except:
        data["Besin Değerleri"] = "N/A"

    return data

def main():
    all_data = []

    for category_name, category_url in categories.items():
        print(f"\n{'='*70}")
        print(f"KATEGORİ: {category_name}")
        print(f"{'='*70}\n")
        
        product_links = get_product_links(category_url, category_name)

        if not product_links:
            print("✗ Ürün linki bulunamadı! Filtreleri kontrol edin.\n")
            continue

        category_data = []
        for idx, link in enumerate(product_links):
            try:
                print(f"[{idx+1}/{len(product_links)}] Scraping...")
                product_data = scrape_product_details(link, category_name)
                category_data.append(product_data)
                print(f"  ✓ {product_data['İsim'][:60]}...\n")
                time.sleep(2)
            except Exception as e:
                print(f"  ✗ Hata: {str(e)[:100]}\n")
                continue

        # CSV kaydet
        if category_data:
            df = pd.DataFrame(category_data)
            filename = f"{category_name}_urunler.csv"
            df.to_csv(filename, index=False, encoding='utf-8-sig')
            print(f"\n✓ {len(category_data)} ÜRÜN KAYDEDİLDİ: {filename}\n")
        else:
            print("\n✗ Hiç veri alınamadı.\n")

        all_data.extend(category_data)
        time.sleep(5)

    if all_data:
        df_all = pd.DataFrame(all_data)
        df_all.to_csv("tum_paketli_gidalar.csv", index=False, encoding='utf-8-sig')
        print(f"\n{'='*70}")
        print(f"✓ TÜM VERİ KAYDEDİLDİ: tum_paketli_gidalar.csv")
        print(f"  Toplam: {len(all_data)} ürün")
        print(f"{'='*70}\n")

    driver.quit()

if __name__ == "__main__":
    main()
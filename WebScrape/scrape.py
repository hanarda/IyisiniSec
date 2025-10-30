from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.chrome.options import Options
from selenium.webdriver.common.action_chains import ActionChains
import pandas as pd
import time
import os
from urllib.parse import urljoin

# Chrome seçenekleri
chrome_options = Options()
# chrome_options.add_argument("--headless")  # İsteğe göre etkinleştirin
chrome_options.add_argument("--no-sandbox")
chrome_options.add_argument("--disable-dev-shm-usage")

# Driver'ı başlat
driver = webdriver.Chrome(options=chrome_options)
wait = WebDriverWait(driver, 10)

# Kategoriler ve URL'leri (Web search'ten elde edilenler, eksik olanlar için tahmin edildi, doğrulayın)
categories = {
    # Süt, Kahvaltılık alt kategorileri
    "Peynir": "https://www.migros.com.tr/peynir-c-6d",
    "Yoğurt": "https://www.migros.com.tr/yogurt-c-6e",
    "Kahvaltılıklar": "https://www.migros.com.tr/kahvaltiliklar-c-73",
    "Sütlü_Tatlı_Krema": "https://www.migros.com.tr/sutlu-tatli-krema-c-72",
    "Zeytin": "https://www.migros.com.tr/zeytin-c-71",
    "Süt": "https://www.migros.com.tr/sut-c-6c",
    "Margarin": "https://www.migros.com.tr/margarin-c-414",  # Tahmin, doğrulayın
    "Tereyağı": "https://www.migros.com.tr/tereyagi-c-413",
    "Yumurta": "https://www.migros.com.tr/yumurta-c-70",  # Tahmin, doğrulayın
    
    # Temel Gıda
    "Konserve": "https://www.migros.com.tr/konserve-c-452",  # Tahmin
    "Bakliyat": "https://www.migros.com.tr/bakliyat-c-428",
    "Sos": "https://www.migros.com.tr/sos-c-113fc",  # Tahmin
    "Sıvı_Yağ": "https://www.migros.com.tr/sivi-yag-c-76",
    "Tuz_Baharat_Harç": "https://www.migros.com.tr/tuz-baharat-harc-c-77",
    "Un": "https://www.migros.com.tr/un-c-45f",  # Tahmin
    "Şeker": "https://www.migros.com.tr/seker-c-ac",
    "Makarna": "https://www.migros.com.tr/makarna-c-425",
    "Bulyon": "https://www.migros.com.tr/bulyon-c-42c",  # Tahmin
    "Özel_Beslenme_Ürünleri": "https://www.migros.com.tr/ozel-beslenme-urunleri-c-7f",
    
    # İçecek
    "Kahve": "https://www.migros.com.tr/kahve-c-476",
    "Gazsız_İçecek": "https://www.migros.com.tr/gazsiz-icecek-c-81",
    "Çay": "https://www.migros.com.tr/cay-c-475",
    "Gazlı_İçecek": "https://www.migros.com.tr/gazli-icecek-c-80",
    "Su": "https://www.migros.com.tr/su-c-84",  # Tahmin
    "Maden_Suyu": "https://www.migros.com.tr/maden-suyu-c-85",
    
    # Atıştırmalık
    "Kuruyemiş": "https://www.migros.com.tr/kuruyemis-c-442",
    "Kuru_Meyve": "https://www.migros.com.tr/kuru-meyve-c-441",
    "Çikolata": "https://www.migros.com.tr/cikolata-c-439",
    "Bisküvi": "https://www.migros.com.tr/biskuvi-c-43c",
    "Cips": "https://www.migros.com.tr/cips-c-440",  # Tahmin
    "Bar_Kaplamalılar": "https://www.migros.com.tr/bar-kaplamalilar-c-43b",
    "Şekerleme": "https://www.migros.com.tr/sekerleme-c-444",
    "Gofret": "https://www.migros.com.tr/gofret-c-43a",  # Tahmin
    "Kek": "https://www.migros.com.tr/kek-c-43d",  # Tahmin
    "Kraker": "https://www.migros.com.tr/kraker-c-27ea",  # Tahmin
    "Mısır_Ve_Pirinç_Patlağı": "https://www.migros.com.tr/misir-ve-pirinc-patlagi-c-1202e",
    "Sakız": "https://www.migros.com.tr/sakiz-c-443",
    
    # Dondurma
    "Kap_Dondurma": "https://www.migros.com.tr/kap-dondurma-c-2763",
    "Tek_Dondurma": "https://www.migros.com.tr/tek-dondurma-c-2764",
    "Buz": "https://www.migros.com.tr/buz-c-2762",  # Tahmin
    
    # Fırın, Pastane
    "Hamur_Pasta_Malzemeleri": "https://www.migros.com.tr/hamur-pasta-malzemeleri-c-45e",
    "Sabah_Sıcakları": "https://www.migros.com.tr/sabah-sicaklari-c-456",
    "Yufka_Erişte_Mantı": "https://www.migros.com.tr/yufka-eriste-manti-c-458",
    "Kuru_Pasta": "https://www.migros.com.tr/kuru-pasta-c-457",  # Tahmin
    "Pasta": "https://www.migros.com.tr/pasta-c-459",  # Tahmin
    "Galeta_Grissini_Gevrek": "https://www.migros.com.tr/galeta-grissini-gevrek-c-45a",
    "Tatlı": "https://www.migros.com.tr/tatli-c-45b",
    "Ekmek": "https://www.migros.com.tr/ekmek-c-455",
    
    # Meze, Hazır Yemek, Donuk
    "Meze": "https://www.migros.com.tr/meze-c-44e",  # Tahmin
    "Paketli_Sandviç": "https://www.migros.com.tr/paketli-sandvic-c-2837",
    "Pratik_Yemek": "https://www.migros.com.tr/pratik-yemek-c-44f",
    "Dondurulmuş_Gıda": "https://www.migros.com.tr/dondurulmus-gida-c-7c",
    "Pişmeye_Hazır_Etler": "https://www.migros.com.tr/pismeye-hazir-etler-c-11fd7"
}

def apply_markalar_filter(category_url):
    """Tüm kategoriler için Markalar filtresinde Reyondan hariç diğerlerini seç"""
    driver.get(category_url)
    time.sleep(3)
    try:
        # Filtre sidebar'ını aç (eğer varsa, placeholder selector - inspect edin)
        try:
            filter_toggle = wait.until(EC.element_to_be_clickable((By.CSS_SELECTOR, "[data-testid='filter-toggle'], .filter-toggle, .sidebar-toggle")))
            filter_toggle.click()
            time.sleep(2)
        except:
            print("Filtre toggle bulunamadı veya zaten açık.")
        
        # Markalar başlığını bul (subtitle-1 class'lı div containing "Markalar")
        markalar_header = wait.until(EC.presence_of_element_located((By.XPATH, "//div[contains(@class, 'subtitle-1') and contains(text(), 'Markalar')]")))
        time.sleep(1)
        
        # Options container'ı bul (.items.extra-margin)
        options_container = markalar_header.find_element(By.XPATH, "./following-sibling::div[contains(@class, 'items extra-margin')]")
        
        # Tüm form field'leri bul (.mdc-form-field.mat-internal-form-field)
        form_fields = options_container.find_elements(By.CSS_SELECTOR, ".mdc-form-field.mat-internal-form-field")
        
        for field in form_fields:
            try:
                # Checkbox'ı bul (.mdc-checkbox .mdc-checkbox__native-control[type='checkbox'])
                checkbox = field.find_element(By.CSS_SELECTOR, ".mdc-checkbox .mdc-checkbox__native-control[type='checkbox']")
                
                # Label'ı bul (.mat-mdc-checkbox-x-input span) ve text'ini al
                label_span = field.find_element(By.CSS_SELECTOR, ".mat-mdc-checkbox-x-input span")
                label_text = label_span.text.strip()
                
                # Eğer "Reyondan" değilse ve checked değilse check et
                if label_text != "Reyondan":
                    if not checkbox.is_selected():
                        checkbox.click()
                        time.sleep(0.5)
                else:
                    # Reyondan ise uncheck et
                    if checkbox.is_selected():
                        checkbox.click()
                        time.sleep(0.5)
            except Exception as e:
                print(f"Checkbox işleme hatası: {e}")
                continue
        
        # Uygula butonuna tıkla (placeholder - inspect edin, örneğin .apply-filter, button[contains(text(), 'Uygula')])
        apply_btn = wait.until(EC.element_to_be_clickable((By.XPATH, "//button[contains(text(), 'Uygula')] | .apply-filter | [data-testid='apply-filters']")))
        apply_btn.click()
        time.sleep(3)
        
        print("Markalar filtresi uygulandı.")
    except Exception as e:
        print(f"Markalar filter hatası {category_url}: {e}")
    return category_url  # Güncellenmiş URL dön (eğer değişirse)

def get_product_links(category_url, category_name):
    """Kategori sayfasından ürün linklerini al, filtre uygula"""
    url = apply_markalar_filter(category_url)
    time.sleep(3)  # Filtre sonrası bekle
    
    # Ürün container'larını bul (Migros için tipik selector: .m-product-tile veya .product-item, inspect edin)
    product_containers = driver.find_elements(By.CSS_SELECTOR, ".m-product-tile")  # Güncelleyin
    
    links = []
    for container in product_containers:
        try:
            link_element = container.find_element(By.CSS_SELECTOR, "a[href*='/p/']")  # Ürün linki
            link = link_element.get_attribute("href")
            if link and link not in links:
                links.append(link)
        except:
            pass
    
    # Sayfalamayı handle et
    page = 1
    while True:
        try:
            next_button = driver.find_element(By.CSS_SELECTOR, ".pagination-next:not(.disabled)")  # Placeholder
            next_button.click()
            time.sleep(3)
            page += 1
            if page > 5:  # Limit sayfaları
                break
            # Yeni linkleri ekle
            new_containers = driver.find_elements(By.CSS_SELECTOR, ".m-product-tile")[-10:]  # Son 10
            for container in new_containers:
                try:
                    link_element = container.find_element(By.CSS_SELECTOR, "a[href*='/p/']")
                    link = link_element.get_attribute("href")
                    if link and link not in links:
                        links.append(link)
                except:
                    pass
        except:
            break
    
    return links[:200]  # Limit ürün sayısını

def scrape_product_details(product_url, category_name):
    """Ürün detay sayfasından bilgileri al"""
    driver.get(product_url)
    time.sleep(3)
    
    data = {}
    data["Kategori"] = category_name
    
    try:
        # Ürün ismi
        name_element = wait.until(EC.presence_of_element_located((By.CSS_SELECTOR, "h1.m-product-title")))  # Güncelleyin
        data["İsim"] = name_element.text.strip()
    except:
        data["İsim"] = "N/A"
    
    try:
        # Fiyat
        price_element = driver.find_element(By.CSS_SELECTOR, ".m-price")  # Güncelleyin
        data["Fiyat"] = price_element.text.strip()
    except:
        data["Fiyat"] = "N/A"
    
    try:
        # Marka
        brand_element = driver.find_element(By.CSS_SELECTOR, ".m-brand-name")  # Güncelleyin
        data["Marka"] = brand_element.text.strip()
    except:
        data["Marka"] = "N/A"
    
    try:
        # Resim URL
        img_element = driver.find_element(By.CSS_SELECTOR, ".m-product-image img")
        data["Resim"] = img_element.get_attribute("src")
    except:
        data["Resim"] = "N/A"
    
    # Kategoriler (breadcrumbs)
    try:
        breadcrumbs = driver.find_elements(By.CSS_SELECTOR, ".m-breadcrumb a")
        data["Üst Kategori"] = breadcrumbs[1].text if len(breadcrumbs) > 1 else category_name
        data["Alt Kategori"] = breadcrumbs[-2].text if len(breadcrumbs) > 2 else "N/A"
    except:
        data["Üst Kategori"] = category_name
        data["Alt Kategori"] = "N/A"
    
    # İçindekiler
    try:
        ingredients = driver.find_element(By.XPATH, "//h3[contains(text(), 'İçindekiler')]/following-sibling::p")
        data["İçindekiler"] = ingredients.text.strip()
    except:
        data["İçindekiler"] = "N/A"
    
    # Besin Değerleri
    try:
        nutrition = driver.find_element(By.CSS_SELECTOR, ".m-nutrition-table")
        data["Besin Değerleri"] = nutrition.text.strip()
    except:
        data["Besin Değerleri"] = "N/A"
    
    return data

def main():
    all_data = []
    
    for category_name, category_url in categories.items():
        print(f"Scraping {category_name}...")
        product_links = get_product_links(category_url, category_name)
        
        category_data = []
        for idx, link in enumerate(product_links):
            try:
                product_data = scrape_product_details(link, category_name)
                category_data.append(product_data)
                print(f"  {idx+1}/{len(product_links)} tamamlandı")
                time.sleep(2)  # Rate limit
            except Exception as e:
                print(f"Error scraping {link}: {e}")
                continue
        
        # Her kategori için ayrı CSV
        if category_data:
            df = pd.DataFrame(category_data)
            filename = f"{category_name}_urunler.csv"
            df.to_csv(filename, index=False, encoding='utf-8-sig')  # UTF-8 BOM for Excel
            print(f"Saved {len(category_data)} products to {filename}")
        
        all_data.extend(category_data)
        time.sleep(5)  # Kategori arası bekleme
    
    driver.quit()

if __name__ == "__main__":
    main()
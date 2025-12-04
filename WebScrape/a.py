# migros_scraper.py
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.chrome.options import Options
from selenium.common.exceptions import TimeoutException, StaleElementReferenceException, NoSuchElementException, ElementClickInterceptedException
import pandas as pd
import time

# ---------- AYARLAR ----------
chrome_options = Options()
# chrome_options.add_argument("--headless")  # istersen aktif et
chrome_options.add_argument("--no-sandbox")
chrome_options.add_argument("--disable-dev-shm-usage")
chrome_options.add_argument("--start-maximized")

driver = webdriver.Chrome(options=chrome_options)
wait = WebDriverWait(driver, 12)

# Kategori dictionary'ini buraya koy (kendi listeni kullan)
categories = {
    "Zeytin": "https://www.migros.com.tr/zeytin-c-71",
    # diğer kategoriler...
}

# ---------- YARDIMCI FONKSİYONLAR ----------
def safe_find(el, by, selector, timeout=6):
    try:
        return WebDriverWait(el, timeout).until(EC.presence_of_element_located((by, selector)))
    except Exception:
        return None

def safe_find_all(el, by, selector, timeout=4):
    try:
        WebDriverWait(el, timeout).until(lambda d: el.find_elements(by, selector) is not None)
        return el.find_elements(by, selector)
    except Exception:
        # fallback
        try:
            return el.find_elements(by, selector)
        except Exception:
            return []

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

# ---------- MARKALAR FİLTRESİ UYGULA ----------
def apply_markalar_filter_on_page():
    """
    Açık kategori sayfasında markalar filtresini uygular.
    'Reyondan' harici tüm markaları seçer, 'Reyondan' seçiliyse kaldırır.
    DOM yeniden yüklendiğinde elementleri yeniden bulur.
    """
    try:
        # Filtre konteynerini bekle
        brands_container = wait.until(EC.presence_of_element_located((By.CSS_SELECTOR, "div.filter__brands")))
        time.sleep(1.5)

        # Tüm markaları tıklamak için döngü
        while True:
            form_fields = brands_container.find_elements(By.CSS_SELECTOR, "div.mdc-form-field.mat-internal-form-field")
            if not form_fields:
                print("⚠️ Marka alanı bulunamadı.")
                return

            print(f"🧩 {len(form_fields)} marka bulundu, seçim başlatılıyor...")

            updated = False
            for i in range(len(form_fields)):
                try:
                    # Her döngüde elementi yeniden bul (stale hatasını önler)
                    brands_container = driver.find_element(By.CSS_SELECTOR, "div.filter__brands")
                    form_fields = brands_container.find_elements(By.CSS_SELECTOR, "div.mdc-form-field.mat-internal-form-field")
                    if i >= len(form_fields):
                        break

                    field = form_fields[i]

                    # Label metnini spesifik olarak al: mdc-label label içindeki mat-subtitle-2 span
                    label_el = field.find_element(By.CSS_SELECTOR, "label.mdc-label")
                    span_text_el = label_el.find_element(By.CSS_SELECTOR, "span.mat-subtitle-2")
                    label_text = span_text_el.text.strip()

                    # Checkbox'ı spesifik olarak bul: mdc-checkbox div içindeki input[type='checkbox']
                    checkbox_container = field.find_element(By.CSS_SELECTOR, "div.mdc-checkbox")
                    checkbox = checkbox_container.find_element(By.CSS_SELECTOR, "input[type='checkbox']")

                    # Reyondan değilse seç, Reyondan'sa (seçiliyse) kaldır
                    if label_text != "Reyondan":
                        checked = checkbox.is_selected() or checkbox.get_attribute("checked") in ("true", "checked")
                        if not checked:
                            click_element(label_el)
                            time.sleep(0.3)
                            updated = True
                    else:
                        # Reyondan için: işaretliyse kaldır (seçili değilse dokunma)
                        checked = checkbox.is_selected() or checkbox.get_attribute("checked") in ("true", "checked")
                        if checked:
                            click_element(label_el)
                            time.sleep(0.3)
                            updated = True

                except StaleElementReferenceException:
                    continue
                except Exception as e:
                    print(f"⚠️ Marka checkbox işlenemedi: {e}")
                    continue

            # Eğer hiç güncelleme yapılmadıysa bitir
            if not updated:
                break

            # DOM yeniden yüklenmiş olabilir, bekle
            time.sleep(1.5)

        print("✅ Markalar filtresi başarıyla uygulandı (Reyondan hariç).")

    except TimeoutException:
        print("⏰ Marka filtresi yüklenemedi (Timeout).")
    except Exception as e:
        print(f"❌ apply_markalar_filter_on_page hata: {e}")


# ---------- ÜRÜN LİNKLERİNİ ÇEK ----------
def get_product_links_from_category(category_url, max_pages=5, max_products=200):
    driver.get(category_url)
    # sayfanın tam yüklenmesi
    time.sleep(2)
    apply_markalar_filter_on_page()
    # Filtre sonrası ürünlerin yüklenmesi için daha uzun bekle
    time.sleep(4)

    links = set()  # Set kullanarak duplicate'leri otomatik önle
    try:
        # ürün kart container
        product_cards_container = safe_find(driver, By.CSS_SELECTOR, "div.mdc-layout-grid__inner.product-cards.list", timeout=10)
        if not product_cards_container:
            print("Ürün kart container bulunamadı.")
            return list(links)

        # Linkleri doğrudan container'dan çek: mat-caption text-color-black product-name class'lı a elementleri
        def extract_links():
            return [a.get_attribute("href") for a in product_cards_container.find_elements(By.CSS_SELECTOR, "a.mat-caption.text-color-black.product-name") if a.get_attribute("href")]

        # İlk sayfa linkleri
        current_links = extract_links()
        links.update(current_links)
        print(f"İlk sayfada {len(current_links)} link bulundu. Toplam: {len(links)}")

        # Sayfalama: Next butonunu bul ve tıkla
        page = 1
        last_count = len(links)
        while page < max_pages and len(links) < max_products:
            # Next butonunu bul - fallback selector'lar
            next_button = None
            next_selectors = [
                "#pagination-button-next",  # ID ile
                "button.mdc-button.mdc-button--unelevated.mat-mdc-unelevated-button.mat-mdc-button-base.button--nonselected.mat-accent"  # Class ile
            ]
            for sel in next_selectors:
                try:
                    next_button = driver.find_element(By.CSS_SELECTOR, sel)
                    if next_button and next_button.is_enabled():
                        break
                except NoSuchElementException:
                    continue
            if not next_button or not next_button.is_enabled():
                print("Sonraki sayfa butonu bulunamadı veya devre dışı.")
                break
            print(f"Sayfa {page + 1} için next butonuna tıklanıyor...")
            click_element(next_button)
            time.sleep(3)  # Sayfa yüklenmesi için bekle
            # Container'ı yeniden bul (DOM değişebilir)
            product_cards_container = safe_find(driver, By.CSS_SELECTOR, "div.mdc-layout-grid__inner.product-cards.list", timeout=8) or product_cards_container
            if not product_cards_container:
                break
            new_links = extract_links()
            added = len(new_links) - len(links.intersection(new_links))
            links.update(new_links)
            print(f"Sayfa {page + 1}: {len(new_links)} link, {added} yeni. Toplam: {len(links)}")
            if added == 0:
                break
            last_count = len(links)
            page += 1
    except Exception as e:
        print("get_product_links_from_category hata:", e)

    final_links = list(links)[:max_products]
    print(f"Toplanan benzersiz link sayısı: {len(final_links)}")
    return final_links

# ---------- ÜRÜN DETAYI ÇEK ----------
def scrape_product_details(product_url, category_name):
    driver.get(product_url)
    time.sleep(1.5)
    data = {"Kategori": category_name, "URL": product_url}

    # Resim: product-detail-wrapper -> aktif swiper-slide -> img
    try:
        wrapper = safe_find(driver, By.CSS_SELECTOR, "div.product-detail-wrapper", timeout=6)
        if wrapper:
            img_el = None
            try:
                img_el = wrapper.find_element(By.CSS_SELECTOR, "div.swiper-slide.swiper-slide-visible.swiper-slide-active img")
            except Exception:
                # fallback: herhangi bir img
                try:
                    img_el = wrapper.find_element(By.CSS_SELECTOR, "img")
                except Exception:
                    img_el = None
            data["Resim"] = img_el.get_attribute("src") if img_el else "N/A"
        else:
            data["Resim"] = "N/A"
    except Exception:
        data["Resim"] = "N/A"

    # name-price-wrapper içindeki h3 (isim), a (marka), price-container -> price subtitle-1 span (fiyat)
    try:
        name_price = safe_find(driver, By.CSS_SELECTOR, "div.product-details div.name-price-wrapper", timeout=6)
        if name_price:
            try:
                h3 = name_price.find_element(By.CSS_SELECTOR, "h3")
                data["İsim"] = h3.text.strip()
            except Exception:
                data["İsim"] = "N/A"
            try:
                brand_a = name_price.find_element(By.CSS_SELECTOR, "a")
                data["Marka"] = brand_a.text.strip()
            except Exception:
                data["Marka"] = "N/A"
            try:
                price_span = name_price.find_element(By.CSS_SELECTOR, "div.price-container div.price.subtitle-1 span")
                data["Fiyat"] = price_span.text.strip()
            except Exception:
                data["Fiyat"] = "N/A"
        else:
            data["İsim"] = data["Marka"] = data["Fiyat"] = "N/A"
    except Exception:
        data["İsim"] = data["Marka"] = data["Fiyat"] = "N/A"

    # Breadcrumbs: breadcrumbs class'lı ul içindeki ul içindeki li'lerden ilk ve son hariç al
    try:
        bc_ul = safe_find(driver, By.CSS_SELECTOR, "ul.breadcrumbs ul")
        breadcrumb_items = []
        if bc_ul:
            lis = bc_ul.find_elements(By.TAG_NAME, "li")
            # atla ilk ve son
            if len(lis) > 2:
                middle = lis[1:-1]
                for i, li in enumerate(middle):
                    text = li.text.strip()
                    if text:
                        breadcrumb_items.append(text)
        if breadcrumb_items:
            data["Parent"] = breadcrumb_items[0]
            data["Childs"] = " > ".join(breadcrumb_items[1:]) if len(breadcrumb_items) > 1 else ""
        else:
            data["Parent"] = data["Childs"] = "N/A"
    except Exception:
        data["Parent"] = data["Childs"] = "N/A"

    # Tabs: mat-mdc-tab-labels içindeki span.mdc-tab__text-label -> 'Besin Değerleri' ve 'Ürün Bilgileri'
    try:
        tabs_container = safe_find(driver, By.CSS_SELECTOR, "div.mat-mdc-tab-labels")
        if tabs_container:
            tab_spans = tabs_container.find_elements(By.CSS_SELECTOR, "span.mdc-tab__text-label")
            for span in tab_spans:
                t = span.text.strip()
                if "Besin Değerleri" in t:
                    # tıklayıp tab'i aktif et
                    try:
                        click_element(span)
                        time.sleep(0.6)
                    except Exception:
                        pass
                    # nutrition-wrapper içindeki tabloyu oku
                    try:
                        nutrition_table_body = safe_find(driver, By.CSS_SELECTOR, "div.desktop-only.nutrition-wrapper table.mdc-data-table__table tbody", timeout=4)
                        if nutrition_table_body:
                            rows = nutrition_table_body.find_elements(By.CSS_SELECTOR, "tr.mdc-data-table__row")
                            nutrition_dicts = []
                            for r in rows:
                                tds = r.find_elements(By.TAG_NAME, "td")
                                if len(tds) >= 2:
                                    name = tds[0].text.strip()
                                    val = tds[1].text.strip()
                                    if name:
                                        nutrition_dicts.append(f"{name}: {val}")
                            data["Besin Değerleri"] = " | ".join(nutrition_dicts) if nutrition_dicts else "N/A"
                        else:
                            data["Besin Değerleri"] = "N/A"
                    except Exception:
                        data["Besin Değerleri"] = "N/A"
                if "Ürün Bilgileri" in t or "Ürün Bilgisi" in t:
                    try:
                        click_element(span)
                        time.sleep(0.6)
                    except Exception:
                        pass
                    try:
                        desc_p = safe_find(driver, By.CSS_SELECTOR, "div.product-description.desktop-only p", timeout=4)
                        data["İçindekiler"] = desc_p.text.strip() if desc_p else "N/A"
                    except Exception:
                        data["İçindekiler"] = "N/A"
        else:
            data["Besin Değerleri"] = "N/A"
            data["İçindekiler"] = "N/A"
    except Exception:
        data["Besin Değerleri"] = "N/A"
        data["İçindekiler"] = "N/A"

    return data

# ---------- ANA AKIŞ ----------
def main():
    all_products = []
    for cat_name, cat_url in categories.items():
        print(f"\n=== Kategori: {cat_name} ===")
        try:
            links = get_product_links_from_category(cat_url, max_pages=6, max_products=200)
            print(f"{cat_name} için {len(links)} ürün linki bulundu.")
        except Exception as e:
            print("Kategori link toplamada hata:", e)
            links = []

        category_products = []
        for i, link in enumerate(links, start=1):
            try:
                print(f"[{cat_name}] {i}/{len(links)} -> {link}")
                product = scrape_product_details(link, cat_name)
                category_products.append(product)
                all_products.append(product)
                # hafif bekle
                time.sleep(1.0)
            except Exception as e:
                print("Ürün çekme hatası:", e)
                continue

        # kategori CSV kaydet
        if category_products:
            df = pd.DataFrame(category_products)
            safe_name = cat_name.replace(" ", "_").replace("/", "_")
            fname = f"{safe_name}_urunler.csv"
            df.to_csv(fname, index=False, encoding="utf-8-sig")
            print(f"{len(category_products)} ürün {fname} olarak kaydedildi.")

        # kategori arası küçük bekleme
        time.sleep(2)

    # tüm ürünleri tek CSV'ye kaydet
    if all_products:
        df_all = pd.DataFrame(all_products)
        df_all.to_csv("tum_kategoriler_urunler.csv", index=False, encoding="utf-8-sig")
        print("Tüm ürünler tum_kategoriler_urunler.csv olarak kaydedildi.")

    driver.quit()

if __name__ == "__main__":
    main()
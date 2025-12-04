from db.database import Base, engine, get_db
from db.repository import ProductRepository
from domain.analyzer import SmartProductAnalyzer
from rules_seed import seed_rules
from db.tables import Rule, Category

# Veritabanını oluşturma (Tüm tabloları yaratır)
# Not: reset_db.py ile tabloları silip yeniden oluşturmak gerekebilir çünkü şema değişti.
Base.metadata.create_all(bind=engine)

def create_mock_products_and_analyze(repo: ProductRepository, analyzer: SmartProductAnalyzer):
    """Örnek ürün verileriyle (dict) analizi test eder."""
    
    # Kategori ID'lerini bulalım
    cheese_cat = repo.get_or_create_category("Peynir")
    
    # ----------------------------------------------------
    # Ürün 1: Koruyuculu ve Yüksek Yağlı Peynir
    # ----------------------------------------------------
    prod1_data = {
        "name": "Kötü Peynir",
        "ingredients_text": "Pastörize inek sütü, tuz, potasyum sorbat, peynir mayası",
        "nutriments": {
            "fat": 25.5,
            "sugars": 1.0
        }
    }
    
    print("\n--- TEST: ÜRÜN 1 (KORUYUCU + YÜKSEK YAĞ) ---")
    results1 = analyzer.analyze(prod1_data, category_id=cheese_cat.id)
    for res in results1:
        print(f"[{res['severity']}] {res['rule_name']}: {res['message']}")

    # ----------------------------------------------------
    # Ürün 2: Palm Yağlı Bisküvi (Genel Kural Testi)
    # ----------------------------------------------------
    # Kategori ID vermiyoruz veya farklı bir kategori veriyoruz
    prod2_data = {
        "name": "Palm Bisküvi",
        "ingredients_text": "Buğday unu, palm yağı, şeker, glikoz şurubu",
        "nutriments": {
            "fat": 15.0
        }
    }
    
    print("\n--- TEST: ÜRÜN 2 (PALM YAĞI - GENEL KURAL) ---")
    # Kategori ID None gönderilirse sadece genel kurallar çalışır mı?
    # Repository mantığına göre: (Rule.category_id == None) her zaman gelir.
    # Eğer kategori ID verirsek O kategori + Genel gelir.
    # Burada kategori vermiyoruz, sadece genel kuralları bekliyoruz.
    results2 = analyzer.analyze(prod2_data, category_id=None)
    for res in results2:
        print(f"[{res['severity']}] {res['rule_name']}: {res['message']}")


if __name__ == "__main__":
    print("Veritabanına bağlanılıyor...")
    
    # Tabloları sıfırdan oluşturmak için drop_all yapalım (Development only)
    Base.metadata.drop_all(bind=engine)
    Base.metadata.create_all(bind=engine)
    print("Tablolar yeniden oluşturuldu.")

    db_generator = get_db()
    db = next(db_generator)

    repo = ProductRepository(db)
    
    # 1. JSON'dan Kuralları Yükle
    seed_rules(repo)
    
    analyzer = SmartProductAnalyzer(repo)

    # 2. Test
    create_mock_products_and_analyze(repo, analyzer) 
    
    db_generator.close()
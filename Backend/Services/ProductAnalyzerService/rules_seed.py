import json
import os
from db.repository import ProductRepository
from db.tables import Rule

def seed_rules(repo: ProductRepository):
    """rules.json dosyasından yeni şemaya uygun kuralları yükler."""
    
    file_path = "rules.json"
    
    if not os.path.exists(file_path):
        print(f"Uyarı: {file_path} bulunamadı.")
        return

    print("--- NEON DB: KURAL YÜKLEME (YENİ ŞEMA) ---")
    
    with open(file_path, "r", encoding="utf-8") as f:
        data = json.load(f)

    # Önce temizleyelim mi? Yoksa üstüne mi yazalım? 
    # Şimdilik basitçe mevcut kuralları silelim (Development ortamı için)
    repo.db.query(Rule).delete()
    repo.db.commit()
    
    count = 0
    for group in data:
        cat_name = group["category_name"]
        category = None
        if cat_name != "Genel":
            category = repo.get_or_create_category(cat_name)
        
        cat_id = category.id if category else None
        
        for rule_data in group["rules"]:
            # JSON'daki alanları Rule modeline map et
            new_rule = {
                "category_id": cat_id,
                "rule_name": rule_data["rule_name"],
                "rule_type": rule_data["rule_type"],
                "target_field": rule_data["target_field"],
                "logic_config": rule_data["logic_config"],
                "explanation_template": rule_data["explanation_template"],
                "severity": rule_data.get("severity", "INFO"),
                "source_reference": rule_data.get("source_reference")
            }
            repo.create_rule(new_rule)
            count += 1
            
    print(f"--- İŞLEM BİTTİ: {count} kural yüklendi. ---")
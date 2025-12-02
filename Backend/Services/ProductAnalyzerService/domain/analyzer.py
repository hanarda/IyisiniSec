from sqlalchemy.orm import Session
from db.repository import ProductRepository
from db.tables import Rule
from typing import List, Dict, Any, Optional

class SmartProductAnalyzer:
    def __init__(self, repo: ProductRepository):
        self.repo = repo

    def _get_value_from_target(self, target_field: str, product_data: Dict[str, Any]) -> Any:
        """
        'nutriments.fat' gibi dot-notation alanları product_data içinden çeker.
        """
        keys = target_field.split('.')
        value = product_data
        try:
            for k in keys:
                if isinstance(value, dict):
                    value = value.get(k)
                elif hasattr(value, k):
                    value = getattr(value, k)
                else:
                    return None
            return value
        except Exception:
            return None

    def _evaluate_blacklist(self, value: Any, config: Dict) -> bool:
        """
        Değerin içinde yasaklı kelimeler var mı?
        Config: {"keywords": ["palm", "glikoz"]}
        """
        if not value or not isinstance(value, (str, list)):
            return False
            
        keywords = config.get("keywords", [])
        
        # Eğer değer bir liste ise (örn: içerik listesi)
        if isinstance(value, list):
            # Basitçe string'e çevirip arayalım veya tek tek bakalım
            # Burada value'nun IngredientDto listesi olabileceğini varsayıyoruz
            text_repr = str(value).lower()
            for kw in keywords:
                if kw.lower() in text_repr:
                    return True
        
        # Eğer değer string ise
        if isinstance(value, str):
            for kw in keywords:
                if kw.lower() in value.lower():
                    return True
                    
        return False

    def _evaluate_range(self, value: Any, config: Dict) -> bool:
        """
        Sayısal değer aralıkta mı?
        Config: {"min": 0, "max": 10} -> Bu aralığın DIŞINDAYSA (veya kurala göre içindeyse) tetiklenir?
        Genelde kural "Yüksek Yağ" ise, min: 20 dersek, 20'den büyükse TRUE döner.
        """
        if value is None:
            return False
            
        try:
            val = float(value)
        except ValueError:
            return False
            
        min_val = config.get("min")
        max_val = config.get("max")
        
        if min_val is not None and val < min_val:
            return False
        if max_val is not None and val > max_val:
            return False
            
        return True

    def analyze(self, product_data: Dict[str, Any], category_id: Optional[int] = None) -> List[Dict[str, Any]]:
        """
        Yeni stateless analiz metodu.
        """
        print(f"\n--- ANALİZ BAŞLADI: Kategori ID: {category_id} ---")
        
        rules = self.repo.get_rules_by_category(category_id)
        results = []
        
        for rule in rules:
            # 1. Hedef veriyi bul
            target_value = self._get_value_from_target(rule.target_field, product_data)
            
            is_triggered = False
            
            # 2. Kural tipine göre değerlendir
            if rule.rule_type == "BLACKLIST":
                is_triggered = self._evaluate_blacklist(target_value, rule.logic_config)
            elif rule.rule_type == "RANGE":
                # RANGE kuralı genelde "Bu aralıkta ise sorun var" veya "Bu aralıkta olmalı" şeklinde olabilir.
                # Basitlik için: Config'deki aralığa GİRİYORSA kural tetiklenir diyelim.
                # Örn: "Yüksek Yağ" -> min: 20. 25 gelirse -> True (Tetiklendi)
                is_triggered = self._evaluate_range(target_value, rule.logic_config)
            elif rule.rule_type == "BOOL":
                # Sadece True/False kontrolü
                is_triggered = bool(target_value) == rule.logic_config.get("expected", True)
            
            if is_triggered:
                results.append({
                    "rule_name": rule.rule_name,
                    "severity": rule.severity,
                    "message": rule.explanation_template,
                    "reference": rule.source_reference
                })
                
        return results
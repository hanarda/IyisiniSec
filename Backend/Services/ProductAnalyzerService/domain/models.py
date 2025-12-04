from typing import List, Optional, Dict
from dataclasses import dataclass, field

@dataclass
class IngredientDto:
    """Hiyerarşik içerik modelimiz (Recursive)"""
    name: str
    percentage: Optional[float] = None
    e_code: Optional[str] = None
    sub_ingredients: List['IngredientDto'] = field(default_factory=list)

@dataclass
class ProductInputDto:
    """Ürün oluşturma komutundaki temel alanlar"""
    product_id: str
    category_id: str
    ingredients: List[IngredientDto]
    # Diğer alanlar: nutrition_facts, images, vb.
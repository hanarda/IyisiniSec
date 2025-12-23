from pydantic import BaseModel, Field
from typing import List, Optional, Dict, Any

class ProductData(BaseModel):
    id: str
    name: str
    ingredients_text: Optional[str] = Field(None, alias="ingredients")
    nutriments: Optional[Dict[str, Any]] = Field(None, alias="nutritionFacts")
    brand: Optional[str] = Field(None, alias="description") # Description contains brand name in request
    category: Optional[str] = None

class ProductAnalysisRequest(BaseModel):
    product: ProductData
    user_preferences: Optional[Dict[str, bool]] = None

class ComparisonRequest(BaseModel):
    products: List[ProductData] # 2 veya daha fazla ürün
    user_preferences: Optional[Dict[str, bool]] = None

class AnalysisResponse(BaseModel):
    result: str

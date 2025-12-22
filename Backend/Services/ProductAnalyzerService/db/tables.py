from sqlalchemy import Column, Integer, String, Text, ForeignKey
from sqlalchemy.dialects.postgresql import JSONB
from sqlalchemy.orm import relationship
from .database import Base

class Category(Base):
    __tablename__ = "categories"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String(100), nullable=False)

class Rule(Base):
    __tablename__ = "rules"

    id = Column(Integer, primary_key=True, index=True)
    category_id = Column(Integer, ForeignKey("categories.id"), nullable=True)
    rule_name = Column(String(200), nullable=False)
    
    # RANGE, BLACKLIST, FORMULA, BOOL
    rule_type = Column(String(50), nullable=False)
    
    # nutriments.fat, ingredients_text, etc.
    target_field = Column(String(100), nullable=False)
    
    # JSON logic: {"min": 0, "max": 10} or {"keywords": ["palm", "sugar"]}
    logic_config = Column(JSONB, nullable=False)
    
    explanation_template = Column(Text, nullable=True)
    
    # INFO, WARNING, ERROR
    severity = Column(String(20), default='INFO')
    
    source_reference = Column(String(255), nullable=True)

    # Relationships
    category = relationship("Category")

class ProductAnalysis(Base):
    """
    Gemini'den gelen analiz sonuçlarını önbelleğe almak için kullanılır.
    Aynı ürün tekrar görüntülendiğinde tekrar API çağrısı yapmamak için.
    """
    __tablename__ = "product_analyses"

    product_id = Column(String(100), primary_key=True, index=True) # MongoDB/Postgres'den gelen product ID string olabilir
    analysis_text = Column(Text, nullable=False)
    created_at = Column(String(50), nullable=True) # Basit timestamp string olarak tutabiliriz veya datetime
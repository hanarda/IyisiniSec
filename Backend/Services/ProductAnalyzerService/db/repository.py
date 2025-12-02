from sqlalchemy.orm import Session
from .tables import Rule, Category
from typing import List, Optional

class ProductRepository:
    def __init__(self, db: Session):
        self.db = db

    def get_rules_by_category(self, category_id: Optional[int]) -> List[Rule]:
        """
        Kategoriye özel kuralları VE genel kuralları (category_id=None) getirir.
        """
        return self.db.query(Rule).filter(
            (Rule.category_id == category_id) | (Rule.category_id.is_(None))
        ).all()

    def create_rule(self, rule_data: dict):
        rule = Rule(**rule_data)
        self.db.add(rule)
        self.db.commit()
        return rule
    
    def get_or_create_category(self, name: str) -> Category:
        cat = self.db.query(Category).filter(Category.name == name).first()
        if not cat:
            cat = Category(name=name)
            self.db.add(cat)
            self.db.commit()
            self.db.refresh(cat)
        return cat
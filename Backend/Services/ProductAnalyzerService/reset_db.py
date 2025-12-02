from db.database import Base, engine
from db.tables import AnalysisRule, ProductAttribute

print("Dropping all tables...")
Base.metadata.drop_all(bind=engine)
print("Tables dropped.")

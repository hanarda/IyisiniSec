import os
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, declarative_base
from dotenv import load_dotenv

# 1. .env dosyasını yükle
load_dotenv()

# 2. Bağlantı adresini al
DATABASE_URL = os.getenv("DATABASE_URL")

if not DATABASE_URL:
    raise ValueError("Lütfen .env dosyasına DATABASE_URL ekleyin!")

# 3. PostgreSQL Engine Oluşturma
# Not: check_same_thread SQLite içindir, burada kaldırdık.
# Neon/Postgres için pool_size gibi ayarlar eklenebilir ama varsayılan yeterlidir.
engine = create_engine(DATABASE_URL)

# 4. Base ve Session
Base = declarative_base()
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

def get_db():
    """Veritabanı oturumu sağlayan generator."""
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
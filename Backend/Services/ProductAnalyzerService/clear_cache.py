from sqlalchemy.orm import Session
from db.database import engine, Base
from db.tables import ProductAnalysis

def clear_cache():
    # Create session
    session = Session(bind=engine)
    try:
        # Delete all records from ProductAnalysis
        num_deleted = session.query(ProductAnalysis).delete()
        session.commit()
        print(f"Deleted {num_deleted} cached analysis records.")
    except Exception as e:
        print(f"Error clearing cache: {e}")
        session.rollback()
    finally:
        session.close()

if __name__ == "__main__":
    clear_cache()

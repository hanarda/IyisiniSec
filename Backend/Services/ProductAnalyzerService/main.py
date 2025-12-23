from fastapi import FastAPI, Depends, HTTPException
from sqlalchemy.orm import Session
from db.database import Base, engine, get_db
from db.repository import ProductRepository
from domain.analyzer import SmartProductAnalyzer
from rules_seed import seed_rules
from db.tables import Rule, Category, ProductAnalysis
from domain.pydantic_models import ProductAnalysisRequest, ComparisonRequest, AnalysisResponse
from domain.gemini_service import GeminiService
import datetime

# Veritabanını oluşturma
Base.metadata.create_all(bind=engine)

app = FastAPI()
gemini_service = GeminiService()

@app.on_event("startup")
def startup_event():
    # Uygulama başlarken seed işlemini yapabiliriz (Opsiyonel, her seferinde yapmamak daha iyi olabilir)
    # Ancak burada demo amaçlı bırakıyorum veya ayrı bir script ile çalıştırılabilir.
    pass

@app.post("/api/analyze/product", response_model=AnalysisResponse)
def analyze_single_product(request: ProductAnalysisRequest, db: Session = Depends(get_db)):
    """
    Tek bir ürünün analizini yapar.
    Önce veritabanında cache var mı bakar, yoksa Gemini'ye sorar ve kaydeder.
    """
    product_id = request.product.id
    
    # 1. Cache Kontrolü
    cached_analysis = db.query(ProductAnalysis).filter(ProductAnalysis.product_id == product_id).first()
    if cached_analysis:
        # Eğer cache'deki veri hata mesajı ise, sil ve yeniden dene
        if "Analiz sırasında hata oluştu" in cached_analysis.analysis_text:
            db.delete(cached_analysis)
            db.commit()
        else:
            return AnalysisResponse(result=cached_analysis.analysis_text)
    
    # 2. Gemini ile Analiz
    analysis_text = gemini_service.analyze_product(request.product, request.user_preferences)
    
    # 3. Sonucu Kaydet (Sadece hata yoksa)
    if "Analiz sırasında hata oluştu" not in analysis_text:
        new_analysis = ProductAnalysis(
            product_id=product_id,
            analysis_text=analysis_text,
            created_at=str(datetime.datetime.now())
        )
        db.add(new_analysis)
        db.commit()
    
    return AnalysisResponse(result=analysis_text)

@app.post("/api/analyze/compare", response_model=AnalysisResponse)
def compare_products_endpoint(request: ComparisonRequest):
    """
    Gönderilen ürünleri karşılaştırır.
    Karşılaştırma dinamik olduğu için (farklı kombinasyonlar) cachelenmez (şimdilik).
    İstenirse kombinasyon hash'i ile cachelenebilir ama şimdilik her seferinde soralım.
    """
    if len(request.products) < 2:
        raise HTTPException(status_code=400, detail="Karşılaştırma için en az 2 ürün gereklidir.")
        
    analysis_text = gemini_service.compare_products(request.products, request.user_preferences)
    return AnalysisResponse(result=analysis_text)

if __name__ == "__main__":
    import uvicorn
    # Doğrudan çalıştırıldığında dev server
    uvicorn.run(app, host="0.0.0.0", port=8002)

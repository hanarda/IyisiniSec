import google.generativeai as genai
import os
from typing import List
from dotenv import load_dotenv
from .pydantic_models import ProductData

class GeminiService:
    def __init__(self):
        load_dotenv()
        # API Key environment variable'dan alınmalı
        api_key = os.getenv("GOOGLE_API_KEY")
        if not api_key:
            print("WARNING: GOOGLE_API_KEY not found in environment variables.")
        else:
            genai.configure(api_key=api_key)
            self.model = genai.GenerativeModel('gemini-2.5-flash')

    def _format_product_for_prompt(self, p: ProductData) -> str:
        info = f"Ürün Adı: {p.name}\n"
        if p.brand:
            info += f"Marka: {p.brand}\n"
        if p.ingredients_text:
            info += f"İçindekiler: {p.ingredients_text}\n"
        if p.nutriments:
            # Tüm besin değerlerini ekle
            info += "Besin Değerleri:\n"
            for k, v in p.nutriments.items():
                info += f"- {k}: {v}\n"
        return info

    def analyze_product(self, product: ProductData) -> str:
        if not hasattr(self, 'model'):
            return "API Key tanımlanmadığı için analiz yapılamadı."

        product_info = self._format_product_for_prompt(product)
        
        prompt = f"""
        Sen Zeki bir Alışveriş Asistanı ve Gurmesin. Amacın kullanıcıya bu ürünün "ALINMAYA DEĞER" olup olmadığını söylemek.
        Sadece sağlıklı olmasına değil, tadına, kalitesine ve vaat ettiği performansa da bakmalısın.
        
        Aşağıdaki ürünü şu başlıklar altında değerlendir:

        1. **İlk İzlenim & Kalite:** İçerik listesi kaliteli bir ürüne mi işaret ediyor yoksa ucuz dolgu maddeleriyle mi dolu? (Palm yağı, glikoz şurubu vs. varsa puan kır ama tadı güzelse belirt).
        2. **Sağlık Dengesi:** Çok mu zararlı? Yoksa arada sırada kaçamak yapılabilir mi? (Obezite riski vs. abartmadan uyar).
        3. **Son Karar (Alınır mı?):** Açıkça "Evet, Alınır", "Belki Denenebilir" veya "Hayır, Uzak Dur" de.
        
        ÖZEL İSTEK:
        Analizinin en sonuna mutlaka 0 ile 10 arasında bir puan ver.
        Format: **Puan:** X/10
        Direkt konuya gir alakasız cümleler kurma.
        Ayrıca 3 başlık için kısa, net ve öz bir özet halinde ver.
        
        Ürün Bilgileri:
        {product_info}
        
        Analiz:
        """
        
        try:
            response = self.model.generate_content(prompt)
            return response.text
        except Exception as e:
            return f"Analiz sırasında hata oluştu: {str(e)}"

    def compare_products(self, products: List[ProductData]) -> str:
        if not hasattr(self, 'model'):
            return "API Key tanımlanmadığı için karşılaştırma yapılamadı."
            
        products_info = ""
        for i, p in enumerate(products):
            products_info += f"--- ÜRÜN {i+1} ---\n{self._format_product_for_prompt(p)}\n"

        prompt = f"""
        Sen Zeki bir Alışveriş Asistanısın. Aşağıdaki ürünleri karşılaştır ve hangisinin "DAHA İYİ BİR TERCİH" olduğuna karar ver.
        
        "Daha iyi" demek her zaman "en sağlıklı" demek değildir. Şunlara bak:
        1. **Kalite/Performans:** Hangi ürün kategorisinin hakkını veriyor? (Örn: Çikolata ise kakao oranı, cips ise yağ kalitesi).
        2. **İçerik Dengesi:** Gereksiz katkı maddesi hangisinde daha az?
        3. **Alınabilirlik:** Hangisi genel olarak daha mantıklı bir seçim?
        
        Cevabın şu formatta olmalı:
        - **Karşılaştırma Analizi:** (Markaları ve ürün özelliklerini kıyasla. Kısa ve öz.)
        - **Kazanan:** [Ürün Adı]
        - **Neden:** (En vurucu sebep. Örn: "Daha temiz içerikli ve kakao oranı yüksek" veya "Benzer içerik ama daha uygun/kaliteli duruyor")
        
        ASLA "zevkler ve renkler" deme. Birini şampiyon ilan et.
        Direkt konuya gir alakasız cümleler kurma.
        Ayrıca 3 başlık için kısa, net bir dille cevapla.
        
        
        Karşılaştırılacak Ürünler:
        {products_info}
        
        Karşılaştırma Sonucu:
        """

        try:
            response = self.model.generate_content(prompt)
            return response.text
        except Exception as e:
            return f"Karşılaştırma sırasında hata oluştu: {str(e)}"

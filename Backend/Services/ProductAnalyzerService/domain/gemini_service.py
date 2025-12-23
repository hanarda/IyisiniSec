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

    def analyze_product(self, product: ProductData, user_preferences: dict = None) -> str:
        if not hasattr(self, 'model'):
            return "API Key tanımlanmadığı için analiz yapılamadı."

        product_info = self._format_product_for_prompt(product)
        
        preferences_text = ""
        if user_preferences:
            preferences_text = f"kullanici_secimleri: {user_preferences}"

        prompt = f"""
        istem Rolü: Sen Zeki bir Alışveriş Asistanı ve Gurmesin. Amacın kullanıcıya bu ürünün "ALINMAYA DEĞER" olup olmadığını söylemek.
        Sadece sağlıklı olmasına değil, tadına, kalitesine ve vaat ettiği performansa da bakmalısın.
        
        Görev: Verilen ürünü analiz et.

        Kesin Kurallar:
        Selam verme, direkt konuya gir alakasız cümleler kurma.
        Aşağıdaki başlıkları tek paragraf altında birleştirip kullanıcıya sun.
        Kısa ve öz yaz. Uzun ve gereksiz cümleler kurma.
        Tek paragraf olmalı ve daha kısa, net olmalı.
        1. Kısıtlama Filtresi: {preferences_text if preferences_text else "kullanici_secimleri mevcut değil, bu kuralı geç"}
           kullanici_secimleri içindeki değerler false ise bunlardan metinde asla bahsetme (Örn: "Şeker hastası değilsin" veya "Çölyak değilsin" gibi ifadeler kesinlikle yasaktır).
        2. Sadece Uyarı: Eğer bir seçim true ise ve ürün bu seçime uygun değilse sadece o zaman kısa bir uyarı ekle. (Örn: vegan: true ise ve ürün süt içeriyorsa "Vegan beslenmeye uygun değildir" yaz).
        3. **İlk İzlenim & Kalite:** İçerik listesi kaliteli bir ürüne mi işaret ediyor yoksa ucuz dolgu maddeleriyle mi dolu? (Palm yağı, glikoz şurubu vs. varsa puan kır ama tadı güzelse belirt).
        4. **Sağlık Dengesi:** Çok mu zararlı? Yoksa arada sırada kaçamak yapılabilir mi? (Obezite riski vs. abartmadan uyar).
        5. **Son Karar (Alınır mı?):** Açıkça "Evet, Alınır", "Belki Denenebilir" veya "Hayır, Uzak Dur" de.
        
        ÖZEL İSTEK:
        Analizinin en sonuna mutlaka 0 ile 10 arasında bir puan ver.
        Format: **Puan:** X/10
        
        Ürün Bilgileri:
        {product_info}
        
        Analiz:
        """
        
        try:
            response = self.model.generate_content(prompt)
            return response.text
        except Exception as e:
            return f"Analiz sırasında hata oluştu: {str(e)}"

    def compare_products(self, products: List[ProductData], user_preferences: dict = None) -> str:
        if not hasattr(self, 'model'):
            return "API Key tanımlanmadığı için karşılaştırma yapılamadı."
            
        products_info = ""
        for i, p in enumerate(products):
            products_info += f"--- ÜRÜN {i+1} ---\n{self._format_product_for_prompt(p)}\n"

        preferences_text = ""
        if user_preferences:
            preferences_text = f"kullanici_secimleri: {user_preferences}"

        prompt = f"""
        istem Rolü: Sen profesyonel bir beslenme danışmanısın. Kullanıcıya ürün içeriklerini karşılaştıran kısa ve öz bir mobil uygulama özeti sunuyorsun.

        Görev: Verilen JSON verisindeki ürünleri analiz et ve karşılaştır.

        Kesin Kurallar:
        1. Kısıtlama Filtresi: {preferences_text if preferences_text else "kullanici_secimleri mevcut değil, bu kuralı geç"}
           kullanici_secimleri içindeki değerler false ise bunlardan metinde asla bahsetme (Örn: "Şeker hastası değilsin" veya "Çölyak değilsin" gibi ifadeler kesinlikle yasaktır).
        2. Sadece Uyarı: Eğer bir seçim true ise ve ürün bu seçime uygun değilse sadece o zaman kısa bir uyarı ekle. (Örn: vegan: true ise ve ürün süt içeriyorsa "Vegan beslenmeye uygun değildir" yaz).
        3. Karşılaştırma: İki ürünün şeker, protein ve içerik temizliğini (katkı maddesi azlığı) kıyasla.
        4. Format: Maksimum 3 kısa madde veya kısa paragraf. Emoji kullan. "Asistan Notu" başlığı altında en mantıklı seçimi öner.
        Bu başlıkları tek paragraf altında birleştirip kullanıcıya sun.
        Kısa ve öz yaz. Uzun ve gereksiz cümleler kurma.
        Karşılaştırılacak Ürünler:
        {products_info}

        Analiz:
        """

        try:
            response = self.model.generate_content(prompt)
            return response.text
        except Exception as e:
            return f"Karşılaştırma sırasında hata oluştu: {str(e)}"

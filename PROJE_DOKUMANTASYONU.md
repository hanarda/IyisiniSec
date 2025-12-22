# İyisiniSec Projesi - Detaylı Teknik Dokümantasyon

## 📋 İçindekiler

1. [Proje Genel Bakış](#proje-genel-bakış)
2. [Mimari Yapı](#mimari-yapı)
3. [Backend Teknolojileri](#backend-teknolojileri)
4. [Veri Toplama ve İşleme](#veri-toplama-ve-işleme)
5. [Frontend Teknolojileri](#frontend-teknolojileri)
6. [Veritabanı Yapılandırması](#veritabanı-yapılandırması)
7. [Servisler Arası İletişim](#servisler-arası-iletişim)
8. [Güvenlik ve Kimlik Doğrulama](#güvenlik-ve-kimlik-doğrulama)

---

## 🎯 Proje Genel Bakış

**İyisiniSec**, tüketicilerin ürünleri sağlık kriterlerine göre değerlendirmelerine yardımcı olan bir ürün analiz ve öneri platformudur. Proje, mikroservis mimarisi kullanarak geliştirilmiş, modern web ve mobil uygulamaları içeren kapsamlı bir sistemdir.

### Temel Özellikler

- **Ürün Analizi**: Ürünlerin içeriklerini ve besin değerlerini analiz ederek sağlık uyarıları sunar
- **Barkod Okuma**: Mobil uygulama ile barkod tarayarak ürün bilgilerine hızlı erişim
- **Kullanıcı Tercihleri**: Diyet tercihleri ve alerji bilgilerine göre kişiselleştirilmiş öneriler
- **Admin Paneli**: Ürün yönetimi, kategori ve marka yönetimi için web tabanlı yönetim paneli
- **Gerçek Zamanlı Bildirimler**: WebSocket ile anlık bildirimler

---

## 🏗️ Mimari Yapı

Proje **mikroservis mimarisi** kullanarak geliştirilmiştir. Her servis bağımsız olarak çalışabilir ve kendi veritabanına sahiptir.

```
┌─────────────────────────────────────────────────────────────┐
│                    API Gateway (YARP)                      │
│                    Port: 5241                              │
└──────────────┬──────────────────────────────────────────────┘
               │
    ┌───────────┼───────────┐
    │           │           │
    ▼           ▼           ▼
┌─────────┐ ┌─────────┐ ┌─────────┐
│ Product │ │  User   │ │Notification│
│ Service │ │ Service │ │  Service │
└─────────┘ └─────────┘ └─────────┘
    │           │           │
    │           │           │
    ▼           ▼           ▼
┌─────────────────────────────────────┐
│  PostgreSQL  │  MongoDB  │  RabbitMQ │
└─────────────────────────────────────┘
```

### Servisler

1. **API Gateway** - Tüm isteklerin tek giriş noktası
2. **ProductService** - Ürün, kategori ve marka yönetimi
3. **UserService** - Kullanıcı yönetimi ve kimlik doğrulama
4. **NotificationService** - Bildirim ve gerçek zamanlı iletişim
5. **ProductAnalyzerService** - Ürün analiz motoru

---

## 🔧 Backend Teknolojileri

### 1. API Gateway (IS.APIGateway)

**Teknoloji Stack:**
- **.NET 10.0** (C#)
- **YARP (Yet Another Reverse Proxy)** - Microsoft'un reverse proxy çözümü
- **CORS** desteği

**Özellikler:**
- Tüm mikroservislere tek noktadan erişim sağlar
- Yönlendirme kuralları `appsettings.json` içinde tanımlanmıştır
- Load balancing (RoundRobin) desteği
- HTTPS yapılandırması

**Yönlendirme Yapılandırması:**
- `/notification/*` → NotificationService (Port: 8080)
- `/products/*` → ProductService (Port: 7275)
- `/brands/*` → ProductService (Port: 7275)
- `/categories/*` → ProductService (Port: 7275)
- `/api/auth/*` → UserService (Port: 7127)
- `/api/Preferences/*` → UserService (Port: 7127)
- `/api/users/*` → UserService (Port: 7127)

### 2. ProductService (IS.ProductService)

**Teknoloji Stack:**
- **.NET 8.0** (C#)
- **CQRS Pattern** (Command Query Responsibility Segregation)
- **MediatR** - CQRS implementasyonu için
- **Entity Framework Core** - PostgreSQL için ORM
- **MongoDB** - NoSQL veritabanı (ürün içerikleri ve besin değerleri için)
- **Hangfire** - Arka plan işleri için
- **MassTransit** - RabbitMQ entegrasyonu
- **CsvHelper** - CSV dosya işleme

**Mimari Katmanlar:**
- **Domain Layer**: Entity'ler ve domain mantığı
- **Application Layer**: CQRS komutları ve sorguları, DTO'lar
- **Infrastructure Layer**: MongoDB, RabbitMQ, Cloudflare Image Service
- **Persistence Layer**: PostgreSQL ve MongoDB repository'leri
- **WebAPI Layer**: Endpoint tanımlamaları

**Özellikler:**
- Ürün CRUD işlemleri
- Kategori ve marka yönetimi
- Toplu CSV yükleme ve işleme
- Ürün görselleri için Cloudflare Image Service entegrasyonu
- İçerik ve besin değeri bilgileri MongoDB'de saklanır
- Ürün durumu yönetimi (IsFinal flag)

**Veri Modeli:**
- **SQL (PostgreSQL)**: Product, Brand, Category, ProductImage, ProductVariants
- **NoSQL (MongoDB)**: ProductIngredients, ProductNutritionFacts

### 3. UserService (IS.UserIAMService)

**Teknoloji Stack:**
- **.NET 8.0** (C#)
- **Entity Framework Core** - PostgreSQL için ORM
- **Keycloak** - Kimlik ve erişim yönetimi (IAM)
- **JWT Bearer Authentication**
- **AutoMapper** - DTO mapping
- **Swagger/OpenAPI** - API dokümantasyonu

**Özellikler:**
- Kullanıcı kayıt ve giriş işlemleri
- Keycloak entegrasyonu ile SSO (Single Sign-On)
- Google OAuth desteği
- Kullanıcı tercihleri yönetimi (diyet tercihleri, alerjiler)
- Favori ürünler yönetimi
- Token yenileme (refresh token)
- Zorla çıkış (force logout)

**Controller'lar:**
- `AuthController`: Kimlik doğrulama işlemleri
- `UsersController`: Kullanıcı bilgileri yönetimi
- `PreferencesController`: Kullanıcı tercihleri yönetimi

**Veritabanı:**
- PostgreSQL (UserPreferencesDb)
- Entity'ler: User, DietaryPreference, UserDietaryPreference, FavoriteProduct

### 4. NotificationService

**Teknoloji Stack:**
- **Go 1.23.1**
- **Gin Framework** - HTTP web framework
- **GORM** - PostgreSQL için ORM
- **Gorilla WebSocket** - WebSocket desteği
- **RabbitMQ** (streadway/amqp) - Mesaj kuyruğu
- **PostgreSQL** (Neon) - Veritabanı

**Özellikler:**
- WebSocket hub ile gerçek zamanlı bildirimler
- RabbitMQ consumer ile event-driven bildirimler
- CSV işleme tamamlandığında bildirim gönderme
- Bildirim geçmişi saklama

**Yapı:**
- **Handler**: HTTP endpoint'leri
- **Service**: İş mantığı
- **Repository**: Veritabanı erişimi
- **WebSocket Hub**: Bağlı istemcileri yönetir
- **RabbitMQ Consumer**: `csv-processed-event-queue` kuyruğunu dinler

**WebSocket Endpoint:**
- `ws://localhost:8080/ws/admin` - Admin paneli için WebSocket bağlantısı

### 5. ProductAnalyzerService

**Teknoloji Stack:**
- **Python 3.x**
- **SQLAlchemy** - ORM
- **PostgreSQL** - Veritabanı
- **python-dotenv** - Ortam değişkenleri

**Özellikler:**
- Ürün içeriklerini analiz eder
- Kategori bazlı ve genel kurallar uygular
- Kural tipleri:
  - **BLACKLIST**: Yasaklı içerik kontrolü (örn: palm yağı, koruyucular)
  - **RANGE**: Besin değeri aralık kontrolü (örn: yüksek yağ oranı)
  - **BOOL**: Boolean kontrol

**Kural Yapılandırması:**
- Kurallar `rules.json` dosyasından yüklenir
- Her kategori için özel kurallar tanımlanabilir
- Genel kurallar tüm ürünler için geçerlidir

**Örnek Kural:**
```json
{
  "rule_name": "Koruyucu İçerir",
  "rule_type": "BLACKLIST",
  "target_field": "ingredients_text",
  "logic_config": {
    "keywords": ["sorbat", "benzoat", "nitrit"]
  },
  "severity": "WARNING"
}
```

---

## 📊 Veri Toplama ve İşleme

### Web Scraping (WebScrape Klasörü)

**Teknoloji:**
- **Python**
- **Selenium WebDriver** - Tarayıcı otomasyonu
- **Pandas** - Veri işleme ve CSV export

**Kaynak:**
- **Migros.com.tr** - Türkiye'nin önde gelen market zinciri

**İşlem Akışı:**

1. **Kategori Listesi**: 50+ kategori için URL'ler tanımlanmış
   - Süt ve Kahvaltılık ürünleri
   - Temel gıda ürünleri
   - İçecekler
   - Atıştırmalıklar
   - Dondurma
   - Fırın ve pastane ürünleri

2. **Filtreleme**: 
   - "Reyondan" markası hariç tutulur
   - Diğer tüm markalar seçilir

3. **Ürün Toplama**:
   - Her kategori sayfasından ürün linkleri toplanır
   - Sayfalama desteği (maksimum 5 sayfa)
   - Her kategoriden maksimum 200 ürün

4. **Ürün Detayları**:
   - Ürün adı
   - Fiyat
   - Marka
   - Resim URL'i
   - Kategori bilgileri
   - İçindekiler listesi
   - Besin değerleri tablosu

5. **Veri Export**:
   - Her kategori için ayrı CSV dosyası oluşturulur
   - UTF-8 BOM encoding (Excel uyumluluğu için)

**Örnek Dosyalar:**
- `migros_filtered_products.csv`
- `Zeytin_urunler.csv`
- `turkey_openfoodfacts_products.csv`

### CSV İşleme (ProductService)

**İşlem Akışı:**

1. **CSV Yükleme**: Admin panelinden CSV dosyası yüklenir
2. **Hangfire Job**: Arka plan işi olarak `ProductCsvProcessor` çalışır
3. **Veri Ayrıştırma**:
   - CsvHelper ile CSV okunur
   - Her satır `ProductCsvModel` DTO'suna dönüştürülür
   - İçerikler JSON formatında parse edilir
   - Besin değerleri JSON formatında parse edilir

4. **Veritabanına Kayıt**:
   - **PostgreSQL**: Product, Brand, Category bilgileri
   - **MongoDB**: ProductIngredients, ProductNutritionFacts (transaction ile)

5. **Event Publishing**:
   - İşlem başarılı/başarısız olduğunda RabbitMQ'ya event gönderilir
   - `CsvProcessedEvent` mesajı yayınlanır
   - NotificationService bu event'i dinler ve WebSocket ile bildirim gönderir

**Hata Yönetimi:**
- SQL başarılı ama MongoDB başarısız olursa transaction rollback yapılır
- Hatalı satırlar loglanır ve işleme devam edilir
- İşlem sonunda CSV dosyası silinir

---

## 💻 Frontend Teknolojileri

### 1. Web Admin Panel (IyisiniSecAdmin)

**Teknoloji Stack:**
- **React 19.1.1** - UI kütüphanesi
- **TypeScript 5.9.3** - Tip güvenliği
- **Vite 7.1.7** - Build tool ve dev server
- **React Router DOM 7.9.5** - Routing
- **Redux Toolkit 2.9.2** - State management
- **TailwindCSS 4.1.16** - CSS framework
- **JWT Decode** - Token işleme

**Özellikler:**
- **Dashboard**: Genel istatistikler ve özet bilgiler
- **Ürün Yönetimi**: Ürün listesi, ekleme, düzenleme, inceleme
- **Kategori Yönetimi**: Kategori CRUD işlemleri
- **Marka Yönetimi**: Marka yönetimi
- **Kullanıcı Yönetimi**: Kullanıcı listesi ve yönetimi
- **Diyet Tercihleri**: Diyet tercihleri yönetimi
- **Toplu İşlemler**: CSV yükleme ve toplu işlemler
- **Gerçek Zamanlı Bildirimler**: WebSocket ile anlık bildirimler

**Sayfa Yapısı:**
- `Login` - Giriş sayfası
- `Dashboard` - Ana sayfa
- `Products` - Ürün listesi ve yönetimi
- `ProductReview` - Ürün inceleme sayfası
- `Categories` - Kategori yönetimi
- `Brands` - Marka yönetimi
- `Users` - Kullanıcı yönetimi
- `DietaryPreferences` - Diyet tercihleri
- `BulkOperations` - Toplu işlemler

**Güvenlik:**
- JWT token tabanlı kimlik doğrulama
- Protected routes (sadece admin erişimi)
- Token yenileme mekanizması
- Unauthorized sayfası

**State Management:**
- Redux Toolkit ile global state yönetimi
- Auth context ile kullanıcı durumu yönetimi

### 2. Mobile App (Android)

**Teknoloji Stack:**
- **Kotlin** - Programlama dili
- **Jetpack Compose** - Modern UI framework
- **CameraX** - Kamera entegrasyonu
- **ML Kit Barcode Scanning** - Barkod okuma
- **Retrofit 2.9.0** - HTTP client
- **Gson** - JSON serialization
- **Glide** - Görsel yükleme
- **Navigation Component** - Sayfa geçişleri
- **ViewModel** - UI state yönetimi

**Özellikler:**
- **Barkod Tarama**: Kamera ile barkod okuma
- **Ürün Arama**: Barkod veya ürün adı ile arama
- **Ürün Detayları**: İçerikler, besin değerleri, analiz sonuçları
- **Kullanıcı Profili**: Tercihler ve favoriler
- **Google OAuth**: Keycloak üzerinden Google ile giriş
- **Offline Destek**: Cache mekanizması

**API Entegrasyonu:**
- API Gateway üzerinden tüm servislere erişim
- Retrofit ile RESTful API çağrıları
- JWT token ile kimlik doğrulama
- Keycloak ile OAuth akışı

**Kamera Özellikleri:**
- CameraX ile kamera erişimi
- ML Kit ile gerçek zamanlı barkod tarama
- Galeri'den görsel seçme desteği
- İzin yönetimi (Accompanist Permissions)

**Ağ Yapılandırması:**
- `localhost:5241` - API Gateway
- `localhost:8080` - Keycloak
- Network security config ile HTTPS/HTTP ayarları

---

## 🗄️ Veritabanı Yapılandırması

### PostgreSQL Veritabanları

#### 1. ProductService Database
- **Ürünler**: Product, Brand, Category, ProductImage, ProductVariants
- **İlişkiler**: Product → Brand, Product → Category (Many-to-One)

#### 2. UserService Database (UserPreferencesDb)
- **Kullanıcılar**: User
- **Tercihler**: DietaryPreference, UserDietaryPreference (Many-to-Many)
- **Favoriler**: FavoriteProduct

#### 3. NotificationService Database (Neon PostgreSQL)
- **Bildirimler**: Notification

#### 4. ProductAnalyzerService Database
- **Kurallar**: Rule, Category
- **İlişkiler**: Rule → Category (Many-to-One, nullable)

### MongoDB (ProductService)

**Database**: `iyisinisec-productdb-nosql`

**Collections:**
- **ProductIngredients**: Ürün içerikleri (nested structure)
- **ProductNutritionFacts**: Besin değerleri

**Neden MongoDB?**
- İçerik ve besin değeri verileri esnek yapıdadır
- Nested document desteği
- Hızlı okuma performansı
- Ürün versiyonlama için snapshot desteği

---

## 🔄 Servisler Arası İletişim

### 1. HTTP/REST İletişimi

Tüm servisler arası iletişim **API Gateway** üzerinden yapılır:
- Client → API Gateway → Microservice
- YARP reverse proxy ile yönlendirme
- Load balancing desteği

### 2. Event-Driven İletişim (RabbitMQ)

**Kuyruklar:**
- `csv-processed-event-queue`: CSV işleme tamamlandığında event

**Event Flow:**
```
ProductService (CSV Processor)
    ↓ (Publish Event)
RabbitMQ Queue
    ↓ (Consume)
NotificationService
    ↓ (Broadcast)
WebSocket Clients (Admin Panel)
```

**Event Yapısı:**
```csharp
public class CsvProcessedEvent
{
    public bool IsSuccess { get; set; }
    public string Message { get; set; }
}
```

### 3. WebSocket İletişimi

**Kullanım:**
- Admin paneli gerçek zamanlı bildirimler için
- NotificationService WebSocket hub'ı üzerinden
- RabbitMQ event'leri WebSocket ile broadcast edilir

**Bağlantı:**
- `ws://localhost:8080/ws/admin`

---

## 🔐 Güvenlik ve Kimlik Doğrulama

### Keycloak Entegrasyonu

**Özellikler:**
- **SSO (Single Sign-On)**: Tek giriş ile tüm servislere erişim
- **OAuth 2.0 / OpenID Connect**: Standart kimlik doğrulama protokolleri
- **Google OAuth**: Google hesabı ile giriş
- **JWT Tokens**: Access token ve refresh token
- **Realm**: `iyisinisec-auth`

**Client'lar:**
- `admin-cli`: Admin paneli için
- `admin-web-client`: Web uygulaması için
- `mobile-client`: Mobil uygulama için

**Token Yapısı:**
- Access Token: API çağrıları için
- Refresh Token: Token yenileme için
- ID Token: Kullanıcı bilgileri için

### JWT Authentication

**UserService:**
- JWT Bearer authentication middleware
- Token validation
- Claims-based authorization

**Frontend:**
- Token localStorage'da saklanır
- Her API çağrısında Authorization header'da gönderilir
- Token expire olduğunda refresh token ile yenilenir

### CORS Yapılandırması

**API Gateway:**
- `http://localhost:5173` (Vite dev server) için CORS açık
- Tüm header ve method'lara izin verilir

---

## 📦 Bağımlılıklar ve Versiyonlar

### Backend

**.NET Servisleri:**
- .NET 8.0 / .NET 10.0
- Entity Framework Core
- MediatR
- Hangfire
- MassTransit
- AutoMapper
- Swagger/OpenAPI

**Go Servisi:**
- Go 1.23.1
- Gin 1.11.0
- GORM 1.31.0
- Gorilla WebSocket
- RabbitMQ Client (streadway/amqp)

**Python Servisi:**
- Python 3.x
- SQLAlchemy
- python-dotenv

### Frontend

**Web:**
- React 19.1.1
- TypeScript 5.9.3
- Vite 7.1.7
- Redux Toolkit 2.9.2
- TailwindCSS 4.1.16

**Mobile:**
- Kotlin
- Android SDK 36
- Jetpack Compose
- CameraX
- ML Kit
- Retrofit 2.9.0

---

## 🚀 Deployment ve Çalıştırma

### Gereksinimler

1. **Veritabanları:**
   - PostgreSQL (yerel veya Neon)
   - MongoDB

2. **Mesaj Kuyruğu:**
   - RabbitMQ

3. **Kimlik Yönetimi:**
   - Keycloak (Port: 8080)

4. **Geliştirme Ortamı:**
   - .NET SDK 8.0+
   - Go 1.23+
   - Python 3.x
   - Node.js 18+
   - Android Studio (mobil uygulama için)

### Servis Portları

- **API Gateway**: 5241
- **ProductService**: 7275
- **UserService**: 7127
- **NotificationService**: 8080
- **Keycloak**: 8080
- **Web Admin Panel**: 5173 (Vite dev server)

### Ortam Değişkenleri

Her servis için `.env` dosyası veya `appsettings.json` içinde:
- Veritabanı bağlantı string'leri
- RabbitMQ URL
- Keycloak yapılandırması
- Cloudflare Image Service API key'leri

---

## 📝 Sonuç

İyisiniSec projesi, modern mikroservis mimarisi kullanarak geliştirilmiş, ölçeklenebilir ve bakımı kolay bir sistemdir. Farklı teknolojilerin bir arada kullanılması, her servisin kendi ihtiyacına göre en uygun teknolojiyi seçmesine olanak sağlamıştır. Event-driven mimari ile servisler arası gevşek bağlantı sağlanmış, gerçek zamanlı bildirimler WebSocket ile desteklenmiştir.

Proje, tüketicilere sağlıklı ürün seçiminde yardımcı olmayı hedefleyen, kapsamlı bir ürün analiz ve öneri platformudur.


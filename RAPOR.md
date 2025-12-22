# İyisiniSec - Kapsamlı Teknik Dokümantasyon

## 📑 İçindekiler

1. [Proje Genel Bakış](#proje-genel-bakış)
2. [Mimari Genel Bakış](#mimari-genel-bakış)
3. [Modül Bazlı Detaylı Analiz](#modül-bazlı-detaylı-analiz)
   - [API Gateway Modülü](#1-api-gateway-modülü-isapigateway)
   - [ProductService Modülü](#2-productservice-modülü-isproductservice)
   - [UserService Modülü](#3-userservice-modülü-isuseriamservice)
   - [NotificationService Modülü](#4-notificationservice-modülü)
   - [ProductAnalyzerService Modülü](#5-productanalyzerservice-modülü)
   - [Web Admin Panel Modülü](#6-web-admin-panel-modülü-iyisinisecadmin)
   - [Mobile App Modülü](#7-mobile-app-modülü-android)
   - [Web Scraping Modülü](#8-web-scraping-modülü-webscrape)
4. [Veritabanı Şemaları](#veritabanı-şemaları)
5. [API Dokümantasyonu](#api-dokümantasyonu)
6. [Deployment ve Kurulum](#deployment-ve-kurulum)
7. [Geliştirme Rehberi](#geliştirme-rehberi)

---

## 🎯 Proje Genel Bakış

**İyisiniSec**, tüketicilerin ürünleri sağlık kriterlerine göre değerlendirmelerine yardımcı olan, mikroservis mimarisi ile geliştirilmiş kapsamlı bir ürün analiz ve öneri platformudur.

### Temel Özellikler

- ✅ **Akıllı Ürün Analizi**: Ürün içerikleri ve besin değerlerini analiz ederek sağlık uyarıları sunar
- 📱 **Barkod Tarama**: Mobil uygulama ile anlık barkod okuma ve ürün bilgisi erişimi
- 👤 **Kişiselleştirilmiş Öneriler**: Kullanıcı tercihleri ve alerji bilgilerine göre özelleştirilmiş ürün önerileri
- 🖥️ **Admin Yönetim Paneli**: Kapsamlı ürün, kategori ve marka yönetimi
- 🔔 **Gerçek Zamanlı Bildirimler**: WebSocket tabanlı anlık bildirim sistemi
- 📊 **Toplu Veri İşleme**: CSV ile toplu ürün yükleme ve işleme
- 🔍 **Kural Tabanlı Analiz**: Kategori bazlı ve genel kurallarla ürün değerlendirme

---

## 🏗️ Mimari Genel Bakış

Proje **mikroservis mimarisi** ve **event-driven architecture** prensiplerine göre tasarlanmıştır. Her servis bağımsız olarak geliştirilebilir, deploy edilebilir ve ölçeklenebilir.

```
┌─────────────────────────────────────────────────────────────┐
│              API Gateway (YARP) - Port: 5241                │
│         Tüm isteklerin tek giriş noktası                     │
└──────────────┬──────────────────────────────────────────────┘
               │
    ┌──────────┼──────────┐
    │          │          │
    ▼          ▼          ▼
┌─────────┐ ┌─────────┐ ┌──────────────┐
│Product  │ │  User   │ │Notification  │
│Service  │ │ Service │ │  Service     │
│:7275    │ │ :7127   │ │ :8080        │
└─────────┘ └─────────┘ └──────────────┘
    │          │              │
    │          │              │
    ▼          ▼              ▼
┌─────────────────────────────────────────────┐
│  PostgreSQL  │  MongoDB  │  RabbitMQ        │
│  (SQL)       │  (NoSQL)  │  (Message Queue) │
└─────────────────────────────────────────────┘
         │
         ▼
┌─────────────────────┐
│ ProductAnalyzer     │
│ Service (Python)    │
│ Kural Tabanlı Analiz│
└─────────────────────┘
```

### Mimari Prensipler

- **Separation of Concerns**: Her servis kendi sorumluluğuna odaklanır
- **Database per Service**: Her servis kendi veritabanına sahiptir
- **API Gateway Pattern**: Tüm client istekleri gateway üzerinden geçer
- **Event-Driven Communication**: Servisler arası gevşek bağlantı için RabbitMQ
- **CQRS Pattern**: ProductService'te command ve query ayrımı
- **Hybrid Database**: SQL (PostgreSQL) ve NoSQL (MongoDB) birlikte kullanımı

---

## 🔍 Modül Bazlı Detaylı Analiz

### 1. API Gateway Modülü (IS.APIGateway)

#### Genel Bakış
Tüm mikroservislere tek noktadan erişim sağlayan reverse proxy servisi.

#### Teknoloji Stack
- **.NET 10.0** (C#)
- **YARP (Yet Another Reverse Proxy)** - Microsoft'un production-ready reverse proxy çözümü
- **CORS** desteği

#### Yapılandırma

**Program.cs:**
```csharp
builder.Services.AddReverseProxy()
    .LoadFromConfig(builder.Configuration.GetSection("ReverseProxy"));
```

**Özellikler:**
- ✅ Tüm mikroservislere tek noktadan erişim
- ✅ Load balancing (RoundRobin algoritması)
- ✅ HTTPS yapılandırması
- ✅ CORS yönetimi
- ✅ Yönlendirme kuralları JSON tabanlı yapılandırma

#### Route Yapılandırması

| Route Pattern | Target Service | Port | Açıklama |
|--------------|----------------|------|----------|
| `/notification/{**catch-all}` | NotificationService | 8080 | Bildirim servisi |
| `/products/{**catch-all}` | ProductService | 7275 | Ürün yönetimi |
| `/brands/{**catch-all}` | ProductService | 7275 | Marka yönetimi |
| `/categories/{**catch-all}` | ProductService | 7275 | Kategori yönetimi |
| `/api/auth/{**catch-all}` | UserService | 7127 | Kimlik doğrulama |
| `/api/Preferences/{**catch-all}` | UserService | 7127 | Kullanıcı tercihleri |
| `/api/users/{**catch-all}` | UserService | 7127 | Kullanıcı yönetimi |

#### Load Balancing
- **Policy**: RoundRobin
- **Timeout**: 1 dakika
- **HTTP Version**: 2.0
- **SSL Certificate Validation**: Development ortamında devre dışı

---

### 2. ProductService Modülü (IS.ProductService)

#### Genel Bakış
Ürün, kategori ve marka yönetiminden sorumlu ana servis. CQRS pattern ve hybrid database (PostgreSQL + MongoDB) kullanır.

#### Teknoloji Stack
- **.NET 8.0** (C#)
- **CQRS Pattern** (MediatR)
- **Entity Framework Core** (PostgreSQL ORM)
- **MongoDB.Driver** (NoSQL)
- **Hangfire** (Background Jobs)
- **MassTransit** (RabbitMQ)
- **CsvHelper** (CSV Processing)
- **Cloudflare Images API** (Image Storage)

#### Mimari Katmanlar

##### 2.1 Domain Layer (`IS.ProductService.Domain`)

**Entity'ler:**

**Product** (PostgreSQL):
```csharp
public class Product : BaseEntity
{
    public string ProductName { get; set; }
    public DateTime CreatedAt { get; set; }
    public bool IsFinal { get; set; }  // Onay durumu
    public string BrandId { get; set; }
    public string CategoryId { get; set; }
    
    // Navigation Properties
    public Category Category { get; set; }
    public Brand Brand { get; set; }
    public List<ProductImage> ProductImages { get; set; }
    public List<ProductVariants> ProductVariants { get; set; }
}
```

**Brand** (PostgreSQL):
```csharp
public class Brand : BaseEntity
{
    public string BrandName { get; set; }
}
```

**Category** (PostgreSQL - Hierarchical):
```csharp
public class Category : BaseEntity
{
    public string CategoryName { get; set; }
    public string? ParentId { get; set; }  // Hiyerarşik yapı
    public string? ImageUrl { get; set; }
}
```

**ProductIngredients** (MongoDB):
```csharp
public class ProductIngredients : BaseEntity
{
    public string ProductId { get; set; }
    public List<Ingredient> Ingredients { get; set; }
    public DateTime LastUpdatedAt { get; set; }
}

public class Ingredient
{
    public string Name { get; set; }
    public decimal? Percentage { get; set; }
    public string? ECode { get; set; }
    public List<Ingredient>? SubIngredients { get; set; }  // Nested structure
}
```

**ProductNutritionFacts** (MongoDB):
```csharp
public class ProductNutritionFacts : BaseEntity
{
    public string ProductId { get; set; }
    public string ServingSize { get; set; } = "100g/ml";
    public double? Calories { get; set; }
    public double? Fat { get; set; }
    public double? SaturatedFat { get; set; }
    public double? TransFat { get; set; }
    public double? Carbohydrate { get; set; }
    public double? Fibre { get; set; }
    public double? Sugars { get; set; }
    public double? Protein { get; set; }
    public Dictionary<string, object>? ExtraFields { get; set; }  // Esnek alanlar
}
```

**ProductImage** (PostgreSQL):
- Ürün görselleri için Cloudflare Images API kullanılır
- Her görsel için URL ve sıralama bilgisi saklanır

**ProductVariants** (PostgreSQL):
- Ürün varyantları (barkod, boyut, vb.)
- Bir ürünün birden fazla varyantı olabilir

##### 2.2 Application Layer (`IS.ProductService.Application`)

**CQRS Yapısı:**

**Commands (Write Operations):**
- `CreateAdminProductCommand` - Admin tarafından ürün oluşturma
- `CreateUserProductCommand` - Kullanıcı tarafından ürün önerisi
- `CreateProductsWithCSVCommand` - CSV ile toplu ürün yükleme
- `UpdateProductCommand` - Ürün güncelleme
- `DeleteProductCommand` - Ürün silme
- `ApproveProductCommand` - Ürün onaylama
- `CreateCategoryCommand` - Kategori oluşturma
- `UpdateCategoryCommand` - Kategori güncelleme
- `DeleteCategoryCommand` - Kategori silme
- `CreateBrandCommand` - Marka oluşturma
- `DeleteBrandCommand` - Marka silme
- `CreateProductIngredientsCommand` - İçerik bilgisi ekleme
- `UpdateProductIngredientsCommand` - İçerik bilgisi güncelleme
- `CreateProductNutritionFactsCommand` - Besin değeri ekleme
- `UpdateProductNutritionFactsCommand` - Besin değeri güncelleme

**Queries (Read Operations):**
- `GetAllProductsQuery` - Sayfalanmış ürün listesi
- `GetProductDetailsQuery` - Ürün detayları
- `GetProductByBarcodeQuery` - Barkod ile ürün arama
- `GetPendingProductsQuery` - Onay bekleyen ürünler
- `GetProductsByRecursiveCategoryIdQuery` - Kategori ve alt kategorilerdeki ürünler
- `GetUserFavoriteProductsQuery` - Kullanıcı favori ürünleri
- `GetProductIngredientsAndNutritionQuery` - Ürün içerik ve besin değerleri
- `GetAllCategoriesWithoutPagingQuery` - Tüm kategoriler
- `GetAllParentCategoriesQuery` - Ana kategoriler
- `GetAllChildCategoriesByParentIdQuery` - Alt kategoriler
- `GetCategoryBreadcrumbQuery` - Kategori breadcrumb
- `GetAllBrandsQuery` - Tüm markalar

**Handler Pattern:**
Her command ve query için özel handler sınıfları:
```csharp
public class CreateAdminProductCommandHandler : IRequestHandler<CreateAdminProductCommand>
{
    // 1. PostgreSQL'e Product kaydet
    // 2. MongoDB'ye Ingredients ve NutritionFacts kaydet (Transaction)
    // 3. Cloudflare'e görselleri yükle
    // 4. ProductImages kaydet
}
```

##### 2.3 Infrastructure Layer (`IS.ProductService.Infrastructure`)

**Özellikler:**

**1. MongoDB Integration:**
- `MongoDbContext` - MongoDB bağlantı yönetimi
- `MongoUnitOfWork` - Transaction yönetimi
- `WriteRepositoryNoSQL<T>` - Generic write repository
- `ReadRepositoryNoSQL<T>` - Generic read repository

**2. RabbitMQ Integration (MassTransit):**
- `CsvProcessedEvent` - CSV işleme tamamlandığında yayınlanan event
- `IPublishEndpoint` - Event publishing

**3. Cloudflare Images Service:**
- `CloudflareImageService` - Görsel yükleme servisi
- Klasör bazlı organizasyon (`products`, `categories`, vb.)

**4. Background Jobs (Hangfire):**
- `ProductCsvProcessor` - CSV dosya işleme job'u
- Hangfire Dashboard: `/hangfire`

##### 2.4 Persistence Layer (`IS.ProductService.Persistence`)

**PostgreSQL Context:**
- `PostgreDBContext` - Entity Framework Core DbContext
- Migration desteği
- `IUnitOfWork` pattern

**Repository Pattern:**
- `IWriteRepositorySQL<T>` / `WriteRepositorySQL<T>` - Generic write operations
- `IReadRepositorySQL<T>` / `ReadRepositorySQL<T>` - Generic read operations
- `IProductRepository` / `ProductRepository` - Product-specific operations
- `ICategoryRepository` / `CategoryRepository` - Category-specific operations

**MongoDB Repository:**
- `IWriteRepositoryNoSQL<T>` / `WriteRepositoryNoSQL<T>`
- `IReadRepositoryNoSQL<T>` / `ReadRepositoryNoSQL<T>`
- `IMongoUnitOfWork` / `MongoUnitOfWork` - Transaction management

##### 2.5 WebAPI Layer (`IS.ProductService.WebAPI`)

**Endpoint Yapısı (Minimal API):**

**Product Endpoints:**
- `POST /products/admin` - Admin ürün oluşturma (form-data, görseller dahil)
- `POST /products/csv` - CSV yükleme
- `GET /products` - Ürün listesi (pagination, filtering)
- `GET /products/{id}/details` - Ürün detayları
- `GET /products/{id}/ingredients-nutritions` - İçerik ve besin değerleri
- `GET /products/barcode/{barcode}` - Barkod ile arama
- `GET /products/category/{categoryId}` - Kategoriye göre ürünler (recursive)
- `GET /products/pending` - Onay bekleyen ürünler
- `GET /products/count` - Toplam ürün sayısı
- `GET /products/pending-count` - Onay bekleyen ürün sayısı
- `POST /products/{id}/images` - Ürün görseli ekleme
- `POST /products/add-barcode` - Barkod ekleme
- `GET /products/list-barcode` - Ürün barkodları
- `POST /products/favorites` - Favori ürünler
- `PUT /products/{id}/approve` - Ürün onaylama

**Category Endpoints:**
- `GET /categories` - Kategori listesi
- `POST /categories` - Kategori oluşturma
- `PUT /categories/{id}` - Kategori güncelleme
- `DELETE /categories/{id}` - Kategori silme
- `GET /categories/parents` - Ana kategoriler
- `GET /categories/{id}/children` - Alt kategoriler
- `GET /categories/{id}/breadcrumb` - Breadcrumb

**Brand Endpoints:**
- `GET /brands` - Marka listesi
- `POST /brands` - Marka oluşturma
- `DELETE /brands/{id}` - Marka silme

#### CSV İşleme Akışı

1. **CSV Yükleme**: Admin panelinden CSV dosyası yüklenir
2. **Hangfire Job**: `ProductCsvProcessor.ProcessCsv()` arka planda çalışır
3. **Veri Ayrıştırma**:
   - CsvHelper ile CSV okunur
   - Her satır `ProductCsvModel` DTO'suna dönüştürülür
   - İçerikler ve besin değerleri JSON formatında parse edilir
4. **Veritabanına Kayıt**:
   - **PostgreSQL**: Product, Brand, Category (bulk insert)
   - **MongoDB**: ProductIngredients, ProductNutritionFacts (transaction ile)
5. **Event Publishing**:
   - Başarılı/başarısız durumda `CsvProcessedEvent` RabbitMQ'ya gönderilir
   - NotificationService bu event'i dinler ve WebSocket ile bildirim gönderir
6. **Temizlik**: İşlem sonunda CSV dosyası silinir

**Hata Yönetimi:**
- SQL başarılı ama MongoDB başarısız olursa transaction rollback
- Hatalı satırlar loglanır, işleme devam edilir
- Event her durumda yayınlanır (success/failure)

---

### 3. UserService Modülü (IS.UserIAMService)

#### Genel Bakış
Kullanıcı yönetimi, kimlik doğrulama ve kullanıcı tercihlerinden sorumlu servis. Keycloak entegrasyonu ile SSO sağlar.

#### Teknoloji Stack
- **.NET 8.0** (C#)
- **Entity Framework Core** (PostgreSQL)
- **Keycloak** (Identity & Access Management)
- **JWT Bearer Authentication**
- **AutoMapper** (DTO Mapping)
- **Swagger/OpenAPI** (API Documentation)

#### Mimari Yapı

##### 3.1 Entities

**User** (PostgreSQL):
```csharp
public class User
{
    public string Id { get; set; }  // Keycloak User ID
    public string Username { get; set; }
    public string Email { get; set; }
    public string FirstName { get; set; }
    public string LastName { get; set; }
    public DateTime CreatedAt { get; set; }
}
```

**DietaryPreference** (PostgreSQL):
```csharp
public class DietaryPreference
{
    public string Id { get; set; }
    public string Name { get; set; }  // "Vegan", "Gluten-Free", vb.
    public string? Description { get; set; }
    public DietaryPreferenceType Type { get; set; }  // Enum
}
```

**UserDietaryPreference** (Many-to-Many):
- User ve DietaryPreference arası ilişki tablosu

**FavoriteProduct** (PostgreSQL):
```csharp
public class FavoriteProduct
{
    public string Id { get; set; }
    public string UserId { get; set; }
    public string ProductId { get; set; }
    public DateTime AddedAt { get; set; }
}
```

##### 3.2 Services

**KeycloakService:**
- Keycloak Admin API entegrasyonu
- Kullanıcı kayıt, giriş, token yenileme
- OAuth 2.0 / OpenID Connect akışı
- Google OAuth desteği

**KeyCloakUserService:**
- Keycloak'tan kullanıcı bilgilerini çekme
- Kullanıcı arama ve filtreleme
- Kullanıcı güncelleme ve silme
- Son kayıt olan kullanıcıları getirme

**UserService:**
- Local veritabanındaki kullanıcı bilgilerini yönetme
- Profil güncelleme
- Kullanıcı silme

**HybridAuthService:**
- Keycloak ve local database senkronizasyonu
- Google OAuth ile giriş yapan kullanıcıları local DB'ye kaydetme
- Kullanıcı tercihlerini senkronize etme

**DietaryPreferenceService:**
- Diyet tercihleri CRUD işlemleri
- Tercih listesi ve filtreleme

**UserDietaryPreferenceService:**
- Kullanıcı-tercih ilişkilerini yönetme
- Kullanıcının tercihlerini getirme/güncelleme

**FavoriteProductService:**
- Favori ürün ekleme/çıkarma
- Kullanıcının favori ürünlerini listeleme

##### 3.3 Controllers

**AuthController:**
- `POST /api/auth/LoginMobile` - Mobil uygulama girişi
- `POST /api/auth/LoginAdminWeb` - Admin panel girişi
- `POST /api/auth/Register` - Kullanıcı kaydı
- `POST /api/auth/RefreshToken` - Token yenileme
- `POST /api/auth/Logout` - Çıkış
- `POST /api/auth/ForceLogout` - Zorla çıkış (admin)
- `POST /api/auth/SyncGoogleUser` - Google OAuth senkronizasyonu

**UsersController:**
- `GET /api/users` - Tüm kullanıcılar (pagination)
- `GET /api/users/profile/{userId}` - Kullanıcı profili
- `GET /api/users/search` - Kullanıcı arama

**PreferencesController:**
- `GET /api/Preferences/dietary` - Diyet tercihleri listesi
- `POST /api/Preferences/dietary` - Diyet tercihi oluşturma
- `GET /api/Preferences/user/{userId}` - Kullanıcının tercihleri
- `PUT /api/Preferences/user/{userId}` - Kullanıcı tercihlerini güncelleme
- `GET /api/Preferences/favorites/{userId}` - Favori ürünler
- `POST /api/Preferences/favorites` - Favori ürün ekleme
- `DELETE /api/Preferences/favorites/{id}` - Favori ürün silme

#### Keycloak Yapılandırması

**Realm**: `iyisinisec-auth`

**Clients:**
- `admin-cli` - Admin paneli için
- `admin-web-client` - Web uygulaması için
- `mobile-client` - Mobil uygulama için

**Authentication Flow:**
1. Kullanıcı giriş yapar (username/password veya Google OAuth)
2. Keycloak JWT token döner (access_token, refresh_token, id_token)
3. Token her API çağrısında Authorization header'da gönderilir
4. UserService token'ı validate eder
5. Token expire olduğunda refresh_token ile yenilenir

---

### 4. NotificationService Modülü

#### Genel Bakış
Gerçek zamanlı bildirimler ve event-driven iletişimden sorumlu servis. Go ile yazılmıştır.

#### Teknoloji Stack
- **Go 1.23.1**
- **Gin Framework** - HTTP web framework
- **GORM** - PostgreSQL ORM
- **Gorilla WebSocket** - WebSocket desteği
- **RabbitMQ** (streadway/amqp) - Message queue
- **PostgreSQL** (Neon) - Veritabanı

#### Mimari Yapı

##### 4.1 Domain Models

**Notification** (PostgreSQL):
```go
type Notification struct {
    ID        uint      `gorm:"primaryKey"`
    UserID    string    `gorm:"index"`
    Title     string
    Message   string
    Type      string    // "info", "warning", "error", "success"
    IsRead    bool      `gorm:"default:false"`
    CreatedAt time.Time
}
```

##### 4.2 WebSocket Hub

**Hub Yapısı:**
```go
type Hub struct {
    clients    map[*Client]bool
    broadcast  chan []byte
    register   chan *Client
    unregister chan *Client
    mu         sync.RWMutex
}
```

**Özellikler:**
- Thread-safe client yönetimi (mutex ile)
- Broadcast mesajları tüm bağlı client'lara gönderir
- Client bağlantı/kopma yönetimi
- Client sayısı takibi

**Endpoint**: `ws://localhost:8080/ws/admin`

##### 4.3 RabbitMQ Consumer

**Queue**: `csv-processed-event-queue`

**Event Yapısı:**
```go
type CsvProcessedEvent struct {
    IsSuccess bool   `json:"isSuccess"`
    Message   string `json:"message"`
}
```

**İşlem Akışı:**
1. ProductService CSV işleme tamamlandığında event yayınlar
2. NotificationService consumer event'i alır
3. Notification veritabanına kaydedilir
4. WebSocket hub üzerinden tüm bağlı client'lara broadcast edilir
5. Admin paneli gerçek zamanlı bildirim alır

##### 4.4 HTTP Endpoints

**Notification Endpoints:**
- `POST /api/notifications` - Bildirim oluşturma
- `GET /api/notifications/:id` - Bildirim detayı
- `DELETE /api/notifications/:id` - Bildirim silme
- `PUT /api/notifications/:id/status` - Bildirim durumu güncelleme
- `GET /api/notifications/user/:userId` - Kullanıcı bildirimleri
- `GET /api/notifications/user/:userId/unread` - Okunmamış bildirimler
- `GET /api/notifications/admin` - Admin bildirimleri

**WebSocket Endpoint:**
- `GET /ws/admin` - WebSocket bağlantısı

---

### 5. ProductAnalyzerService Modülü

#### Genel Bakış
Ürün içeriklerini ve besin değerlerini analiz eden, kural tabanlı değerlendirme yapan Python servisi.

#### Teknoloji Stack
- **Python 3.x**
- **SQLAlchemy** - ORM
- **PostgreSQL** - Veritabanı
- **python-dotenv** - Environment variables

#### Mimari Yapı

##### 5.1 Database Models

**Category:**
```python
class Category(Base):
    __tablename__ = "categories"
    id = Column(Integer, primary_key=True)
    name = Column(String(100), nullable=False)
```

**Rule:**
```python
class Rule(Base):
    __tablename__ = "rules"
    id = Column(Integer, primary_key=True)
    category_id = Column(Integer, ForeignKey("categories.id"), nullable=True)
    rule_name = Column(String(200), nullable=False)
    rule_type = Column(String(50), nullable=False)  # "RANGE", "BLACKLIST", "BOOL"
    target_field = Column(String(100), nullable=False)  # "nutriments.fat", "ingredients_text"
    logic_config = Column(JSONB, nullable=False)  # {"min": 20} veya {"keywords": ["palm"]}
    explanation_template = Column(Text)
    severity = Column(String(20), default='INFO')  # "INFO", "WARNING", "ERROR"
    source_reference = Column(String(255))
```

##### 5.2 Analyzer Logic

**SmartProductAnalyzer Sınıfı:**

**Kural Tipleri:**

1. **BLACKLIST**:
   - Yasaklı içerik kontrolü
   - `logic_config`: `{"keywords": ["palm", "glikoz"]}`
   - İçerik metninde yasaklı kelimeleri arar

2. **RANGE**:
   - Besin değeri aralık kontrolü
   - `logic_config`: `{"min": 20}` veya `{"min": 0, "max": 10}`
   - Sayısal değerin belirtilen aralıkta olup olmadığını kontrol eder

3. **BOOL**:
   - Boolean kontrol
   - `logic_config`: `{"expected": true}`
   - Değerin beklenen boolean değere eşit olup olmadığını kontrol eder

**Analiz Akışı:**
1. Ürün verisi ve kategori ID alınır
2. Kategoriye özel kurallar ve genel kurallar getirilir
3. Her kural için:
   - `target_field` (örn: `nutriments.fat`) ürün verisinden çıkarılır
   - Kural tipine göre değerlendirme yapılır
   - Kural tetiklenirse sonuç listesine eklenir
4. Sonuçlar severity ve açıklama ile döner

**Örnek Kural (rules.json):**
```json
{
  "category_name": "Peynir",
  "rules": [
    {
      "rule_name": "Koruyucu İçerir",
      "rule_type": "BLACKLIST",
      "target_field": "ingredients_text",
      "logic_config": {
        "keywords": ["sorbat", "benzoat", "nitrit"]
      },
      "explanation_template": "Ürün koruyucu madde içermektedir.",
      "severity": "WARNING",
      "source_reference": "Gıda Katkı Maddeleri Yönetmeliği"
    },
    {
      "rule_name": "Yüksek Yağ Oranı",
      "rule_type": "RANGE",
      "target_field": "nutriments.fat",
      "logic_config": {
        "min": 20
      },
      "explanation_template": "Bu peynir yüksek yağ oranına sahiptir (%20+).",
      "severity": "INFO",
      "source_reference": "Beslenme Rehberi"
    }
  ]
}
```

**Genel Kurallar:**
- `category_name: "Genel"` olan kurallar tüm ürünler için geçerlidir
- Kategoriye özel kurallar + genel kurallar birlikte uygulanır

---

### 6. Web Admin Panel Modülü (IyisiniSecAdmin)

#### Genel Bakış
React ve TypeScript ile geliştirilmiş, admin işlemleri için kapsamlı web arayüzü.

#### Teknoloji Stack
- **React 19.1.1** - UI library
- **TypeScript 5.9.3** - Type safety
- **Vite 7.1.7** - Build tool & dev server
- **React Router DOM 7.9.5** - Routing
- **Redux Toolkit 2.9.2** - State management
- **TailwindCSS 4.1.16** - CSS framework
- **JWT Decode** - Token parsing

#### Proje Yapısı

```
src/
├── app/                    # API clients & Redux store
│   ├── api.ts             # Base API configuration
│   ├── authApi.ts         # Authentication API
│   ├── productApi.ts      # Product API
│   ├── categoryApi.ts    # Category API
│   ├── brandApi.ts       # Brand API
│   ├── userApi.ts        # User API
│   ├── preferencesApi.ts # Preferences API
│   └── store.ts          # Redux store configuration
├── components/            # Reusable components
│   ├── Navbar.tsx
│   ├── Sidebar.tsx
│   ├── ToastNotification.tsx
│   ├── product/
│   │   ├── ProductModal.tsx
│   │   └── VariantModal.tsx
│   ├── category/
│   │   └── CategoryModal.tsx
│   ├── brand/
│   │   └── BrandModal.tsx
│   └── preferences/
│       └── DietaryPreferenceModal.tsx
├── contexts/              # React contexts
│   └── AuthContext.tsx   # Authentication context
├── hooks/                # Custom hooks
│   └── useNotificationWebSocket.ts  # WebSocket hook
├── pages/                # Page components
│   ├── Login.tsx
│   ├── Dashboard.tsx
│   ├── Products.tsx
│   ├── ProductReview.tsx
│   ├── Categories.tsx
│   ├── Brands.tsx
│   ├── Users.tsx
│   ├── DietaryPreferences.tsx
│   ├── BulkOperations.tsx
│   ├── AdminLayout.tsx
│   └── Unauthorized.tsx
└── App.tsx              # Main app component
```

#### Özellikler

**1. Authentication & Authorization:**
- JWT token tabanlı kimlik doğrulama
- Protected routes (sadece admin erişimi)
- Token yenileme mekanizması
- Auto-logout on token expire

**2. Dashboard:**
- Genel istatistikler (toplam ürün, onay bekleyen, vb.)
- Grafikler ve özet bilgiler

**3. Product Management:**
- Ürün listesi (pagination, filtering, sorting)
- Ürün ekleme (form-data, çoklu görsel yükleme)
- Ürün düzenleme
- Ürün inceleme (detaylı görünüm)
- Ürün onaylama/reddetme
- Barkod yönetimi

**4. Category Management:**
- Hiyerarşik kategori yapısı
- Kategori ekleme/düzenleme/silme
- Breadcrumb gösterimi
- Alt kategori yönetimi

**5. Brand Management:**
- Marka listesi
- Marka ekleme/silme

**6. User Management:**
- Kullanıcı listesi (pagination)
- Kullanıcı arama
- Kullanıcı profili görüntüleme

**7. Dietary Preferences:**
- Diyet tercihleri listesi
- Tercih ekleme/düzenleme/silme

**8. Bulk Operations:**
- CSV yükleme
- Toplu işlem durumu takibi
- Gerçek zamanlı bildirimler (WebSocket)

**9. Real-time Notifications:**
- WebSocket bağlantısı
- CSV işleme bildirimleri
- Toast notification sistemi

#### State Management

**Redux Toolkit:**
- Global state yönetimi
- API çağrıları için RTK Query benzeri yapı
- Cache yönetimi

**Auth Context:**
- Kullanıcı durumu
- Token yönetimi
- Login/logout işlemleri

---

### 7. Mobile App Modülü (Android)

#### Genel Bakış
Kotlin ve Jetpack Compose ile geliştirilmiş Android mobil uygulama. Barkod tarama ve ürün analizi özellikleri sunar.

#### Teknoloji Stack
- **Kotlin** - Programming language
- **Jetpack Compose** - Modern UI framework
- **CameraX** - Camera integration
- **ML Kit Barcode Scanning** - Barcode reading
- **Retrofit 2.9.0** - HTTP client
- **Gson** - JSON serialization
- **Glide** - Image loading
- **Navigation Component** - Navigation
- **ViewModel** - UI state management
- **Accompanist Permissions** - Permission handling

#### Proje Yapısı

```
app/src/main/
├── java/com/example/barkod/
│   ├── data/
│   │   ├── api/              # API interfaces
│   │   │   ├── AuthApi.kt
│   │   │   ├── ProductApi.kt
│   │   │   ├── CategoryApi.kt
│   │   │   ├── PreferencesApi.kt
│   │   │   ├── UserApi.kt
│   │   │   └── KeycloakApi.kt
│   │   ├── network/
│   │   │   └── RetrofitClient.kt  # Retrofit configuration
│   │   └── repository/        # Data repositories
│   ├── domain/               # Domain models
│   ├── ui/
│   │   ├── screens/          # Compose screens
│   │   ├── components/       # Reusable components
│   │   └── theme/            # Material Design theme
│   ├── viewmodel/            # ViewModels
│   ├── util/                 # Utilities
│   │   ├── Config.kt         # API configuration
│   │   └── JWTUtils.kt       # JWT parsing
│   └── MainActivity.kt
└── res/
    └── xml/
        └── network_security_config.xml  # Network security
```

#### Özellikler

**1. Barcode Scanning:**
- CameraX ile kamera erişimi
- ML Kit ile gerçek zamanlı barkod tarama
- Galeri'den görsel seçme
- İzin yönetimi

**2. Product Search:**
- Barkod ile ürün arama
- Ürün adı ile arama
- Ürün detayları görüntüleme

**3. Product Details:**
- Ürün bilgileri
- İçerikler listesi
- Besin değerleri tablosu
- Analiz sonuçları (ProductAnalyzerService'ten)

**4. User Profile:**
- Google OAuth ile giriş (Keycloak üzerinden)
- Kullanıcı tercihleri yönetimi
- Favori ürünler
- Profil bilgileri

**5. Authentication:**
- Keycloak OAuth akışı
- PKCE (Proof Key for Code Exchange) güvenliği
- Token yönetimi
- Auto-login

#### API Configuration

**Base URL**: `http://localhost:5241/` (API Gateway)

**Keycloak Configuration:**
- Host: `http://localhost:8080`
- Realm: `iyisinisec-auth`
- Client ID: `mobile-client`
- Redirect URI: `iyisinisec://callback`

**Network Security:**
- Development ortamında HTTP izni
- Localhost ve emulator IP desteği
- Cloudflare Images domain izni

---

### 8. Web Scraping Modülü (WebScrape)

#### Genel Bakış
Migros.com.tr'den ürün verilerini toplayan Python script'leri.

#### Teknoloji Stack
- **Python 3.x**
- **Selenium WebDriver** - Browser automation
- **Pandas** - Data processing & CSV export

#### Özellikler

**1. Category-Based Scraping:**
- 50+ kategori için URL tanımları
- Kategori bazlı ürün toplama

**2. Filtering:**
- "Reyondan" markası hariç tutulur
- Diğer tüm markalar seçilir

**3. Product Collection:**
- Kategori sayfalarından ürün linkleri toplama
- Sayfalama desteği (maksimum 5 sayfa)
- Her kategoriden maksimum 200 ürün

**4. Product Details:**
- Ürün adı
- Fiyat
- Marka
- Resim URL'i
- Kategori bilgileri (breadcrumb)
- İçindekiler listesi
- Besin değerleri tablosu

**5. Data Export:**
- Her kategori için ayrı CSV dosyası
- UTF-8 BOM encoding (Excel uyumluluğu)
- `{KategoriAdı}_urunler.csv` formatında

#### Kategori Listesi

- Süt ve Kahvaltılık: Peynir, Yoğurt, Süt, Tereyağı, Margarin, Yumurta, Zeytin, vb.
- Temel Gıda: Bakliyat, Konserve, Sos, Sıvı Yağ, Tuz/Baharat, Un, Şeker, Makarna, vb.
- İçecek: Su, Gazlı/Gazsız İçecek, Çay, Kahve, Maden Suyu
- Atıştırmalık: Kuruyemiş, Kuru Meyve, Çikolata, Bisküvi, Cips, Şekerleme, vb.
- Dondurma: Kap Dondurma, Tek Dondurma, Buz
- Fırın/Pastane: Ekmek, Hamur İşleri, Pasta, Tatlı, vb.

---

## 🗄️ Veritabanı Şemaları

### PostgreSQL Veritabanları

#### ProductService Database

**Tables:**
- `Products` - Ürün bilgileri
- `Brands` - Markalar
- `Categories` - Kategoriler (hierarchical)
- `ProductImages` - Ürün görselleri
- `ProductVariants` - Ürün varyantları (barkod)

**Relationships:**
- Product → Brand (Many-to-One)
- Product → Category (Many-to-One)
- Product → ProductImages (One-to-Many)
- Product → ProductVariants (One-to-Many)
- Category → Category (Self-referencing, Parent-Child)

#### UserService Database (UserPreferencesDb)

**Tables:**
- `Users` - Kullanıcı bilgileri
- `DietaryPreferences` - Diyet tercihleri
- `UserDietaryPreferences` - Kullanıcı-Tercih ilişkisi (Many-to-Many)
- `FavoriteProducts` - Favori ürünler

**Relationships:**
- User → UserDietaryPreference (One-to-Many)
- DietaryPreference → UserDietaryPreference (One-to-Many)
- User → FavoriteProduct (One-to-Many)

#### NotificationService Database

**Tables:**
- `Notifications` - Bildirimler

#### ProductAnalyzerService Database

**Tables:**
- `Categories` - Kategoriler
- `Rules` - Analiz kuralları

**Relationships:**
- Rule → Category (Many-to-One, nullable)

### MongoDB (ProductService)

**Database**: `iyisinisec-productdb-nosql`

**Collections:**
- `ProductIngredients` - Ürün içerikleri (nested documents)
- `ProductNutritionFacts` - Besin değerleri (flexible schema)

**Neden MongoDB?**
- İçerik ve besin değeri verileri esnek yapıdadır
- Nested document desteği (SubIngredients)
- Hızlı okuma performansı
- Ürün versiyonlama için snapshot desteği
- ExtraFields ile dinamik alan desteği

---

## 📡 API Dokümantasyonu

### Authentication

Tüm API çağrıları (login hariç) JWT token gerektirir:

```
Authorization: Bearer {access_token}
```

### Endpoint Grupları

#### Product Endpoints
Base URL: `https://localhost:5241/products`

| Method | Endpoint | Açıklama | Auth |
|--------|----------|----------|------|
| POST | `/admin` | Admin ürün oluşturma | ✅ |
| POST | `/csv` | CSV yükleme | ✅ |
| GET | `/` | Ürün listesi | ❌ |
| GET | `/{id}/details` | Ürün detayları | ❌ |
| GET | `/barcode/{barcode}` | Barkod ile arama | ❌ |
| GET | `/category/{categoryId}` | Kategoriye göre ürünler | ❌ |
| GET | `/pending` | Onay bekleyen ürünler | ✅ |
| PUT | `/{id}/approve` | Ürün onaylama | ✅ |

#### Category Endpoints
Base URL: `https://localhost:5241/categories`

| Method | Endpoint | Açıklama | Auth |
|--------|----------|----------|------|
| GET | `/` | Kategori listesi | ❌ |
| POST | `/` | Kategori oluşturma | ✅ |
| GET | `/parents` | Ana kategoriler | ❌ |
| GET | `/{id}/children` | Alt kategoriler | ❌ |
| GET | `/{id}/breadcrumb` | Breadcrumb | ❌ |

#### Brand Endpoints
Base URL: `https://localhost:5241/brands`

| Method | Endpoint | Açıklama | Auth |
|--------|----------|----------|------|
| GET | `/` | Marka listesi | ❌ |
| POST | `/` | Marka oluşturma | ✅ |
| DELETE | `/{id}` | Marka silme | ✅ |

#### Auth Endpoints
Base URL: `https://localhost:5241/api/auth`

| Method | Endpoint | Açıklama | Auth |
|--------|----------|----------|------|
| POST | `/LoginMobile` | Mobil giriş | ❌ |
| POST | `/LoginAdminWeb` | Admin giriş | ❌ |
| POST | `/Register` | Kayıt | ❌ |
| POST | `/RefreshToken` | Token yenileme | ❌ |
| POST | `/Logout` | Çıkış | ❌ |
| POST | `/SyncGoogleUser` | Google OAuth senkronizasyonu | ✅ |

#### User Endpoints
Base URL: `https://localhost:5241/api/users`

| Method | Endpoint | Açıklama | Auth |
|--------|----------|----------|------|
| GET | `/` | Kullanıcı listesi | ✅ |
| GET | `/profile/{userId}` | Kullanıcı profili | ✅ |

#### Preferences Endpoints
Base URL: `https://localhost:5241/api/Preferences`

| Method | Endpoint | Açıklama | Auth |
|--------|----------|----------|------|
| GET | `/dietary` | Diyet tercihleri | ❌ |
| GET | `/user/{userId}` | Kullanıcı tercihleri | ✅ |
| PUT | `/user/{userId}` | Tercihleri güncelleme | ✅ |
| GET | `/favorites/{userId}` | Favori ürünler | ✅ |
| POST | `/favorites` | Favori ekleme | ✅ |
| DELETE | `/favorites/{id}` | Favori silme | ✅ |

#### Notification Endpoints
Base URL: `https://localhost:5241/notification/api/notifications`

| Method | Endpoint | Açıklama | Auth |
|--------|----------|----------|------|
| GET | `/admin` | Admin bildirimleri | ✅ |
| GET | `/user/{userId}` | Kullanıcı bildirimleri | ✅ |
| GET | `/user/{userId}/unread` | Okunmamış bildirimler | ✅ |

---

## 🚀 Deployment ve Kurulum

### Gereksinimler

#### Backend
- .NET SDK 8.0+
- Go 1.23+
- Python 3.8+
- PostgreSQL 14+
- MongoDB 6.0+
- RabbitMQ 3.12+
- Keycloak 22+

#### Frontend
- Node.js 18+
- npm/yarn
- Android Studio (mobil uygulama için)

### Servis Portları

| Servis | Port | Protokol |
|--------|------|----------|
| API Gateway | 5241 | HTTPS |
| ProductService | 7275 | HTTPS |
| UserService | 7127 | HTTPS |
| NotificationService | 8080 | HTTP |
| Keycloak | 8080 | HTTP |
| Web Admin Panel | 5173 | HTTP (dev) |

### Ortam Değişkenleri

#### ProductService (.env veya appsettings.json)
```json
{
  "ConnectionStrings": {
    "DefaultConnection": "Host=localhost;Port=5432;Database=ProductDb;Username=postgres;Password=postgres"
  },
  "Mongo": {
    "ConnectionString": "mongodb://localhost:27017",
    "DatabaseName": "iyisinisec-productdb-nosql"
  },
  "RabbitMQ": {
    "Host": "localhost",
    "Port": 5672,
    "Username": "guest",
    "Password": "guest"
  },
  "Cloudflare": {
    "AccountId": "...",
    "ApiToken": "..."
  }
}
```

#### UserService (appsettings.json)
```json
{
  "ConnectionStrings": {
    "DefaultConnection": "Host=localhost;Port=5432;Database=UserPreferencesDb;Username=postgres;Password=postgres"
  },
  "KeyCloakConfiguration": {
    "HostName": "http://localhost:8080",
    "Realm": "iyisinisec-auth",
    "ClientId": "admin-cli",
    "ClientSecret": "...",
    "AdminWebClientId": "admin-web-client",
    "AdminWebClientSecret": "...",
    "MobileClientId": "mobile-client"
  }
}
```

#### NotificationService (.env)
```
NEON_DB_URL=postgresql://user:password@host/database
RABBITMQ_URL=amqp://guest:guest@localhost:5672/
```

#### ProductAnalyzerService (.env)
```
DATABASE_URL=postgresql://user:password@host/database
```

### Kurulum Adımları

1. **Veritabanları Kurulumu:**
   ```bash
   # PostgreSQL
   docker run -d -p 5432:5432 -e POSTGRES_PASSWORD=postgres postgres:14
   
   # MongoDB
   docker run -d -p 27017:27017 mongo:6
   
   # RabbitMQ
   docker run -d -p 5672:5672 -p 15672:15672 rabbitmq:3-management
   ```

2. **Keycloak Kurulumu:**
   ```bash
   docker run -d -p 8080:8080 -e KEYCLOAK_ADMIN=admin -e KEYCLOAK_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:22.0 start-dev
   ```

3. **Backend Servisleri:**
   ```bash
   # ProductService
   cd Backend/Services/ProductService/IS.ProductService/IS.ProductService.WebAPI
   dotnet restore
   dotnet ef database update
   dotnet run
   
   # UserService
   cd Backend/Services/UserService/IS.UserIAMService
   dotnet restore
   dotnet ef database update
   dotnet run
     
   # ProductAnalyzerService
   cd Backend/Services/ProductAnalyzerService
   pip install -r requirements.txt
   python main.py
   ```

4. **API Gateway:**
   ```bash
   cd Backend/APIGateway/IS.APIGateway
   dotnet restore
   dotnet run
   ```

5. **Frontend:**
   ```bash
   # Web Admin Panel
   cd Frontend/web/IyisiniSecAdmin
   npm install
   npm run dev
   ```

---

## 💻 Geliştirme Rehberi

### Code Style

#### C# (.NET)
- C# coding conventions
- Async/await pattern
- Dependency Injection
- Repository Pattern
- CQRS Pattern

#### Python
- PEP 8
- Type hints
- Docstrings

#### TypeScript/React
- ESLint configuration
- TypeScript strict mode
- Functional components
- Hooks pattern

### Git Workflow

1. Feature branch oluştur: `git checkout -b feature/feature-name`
2. Değişiklikleri commit et: `git commit -m "feat: add feature"`
3. Branch'i push et: `git push origin feature/feature-name`
4. Pull Request oluştur

### Testing

- Unit tests (her servis için)
- Integration tests
- E2E tests (frontend için)

### Logging

- Structured logging
- Log levels: Debug, Info, Warning, Error, Critical
- Centralized logging (gelecekte ELK stack)

---

## 📝 Sonuç

İyisiniSec projesi, modern yazılım geliştirme prensipleri kullanılarak geliştirilmiş, ölçeklenebilir ve bakımı kolay bir mikroservis mimarisidir. Her modül kendi sorumluluğuna odaklanmış, bağımsız olarak geliştirilebilir ve deploy edilebilir yapıdadır.

Proje, tüketicilere sağlıklı ürün seçiminde yardımcı olmayı hedefleyen, kapsamlı bir ürün analiz ve öneri platformudur.

---

## 📞 İletişim ve Destek

Sorularınız ve önerileriniz için proje maintainer'ları ile iletişime geçebilirsiniz.

---

**Son Güncelleme**: 2024


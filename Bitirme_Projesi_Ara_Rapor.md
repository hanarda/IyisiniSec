# BİTİRME PROJESİ ARA RAPORU

## I. BİTİRME PROJESİNİN DURUMU

### 1.1 Projenin Genel Tanımı ve Amacı

Bu bitirme projesi, tüketicilerin günlük alışverişlerinde ürün içerik bilgilerine erişimlerini kolaylaştıran, bu içeriklerin yapay zekâ destekli analizini sağlayan ve farklı markaların ürünlerini karşılaştırma imkânı sunan bir mobil uygulama geliştirmeyi hedeflemektedir. Proje, enflasyon ortamında tüketicilerin fiyat odaklı alışveriş yaparken ürün içeriklerini göz ardı etmesi sorununa çözüm getirmeyi amaçlamaktadır.

Proje, tüketicilerin sağlıklı besin tüketme hakkını desteklemek, bilinçli seçimler yapmalarına yardımcı olmak ve markalar üzerinde şeffaflık baskısı oluşturarak ürün içeriklerinin sağlıklı hâle gelmesini teşvik etmek gibi sosyal sorumluluk hedeflerini de içermektedir.

### 1.2 Kullanılan Yöntem ve Teknolojiler

Proje, mikroservis mimarisi prensiplerine uygun olarak geliştirilmektedir. Backend katmanında, her servisin bağımsız olarak çalışabilmesi için ayrı servisler oluşturulmuştur. ProductService, .NET 8 platformu üzerinde Onion Architecture (Katmanlı Mimari) prensiplerine göre tasarlanmıştır. Bu mimari, Domain-Driven Design (DDD) yaklaşımıyla uyumlu olarak, iş mantığının merkeze alındığı ve bağımlılıkların dış katmanlara doğru yönlendirildiği bir yapı sunmaktadır.

Veri yönetimi için hibrit bir veritabanı yaklaşımı benimsenmiştir. İlişkisel veriler (ürün, kategori, marka) PostgreSQL veritabanında saklanırken, içerik ve besin değeri gibi yapılandırılmamış veriler MongoDB'de tutulmaktadır. Bu yaklaşım, veri modelinin doğasına uygun depolama sağlamakta ve performans optimizasyonu imkânı sunmaktadır.

Komut ve sorgu sorumluluklarının ayrılması (CQRS) prensibi uygulanmıştır. MediatR kütüphanesi kullanılarak, komut ve sorgu işlemleri birbirinden bağımsız handler'lar aracılığıyla yönetilmektedir. Bu yaklaşım, kodun bakımını kolaylaştırmakta ve ölçeklenebilirliği artırmaktadır.

Mobil uygulama, Android platformu için Jetpack Compose ile geliştirilmektedir. Barkod okuma işlemi için Google ML Kit Barcode Scanning API'si, içerik metinlerinin çıkarılması için ise ML Kit Text Recognition API'si kullanılmaktadır. Bu teknolojiler, cihaz üzerinde çalışarak internet bağlantısı gerektirmeden gerçek zamanlı işlem yapabilme imkânı sunmaktadır.

Ürün verilerinin toplanması için web scraping yöntemi kullanılmaktadır. Selenium WebDriver ile Migros e-ticaret sitesinden ürün bilgileri otomatik olarak çıkarılmakta ve CSV formatında saklanmaktadır.

### 1.3 Çalışmanın Zorlu ve İlginç Kısımları

Projenin en zorlu kısmı, mikroservis mimarisinde veri tutarlılığının sağlanmasıdır. PostgreSQL ve MongoDB arasında dağıtık işlemler gerçekleştirilirken, transaction yönetimi ve hata durumlarında veri bütünlüğünün korunması kritik bir konudur. Bu sorun, MongoDB transaction'ları ve SAGA pattern yaklaşımı ile çözülmeye çalışılmaktadır.

Event Sourcing yaklaşımı ile ürün içerik değişikliklerinin takip edilmesi, projenin ilginç bir yönüdür. Bu yaklaşım sayesinde, bir ürünün içeriğinin zaman içindeki değişimleri kaydedilmekte ve kullanıcılara bu değişiklikler gösterilebilmektedir. Bu özellik, tüketicilerin ürün içeriklerindeki değişiklikleri fark etmelerine ve markaların şeffaflığını artırmaya yardımcı olmaktadır.

OCR teknolojisi ile ürün ambalajlarından içerik bilgilerinin otomatik çıkarılması, kullanıcı deneyimini önemli ölçüde iyileştirmektedir. Ancak, farklı ambalaj tasarımları ve metin formatları nedeniyle OCR doğruluğunun artırılması sürekli bir geliştirme alanıdır.

Web scraping işleminde, dinamik web sayfalarındaki elementlerin güvenilir şekilde bulunması ve sayfa yapısındaki değişikliklere karşı dayanıklılık sağlanması teknik bir zorluktur. Bu sorun, çoklu selector stratejileri ve hata yönetimi mekanizmaları ile ele alınmaktadır.

### 1.4 Beklenen Sonuçlar

Projenin tamamlanmasıyla birlikte, tüketicilerin barkod tarama yoluyla ürün içerik bilgilerine hızlıca erişebileceği bir mobil uygulama ortaya çıkacaktır. Yapay zekâ destekli analizler sayesinde, içeriklerin sağlık açısından objektif değerlendirmeleri kullanıcılara sunulacaktır.

Topluluk katkısı mekanizması ile veri tabanının sürekli büyümesi ve güncellenmesi hedeflenmektedir. Güvenilir kullanıcı sistemi ile, topluluk üyelerinin ürün ekleme ve düzenleme yetkileri dağıtılarak, veri kalitesi ve güncelliği sağlanacaktır.

Ürün karşılaştırma özelliği ile kullanıcılar, farklı markaların benzer ürünlerini içerik ve sağlık değerlendirmesi açısından karşılaştırabilecektir. Bu özellik, tüketicilerin daha bilinçli seçimler yapmasına yardımcı olacaktır.

Puan ve rozet sistemi ile kullanıcı etkileşiminin artırılması ve topluluk aidiyetinin güçlendirilmesi hedeflenmektedir. Bu mekanizma, kullanıcıların uygulamayı aktif olarak kullanmasını teşvik edecektir.

## II. MEVCUT DURUM

### 2.1 Tamamlanan Çalışmalar

#### 2.1.1 Backend Geliştirmeleri

**ProductService (.NET 8)**

ProductService, Onion Architecture prensiplerine uygun olarak üç ana katmanda organize edilmiştir: Domain, Application ve Infrastructure. Domain katmanında, Product, Brand, Category, ProductImage gibi temel entity'ler tanımlanmıştır. Ayrıca, ProductIngredients ve ProductNutritionFacts için MongoDB'de saklanacak entity'ler ve bunların geçmiş versiyonlarını tutmak için ProductIngredientsHistory ve ProductNutritionFactsHistory snapshot entity'leri oluşturulmuştur.

Application katmanında, CQRS pattern'i uygulanmıştır. Brand modülü için CreateBrandCommand, DeleteBrandCommand ve GetAllBrandsQuery işlemleri tamamlanmıştır. Bu işlemler, MediatR kütüphanesi aracılığıyla handler'lar tarafından yönetilmektedir. Category modülü için GetAllParentCategoriesQuery, GetAllChildCategoriesByParentIdQuery ve GetCategoryBreadcrumbQuery sorguları implement edilmiştir.

Product modülünde, CreateAdminProductCommand handler'ı geliştirilmiştir. Bu handler, ürün bilgilerini PostgreSQL'e kaydederken, içerik ve besin değeri bilgilerini MongoDB'ye transaction içinde yazmaktadır. Ayrıca, her ürün için ilk versiyon olarak history kayıtları oluşturulmaktadır. CreateProductsWithCSVCommand tanımlanmış olup, handler implementasyonu devam etmektedir.

Persistence katmanında, generic repository pattern'i uygulanmıştır. IReadRepositorySQL ve IWriteRepositorySQL interface'leri ile PostgreSQL işlemleri, IReadRepositoryNoSQL ve IWriteRepositoryNoSQL interface'leri ile MongoDB işlemleri yönetilmektedir. UnitOfWork pattern'i ile transaction yönetimi sağlanmaktadır. ProductRepository'de, recursive CTE (Common Table Expression) kullanılarak hiyerarşik kategori yapısındaki tüm alt kategorilerin ürünleri sorgulanabilmektedir.

Infrastructure katmanında, MongoDataProcessor sınıfı ile MongoDB işlemleri için transaction yönetimi ve hata durumlarında retry mekanizması hazırlanmıştır. ProductCsvProcessor interface'i tanımlanmış olup, CSV dosyalarından ürün verilerinin işlenmesi için altyapı hazırlanmaktadır.

API katmanında, Minimal API yaklaşımı kullanılarak endpoint'ler tanımlanmıştır. Brand endpoint'leri (GET /api/brands, POST /api/brands, DELETE /api/brands/{id}) tam olarak çalışır durumdadır. Product ve Category endpoint'leri için route tanımlamaları yapılmış olup, handler entegrasyonları devam etmektedir.

Entity Framework Core migrations ile veritabanı şeması oluşturulmuştur. PostgreSQL bağlantı yapılandırması appsettings.json dosyasında tanımlanmıştır.

**NotificationService (Go)**

NotificationService, Go programlama dili ile geliştirilmiştir. AWS Secrets Manager entegrasyonu yapılarak, veritabanı bağlantı bilgileri güvenli şekilde yönetilmektedir. GORM ORM kütüphanesi kullanılarak PostgreSQL veritabanı bağlantısı kurulmuştur.

Notification entity'si için veritabanı şeması tasarlanmıştır. Bu şema, Status, Type, TargetUserID ve Payload (JSONB) alanlarını içermektedir. Payload alanı, farklı bildirim türleri için esnek bir yapı sunmaktadır. AdminPendingPayload ve UserThankYouPayload gibi özel payload tipleri tanımlanmıştır.

Auto-migration özelliği ile veritabanı şeması otomatik olarak oluşturulmaktadır. Servis, 8080 portunda HTTP isteklerini dinlemek üzere yapılandırılmıştır.

**API Gateway ve Servisler Arası İletişim**

Mikroservis mimarisinde servisler arası iletişim için API Gateway yapısı tasarlanmıştır. Gateway, tüm istemci isteklerini tek bir noktadan yöneterek, routing, authentication ve rate limiting gibi cross-cutting concern'leri merkezi olarak ele almaktadır.

**Veritabanı Tasarımı**

PostgreSQL veritabanında, Products, Brands, Categories ve ProductImages tabloları oluşturulmuştur. Products tablosu, BrandId ve CategoryId ile ilişkisel bağlantılar içermektedir. Categories tablosu, ParentId alanı ile hiyerarşik yapıyı desteklemektedir.

MongoDB'de, ProductIngredients, ProductNutritionFacts, ProductIngredientsHistory ve ProductNutritionFactsHistory koleksiyonları tanımlanmıştır. Bu koleksiyonlar, esnek şema yapısı sayesinde farklı ürün tipleri için farklı alanlar içerebilmektedir.

**AWS Altyapısı**

AWS IAM (Identity and Access Management) kullanılarak, servislerin güvenli şekilde AWS kaynaklarına erişimi sağlanmıştır. RDS (Relational Database Service) üzerinde PostgreSQL veritabanı instance'ı oluşturulmuştur. Secrets Manager ile veritabanı kimlik bilgileri güvenli şekilde saklanmakta ve servisler tarafından dinamik olarak alınmaktadır.

#### 2.1.2 Mobil Uygulama Geliştirmeleri

**Arayüz Tasarımı ve Navigasyon**

Mobil uygulama, Jetpack Compose ile modern ve kullanıcı dostu bir arayüz tasarımına sahiptir. Bottom navigation bar ile ana ekranlar arasında geçiş sağlanmaktadır. Ana ekranlar şunlardır: HomeScreen, FavoritesScreen, HistoryScreen ve ProfileScreen. Merkezi konumda bulunan büyük bir FloatingActionButton ile barkod tarama ekranına hızlı erişim sağlanmaktadır.

Navigation component kullanılarak, ekranlar arası geçişler yönetilmektedir. Deep linking desteği ile, barkod parametresi ile direkt olarak ürün detay ekranına yönlendirme yapılabilmektedir.

**Barkod Tarama Özelliği**

BarcodeScannerScreen ekranı, CameraX kütüphanesi ile gerçek zamanlı kamera görüntüsü sağlamaktadır. ML Kit Barcode Scanning API'si kullanılarak, kameradan gelen görüntülerde barkod tespiti yapılmaktadır. Tespit edilen barkod, yeşil bir çerçeve ile vurgulanmaktadır.

Barkod tespit edildiğinde, uygulama önce yerel ProductDB'de ürün bilgisini aramaktadır. Eğer ürün bulunursa, IngredientsDisplayScreen ekranına yönlendirme yapılmaktadır. Ürün bulunamazsa, kullanıcıdan içerik bilgilerini yakalaması için IngredientsCaptureScreen ekranına yönlendirilmektedir.

Galeriden görsel seçme özelliği de mevcuttur. Kullanıcılar, daha önce çektikleri barkod fotoğraflarını galeriden seçerek işleyebilmektedir. Torch (fener) özelliği ile düşük ışık koşullarında barkod okuma kolaylaştırılmıştır.

**İçerik Yakalama ve OCR**

IngredientsCaptureScreen ekranı, kullanıcıların ürün ambalajındaki içerik bilgilerini fotoğraflamasını sağlamaktadır. Kullanıcı, ekranda görünen sürüklenebilir ve yeniden boyutlandırılabilir bir çerçeve ile içerik bölümünü seçebilmektedir. Bu çerçeve, kullanıcının istediği konuma ve boyuta ayarlanabilmektedir.

Fotoğraf çekildiğinde, seçilen çerçeve alanı kırpılarak ML Kit Text Recognition API'sine gönderilmektedir. OCR işlemi sonucunda elde edilen metin, parseIngredientsText fonksiyonu ile işlenmektedir. Bu fonksiyon, düzenli ifadeler kullanarak besin değerlerini ve içerik bilgilerini yapılandırılmış formata dönüştürmektedir.

İşlenen içerik bilgileri, yerel ProductDB'ye kaydedilmektedir. Ayrıca, çekilen fotoğraf galeriye kaydedilmektedir. Bu sayede, kullanıcılar daha sonra bu fotoğraflara erişebilmektedir.

**Ürün İçerik Görüntüleme**

IngredientsDisplayScreen ekranı, kaydedilmiş ürün içerik bilgilerini kullanıcıya göstermektedir. Bu ekran, barkod numarası ve içerik listesini düzenli bir formatta sunmaktadır.

#### 2.1.3 Web Scraping Geliştirmeleri

**Migros E-ticaret Sitesi Scraping**

Selenium WebDriver kullanılarak, Migros e-ticaret sitesinden ürün bilgileri otomatik olarak çıkarılmaktadır. Scraping işlemi, kategoriler bazında organize edilmiştir. Her kategori için, ürün listesi sayfaları taranmakta ve ürün detay sayfalarına gidilerek bilgiler çıkarılmaktadır.

Markalar filtresi uygulanarak, "Reyondan" markası hariç diğer tüm markaların ürünleri toplanmaktadır. Bu filtreleme, sayfa yapısındaki checkbox'ların programatik olarak işaretlenmesi ile gerçekleştirilmektedir.

Ürün detay sayfalarından şu bilgiler çıkarılmaktadır: ürün adı, marka, fiyat, resim URL'i, kategori hiyerarşisi (breadcrumb), içindekiler ve besin değerleri tablosu. Besin değerleri tablosu, sayfadaki tab yapısından okunarak yapılandırılmış formata dönüştürülmektedir.

Çıkarılan veriler, pandas kütüphanesi kullanılarak DataFrame formatına dönüştürülmekte ve CSV dosyası olarak kaydedilmektedir. Her kategori için ayrı CSV dosyası oluşturulmakta, ayrıca tüm kategorilerin birleşik verisi için genel bir CSV dosyası da üretilmektedir.

Hata yönetimi ve retry mekanizmaları ile, sayfa yükleme hataları ve element bulunamama durumları ele alınmaktadır. StaleElementReferenceException gibi Selenium'a özgü hatalar için yeniden deneme stratejileri uygulanmaktadır.

### 2.2 Devam Eden Çalışmalar

#### 2.2.1 Backend Geliştirmeleri

**AuthService**

Token bazlı kimlik doğrulama ve yetkilendirme sistemi geliştirilmektedir. JWT (JSON Web Token) kullanılarak, kullanıcı oturumları yönetilecektir. Refresh token mekanizması ile güvenli oturum yenileme sağlanacaktır.

**UserService**

Kullanıcı kayıt ve giriş işlemleri için UserService geliştirilmektedir. Hesap oluşturma, e-posta doğrulama, şifre sıfırlama gibi temel kullanıcı yönetimi özellikleri implement edilmektedir. Profil görüntüleme ve düzenleme işlemleri için endpoint'ler hazırlanmaktadır.

**Güvenilir Kullanıcı Sistemi**

Topluluk katkısı mekanizması için, kullanıcıların güvenilirlik puanları hesaplanacak ve bu puanlara göre ürün ekleme/düzenleme yetkileri dağıtılacaktır. Bu sistem, spam ve yanlış bilgi girişini önlemek için kritik öneme sahiptir.

**Product Endpoint'leri**

Product endpoint'leri için handler implementasyonları devam etmektedir. GetProductByBarcodeQuery ve GetProductsByRecursiveCategoryIdQuery sorguları için repository entegrasyonları tamamlanmaktadır.

**CSV Import İşlemi**

CreateProductsWithCSVCommandHandler için implementasyon geliştirilmektedir. CSV dosyasından okunan veriler, Product entity'lerine dönüştürülerek veritabanına kaydedilecektir. Hata yönetimi ve doğrulama mekanizmaları eklenmektedir.

#### 2.2.2 Mobil Uygulama Geliştirmeleri

**Backend Entegrasyonu**

Mobil uygulama ile backend servisleri arasındaki entegrasyon çalışmaları devam etmektedir. Retrofit veya Ktor gibi HTTP istemci kütüphaneleri kullanılarak, API çağrıları yapılacaktır. Hata yönetimi ve retry mekanizmaları implement edilmektedir.

**Favoriler Özelliği**

FavoritesScreen ekranı için backend entegrasyonu yapılmaktadır. Kullanıcıların favori ürünlerini kategori bazında listeleyebilmesi için gerekli API endpoint'leri hazırlanmaktadır.

**Profil Yönetimi**

ProfileScreen ekranı için kullanıcı bilgilerinin görüntülenmesi ve düzenlenmesi özellikleri geliştirilmektedir. Rozet ve puan bilgilerinin gösterilmesi için UI component'leri hazırlanmaktadır.

#### 2.2.3 Admin Paneli Geliştirmeleri

Admin paneli üzerinden CRUD işlemleri için arayüz geliştirilmektedir. OCR ile elde edilen verilerin düzenlenmesi ve ProductService üzerinden veritabanına kaydedilmesi için form yapıları oluşturulmaktadır.

Topluluk katkısı ile elde edilen verilerin onaylanması için bir moderasyon paneli hazırlanmaktadır. Bu panelde, bekleyen ürün ekleme/düzenleme istekleri listelenecek ve admin tarafından onaylanabilecektir.

## III. PLANLANAN PROJE GÖREVLERİ

### 3.1 Yapay Zekâ Entegrasyonu

Yapay zekâ destekli içerik analizlerinin entegrasyonu için AnalyzeService geliştirilecektir. Bu servis, ürün içeriklerini analiz ederek sağlık açısından objektif değerlendirmeler üretecektir. Makine öğrenmesi modelleri kullanılarak, içeriklerdeki zararlı maddeler, alerjen bilgileri ve besin değeri skorları hesaplanacaktır.

ComparisonService ile farklı markaların ürünlerinin karşılaştırılması sağlanacaktır. Bu servis, benzer ürünleri içerik, besin değeri ve sağlık skoru açısından karşılaştırarak kullanıcılara öneriler sunacaktır.

### 3.2 Puan ve Rozet Sistemi

Kullanıcıların uygulamanın özelliklerini kullandıkça puan kazanması için bir gamification mekanizması geliştirilecektir. Ürün ekleme, içerik yakalama, topluluk katkısı gibi aktiviteler için farklı puan değerleri atanacaktır.

Rozet sistemi ile, belirli başarımları tamamlayan kullanıcılar rozet kazanacaktır. Bu rozetler, kullanıcı profillerinde sergilenecek ve topluluk içinde prestij sağlayacaktır.

### 3.3 Topluluk Katkısı ve Güvenilir Kullanıcı Sistemi

Topluluk katkısı mekanizması ile, kullanıcılar ürün ekleyebilecek ve mevcut ürün bilgilerini düzenleyebilecektir. Güvenilir kullanıcı sistemi ile, yüksek puanlı ve güvenilir kullanıcıların eklediği veriler otomatik olarak onaylanacak, diğer kullanıcıların eklediği veriler ise moderasyon sürecinden geçecektir.

Kullanıcı arayüzü için gerekli component'lar geliştirilecektir. Ürün ekleme formu, içerik düzenleme arayüzü ve katkı geçmişi görüntüleme ekranları oluşturulacaktır.

### 3.4 Backend Geliştirmeleri

Event Sourcing yaklaşımı ile ürün içerik değişikliklerinin kaydedilmesi tamamlanacaktır. Her değişiklik, bir event olarak kaydedilecek ve kullanıcılara ürün içeriğinin zaman içindeki değişimleri gösterilebilecektir.

Servisler arası iletişim için message queue yapısı kurulacaktır. RabbitMQ veya Apache Kafka gibi bir mesajlaşma sistemi kullanılarak, servisler arasında asenkron iletişim sağlanacak ve veri tutarlılığı garanti edilecektir.

API Gateway yapısı tamamlanacak ve tüm istemci istekleri bu gateway üzerinden yönetilecektir. Authentication, authorization, rate limiting ve logging gibi cross-cutting concern'ler gateway seviyesinde ele alınacaktır.

### 3.5 AuthService ve Yetkilendirme

Token bazlı doğrulama ve yetkilendirme sistemi tamamlanacaktır. JWT token'ları ile kullanıcı oturumları yönetilecek, role-based access control (RBAC) ile farklı kullanıcı tiplerine farklı yetkiler verilecektir.

OAuth 2.0 veya OpenID Connect protokolleri ile üçüncü taraf kimlik doğrulama sağlayıcıları (Google, Apple) entegrasyonu yapılacaktır.

### 3.6 Mobil Uygulama Geliştirmeleri

Kullanıcı deneyimini iyileştirecek ek arayüz geliştirmeleri yapılacaktır. Ürün karşılaştırma ekranı, detaylı besin değeri görüntüleme ve grafik gösterimleri eklenecetir.

Kullanıcının favori ürünlerini kategori bazında listeleyebilmesi için gelişmiş filtreleme ve sıralama özellikleri eklenecektir.

Karanlık ve aydınlık mod seçeneği implement edilecektir. Kullanıcı tercihleri cihazda saklanacak ve uygulama açıldığında seçilen tema uygulanacaktır.

### 3.7 OCR ve Veri Toplama İyileştirmeleri

OCR doğruluğunu artırmak için, farklı ambalaj formatları için özel preprocessing teknikleri uygulanacaktır. Image enhancement, noise reduction ve text region detection gibi teknikler kullanılacaktır.

Market ziyaretleri sırasında OCR ile içindekiler verilerinin çekilmesi için mobil uygulama özellikleri geliştirilecektir. Çekilen fotoğraflar, admin paneline gönderilecek ve burada düzenlenerek veritabanına kaydedilecektir.

Web admin tarafına CSV ile veri ekleme özelliği eklenecektir. Toplu ürün ekleme işlemleri için CSV import mekanizması tamamlanacaktır.

### 3.8 Test ve Kalite Güvencesi

Unit testler yazılarak, kritik iş mantığı fonksiyonlarının doğruluğu garanti edilecektir. Integration testler ile servisler arası iletişim test edilecektir.

End-to-end testler ile, kullanıcı senaryoları simüle edilecek ve sistemin bütünsel çalışması doğrulanacaktır.

Performans testleri yapılarak, sistemin yük altında nasıl davrandığı analiz edilecektir. Load testing ve stress testing ile sistemin ölçeklenebilirliği değerlendirilecektir.

### 3.9 Dokümantasyon ve Deployment

API dokümantasyonu Swagger/OpenAPI ile tamamlanacaktır. Tüm endpoint'ler için detaylı açıklamalar, request/response örnekleri ve hata kodları dokümante edilecektir.

Docker containerization ile tüm servisler containerize edilecek ve Docker Compose ile lokal geliştirme ortamı kurulacaktır.

CI/CD pipeline'ı kurularak, kod değişikliklerinin otomatik olarak test edilmesi ve production ortamına deploy edilmesi sağlanacaktır.

AWS altyapısında, servislerin cloud-native şekilde çalışması için ECS (Elastic Container Service) veya EKS (Elastic Kubernetes Service) kullanılacaktır. Auto-scaling ve load balancing yapılandırmaları yapılacaktır.

---

**Rapor Tarihi:** 2025

**Proje Durumu:** Ara Değerlendirme Aşaması

**Sonraki Milestone:** 19/01/2025 - Final Teslim


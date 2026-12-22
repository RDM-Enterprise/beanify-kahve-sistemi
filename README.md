# Coffee Java — Özelleştirilebilir Kahve Sipariş ve Yönetim Sistemi

Java 21, **Swing** ve **FlatLaf** kullanılarak geliştirilmiş modern koyu temalı, özelleştirilebilir kahve sipariş ve barista yönetim uygulaması (ayrıca `web/` klasöründe **GitHub Pages / `github.io`** üzerinde birebir çalışan web sürümü ve otomatik `.jar` indirme desteğiyle birlikte).

## Canlı Web Sürümü (GitHub Pages)

- **Web Adresi:** https://rdm-enterprise.github.io/beanify-kahve-sistemi/
- Her `main` push işleminde `.github/workflows/pages.yml` otomatik olarak:
  1. Web arayüzünü (`web/`), gerçek kahve görsellerini (`src/main/resources/images/`) ve başlangıç JSON verilerini (`data/`) birleştirir.
  2. Java 21 + Maven ile güncel `coffee-java.jar` masaüstü paketini derleyip sitedeki **Masaüstü (.jar) İndir** butonuna bağlar.

## Özellikler

0. **Kullanıcı Girişi & Yeni Kullanıcı Kaydı (JSON Veri Saklama)**
   - **Giriş Yap & Yeni Kayıt Sekmeleri:** E-posta, telefon, favori şube ve şifre doğrulamalı kayıt/giriş paneli (`AuthPage`)
   - **JSON Veri Tabanı (`data/users.json`):** Tüm kullanıcılar, SHA-256 şifre özetleri, sadakat puanları, telefon ve favori şube bilgileri `data/users.json` dosyasında okunabilir UTF-8 JSON formatında tutulur
   - **Demo Hesaplar:** `sabri@coffeejava.app` / `123456` (Müşteri) ve `barista@coffeejava.app` / `123456` (Barista)
   - Yeni kayıt olan her kullanıcıya otomatik **+100 ★ hoş geldin puanı** tanımlanır; yan menüden **Çıkış Yap** ile hesap değiştirilebilir
1. **Ana Sayfa & Menü Kataloğu**
   - Kategori filtreleme (*Tüm Kahveler, Espresso, Latte, Soğuk Kahveler, Özel Tarifler*) ve anlık arama
   - Şube seçimi, çalışma durumu rozeti ve uygulama içi toast bildirimleri
   - `src/main/resources/images/` klasöründen yüklenen gerçek kahve fotoğrafları (`.jpg`/`.png`) ve arayüz ikonları (`.png`)
   - Tek tıkla standart ekleme (`+`) veya karta tıklayarak özelleştirme
   - Sağ panelde canlı güncellenen mini sepet (*Ara Toplam, Ekstra Ücretler, Toplam*)
2. **Kahve Özelleştirme Atölyesi (Core Feature)**
   - **Boyut seçimi:** `S (250ml)`, `M (350ml)`, `L (450ml)`
   - **Süt seçeneği:** Tam Yağlı, Yulaf Sütü, Badem Sütü, Laktozsuz, Sütsüz
   - **Espresso / Matcha Shot:** `1–4` shot arası artırma/azaltma
   - **Şuruplar & Soslar:** Vanilya, Karamel ve Fındık şurubu pompa kontrolü (`0–4`)
   - **Tatlılık Derecesi & Ekstralar:** Tarçın, Krema, Çikolata Sosu, Ekstra Buz
   - **Kahve Görseli & Canlı Malzeme Özeti:** Ürünün kendi fotoğrafı orijinal oranında gösterilir; seçilen malzemeler anlık etiketlerle listelenir, fiyat ve kalori (`kcal`) canlı hesaplanır
3. **Sepetim & Ödeme Sayfası**
   - Sepetteki özelleştirilmiş kahveleri görüntüleme, adet değiştirme, **Düzenle** ile tekrar atölyede açma veya silme
   - İndirim kodu desteği (`COFFEEJAVA10`, `OGRENCI15`, `HOSGELDIN25`)
   - Ödeme yöntemleri: **Kredi / Banka Kartı** (Luhn doğrulamalı) ve **Nakit (Kasada)** + **1000 ★ Sadakat Puanı ile Ücretsiz Kahve** kullanımı
4. **Sipariş Takip & Barista Paneli**
   - 4 adımlı canlı durum göstergesi (*Sipariş Alındı → Hazırlanıyor → Hazır Bekliyor → Teslim Edildi*) ve sipariş numarası rozeti
   - Sipariş Takip ekranında yalnızca salt okunur durum takibi; Barista Panelinde aktif kuyruk ve durum ilerletme yönetimi
5. **Profilim & Ayarlar**
   - Sadakat puanı ilerleme çubuğu, `data/users.json` üzerine anlık kaydedilen **Bilgilerimi Düzenle** penceresi ve `data/orders.json` dosyasında kullanıcı koduna göre kalıcı tutulan **Kişisel Sipariş Geçmişi** tablosu
   - Şube, bildirim ve barista simülasyon hızı ayarları

## Kullanılan Tasarım Desenleri (Design Patterns)

| Desen | Sınıflar | Amaç |
|---|---|---|
| **Decorator** | `Beverage`, `BaseBeverage`, `BeverageDecorator`, `SizeDecorator`, `MilkDecorator`, `ShotDecorator`, `SyrupDecorator`, `SweetnessDecorator`, `ExtraDecorator` | Kahve üzerine eklenen her özelleştirmenin fiyat, kalori ve etiket bilgisini dinamik olarak sarmalaması |
| **Builder** | `CoffeeConfig`, `CoffeeConfig.Builder` | Çok parametreli kahve konfigürasyonunun adım adım ve *immutable* (değiştirilemez) olarak üretilmesi; `toBuilder()` ile sepetteki ürünün düzenlenmesi |
| **Factory** | `BeverageFactory` | `CoffeeConfig` nesnesini uygun `BeverageDecorator` zincirine dönüştürme |
| **Strategy** | `PaymentMethod` (`CardPayment`, `CashPayment`), `Discount` | Ödeme ve indirim hesaplama algoritmalarının çalışma zamanında seçilmesi |
| **Observer** | `Cart`, `OrderService`, `AppSettings` | Sepet, sipariş durumu veya ayarlar değiştiğinde tüm ekranların otomatik güncellenmesi |
| **Singleton** | `Cart`, `OrderService`, `AppSettings` | Uygulama genelinde tekil sepet, sipariş kuyruğu ve ayar yönetimi |
| **State** | `OrderStatus` | Sipariş yaşam döngüsü geçişlerinin ve barista aksiyon etiketlerinin durum bazlı yönetimi |

## Gereksinimler

- **Java 21+**
- **Apache Maven 3.8+**

## Çalıştırma

```bash
# Testleri çalıştır
mvn test

# Uygulamayı doğrudan Maven ile başlat
mvn compile exec:java

# Çalıştırılabilir (fat/shaded) JAR üret ve başlat
mvn package
java -jar target/coffee-java.jar
```

## Görselleri Değiştirme ve Yeni Görsel Ekleme

Tüm ürün görselleri, marka logoları ve ikonlar Java kodu ile çizilmez; doğrudan `src/main/resources/images/` altında ayrı `.jpg` / `.png` dosyaları olarak tutulur:

```text
src/main/resources/images/
├── brand/
│   ├── logo.png                 # Sol menü ve pencere logosu
│   └── avatar.png               # Kullanıcı profil görseli
├── coffees/
│   ├── espresso.jpg             # Ürün fotoğrafları (.jpg veya .png)
│   ├── latte.jpg
│   ├── ...
│   └── default.jpg              # Görseli henüz eklenmemiş ürünler için yedek görsel
└── icons/
    ├── cup.png                  # Arayüz ikonları (.png veya .jpg)
    ├── cart.png
    └── ...
```

- **Mevcut görseli değiştirme:** Aynı isimle yeni `.png` veya `.jpg` dosyasını ilgili klasöre kopyalamanız yeterlidir (`ImageAssets` hem `.png` hem `.jpg`/`.jpeg` uzantılarını otomatik algılar; çalışma dizinindeki `./images/` klasörü üzerinden JAR yeniden derlenmeden de ezilebilir).
- **Yeni kahve ve görsel ekleme:** Görseli `src/main/resources/images/coffees/yeni_kahve.png` (veya `.jpg`) olarak ekleyin ve `MenuRepository.java` listesine `"yeni_kahve.png"` dosya adıyla yeni bir `MenuItem` satırı ekleyin.
- **Yeni ikon kullanma:** İkonu `src/main/resources/images/icons/yeni_ikon.png` olarak ekleyip `Icons.fromFile("yeni_ikon.png", 18)` ile çağırın. Tek renkli şablon PNG'ler tema rengine otomatik boyanır; çok renkli özel PNG ikonların kendi orijinal renkleri korunur.

## Proje Yapısı

```text
src/main/java/com/rdm/coffeejava/
├── App.java                     # Giriş noktası
├── model/                       # Veri modelleri, CoffeeConfig (Builder), OrderStatus (State)
├── decorator/                   # Beverage & özelleştirme Decorator sınıfları + BeverageFactory
├── payment/                     # Ödeme Strategy sınıfları (Luhn kart doğrulama dahil)
├── service/                     # Cart, OrderService, DiscountService, MenuRepository, AppSettings
└── ui/
    ├── Theme.java               # FlatLaf koyu kahve teması ve renk paleti
    ├── ImageAssets.java         # PNG/JPG görsel ve ikon yükleyici & HiDPI önbellek
    ├── Icons.java               # images/icons/ altından PNG ikon okuyucu
    ├── UI.java                  # Ortak Swing bileşenleri (RoundedPanel, CoffeeImage, LogoView, Avatar, TagChip, Toast...)
    ├── MainFrame.java           # Ana pencere, sol menü, navigasyon ve barista zamanlayıcısı
    └── pages/                   # AuthPage, MenuPage, CustomizePage, CheckoutPage, TrackingPage, BaristaPage, ProfilePage, SettingsPage
```

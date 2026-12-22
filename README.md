# Bakımetre

Otomobil ve motosiklet için bakım, yakıt ve tarih (muayene, sigorta, kasko, MTV) hatırlatıcı Android uygulaması.
Tamamen ücretsiz ve reklamsız.

## Şu an neler çalışıyor

- İlk açılışta "Bakımetre'ye hoş geldiniz" ekranı: araç ekle ya da yedeği geri yükle (araç yokken görünür)
- Araç ekleme ekranı (araç türü: otomobil / motosiklet, marka, model, yıl, yakıt türü, güncel km, plaka)
- Motosiklette motora özel hazır parça listesi (zincir, buji, valf ayarı, ön/arka lastik…); kasko ve mevsim lastiği tarihleri başta kapalı gelir
- Özet ekranı: araç kartı, güncel km, km güncelleme
- Km geçmişi: girilen her km, aradaki fark, bu yıl ve son 3 ayda yapılan yol; yanlış km düzenlenir ya da silinir
- Birden çok araç ekleme ve üst çubuktan araç değiştirme
- Aracı düzenleme ve silme
- Bakım kaydı: tarih, km, tutar, servis adı, not ve değişen parçalar (hazır liste + listede olmayan parça)
- Bakım sekmesi: her parça için "kaç km / kaç ay kaldı", renkli durum (yeşil, sarı, kırmızı) ve bakım geçmişi
- Parça değişim aralıklarını (km ve ay) düzenleme, parçayı takip dışı bırakma
- Yakıt kaydı (tarih ve tutar), Yakıt sekmesinde bu ay / bu yıl toplamı ve aylara göre kayıtlar
- Özet'te en yakın 4 bakım ve bu ayın gideri (yakıt + bakım)
- Tarihler sekmesi: muayene, trafik sigortası, kasko, MTV (Ocak ve Temmuz) ve kış/yaz lastiği tarihleri, kalan gün ve "Yenilendi" düğmesi
- Bakım bildirimi: parça değişimi yaklaşınca bir kez, gecikince bir kez; aynı aracın parçaları tek bildirimde
- Yanlış km koruması: çok büyük ya da eskisinden küçük km kaydedilmeden önce sorulur, düzeltilince km geçmişi de düzelir
- Tarih bildirimleri: tarihlerden 30, 7 ve 1 gün önce, son gün ve tarih geçince (her sabah kontrol edilir)
- Ayarlar: haftalık ya da aylık "Güncel km'ni gir" hatırlatması, bildirim izni, en altta Hakkında (isim ve sürüm)
- Özet'te yaklaşan 3 tarih; muayene, sigorta ya da kasko tarihi girilmemişse "Tarihi gir" hatırlatması
- Araç eklenince bir kez "Son yağ bakımı hangi km'deydi?" sorusu (bilinmiyorsa atlanabilir)
- Her parça için "son değiştiği km ve tarih" girilebilir; kayıt olmadan da kalan km hesaplanır
- Boş ekranlarda nereden başlanacağını gösteren ipuçları, açık ve koyu tema
- Giderler ekranı: aylara göre yakıt + bakım grafiği, yıllık toplam, aylık ortalama, yapılan yol ve km başına maliyet
- Bakım kaydına fiş/fatura fotoğrafı (kamera ya da galeri)
- Yedekleme: Ayarlar'dan tüm veriler ve fotoğraflar tek .zip dosyasına alınır, aynı yerden geri yüklenir
- Görünüm: beyaz zemin, koyu mor ve turuncu; plaka ile araç değiştirme, sıradaki bakımları gösteren yol tabelası, kartsız düz listeler, Overpass yazı tipi (`licenses/Overpass-OFL.txt`)
- Ayarlar'da açık / koyu tema ve (Android 12+) duvar kâğıdı renkleri; açılış ekranı ve uygulama simgesi (mor zemin, turuncu yol halkası, saat, yakıt ve bakım rozetleri)
- Km başına maliyet: son 3 ay, bu yıl ve tüm zamanlar için (yakıt + bakım ÷ yapılan yol); en az 1.500 km yol gerekir
- Yakıt sekmesinde "Son 3 ay · 100 km'de yakıt" parası (litre ya da depo fullemek gerekmez)
- Ana ekran widget'ı: seçili aracın en acil 2 bakımı ve en yakın tarihi; veri değişince ve her gün yenilenir; geciken satır turuncu görünür
- Bakım sekmesinde "PDF rapor": araç bilgileri, parça durumu ve tüm bakım kayıtları; paylaşılır ya da dosyaya kaydedilir

## Teknik bilgi

- Dil: Kotlin, arayüz: Jetpack Compose (Material 3)
- Veriler telefondaki Room veritabanında durur; sunucu ve üyelik yok
- En düşük Android sürümü: 8.0 (API 26)

## Klasör yapısı

```
app/src/main/java/com/rdvnrslnn/aracbakim/
├── MainActivity.kt          Uygulamanın giriş noktası
├── AracBakimApp.kt          Veritabanını bir kez oluşturur, günlük hatırlatma görevini kurar
├── notify/                  Bildirimler ve her gün çalışan hatırlatma görevi (ReminderWorker)
├── widget/                  Ana ekran widget'ı (BakimWidget) ve gösterdiği içerik
├── report/                  PDF bakım raporu (içerik, çizim, paylaşma / kaydetme)
├── data/                    Veritabanı: araç, parça, bakım, yakıt ve tarih tabloları, kalan km hesabı, ayarlar
└── ui/
    ├── AracBakimNavHost.kt  Ekranlar arası geçiş
    ├── HomeScreen.kt        Alt menülü ana ekran (Özet, Bakım, Yakıt, Tarihler)
    ├── MainViewModel.kt     Seçili araç ve km güncelleme
    ├── summary/             Özet ekranı
    ├── maintenance/         Bakım sekmesi, bakım formu, parça aralığı penceresi
    ├── fuel/                Yakıt sekmesi ve yakıt formu
    ├── dates/               Tarihler sekmesi
    ├── settings/            Ayarlar ekranı
    ├── welcome/             İlk açılıştaki karşılama ekranı
    ├── vehicle/             Araç ekleme / düzenleme ekranı
    ├── km/                  Km geçmişi ekranı
    ├── costs/               Giderler ekranı, yıllık özet ve km başına maliyet hesabı
    ├── common/              Km ve para biçimlendirme
    └── theme/               Renkler
```

## Veritabanı güncellemeleri

Veritabanına tablo eklendiğinde `AppDatabase` içindeki `version` artırılır ve bir `AutoMigration` eklenir.
Her sürümün şeması `app/schemas/` klasörüne yazılır; bu dosyalar silinmemeli, yoksa telefondaki eski veriler taşınamaz.

## Testler

Android Studio'da `app/src/test` klasörüne sağ tıklayıp **Run 'Tests in ...'** de, ya da terminalde `./gradlew test` çalıştır.

## Android Studio'da açma

1. Android Studio'yu aç, **File > New > Project from Version Control** seç.
2. URL kısmına `https://github.com/rdvnrslnn/arac-bakim.git` yaz, **Clone** de.
3. Proje açılınca sağ altta Gradle eşitlemesinin bitmesini bekle (ilk seferde birkaç dakika sürer).
4. Telefonu USB ile bağla (Geliştirici seçenekleri ve USB hata ayıklama açık olmalı) ve yeşil ▶ düğmesine bas.

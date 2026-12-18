# Araç Bakım

Araç bakım, yakıt ve tarih (muayene, sigorta, kasko, MTV) hatırlatıcı Android uygulaması.
Tamamen ücretsiz; gelir yalnızca ekranın altındaki küçük bir reklamdan gelecek.

## Şu an neler çalışıyor

- İlk açılışta araç ekleme ekranı (marka, model, yıl, yakıt türü, güncel km, plaka)
- Özet ekranı: araç kartı, güncel km, km güncelleme
- Birden çok araç ekleme ve üst çubuktan araç değiştirme
- Aracı düzenleme ve silme
- Bakım, Yakıt ve Tarihler sekmeleri şimdilik "Yakında" yazıyor

## Teknik bilgi

- Dil: Kotlin, arayüz: Jetpack Compose (Material 3)
- Veriler telefondaki Room veritabanında durur; sunucu ve üyelik yok
- En düşük Android sürümü: 8.0 (API 26)

## Klasör yapısı

```
app/src/main/java/com/rdvnrslnn/aracbakim/
├── MainActivity.kt          Uygulamanın giriş noktası
├── AracBakimApp.kt          Veritabanını bir kez oluşturur
├── data/                    Veritabanı: Vehicle (araç), VehicleDao, AppDatabase, VehicleRepository
└── ui/
    ├── AracBakimNavHost.kt  Ekranlar arası geçiş
    ├── HomeScreen.kt        Alt menülü ana ekran (Özet, Bakım, Yakıt, Tarihler)
    ├── MainViewModel.kt     Seçili araç ve km güncelleme
    ├── summary/             Özet ekranı
    ├── vehicle/             Araç ekleme / düzenleme ekranı
    ├── common/              Km ve para biçimlendirme
    └── theme/               Renkler
```

## Android Studio'da açma

1. Android Studio'yu aç, **File > New > Project from Version Control** seç.
2. URL kısmına `https://github.com/rdvnrslnn/arac-bakim.git` yaz, **Clone** de.
3. Proje açılınca sağ altta Gradle eşitlemesinin bitmesini bekle (ilk seferde birkaç dakika sürer).
4. Telefonu USB ile bağla (Geliştirici seçenekleri ve USB hata ayıklama açık olmalı) ve yeşil ▶ düğmesine bas.

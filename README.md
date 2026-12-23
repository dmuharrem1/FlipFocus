# FlipFocus 🏔️

**Telefonu ters çevir, zirveye tırman.**

FlipFocus, ders çalışırken telefondan uzak durmayı oyunlaştıran bir Android uygulamasıdır. Telefonu masaya ekranı alta gelecek şekilde koyduğunda sayaç başlar. Süre dolmadan telefonu kaldırırsan oturum başarısız sayılır. Her çalışma oturumu bir dağ tırmanışına dönüşür.

## Ekranlar

<p align="center">
  <img src="screenshots/home.jpeg" width="200" alt="Ana ekran">
  <img src="screenshots/waiting.jpeg" width="200" alt="Bekleme">
  <img src="screenshots/running.PNG" width="200" alt="Tırmanış">
  <img src="screenshots/summit.PNG" width="200" alt="Zirve">
</p>

<p align="center">
  <img src="screenshots/fog.PNG" width="200" alt="Sis">
  <img src="screenshots/stats.jpeg" width="200" alt="İstatistik">
  <img src="screenshots/mountains.jpeg" width="200" alt="Dağlarım">
</p>

<p align="center"><i>Ana ekran · Bekleme · Tırmanış · Zirve · Sis · İstatistik · Dağlarım</i></p>

## Özellikler

- **Ters çevirince başlayan sayaç:** İvmeölçer ve yakınlık sensörü ile telefonun masaya ters konduğu algılanır, sayaç kendiliğinden başlar.
- **Kaldırınca başarısız:** Telefon kaldırılırsa 3 saniyelik tolerans süresi (sis uyarısı) başlar. Geri konmazsa oturum "Sis bastırdı" olarak kaydedilir.
- **Ekran kapalıyken çalışma:** Sayaç foreground service ile arka planda çalışır, ekran kapansa da süre işlemeye devam eder.
- **Canlı kilit ekranı bildirimi:** Kilit ekranında ve bildirim panelinde özel tasarımlı bir bildirim görünür. Bildirimde saniye saniye akan geri sayım, rakım ve dağ üzerinde zirveye ilerleyen tırmanışçı yer alır. Durum çubuğunda uygulamanın dağ ikonu çıkar.
- **Dağ tırmanışı sistemi:** Her dakika 5 metre tırmanış demektir. Her ders Uludağ'dan Everest'e uzanan 7 dağlık bir rotada ilerler.
- **Günlük ve haftalık grafikler:** Son 7 gün sıradağ grafiğiyle, son 8 hafta sütun grafiğiyle gösterilir.
- **Ders bazında istatistik:** Her dersin toplam süresi, zirve ve sis sayısı, fethedilen dağları tutulur.
- **Günlük hedef ve seri:** Günlük çalışma hedefi belirlenebilir, art arda çalışılan gün sayısı gösterilir.
- **İlk açılış tanıtımı:** Uygulama ilk kez açıldığında 3 sayfalık kısa bir tanıtım gösterilir. Bu tanıtım yalnızca bir kez çıkar.

## Nasıl çalışır?

### Ters algılama
Telefon ekran yukarı dururken ivmeölçerin z ekseni yaklaşık **+9.8**, ekran aşağı dururken **−9.8** m/s² okur. `FaceDownClassifier`:
- Değerleri **low-pass filtre** ile yumuşatır, masaya hafif vuruşlar sonucu bozmaz.
- **Histerezis** kullanır: Ters sayılmak için z/|g| < −0.80, ters olmaktan çıkmak için > −0.55 olmalı. Böylece sınırdaki değerler durumu sürekli değiştirmez. Telefon yaklaşık 35°'ye kadar eğik dursa da ters kabul edilir, bu yüzden kalın kılıflı ya da kamerası çıkıntılı telefonlarda da çalışır.

Yakınlık sensörü de ekranın önünün kapalı olmasını şart koşar. Böylece telefon ters halde masadan kaldırılsa bile algılanır.

### Oturum akışı
`Idle → Waiting → Running → Finished (Zirve / Sis)`

| Durum | Açıklama |
|---|---|
| Waiting | "Telefonu ters çevir" bekleniyor. 1,5 sn ters kalınca sayaç başlar. |
| Running | Tırmanış sürüyor. Kaldırılırsa 3 sn tolerans tanınır. |
| Finished | Süre dolduysa "Zirvedesin", tolerans aşıldıysa "Sis bastırdı". |

### Tırmanış hesabı
Gerçek dağcılar ortalama saatte ~300 m dikey tırmanır. Bu yüzden **1 dakika = 5 metre**.

| Sıra | Dağ | Yükseklik | Gereken süre |
|---|---|---|---|
| 1 | Uludağ | 2.543 m | ~8,5 saat |
| 2 | Erciyes | 3.917 m | ~13 saat |
| 3 | Mont Blanc | 4.806 m | ~16 saat |
| 4 | Ağrı Dağı | 5.137 m | ~17 saat |
| 5 | Kilimanjaro | 5.895 m | ~19,5 saat |
| 6 | K2 | 8.611 m | ~28,5 saat |
| 7 | Everest | 8.849 m | ~29,5 saat |

Süreye sadece **başarılı** oturumlar sayılır.

## Teknolojiler

- **Kotlin** ve **Jetpack Compose** (Material 3)
- **Room** (yerel veritabanı) ve **KSP**
- **DataStore** (ayarlar ve tanıtım bilgisi)
- **Navigation Compose**
- **ViewModel** ve **StateFlow**
- **Foreground Service**, WakeLock, bildirimler
- **RemoteViews** ile özel bildirim tasarımı
- **SensorManager** (ivmeölçer, yakınlık sensörü)
- **Canvas** ile çizilen dağ sahnesi ve grafikler (harici grafik kütüphanesi yok)
- **JUnit** birim testleri

## Proje yapısı

```
app/src/main/java/com/flipfocus/app/
├── data/          Room tabloları, DAO'lar, veritabanı, repository'ler, OnboardingStore
├── sensor/        FaceDownClassifier, FlipDetector
├── service/       FocusService (arka plan sayacı), FocusState, ClimbArt (bildirimdeki dağ çizimi)
├── stats/         StatsCalculator (günlük, haftalık, seri hesapları)
├── util/          Mountains (dağ rotası, metre hesabı), TimeFormat
└── ui/
    ├── components/  MountainScene (dağ sahnesi)
    ├── home/        Ana ekran
    ├── onboarding/  İlk açılış tanıtımı
    ├── session/     Bekleme, tırmanış, zirve ve sis ekranları
    ├── stats/       İstatistik ekranı
    ├── subjects/    Dağlarım ekranı
    └── theme/       Renkler ve tema
```

## Testler

`app/src/test` klasöründe 15 birim testi bulunur:
- `FaceDownClassifierTest`: ters algılama, eğik duruş ve histerezis
- `StatsCalculatorTest`: günlük ve haftalık toplamlar, seri
- `MountainsTest`: metre hesabı ve dağlar arası geçiş

## Çalıştırma

1. Projeyi Android Studio ile aç ve Gradle Sync'i bekle.
2. Bir cihaz ya da emülatör seç ve **Run**'a bas.
3. Minimum Android sürümü: **8.0 (API 26)**

**Emülatörde test:** Extended Controls → Virtual sensors
- *Additional sensors* → **Proximity: 0**
- *Device Pose* → **X-Rot: 90** (telefon yüzüstü)
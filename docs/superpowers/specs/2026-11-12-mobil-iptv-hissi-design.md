# Mobil "IPTV hissi" + otomatik güncelleme — tasarım

Tarih: 2026-11-12 · Dal: `main` · Kapsam: yalnız telefon/tablet uygulaması
(`dev.anon.novatv.mobile`) ve onun paylaştığı `:ui` parçaları.

## 1. Amaç

Telefon uygulaması bugün çalışıyor ama üç yerde "bitmemiş" görünüyor
(kullanıcı ekran görüntüleri, 2026-11-11):

1. Alt çubukta her sekmenin üstünde anlamsız gri kare var; etiketler
   kesiliyor ("KÜTÜPH…").
2. Kaynak formunda tür seçicinin üçüncü çipi ekran dışında kalıyor, kaydırma
   ipucu yok.
3. Çoklu ekranda kanal şeridi, program alt yazısı ve "Kanalı kaldır" çipi aynı
   köşelere biniyor; iki 16:9 kutu + başlık + çipler ekrana sığmıyor.

Ayrıca iki istek: **kanal öncelikli liste** yönünde IPTV hissi ve **mobil için
otomatik güncelleme**.

Başarı: telefonda ilk açılışta liste "yayın akışı" gibi okunur; hiçbir yazı
kesilmez veya binmez; uygulama yeni sürümü kendisi bulur, doğrular ve sistem
kurulum ekranına verir. **TV gövdesi değişmez** (§9).

## 2. Karar: kanal öncelikli liste

Sıralama dili: **numara → logo → kanal adı → şimdi/sıradaki**. Program bilgisi
kanalın altında ikinci satırdır, kanal adını geçmez. Poster/afiş yok; liste
hızlı kaydırılır.

- Satır yüksekliği 72 dp (bugün 56 dp): 40 dp logo, iki metin satırı.
- Numara sabit sütunda (`#12`, mono, 34 dp, sağa yaslı, `TextDim`). Numara
  yoksa sütun boş kalır, ad kaymaz.
- Logo varsa gerçek görsel (Coil, bugünkü `ChannelLogo`); yoksa **harf değil
  numara** kutusu — IPTV listelerinde numara daha ayırt edici.
- İkinci satır: `Şimdi · 21:00–22:00  program adı`; rehber yoksa bugünkü grup
  adı kalır.
- İlerleme çubuğu: program varsa 2 dp, `Accent` %55; yoksa çizilmez.
- "Sıradaki" satırı yalnız rehber varsa, üçüncü satır olarak değil, ikinci
  satırın sağında soluk `→ 22:00` olarak.
- Favori ve taşma düğmeleri 48 dp kalır (değişmez).

Veri: rehber `EpgRepository`'de okunur (bugün yalnız yazıyor). Yeni okuma
sözleşmesi:

```kotlin
data class NowNext(val now: EpgProgram?, val next: EpgProgram?)

fun observeNowNext(channelId: Long, from: Long): Flow<NowNext>
```

`from` çağıran taraftan gelir; ekran 30 saniyede bir "şimdi"yi tazeler, böylece
N satır için N zamanlayıcı kurulmaz. Sorgu `EpgDao.observeWindow(channelId,
from, from + 4h)` üzerinden tek akıştır.

`core:sync` içinde küçük bir arayüz durur:

```kotlin
fun interface EpgNowNext {
    fun observe(channelId: Long, from: Long): Flow<NowNext>
}
```

`EpgRepository` bunu uygular. `feature:live` bugün `core:sync`'e bağlı; yeni
bağımlılık yok. `LiveScreen` imzasına **varsayılanı `null`** olan
`nowNext: EpgNowNext?` parametresi eklenir; TV çağrısı onu geçmez, TV gövdesi
aynı kalır.

## 3. Gezinme: ikonlar ve etiketler

Bugünkü `TabGlyph` süsü (18 dp yuvarlak kare) kaldırılır. Yerine `:ui` içinde
çizilen beş çizgi ikon gelir (`NovaGlyph`): canlı (yayın dalgası), rehber
(ızgara), kütüphane (film şeridi), kayıtlar (kayıt noktası), daha (üç nokta).
Vektör dosyası veya ikon kütüphanesi eklenmez; `Canvas` ile 20 dp kutuda,
1,6 dp çizgi, seçiliyken dolu çekirdek + mevcut kırmızı damga korunur.

- `NovaTab` veri sınıfına `glyph: NovaGlyph = NovaGlyph.More` eklenir
  (varsayılan: mevcut testler ve çağrılar derlenir).
- Etiket: 10 sp, harf aralığı 0,8 sp, tek satır, `softWrap = false`.
  411 dp'de beş sekme ≈ 82 dp; "Kütüphane" 9 karakter bu genişliğe sığar.
  Etiketler kısaltılmaz, tam ad kalır.
- `testTag`'ler (`tab-live`, `tab-guide`, `tab-library`, `tab-recordings`,
  `tab-more`) ve ray düzeni korunur.
- `NovaScaffold` yalnız `:mobile`'da kullanılıyor; TV kabuğu bu dosyayı
  çizmiyor (§9 doğrulaması).

## 4. Kaynak formu: tür seçici

Yatay kaydırmalı `Row` yerine eşit genişlikte üçlü segment: her çip
`weight(1f)`, en az 48 dp yüksek, 12 sp, tek satır. 411 dp'de iç genişlik
≈ 379 dp → çip başına ≈ 121 dp; "M3U / M3U8" sığar. Kaydırma yok, taşma yok.
`type-XTREAM`, `type-M3U`, `type-STALKER` etiketleri korunur.

## 5. Çoklu ekran

- Kutular **kalan yüksekliği paylaşır** (her biri `weight(1f)`), 16:9 sabit
  oran kaldırılır; video `RESIZE_MODE_FIT` ile kutu içinde ortalanır. Böylece
  başlık + çipler + iki kutu kaydırmasız sığar.
- Kutu üstü tek şerit: solda `● ` (odaklı kutuda kırmızı, değilse soluk) +
  kanal adı (1 satır) + sağda yalnız simge "kaldır" düğmesi (48 dp, `×`).
  "Ses açık" yazısı kalkar, yerine aynı nokta rengi geçer; program alt yazısı
  videodan çıkar, kutunun **altında** tek satır caption olur (rehber varsa).
- "Kanalı kaldır" metin çipi kaldırılır; `multiwall-clear-N` etiketi simge
  düğmesinde kalır.
- Düzen çipleri (`multiwall-2`, `multiwall-4`) korunur. 4 seçilirse yine iki
  kutu çizilir; "Telefonda iki kutu" rozeti başlığın altında tek satır caption
  olur, düzeni itmez.

## 6. Otomatik güncelleme (yalnız mobil)

### 6.1 Sözleşme

Yeni modül `core:update` (Android kütüphanesi, OkHttp zaten `:core:network`'te):

```kotlin
data class UpdateInfo(
    val version: String,        // "0.1.1"
    val publishedAt: String,    // ISO-8601
    val apkName: String,
    val apkUrl: String,         // https://github.com/.../download/v0.1.1/...
    val apkSize: Long,
    val sumsUrl: String?,       // aynı sürümün SHA256SUMS.txt varlığı
)

class UpdateChecker(http: OkHttpClient, endpoint: String = GITHUB_LATEST) {
    suspend fun latest(): UpdateInfo?        // sürüm yoksa/null
}

fun isNewer(remote: String, current: String): Boolean   // saf, testli
```

- Uç nokta: `https://api.github.com/repos/SamulVanunu/novatv/releases/latest`
  (depo herkese açık, anahtar gerekmez, IP başına 60/saat — 24 saatte bir
  denetim bunun çok altında).
- Varlık seçimi: adı `NovaTV-Mobil-*.apk` olan; yoksa güncelleme yok sayılır
  (TV APK'sı asla indirilmez).
- Karşılaştırma: `v?X.Y.Z` semver; yerel sürüm `PackageManager`'dan
  (`BuildConfig` açılmaz).
- İndirme: `cacheDir/updates/<apkName>`; akış sırasında SHA-256 hesaplanır,
  `SHA256SUMS.txt`'teki değerle karşılaştırılır. Eşleşmezse dosya silinir,
  hata gösterilir — **doğrulama başarısızsa kurulum yok**.
- Kurulum: `FileProvider` (`${applicationId}.updates`, `cache-path`) +
  `ACTION_VIEW` / `application/vnd.android.package-archive`.
  `canRequestPackageInstalls()` false ise önce
  `ACTION_MANAGE_UNKNOWN_APP_SOURCES` ekranı açılır, dönüşte akış kaldığı
  yerden denenir. Sessiz kurulum yok; sistem onay ekranı her zaman görünür.

### 6.2 Akış ve arayüz

- Açılışta bir kez denetlenir; son denetim zamanı `PreferenceStore`'da
  (`update_last_check`, 24 saat). Yedek allowlist'i dışında kalır.
- "Daha" sekmesinde yeni **Güncelleme** bölümü: "Sürüm 0.1.1" + satır
  "Güncellemeyi denetle". Yeni sürüm bulunduysa satırın alt yazısı
  "0.1.1 hazır · 15,2 MB" olur.
- "İndir ve kur" → ilerleme çubuğu (yüzde + MB), iptal yok (kısa iş),
  hata metinleri Türkçe: ağ yok, doğrulama başarısız, kurulum izni yok.
- Güncelleme yoksa "En son sürümdesin".

### 6.3 İzinler ve manifest

`:mobile` manifestine `REQUEST_INSTALL_PACKAGES` ve FileProvider kaydı.
`:app-common` ve TV manifestine dokunulmaz; TV uygulaması güncelleme denetlemez.

## 7. Sürüm ve yayın

- Mobil `versionCode 2`, `versionName "0.1.1"`. TV `0.1.0` kalır.
- GitHub sürümü `v0.1.1`: yalnız mobil APK + `SHA256SUMS.txt`.
- Depo herkese açık olduğu için güncelleme uç noktası kimlik doğrulaması
  gerektirmez.

## 8. Test ve doğrulama

Birim (JVM):
- `isNewer("0.1.1","0.1.0")`, eşit sürüm, `v` öneki, iki haneli sürüm.
- `UpdateChecker` ayrıştırma: örnek JSON gövdesi; mobil varlık seçimi; TV
  varlığı varken mobil varlık yoksa `null`.
- `SHA256SUMS` ayrıştırma ve eşleşme/uyuşmazlık.
- `liveProgress(start, end, now)` ve `nowNext` seçimi (saf fonksiyon).
- `NovaGlyph` enum'unun beş sekmeyi de kapsadığı ve her sekmenin farklı
  glif taşıdığı (kopyala-yapıştır hatası olmadığı) test edilir.

Cihaz (nova-tel, 1080×2400@420):
- Alt çubuk: beş ikon ayırt edilir, hiçbir etiket kesilmez.
- Canlı: numara/logo/ad/şimdi-sıradaki/ilerleme; rehbersiz kaynakta grup adı.
- Kaynak formu: üç tür çipi tam görünür.
- Çoklu ekran: iki kutu kaydırmasız, hiçbir yazı binmez; kaldır simgesi çalışır.
- Güncelleme: 0.1.0 kurulu → "0.1.1 hazır" → indir → hash doğrulanır →
  sistem kurulum ekranı → 0.1.1 açılır.
- tv36: TV gövdesi değişmedi (Canlı, Rehber, oynatıcı OSD, BACK) — regresyon
  turu.

## 9. Kapsam dışı

- TV uygulamasında görsel veya davranış değişikliği (gövde dosyalarına
  dokunulmaz; `:ui` değişiklikleri yalnız mobil kabuğu etkiler).
- TV için otomatik güncelleme.
- Sessiz/arka plan kurulum, mağaza yayını, imza doğrulaması (APK imzasını
  Android kurulumu denetler; hash yalnız indirme bütünlüğü içindir).
- İkon kütüphanesi veya vektör varlık paketi eklemek.
- Rehber senkronu; yalnız okuma eklenir.

## 10. Bitti sayılır

- Telefonda hiçbir sekme etiketi kesilmez, beş ikon birbirinden ayırt edilir.
- Canlı liste IPTV diliyle okunur: numara, logo, ad, şimdi/sıradaki, ilerleme.
- Kaynak formu ve çoklu ekran 411 dp'de taşmadan, üst üste binmeden çizilir.
- 0.1.0 kurulu cihaz, uygulama içinden 0.1.1'i bulup hash doğrulayarak kurar.
- `./gradlew test` yeşil; TV regresyon turu temiz.

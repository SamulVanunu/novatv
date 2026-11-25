# Play Console yükleme adımları — Zemberek

Hazırlık tarihi: 26.11.2026 · Uygulama: `com.zemberek.player` · sürüm 0.2.0 (versionCode 3)

Bu sayfa, geliştirici hesabı açıldıktan sonra Console'da yapılacak işleri tek
oturumluk liste hâline getirir. Kod tarafında yapılacak bir şey kalmadı;
aşağıdaki sekiz adımın tamamı web arayüzünde.

## 0. Yüklemeden önce doğrulananlar (kod tarafı, kanıtlı)

| Konu | Durum |
|---|---|
| `targetSdk` kuralı | **36** — Play 31.08.2026'dan sonra yeni uygulamalarda Android 16 istiyor, uzatma 1 Kasım 2026'da bitti (kaynak: `developer.android.com/google/play/requirements/target-sdk`, 26.11.2026). `:mobile` 36'ya çıkarıldı; `:app` (TV) Play'e çıkmadığı için 35'te. |
| Play manifesti | Birleşik manifestte `REQUEST_INSTALL_PACKAGES`, `SYSTEM_ALERT_WINDOW`, `FileProvider`, `AutoStartReceiver` yok; `RECEIVE_BOOT_COMPLETED` + `RecordingBootReceiver` + `ReminderBootReceiver` var (kayıt ve hatırlatıcı bunu kullanıyor). |
| İçerik | Uygulama geliştirici içeriği taşımıyor; mock sunucu (demo/demo) yalnız geliştirme aracı, APK/AAB içinde değil. |
| Lint | `lintVitalPlayRelease` → "No issues found." |
| Cihaz | Play debug 0.2.0: boş açılış, ilk kaynak, kapılar (kaynak/profil/çoklu ekran/kayıt), upsell, yedek/geri yükle, oynatıcı — Android 15 emülatöründe tur atıldı. |
| Doğrulanamayan | Gerçek satın alma (hesap yok) ve Android **16** cihazında davranış (eldeki emülatör API 35). |

## 1. Hesap ve kimlik

1. play.google.com/console → geliştirici hesabı (tek seferlik 25 USD), kimlik doğrulama.
2. "Hesap ayrıntıları"ndaki geliştirici adı ve iletişim e-postası mağaza
   sayfasında görünür; `docs/store/2026-11-25-play-listing.md` metinleriyle
   aynı kişi/kanalı kullansın.

## 2. Uygulama kaydı

- Paket: `com.zemberek.player` · varsayılan dil: **Türkçe (Türkiye)** · tür: Uygulama · ücretsiz.
- İlk ekran "Uygulama kurulumu" — mağaza kaydı ve içerik derecelendirmesi
  formu; yanıtlar `docs/store/2026-11-25-play-listing.md` içindeki tabloda.
- **Yasaklı dil:** "IPTV", "kanal paketi", "binlerce kanal", "ücretsiz yayın",
  "spor kanalları". Başlık/açıklama yalnız oynatıcı ve kendi listeni ekle
  çerçevesinde; tam metin listedeki dosyada hazır.

## 3. Gizlilik politikası

`docs/store/2026-11-25-privacy-policy.md` içeriğini kalıcı bir sayfaya koy
(kendi alan adın ya da GitHub Pages), URL'yi hem "Veri güvenliği" hem "Uygulama
iletişimi" alanlarına gir. Sayfa yayına girmeden AAB gönderimi engellenir.

## 4. Uygulama içi ürün

- Tür: **Ürün (non-consumable / one-time product)** · kimlik: `zemberek_pro_lifetime`
- Durum: etkin · fiyat: 4,99 USD karşılığı TR kademesi; indirim/kampanya tanımlama.
- Ad: `Zemberek Pro` · açıklama: "Sınırsız kaynak, ek profiller, çoklu ekran, kayıtlar".
- Konsoldaki ürün tanıtım metni uygulamanın kendi upsell ekranında
  gösterilmez; fiyat Play'den okunur (`PurchaseState.Offer`).

Kod tarafında ürün kimliği tek yerde: `core/entitlement/.../Entitlements.kt`
içindeki `PRO_PRODUCT_ID`. Yeni ürün eklerken (ör. `zemberek_support_small`)
Console'daki kimliği buraya ve `BillingBackend`'in istediği ürün listesine eklemek yeter.

## 5. Lisans test kullanıcısı

Play Console → Kullanıcı ve test → **Lisans testçileri** grubuna kendi ikinci
Google hesabını ekle. Aynı hesap dahili test kanalına da davetli olmalı.

## 6. İmzalama (Play App Signing)

Yükleme anahtarı mevcut `keystore.properties` (depolanmış `.jks`, parolası
yerelde). Play App Signing'e geçerken Console bu anahtarı **yükleme anahtarı**
olarak ister; dağıtım anahtarını Google üretir. Parmak izleri (kendi
kaydınla karşılaştır):

```
SHA-1:    D3:DD:00:9B:78:51:19:D9:EA:A4:39:38:D2:5B:E0:E5:A7:29:10:1B
SHA-256:  95:68:CE:E0:AA:44:A1:49:E0:AA:BB:59:89:CD:E1:92:27:F3:12:91:CE:F3:AF:E3:4D:DB:23:01:67:25:B4:71
```

Play App Signing anahtarının parmak izi Console üretince **ayrıca** not al:
GitHub yan yükleme APK'ları bizim anahtarla imzalanmaya devam edeceği için
ikisi bir daha asla eşleşmeyecek. Yan yüklemeden Play'e geçen kullanıcı
uygulamayı kaldırıp yeniden kurmalı (aynı paket adı, farklı imza) — bunu
README ve mağaza SSS'sinde söyle.

## 7. Ürün güvenliği ve veri güvenliği formu

- "Veri toplama": **hayır** (kaynak adresi, kullanıcı adı, şifre, geçmiş, PIN
  cihazda ve şifreli; dışarı gitmiyor).
- "Veri paylaşma": hayır. Reklam/analitik SDK yok.
- Satın alma verisi Google Play tarafından işlenir — formda "uygulama içi
  satın alma" işaretliyse Play'in kendi işlediği alanlar otomatik gelir.
- "Uygulama içi satın alma" sorusuna **evet**, ürün `zemberek_pro_lifetime`.
- Uyarı/icerik derecelendirmesi formunda "uygulama içerik sunmaz, kullanıcı
  kendi listesini ekler" açıkça yaz.

## 8. Sürüm gönderimi

```bash
cd ~/nova-tv
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :mobile:bundlePlayRelease --max-workers=1
sha256sum mobile/build/outputs/bundle/playRelease/mobile-play-release.aab
```

1. **Kapalı test** kanalına AAB'yi yükle, 12 testçiyle bir tur attır
   (Play'in "görünüm izinleri" sorusu çıkarsa: uygulamada üstte gösterme
   izni yok, telefon kanalında açılışta başlatma yok).
2. **Dahili test** kanalına terfi ettir; lisans test hesabıyla telefonda:
   satın al → Pro açılıyor mu → uygulamayı kapat/aç → Pro hâlâ açık mı →
   "Satın almaları geri yükle" → ikinci Android hesabında/profilinde Pro.
3. Bu tur görilmeden üretim kanalı açılmaz.
4. Üretim yayınında "Kapsamlı sürüm yayınlama" yerine **Aşamalı yayın**
   seç (%10–20 ile başla); ilk 48 saat Android vitrine (crash/anr) bak.

## 9. Aynı commit'ten GitHub sürümü

Play yayınından sonra aynı commit'i GitHub'da da yayınla ki iki kanal aynı
sürümü taşısın:

```bash
mkdir -p ~/Downloads/zemberek
cp mobile/build/outputs/apk/github/release/mobile-github-release.apk \
   ~/Downloads/zemberek/Zemberek-Mobil-0.2.0-release.apk
cd ~/Downloads/zemberek && sha256sum Zemberek-Mobil-0.2.0-release.apk > SHA256SUMS.txt
```

GitHub sürümüne ikisini birlikte ekle. Uygulama içi güncelleme denetimi
`SHA256SUMS.txt`'yi okur; yayınlandıktan sonra telefonda "Daha → Güncelleme →
Denetle" ile uçtan uca doğrula (önceki sürümü kurup indirme/kurulum akışını gör).

## 10. Yayından sonra ilk hafta

- Mağaza sayfası dönüşümünü ve kaldırma oranını Console'dan oku (tasarım §17.1:
  eşik ayda 200 kurulum).
- İlk ekran görüntüsünün "uygulama içerik sunmaz" cümlesini ilk karede
  gösterdiğinden emin ol; inceleme reddi gelirse gerekçede bu cümleye atıf ver.
- İlk red senaryosu: "yayın hizmeti" ithamı. Yanıt şablonu: uygulama yalnız
  kullanıcının girdiği adresi açar, sunucu barındırmaz, içerik listelemez,
  kaynak formu boş açılır.

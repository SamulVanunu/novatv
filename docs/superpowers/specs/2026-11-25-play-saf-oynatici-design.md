# Play için "saf oynatıcı" + tek seferlik Pro — tasarım

Tarih: 2026-11-25 · Dal: `main` üzerinden yeni iş · Kapsam: yalnız telefon/tablet
uygulaması (`:mobile`). TV uygulaması (`:app`) bu işten etkilenmez.

## 1. Amaç ve neden

Telefon uygulaması Google Play'e yüklenecek. Uygulama **saf oynatıcı** olarak
kalıyor: içeride tek bir kanal, liste veya yayın yok; tüm kaynakları kullanıcı
kendi adresiyle (Xtream / M3U / Stalker) kendisi ekliyor. Gelir, özellik
kilidiyle sağlanacak.

Neden şimdi: mağazaya ilk yüklemeden önceki kararlar (paket adı, imzalama
anahtarı, `targetSdk`, kendi kendine güncelleme yolu) yüklemeden sonra ya
pahalıya mal oluyor ya hiç değişemiyor. Bu iş o kararları kapatır.

Başarı: Play Console'a yüklenmiş, ücretli özellikleri Play Billing üzerinden
çalışan, incelemeden geçme şansı yüksek bir AAB; aynı kod tabanından çıkan
GitHub sürümü eskisi gibi kendi kendine güncellenebiliyor.

## 2. Hedefler

- Play derlemesi: politika aykırı parçalar temiz (kendi kendine APK kurma,
  `REQUEST_INSTALL_PACKAGES`).
- Tek seferlik satın alma ile Pro kilidi; hesap yok, sunucu yok.
- Ücretsiz katman izlemeyi tam olarak mümkün kılıyor.
- Aynı kod tabanı iki dağıtım kanalı üretir: Play (AAB) ve GitHub (APK).
- Mağaza dili ve ekran görüntüleri "içerik yok, oynatıcı" gerçeğini yansıtır.

## 3. Hedef olmayanlar

- Abonelik (mimari izin verir, bu turda üründe yok).
- Reklam, analiz, hesap sistemi, uzak özellik anahtarı.
- TV uygulamasının para kazanması veya Play'e çıkması.
- Yeni oynatıcı/EPG özelliği.

## 4. Anti-hedefler

- Kullanıcının kaynağını açmasını engelleyen bir ücret duvarı — "para vermeden
  izlenmiyor" yorumu ürünün sonu olur.
- Mağaza metninde "IPTV", "kanal paketi", "binlerce kanal" dili.
- Kullanıcı listesini, adresini veya şifresini telemetry olarak dışarı göndermek.

## 5. Kısıtlar

- **Play politikası:** Play dışından APK indiren/kuran uygulama kabul edilmiyor.
  Bugünkü `core:update` akışı (GitHub sürümü + SHA-256 + FileProvider + sistem
  kurulum ekranı) bu yüzden Play derlemesinde yer alamaz.
- **Play Billing zorunlu:** uygulamanın içindeki dijital özellik kilidi Google
  Play Billing üzerinden açılır; kendi ödeme sayfamız/sözleşmemiz olmaz.
- **AAB + Play App Signing:** yeni uygulamalar bundle ister; Play uygulamanın
  imzalama anahtarını kendisi tutar, bizim anahtar yükleme anahtarı olur.
- **Paket adı ilk yüklemede kilitlenir:** `applicationId` sonradan değişmez.
- **`targetSdk`:** şu an 35. Play'in yeni yükleme/güncellemeler için istenen
  asgari seviye 31 Ağustos 2026 sonrası yükselmiş olabilir (36 gibi). Bunu
  yüklemeden önce Play Console'un kendisinden doğrulamak gerekiyor; tasarım
  kararı: doğrulanana kadar 35 kalır, gerekirse bu işin içinde yükseltilir.
- Zorunlu ama kod dışı işler: geliştirici hesabı (tek seferlik ücret), gizlilik
  politikası URL'si, veri güvenliği formu, içerik derecelendirmesi.

## 6. Yaklaşımlar

**A) İki ayrı uygulama (Play için ayrı bir projeden çıkarma).** En "temiz"
görünür ama aynı ekranı iki yerde tutmak demek; EPG, liste ve oynatıcı
davranışı iki kopyada ayrılmaya mahkûm. Eleniyor.

**B) Tek kod tabanı, ürün çeşni (flavor) ile kanal ayrımı.** `:mobile`
modülüne `play` ve `github` çeşnisi: güncelleme ekranı, `REQUEST_INSTALL_PACKAGES`
ve FileProvider yalnız `github` kaynak kümesinde; entitlement sağlayıcısı
çeşniye göre değişir. Tek ekran ağacı, tek test yüzeyi, iki çıktı. **Seçilen.**

**C) Tek derleme, güncelleme özelliğini tamamen silmek.** En az dosya, ama
GitHub kanalında çalışan kendi kendine güncellemeyi de çöpe atar; bu turda
test edilip doğrulanmış bir özelliği sıfırlamak gereksiz. Eleniyor.

## 7. Ücret sınırı (kararlaştırıldı)

**Ücretsiz:** bir kaynak, canlı listesi + rehber, oynatıcı (ses/altyazı seçimi,
PiP, AFR dahil), arama, favoriler, görünüm ayarları, özel user-agent/referer,
**tek profil + o profilin PIN'i ve yaş sınırı**, yedek al / geri yükle.

**Pro:** sınırsız kaynak, ek profiller, çoklu ekran, kayıtlar.

İki düzeltme (önceki taslaktan):

- **Ebeveyn kilidi para ile satılmaz.** Profiller Pro olsa da ücretsiz katmanda
  tek varsayılan profil kalır ve o profil PIN + yaş sınırı taşıyabilir;
  `ParentalGuardState` ücretsiz kullanıcı için de çalışmaya devam eder. Pro,
  *ek* profil sayısını satar. Aksi halde çocuk kilidini kaldırmış oluruz.
- **Yedek al / geri yükle ücretsiz.** Yalnız görünüm ve profil adlarını taşıyan
  bir göç aracını ücretlendirmek, yeni telefonda insanı kaynağını yeniden
  yazmaya zorlar; ilk izlenim bunu affetmez.

Ölçü: izlemeyi mümkün kılan her şey ücretsiz; para isteyen şey çok kaynaklı
kurulum, ev halkı profilleri ve ileri kullanım araçları. Fiyat: tek seferlik,
yüklemeden önce Play Console'da belirlenir; başlangıç önerisi 4,99 USD
karşılığı TL fiyatı (Play küresel cirosu 1 M$'a kadar %15 alır).

## 8. Entitlement mimarisi

Yeni `:core:entitlement` modülü, tek bir soru sorar:

```kotlin
interface Entitlements {
    val pro: StateFlow<Boolean>          // özellik kapıları bunu okur
    suspend fun refresh()                // başlarken ve satın alma sonrası
    val state: StateFlow<PurchaseState>  // Yukleniyor / Ucretsiz / Pro / Hata
}
```

- `:core:entitlement` arayüzü, kapı bileşenlerini (`ProGate`, `ProUpsellScreen`)
  ve kilidi yiyen navigasyon sarmalayıcısını taşır; Play Billing'e bağımlılığı
  yoktur.
- Play çeşnisi `BillingEntitlements` uygular: tek non-consumable ürün
  (ürün kimliği `yayin_pro`), `queryProductDetails` → ödeme akışı → satın
  alma doğrulama + `acknowledgePurchase`. Satın almalar `queryPurchases` ile
  uygulamaya başlarken geri gelir; yeni telefonda ayrı "geri yükle" düğmesine
  gerek kalmadan Pro açılır, çevrimdışıyken de çalışır.
- GitHub çeşnisi `OpenEntitlements` uygular: `pro` hep `true`, satın alma
  ekranı yok. Kendi dağıtım kanalımız olduğu için bilinçli; Play derlemesine
  sızmaması derleme çeşnisinden garantilenir.
- Kilit noktası tek yerden sorulur; hiçbir ekran `BillingClient` görmez. Yarın
  abonelik eklemek `BillingEntitlements` içine ikinci bir ürün eklemek olur.

## 9. Kullanıcıya görünen

- "Daha" ekranının altına tek satır: `PRO — Sınırsız kaynak · profiller · çoklu ekran · kayıtlar`,
  sağda `KEŞFET`.
- `KEŞFET` tek ekran açar: üç madde, fiyat, `SATIN AL`, altında `Satın almaları geri yükle`
  ve kısa "tek seferlik, hesap gerekmez" notu.
- Kilitli girişimler (ikinci kaynak eklemek, çoklu ekran, kayıtlar, profil,
  yedek) dokununca aynı upsell ekranına götürür; veri kaybolmaz, form açık
  kaldığı yerden devam eder.
- Pro açıkken upsell ekranı ve kilit rozetleri tamamen kaybolur.

## 10. Dağıtım ve derleme

- `:mobile` içinde `productFlavors { play { … } github { … } }`; tek boyut
  `store`. Çeşniye özel manifest/kaynak klasörleri: `src/play/…`, `src/github/…`.
- Play kanalı: `bundlePlayRelease` → AAB → Play Console (dahili test yolu önce).
- GitHub kanalı: `assembleGithubRelease` → bugünkü `NovaTV-Mobil-<sürüm>-release.apk`
  + `SHA256SUMS.txt`; kendi kendine güncelleme yalnız bu kanalda.
- İmzalama: mevcut `keystore.properties` Play'de yükleme anahtarı olarak
  kullanılır; uygulama imzalama anahtarını Play üstlenir.

## 11. Mağaza dili (yükleme metinleri)

- Uzun açıklamada geçen şey: kendi bağlantınızı/listenizi eklediğiniz bir
  oynatıcı; hiçbir içerik sunulmadığı; abonelik satışının bizimle olmadığı.
- Ekran görüntüleri: boş durum + kullanıcı kaynaklı liste. Mock/demo verinin
  hiçbir hali mağazaya gitmez.
- İzin listesi yayına açıkça yazılır; fazlalık izin eklenmez.

## 12. Doğrulama

- Birim testler: kapı kararları (Pro kapalıyken kilitli girişimler, açıkken
  serbest), `BillingEntitlements` durum geçişleri (sahte `BillingClient`
  sahtesiyle, Play kütüphanesini testte taklit eden kendi double'ımızla).
- Cihaz: Play CHANNEL sürümü dahili yolda + lisans test hesabıyla gerçek satın
  alma, uygulama yeniden başlatınca Pro'nun kalıcı olması, "geri yükle".
- GitHub CHANNEL sürümünde güncelleme ekranının hâlâ çalıştığı ve Play AAB'sinde
  `REQUEST_INSTALL_PACKAGES` bulunmadığı (açıkça kontrol edilir: kurulu
  sürümün izin listesi).
- TV uygulaması: bu işin dokunuşlarından etkilenmediği tek derleme + tur ile
  gösterilir.

## 13. Yapımcıya kalan kararlar

- Play Billing kütüphanesinin sürümü ve API'si (derlemeden önce güncel
  sürüm doğrulanır), `acknowledge` zamanlaması, hata durumlarında görünecek
  metinler.
- Çeşni adlarının gradle çıktı adındaki yeri (APK adının bugünkü biçimi
  korunur).
- Upsell ekranının görsel dili: mevcut ink/krem/kırmızı kimliği, yeni renk yok.

## 14. Kimlik (kararlaştırıldı)

- **Mağaza adı: Zemberek.** Play'de bu adla hiçbir uygulama yok (tarandı:
  25.11.2026, `Zemberek` araması yalnızca alakasız oyunlar döndürüyor).
  Kaynak kadrosundaki çakışmalar nedeniyle "Nova Player" reddedildi.
- **Paket: `com.zemberek.player`.** Tek kimlik kararı: telefon uygulaması
  `dev.anon.novatv.mobile`'dan buraya taşınır ve GitHub kanalı da aynı paketi
  üretir. Bedeli bilerek kabul edildi: mevcut yan yükleme kullanıcıları bir kez
  kaldırıp yeniden kuracak (yedek dosyası görünüm/profil taşır, kaynak taşımaz).
- **TV uygulaması paketini korur** (`dev.anon.novatv`); yalnız görünen adı
  ileride "Zemberek TV" olarak eşitlenebilir. Paket adı değişmediği için TV
  kurulumları ve yan yükleme güncellemeleri etkilenmez.
- **Sürüm treni tek kalır:** her mobil sürüm aynı commit'ten hem Play AAB'si
  hem GitHub APK'sı üretir. Sürüm etiketi depoda ortak (`vX.Y.Z`), yan yükleme
  kanalı sessizce ölmez. Yayın varlıkları yeni adla üretilir
  (`Zemberek-Mobil-<sürüm>-release.apk`) ve güncelleme denetleyicisinin varlık
  öneki de buna göre değişir; depo adresi (`SamulVanunu/novatv`) kalır.
- **`applicationId` değişikliğinin zorunlu sonuçları:** FileProvider yetkisi
  `${applicationId}.updates` kendiliğinden yeni pakete döner; güncelleme
  denetleyicisi yeni varlık önekini arar; Play App Signing yeni bir uygulama
  imzalama anahtarı üretir (mevcut `keystore.properties` yükleme anahtarı
  olur), yani eskiyle imza uyumu aranmaz.
- **Geliştirici hesabı henüz yok.** Bu yüzden plan AAB üretimi + sahte
  `BillingClient` ile birim testlerinde durur; gerçek satın alma, dahili test
  kanalı ve lisans test kullanıcısı hesap açıldıktan sonra yapılacak ayrı bir
  kilometre taşıdır. Kod bu kilometre taşını beklemez.

## 15. Play'e çıkmayacak izinler (kararlaştırıldı)

`SYSTEM_ALERT_WINDOW` + `RECEIVE_BOOT_COMPLETED` (açılışta otomatik başlatma ve
ekran üstü katman) telefon uygulamasından **çıkar**. Bu bir televizyon
alışkanlığıdır; telefonda anlamsızdır ve Play'de gerekçe ister. Ayarlar
ekranındaki satır yalnız mobilde gizlenir; TV uygulaması davranışını korur.

`SCHEDULE_EXACT_ALARM` ve kayıt foreground servisi yalnız Pro kayıtlar için
gerekir; bunlar Play'de gerekçelendirilebilir kullanım sayılıyor ve kayıt
özelliği ürünün parçası olduğu için kalır.

## 16. Entitlement kapısının yeri

`Entitlements` paylaşılan `NovaGraph`/`:app-common` içine girmez. Kapılar
`MobileNavHost` çağrı geri dönüşlerinde uygulanır; `:app` ve `:app-common`
hiç dokunulmaz. Böylece TV uygulaması bu işten derleme düzeyinde bile
etkilenmez.

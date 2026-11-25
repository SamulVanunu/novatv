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
- **`targetSdk`:** mobil **36**. Play'in yayımladığı kural (26.11.2026'da
  `developer.android.com/google/play/requirements/target-sdk` adresinden
  okundu): 31 Ağustos 2026'dan itibaren yeni uygulamalar ve güncellemeler
  Android 16 (API 36) hedeflemek zorunda; TV uygulamaları için eşik API 34,
  eskiler için 35. 35 hedefleyen bir gönderim reddedilir, uzatma 1 Kasım 2026
  ile bitti. TV (`:app`) Play'e çıkmadığı için 35'te bırakıldı.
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

Çıkarılanlar: `SYSTEM_ALERT_WINDOW` izni, `AutoStartReceiver` kaydı ve
Ayarlar'daki "Açılışta başlat" satırı (yalnız mobilde gizlenir). Bunlar bir
televizyon alışkanlığıdır; telefonda anlamsızdır ve Play'de gerekçe ister.

`RECEIVE_BOOT_COMPLETED` **kalır** (önceki taslakta çıkarılıyordu, plan sırasında
düzeltildi): bu izin telefonda yalnız otomatik başlatma için değil, `BootCompleted`
ile yarım kalan kayıtların (`RecordingBootReceiver`) ve rehber hatırlatıcılarının
(`ReminderBootReceiver`) yeniden kurulması için de gerekiyor. Silmek Pro kayıt
özelliğinin yeniden başlatma sonrası kurtarmasını bozardı.

`SCHEDULE_EXACT_ALARM` ve kayıt foreground servisi yalnız Pro kayıtlar için
gerekir; bunlar Play'de gerekçelendirilebilir kullanım sayılıyor ve kayıt
özelliği ürünün parçası olduğu için kalır.

## 16. Entitlement kapısının yeri

`Entitlements` paylaşılan `NovaGraph`/`:app-common` içine girmez. Kapılar
`MobileNavHost` çağrı geri dönüşlerinde uygulanır; `:app` ve `:app-common`
hiç dokunulmaz. Böylece TV uygulaması bu işten derleme düzeyinde bile
etkilenmez.

## 17. Sürdürülebilirlik ve gelir modeli

### 17.1 Gerçekçi tablo: Play tek başına büyümeyi getirmez

Mağaza dilinde "IPTV", "kanal paketi", "binlerce kanal" dili yok (§ anti-hedefler).
Bu, incelemeden geçmenin bedeli olarak **organik keşfedilebilirliği zayıflatır**:
"iptv player", "xtream", "m3u player" aramalarında rakipler çıkar, biz çıkmayız.
Beklenen bu: ilk aylarda kurulumların çoğu GitHub deposu, Reddit/forum, YouTube
anlatımı ve doğrudan bağlantılardan gelir; Play mağaza araması ikinci sıradadır.

Sonuç: "bir anda patlama olmazsa" varsayılan durumdur ve plan bunu kaldıracak
şekilde kurulur. Ürün **stok geliri biriktirmez** — tek seferlik satın almada her
ay yeniden kurulum gerekir. Bu §17.3'deki gelir merdiveninin asıl nedenidir.

### 17.2 Maliyet tarafı: neden "batmaz"

Sunucu, içerik, lisans, analitik yok; tek tekrarlayan maliyet zaman ve Play'in
tek seferlik hesap ücreti. Yani sorun para yakmak değil, **aylık bakım saatini**
kontrol altında tutmak: Android sürüm çıktılarında (`targetSdk`), Billing
kütüphanesinde ve Play politikalarında zorunlu uyum. Yıllık gerçek bütçe:
ayda 2–6 saat.

Gider tarafında bilinen sabitler: Play cirosu 1 M$/yıla kadar **%15** keser;
`4,99 USD` raf fiyatından geliştiriciye kalan kaba hesapla **~4,2 USD** (KDV'yi
Google tahsil eder, ödeme eşeli ve kur farkı ayrıca). Türkiye fiyat kademesi
Play tarafından belirlenir; biz yalnız kademe seçeriz.

### 17.3 Gelir merdiveni (sırayla, hepsi aynı kapıyı kullanır)

| # | Model | Ne zaman | Not |
|---|---|---|---|
| 1 | Ücretsiz oynatıcı | şimdi | İzlemeyi tam yapar; tek kaynak + tek profil. Reklam yok. |
| 2 | **Pro ömür boyu** (`zemberek_pro_lifetime`, non-consumable) | bu iş | Tek seferlik. Satılabilir olması için ücretsiz katmanın gerçekçi kalması gerekir. |
| 3 | **Destek ürünleri** (consumable: "kahve", "sigara", "bilet") | 2. adım | En ucuz ek gelir; Play izin veriyor. Mimari: aynı `BillingBackend`, farklı ürün tipi. |
| 4 | **Pro yıllık abonelik** (`zemberek_pro_year`) | hacim oturduğunda | Tek seferlik ucuz kalıyorsa asıl gelir buradan gelir; iki SKU yan yana durur ("öde-geç" + "abone ol"), mevcut olan kaybolmaz. |
| 5 | Görünüm/tema paketi (consumable) | talep olursa | Kimlik kuralı bozulmaz: palet aynı, yalnız vurgu değişir. |
| 6 | **Beyaz etiket / B2B lisans** | fırsat gelirse | Gerçek ve en yüksek gelir kapısı: kendi içeriğine sahip kurumlar (spor salonu, otel, yayıncı) için markalı oynatıcı. Kontrat + tek seferlik lisans; Play hesabına bağımlı değil. |
| 7 | İkinci mağaza (Galaxy Store, Amazon Appstore, AppGallery) | Play sonrası | `Entitlements` arayüzü çeşni düzeyinde; mağazanın kendi ödeme API'si ayrı bir adaptördür. Hesap tek hesap riskini de azaltır. |

Kural: **yeni SKU, yeni kapı demek değil.** `ProGate` yalnız `pro` okur; ürün
çeşidi `BillingBackend` içinde kalır.

### 17.4 Reklam: karar — hayır, ve neden "belki"nin şartları

Gelir modeli olarak reklam **bu üründe çalışmaz**; gerekçeler ölçülebilir olanlar:

1. **Dolgu düşük.** TR hedefli banner/interstitial eCPM'leri Batı'ya göre çok
   düşük; oynatıcı kategorisinde oturum başına gösterilebilir reklam sayısı da
   az (kullanıcı izliyor). Reklamla elde edilecek aylık rakam, aynı kullanıcıların
   Pro'ya dönüştürme ihtimalinin altında kalır — **kendi satışını yamyar.**
2. **Sözleşmeyi bozar.** Ürünün teklifi "reklam yok, hesabın yok, verilerin
   cihazda". Reklam SDK'sı = çerez/cihaz kimliği = Play **veri güvenliği**
   formunda "veri toplanıyor" + gizlilik politikası değişikliği + EEA kullanıcıları
   için UMP/GDPR rıza akışı (TR tarafında KVKK aydınlatması). Bu, mağaza kaydını
   ve ürünün vaadini zayıflatır.
3. **Politika riski.** "İçerik sunmayan oynatıcı" konumu reklamla birleşince
   Play incelemesinde daha çok soru çeker; tek geliştirici hesabı tek gelir
   noktası olduğu için hesap riske atılmaz.
4. **UX.** Reklam gösterecek tek makul yer "Daha" ekranı ve sekme geçişleri;
   bunlar da ürünün en çok kullanılan yeri.

Reklam ileride **gelir modeli** olarak değil, yalnız **en alt katmanı
sübvanse eden, kullanıcının kendisinin başlattığı rewarded** biçiminde
değerlendirilir; o durumda bile: Pro'da hiçbir reklam olmaz, rewarded Pro
kilidini açmaz (açarsa Pro satmaz), ve SDK yalnız `github` dışında bir çeşnide
değil, ayrı bir modülde ve kapıyla durur. Bugünkü plan reklam SDK'sı
içermez ve içermez kalmalı.

### 17.5 Ölçüm: analitik yok, bu bilinçli bir kısıt

Gizlilik taahhüdü gereği analitik SDK yok → upsell görüntülenme/tıklama hunisi
görünmez. Kararlar Play Console'un verdiği kadarla yürür: kurulum, kaldırma,
gelir, mağaza sayfası dönüşümü. Fiyat/SKU kararları bu yüzden **takvimle**
alınır, veriyle değil: 3. ay "Pro satıyor mu", 6. ay "fiyat kademesi değişmeli
mi", 12. ay "abonelik veya ikinci mağaza" (bkz. plan Task 9 kontrol noktaları).

### 17.6 "Patlama olmazsa" ne olur (somut eşikler)

- **3. ay:** kurulum ayda < 200 ve Pro satışı 0–2 → suçlu genelde vitrindir
  (ekran görüntüsü/ilk cümle), kod değil. Vitrin ve dış kanal işi tekrarlanır.
- **6. ay:** ayda < 500 kurulum ve < 20 USD → fiyat ve ücretsiz sınır
  yeniden konuşulur (tek seferlik ucuzlamaz; destek ürünleri eklenir).
- **12. ay:** ayda < 500 kurulum ve < 50 USD → ürün **bakım moduna** alınır:
  yeni özellik yok, yalnız Android/Play uyumluluk sürümleri; enerji beyaz
  etiket veya ikinci mağazaya kayar. Ürün kapanmaz, GitHub kanalı açık kalır.

Eşiklerin ortak yanı: gelir düşükse bile ürün zarar ettirmiyor; karar
"devam/yatırımı kaydırma" kararıdır, "kapat" kararı değil.

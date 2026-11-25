# Play listeleme metinleri — Zemberek

Tarih: 25.11.2026 · Durum: taslak, hesap açılınca Console'a girilecek.

**Yasaklı dil (inceleme reddi sebebi):** "IPTV", "kanal paketi", "binlerce
kanal", "ücretsiz yayın", "spor kanalları", "test yayınları", demo/hesap
dağıtma imaı. Uygulama içerik sunmaz; metin bunu her yerde açıkça söyler.
Ekran görüntüleri boş durum + kullanıcının kendi kaynağıyla çekilir; mockları
sunucu (demo/demo) hiçbir mağaza varlığında görünmez.

## Başlık (30 karakter)

- TR: `Zemberek — M3U/Xtream Oynatıcı`
- EN: `Zemberek: M3U & Xtream Player`

## Kısa açıklama (80 karakter)

- TR: `Kendi M3U, Xtream veya Stalker listenizi ekleyin; uygulama içerik sunmaz.`
- EN: `Add your own M3U, Xtream or Stalker playlist. The app ships no content.`

## Tam açıklama (TR)

```
Zemberek kendi medya listenizi oynattığınız bir video oynatıcıdır. Uygulama
hiçbir içerik getirmez, yayın listesi satmaz ve barındırmaz: izleyeceğiniz her
şeyi kendiniz eklersiniz.

NE EKLEYEBİLİRSİNİZ
· M3U / M3U8 oynatma listesi (bağlantı veya dosya)
· Xtream Codes API adresi (sunucu, kullanıcı adı, şifre)
· Stalker portal adresi
Kaynak bilgilerinizin tamamı telefonunuzda kalır.

ÖZELLİKLER
· Canlı liste, gruplar, favoriler, son izlenenler
· Rehber (EPG): "şimdi / sıradaki" listesi ve program detayı
· Arama, film ve dizi kütüphanesi, poster görünümü
· Oynatıcı: altyazı ve ses seçimi, küçük ekran (PiP), ses/parlaklık jestleri
· İki kanalı aynı ekranda izleme (Pro)
· Planlı kayıt (Pro) ve kayıt listesi
· Profil, PIN ve yaş sınırı; ebeveyn kilidi
· Görünüm: tema, yazı boyutu, saat biçimi
· Yedek al / geri yükle (görünüm ve profil adları)

ÜCRETSİZ
Bir kaynak, bir profil (PIN ve yaş sınırı dahil), oynatıcı, rehber, arama,
favoriler, yedek. Reklam yok, hesap yok, takip yok.

ZEMBEREK PRO (tek seferlik)
Sınırsız kaynak, ek profiller, çoklu ekran ve kayıtlar. Satın alma Google Play
tarafından yönetilir; Pro, aynı Play hesabıyla yeni telefonunuzda
"Satın almaları geri yükle" ile gelir. Abonelik yoktur.

GİZLİLİK
Kaynak adresiniz, kullanıcı adınız ve şifreniz cihazınızda, veritabanında
şifreli olarak saklanır ve hiçbir sunucuya gönderilmez. Uygulamada reklam ve
analitik yazılımı yoktur.

SORUMLULUK
Zemberek bir oynatıcıdır. Eklediğiniz listelerin içerdiği yayınların telif ve
kullanım hakları size ve kaynak sağlayıcınıza aittir. Yalnızca kullanma
hakkına sahip olduğunuz kaynakları ekleyin.
```

## Full description (EN)

```
Zemberek is a video player for playlists you add yourself. It ships no
content, hosts no streams and sells no channel lists.

WHAT YOU CAN ADD
· M3U / M3U8 playlists (URL or file)
· Xtream Codes API servers (address, username, password)
· Stalker portal addresses
All credentials stay on your device.

FEATURES
· Live list with groups, favourites and watch-again
· EPG: now / next list with programme details
· Search, movie and series library
· Player: subtitle and audio tracks, picture-in-picture, gestures
· Two channels on one screen (Pro)
· Scheduled recordings (Pro)
· Profiles with PIN and age limit (parental lock)
· Appearance: theme, text size, clock format
· Backup / restore of your settings

FREE
One source, one profile (PIN and age limit included), player, guide, search,
favourites, backup. No ads, no account, no tracking.

ZEMBEREK PRO (one time purchase)
Unlimited sources, extra profiles, multi-view and recordings. Managed by
Google Play; restore purchases on a new phone. No subscription.

PRIVACY
Playlist addresses, usernames and passwords are stored locally in an encrypted
database and never sent anywhere. No analytics or advertising SDKs.

RESPONSIBILITY
Zemberek only plays what you add. You are responsible for the media you
connect; add only sources you are entitled to use.
```

## Console alanları

| Alan | Değer |
|---|---|
| Kategori | Video oynatıcılar (Media & Video → Video Players) |
| İçerik derecelendirmesi | 3+ (kullanıcının eklediği içerik denetlenemez; soru formunda "uygulama içerik sunmaz" belirtilir) |
| Reklam | Hayır |
| Uygulama içi satın alma | Evet — `zemberek_pro_lifetime` (tek seferlik, tüketilemez) |
| Fiyat kademesi | 4,99 USD karşılığı TR kademesi; indirim/kampanya yok |
| İletişim | geliştirici e-postası (Console → Uygulama yönetimi → Uygulama iletişimi) |
| Gizlilik politikası URL'si | `docs/store/2026-11-25-privacy-policy.md` içeriği bir sayfaya yayımlanır |
| Hedef kitle | 18+ değil; genel |
| Hedeflenen coğrafya | TR öncelikli, EN metinli |

## Veri güvenliği (Data safety) yanıtları

- **Toplanan veri:** yok. Uygulama kaynak adresi, kullanıcı adı, şifre, izleme
  geçmişi, profil PIN'i verilerini cihazdan dışarı göndermez.
- **Paylaşım:** yok (reklam/analitik SDK yok).
- **Satın alma:** satın alma ayrıntıları (ürün, sipariş jetonu) Google Play
  tarafından işlenir; geliştirici yalnız Play Console raporlarını görür.
- **Şifreleme:** veri tabanı `androidx.security:security-crypto` ile
  şifrelenir; kaynak şifreleri ayrı anahtar altında tutulur.
- **Silme:** uygulmayı kaldırınca cihazdaki tüm veriler silinir; sunucu
  olmadığı için uzak kayıt yoktur.
- **Çocuklara uygunluk:** hedef kitle genel; içerik uygulamanın kendisinde yok.

## Keşfedilebilirlik planı (tasarım §17.1)

Yasaklı kelimeler yüzünden "iptv player" aramasında çıkmayız — bu kabul edilmiş
bedeldir. Karşılığında başlık ve açıklamada kullanılabilecek terimler: `m3u
oynatıcı`, `m3u player`, `xtream player`, `xtream codes`, `playlist player`,
`m3u8`, `stalker portal`, `m3u tv`, `kendi listeni ekle`. Başlık TR/EN ikilisi
bu kelimelerden üçünü taşıyor; tam açıklamada tamamı geçiyor.

İlk ayların kurulum kaynağı Play araması değil:

1. GitHub deposu (yan yükleme kanalı) — README'de Play bağlantısı.
2. Kısa anlatım videosu: kaynak ekleme 40 saniye; açıklama satırına Play linki.
3. Forum/topluluk gönderileri (reddit r/IPTV outside store rules: yalnız
   oynatıcı anlatımı, içerik paylaşımı yok), TR donanım/forum siteleri.
4. Mağaza sayfası dönüşümü: ilk ekran görüntüsü boş durum + "kendi listenizi
   ekleyin" cümlesi; ikinci ekran görüntüsü kullanıcının kendi kaynağıyla
   canlı liste (kişisel veriler bulanık).

Fiyat: tek seferlik, indirim yok; fiyat istikrarı güven verir ve tek seferlik
satışta indirim sonraki alıcıların fiyat algısını bozar.

## Ekran görüntüleri (çekilecek liste)

1. Boş durum: "Henüz kaynak yok" + "Kaynak ekle" (mock kapalı).
2. Kaynak formu: alan adları görünür, girilmiş değer yok.
3. Canlı liste: kullanıcının kendi kaynağı (ad/logo bulanık), `#1` numaralı satır.
4. Oynatıcı: altyazı/ses seçici açık.
5. Rehber: "şimdi / sıradaki".
6. "Daha" ekranı: Pro satırı görünür (Play çeşnisi).
7. Pro ekranı: fiyat Play'in kendi yerel fiyatıyla.

Feature graphic: mürekkep zemin + krem tipografi + tek kırmızı vurgu (Zemberek
dişlisi); içerik görseli yok.

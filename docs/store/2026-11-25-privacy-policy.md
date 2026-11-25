# Gizlilik Politikası — Zemberek

Yürürlük tarihi: 25.11.2026 · Uygulama: `com.zemberek.player` (Zemberek)

> Bu metin Google Play'in gizlilik politikası gereksinimi için yazıldı. Bir web
> sayfasına olduğu gibi konur; Console'daki "Gizlilik politikası URL'si" alanına
> o sayfanın adresi girilir. İletişim e-postası Console'un uygulama iletişim
> alanındaki adresle aynı olmalı.

## Özet

Zemberek kendi medya listenizi (M3U/M3U8, Xtream Codes, Stalker portal)
eklediğiniz bir video oynatıcıdır. Uygulamanın çalışması için bir hesap
gerekmez. Uygulama **hiçbir kişisel veriyi toplamaz, hiçbir sunucuya
göndermez ve üçüncü taraflarla paylaşmaz.** Reklam ve analitik yazılımı
bulunmaz.

## 1. Cihazınızda tutulan veriler

Aşağıdaki veriler yalnızca telefonunuzda bulunur ve uygulama kaldırıldığında
sistem tarafından silinir:

| Veri | Neden tutulur | Nerede |
|---|---|---|
| Kaynak adresi, kullanıcı adı, şifre (Xtream/M3U/Stalker) | Listenizi yüklemek ve yayına bağlanmak | Cihazdaki şifreli veritabanı |
| Favoriler, son izlenenler, izleme geçmişi | Liste ve "devam et" özellikleri | Cihazdaki veritabanı |
| Profil adı, PIN, yaş sınırı | Profil ve ebeveyn kilidi | Cihazdaki veritabanı |
| Tercihler (tema, yazı boyutu, altyazı/ses seçimi) | Görünüm ve oynatma davranışı | Cihazdaki tercih deposu |
| Kayıt dosyaları ve planları | Planlı kayıt özelliği | Cihazın depolama alanı |

Kaynak şifreleri `androidx.security:security-crypto` ile korunan anahtar altında
saklanır ve hiçbir ağ isteğinde log veya hata raporuna yazılmaz; bağlantı
adresi ayrıştırılırken kullanıcı adı/şifre alanı maskelenir.

Yedek alma/geri yükleme özelliği yalnızca **sizin seçtiğiniz bir dosyaya**
yazar; uygulama bunu kendi başına hiçbir yere göndermez.

## 2. Uygulamanın yaptığı ağ bağlantıları

Uygulama yalnızca **sizin eklediğiniz** kaynak sunucularına bağlanır: oynatma
listesini indirmek, rehber (EPG) verisini almak ve yayını almak için. Bu
bağlantılarda standart teknik bilgiler (IP adresi, User-Agent, istenen dosya
yolu) karşı tarafa görünür; bu, eklediğiniz sunucunun zaten sahip olduğu
bilgidir. Uygulamanın kendi sunucusu yoktur.

## 3. Satın almalar

Zemberek Pro, Google Play'in tek seferlik uygulaması içi satın almasıdır. Satın
alma ayrıntılarını (ürün, sipariş jetonu, satın alma durumu) **Google Play**
işler ve yönetir; geliştirici olarak biz yalnızca Google Play Console'daki
toplu satış raporlarını görürüz — bu raporlar bireysel kullanıcıyı tanımlamaz.
Satın alma için ad, e-posta veya ödeme bilgisi istemeyiz; uygulama içinde hesap
açılmaz.

## 4. Üçüncü taraf yazılımlar

Uygulama reklam, analitik, çapraz takip veya hata toplama (crash reporting)
yazılımı içermez. Kullanılan açık kaynak kütüphaneler (oynatıcı, ağ istemcisi,
araç kütüphaneleri) veri toplamaz. Google Play Billing, satın alma durumunu
doğrulamak için Google ile iletişim kurar.

## 5. Çocuklar

Uygulama genel kullanıma yöneliktir ve 13 yaş altı çocuklara yönelik değildir.
Uygulama içerik sunmadığı için izlenecek medyanın sorumluluğu kullanıcıya
aittir; profil başına PIN ve yaş sınırı ayarlanabilir.

## 6. Veri sahibi hakları

Veriler cihazınızda olduğu için silme hakkı doğrudan uygulamanın
kullanımındadır: uygulama ayarlarından kaynakları ve profilleri silin veya
uygulamayı kaldırın — uzakta silinecek bir kayıt yoktur. KVKK/GDPR kapsamında
bir talep gelmesi halinde, işlediğimiz bir kişisel veri bulunmadığı için bu
durum yazılı olarak bildirilir.

## 7. Değişiklikler

Politika değişirse bu sayfada yeni yürürlük tarihiyle yayımlanır ve uygulamanın
"İzinler ve gizlilik" ekranındaki özet güncellenir.

## İletişim

Soru ve talepler için: Console'da belirtilen geliştirici e-posta adresi.

## Uygulama içindeki özet

Uygulamanın kendi ekranlarında bu politikanın tekrarı yok: veri akışı olmadığı
için Play'in "Veri güvenliği" formu ve kaynak formundaki "bilgileriniz
cihazınızda kalır" satırı yeterli tutuldu. Politika değişir veya bir veri
akışı eklenirse (örneğin hata raporu) uygulama içinde kalıcı bir bağlantı
açılır.

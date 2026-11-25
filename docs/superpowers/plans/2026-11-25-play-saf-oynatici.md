# Play için saf oynatıcı + Zemberek Pro — uygulama planı

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development
> (recommended) or superpowers:executing-plans to implement this plan task-by-task.
> Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Telefon uygulamasını **Zemberek** adıyla, `com.zemberek.player` paketiyle
Google Play'e yüklenebilir hale getirmek: Play derlemesinde kendi kendine APK
kurma yolu ve fazlalık izinler yok; Pro özellikleri tek seferlik Play Billing
satın alımıyla açılıyor; aynı commit'ten GitHub APK'sı eskisi gibi kendi kendine
güncellenebiliyor.

**Architecture:** `:mobile` içinde tek boyutlu iki ürün çeşnisi: `play` ve
`github`. Ortak kalan her şey `src/main`; güncelleme akışı yalnız
`src/github`'da, Play Billing adaptörü ve manifest izinleri yalnız `src/play`'de.
Pro kapısı yeni `:core:entitlement` modülünde saf mantık + saf Kotlin durum
makinesi olarak yaşar; Billing kütüphanesini yalnız `play` çeşnisindeki adaptör
görür. Kapılar `MobileNavHost`'un geri çağrılarında uygulanır; `:app`,
`:app-common` ve `NovaGraph` değişmez.

**Tech Stack:** Kotlin 2.1.10, Compose (BOM 2025.02.00), AGP 8.13.2,
Play Billing 9.1.0, JUnit4, kotlinx-coroutines-test.

**Spec:** `docs/superpowers/specs/2026-11-25-play-saf-oynatici-design.md`

## Global Constraints

- **TV uygulaması değişmez:** `:app`, `:app-common` (izin/manifest dahil) ve
  `NovaGraph` dosyalarına dokunulmaz. Mobil manifesti `:app-common`'tan gelen
  kayıtları `tools:node="remove"` ile eler. TV'nin mevcut `testTag`'leri
  (`settings-autostart`, `settings-autostart-hint` dahil) korunur.
- **Tek kod tabanı, iki çıktı:** her sürüm aynı commit'ten `bundlePlayRelease`
  (AAB) ve `assembleGithubRelease` (APK + `SHA256SUMS.txt`) üretir.
- **Kimlik:** mürekkep `#0C0C0D`, krem `#F6F1E7`, tek sinyal kırmızısı
  `#E8322A` (`NovaColors.Accent` yalnız damga/ilerleme). Yeni renk, yeni ikon
  kütüphanesi, yeni varlık paketi yok.
- **Ücretsiz katman izlemeyi tam yapar:** bir kaynak, tek profil (PIN + yaş
  sınırı dahil), yedek al/geri yükle, arama, favoriler, oynatıcı. Ebeveyn
  kilidi hiçbir koşulda kilitlenmez.
- **Gizli bilgi yok:** ürün kimliği dışında anahtar/token yok; kaynak adresi,
  kullanıcı adı ve şifre loglanmaz.
- **Reklam ve analitik SDK yok** (tasarım §17.4): veri güvenliği formu
  "toplanmıyor" kalır, ölçüm Play Console'dan yapılır. Yeni SKU reklamı
  etkilemez; reklam konusu bu planda kod değiştirmez.
- **Türkçe metin**, mevcut ekranların cümle düzeni ve noktalamasıyla aynı.
- **Dokunma hedefleri ≥ 48 dp** (satırlar 56 dp).
- Komutlar: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew … --max-workers=2`;
  aynı anda tek Gradle derlemesi. `keystore.properties` untracked kalır.
- Paket değişikliği bilinçli: eski `dev.anon.novatv.mobile` kurulumu yeni
  paketi güncellemez; cihaz doğrulamasında önce kaldırılır.

## Plan kararı — tasarımdan bir düzeltme

Tasarım §15 `RECEIVE_BOOT_COMPLETED` izninin de çıkarılmasını söylüyor. Bu izin
telefonda yalnız "açılışta başlat" için değil, **yarıda kalan kayıtların ve
rehber hatırlatıcılarının yeniden kurulması** için de kullanılıyor
(`RecordingBootReceiver`, `ReminderBootReceiver`). İzni silmek Pro kayıt
özelliğinin yeniden başlatma sonrası kurtarmasını bozar; Play bu izni normal
kullanım sayıyor. Bu yüzden:

- **Çıkarılan:** `SYSTEM_ALERT_WINDOW` izni + `AutoStartReceiver` kaydı +
  Ayarlar'daki "Açılışta başlat" satırı (mobilde).
- **Kalan:** `RECEIVE_BOOT_COMPLETED` (kayıt/hatırlatıcı kurtarma).

Uygulama sırasında tasarım §15 bu iki satırla güncellenir. Kullanıcı bunu
reddederse alternatif, izni de silip kayıt kurtarmayı feda etmektir — önerilmez.

---

### Task 1: Marka ve paket kimliği — `com.zemberek.player`

**Files:**
- Modify: `mobile/build.gradle.kts` (`namespace`, `applicationId`)
- Rename: `mobile/src/main/java/dev/anon/novatv/mobile/*.kt` →
  `mobile/src/main/java/com/zemberek/player/*.kt`
- Rename: `mobile/src/test/kotlin/dev/anon/novatv/mobile/*.kt` →
  `mobile/src/test/kotlin/com/zemberek/player/*.kt`
- Modify: `mobile/src/main/res/values/strings.xml`
- Modify: `core/update/src/main/kotlin/dev/anon/novatv/core/update/ReleaseJson.kt`
- Modify: `core/update/src/main/kotlin/dev/anon/novatv/core/update/UpdateChecker.kt`
- Modify: `core/update/src/test/kotlin/dev/anon/novatv/core/update/ReleaseJsonTest.kt`
- Modify: `mobile/src/main/java/com/zemberek/player/MobileNavHost.kt` (yedek dosya adı)
- Modify: `README.md` (mobil sürüm/varlık adları)

**Interfaces:**
- Produces: paket `com.zemberek.player`, uygulama adı `Zemberek`.
- Produces: güncelleme varlık öneki `Zemberek-Mobil-` (tek yerden: `ReleaseJson`).

- [ ] **Step 1: Testi önce değiştir (kırmızı)**

`ReleaseJsonTest` içindeki tüm `NovaTV-Mobil-…` varlık adlarını
`Zemberek-Mobil-…` yap. Yeni bir test ekle:

```kotlin
@Test
fun `eski NovaTV varligi guncelleme sayilmaz`() {
    val body = """
        {"tag_name":"v0.2.0","published_at":"2026-11-25T00:00:00Z","assets":[
          {"name":"NovaTV-Mobil-0.2.0-release.apk","size":1,
           "browser_download_url":"https://x/old.apk"}]}
    """.trimIndent()
    assertNull(ReleaseJson.parse(body))
}
```

- [ ] **Step 2: Kırmızıyı gör**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:update:testDebugUnitTest --tests '*ReleaseJsonTest*' --max-workers=2`
Expected: FAIL — `parse` eski öneki hâlâ kabul ediyor.

- [ ] **Step 3: Öneki ve kullanıcı aracısını değiştir**

`ReleaseJson.parse` içinde:
`name.startsWith("Zemberek-Mobil-") && name.endsWith(".apk")`.
`UpdateChecker` içinde `USER_AGENT = "Zemberek"`.

- [ ] **Step 4: Modülü taşı**

```bash
cd ~/nova-tv/mobile/src
mkdir -p main/java/com/zemberek/player test/kotlin/com/zemberek/player
git mv main/java/dev/anon/novatv/mobile/. main/java/com/zemberek/player/
git mv test/kotlin/dev/anon/novatv/mobile/. test/kotlin/com/zemberek/player/
find main/java test/kotlin -type d -empty -delete
grep -rl 'dev\.anon\.novatv\.mobile' main/java test/kotlin \
  | xargs sed -i 's/dev\.anon\.novatv\.mobile/com.zemberek.player/g'
```

`mobile/build.gradle.kts`: `namespace = "com.zemberek.player"`,
`applicationId = "com.zemberek.player"`, `versionCode = 3`,
`versionName = "0.2.0"`.

`strings.xml`: `<string name="app_name">Zemberek</string>`; yorumu
"`app-common`'taki etiketi telefonda ezer" olarak güncelle.

`MobileNavHost` içindeki iki yedek dosya adı `novatv-backup.json` →
`zemberek-backup.json`.

- [ ] **Step 5: Yeşili gör**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:update:testDebugUnitTest :mobile:testGithubDebugUnitTest --max-workers=2`
Expected: `:mobile` henüz çeşni taşımadığı için ikinci görev yok; onun yerine
`:mobile:testDebugUnitTest`. Tüm testler PASS.

- [ ] **Step 6: README ve commit**

README'de mobil kurulum/sürüm bölümündeki APK adını
`Zemberek-Mobil-<sürüm>-release.apk`, uygulama adını `Zemberek` yap; TV'nin
`NovaTV` adı ve paketi değişmediğini bir cümleyle yaz.

```bash
git add -A && git commit -m "refactor(mobil): Zemberek markasi ve com.zemberek.player paketi"
```

---

### Task 2: `:core:entitlement` — saf kapı ve satın alma durumu

**Files:**
- Modify: `settings.gradle.kts`
- Create: `core/entitlement/build.gradle.kts`
- Create: `core/entitlement/src/main/AndroidManifest.xml` (boş `<manifest/>`)
- Create: `core/entitlement/src/main/kotlin/dev/anon/novatv/core/entitlement/Entitlements.kt`
- Create: `core/entitlement/src/main/kotlin/dev/anon/novatv/core/entitlement/ProLimits.kt`
- Create: `core/entitlement/src/main/kotlin/dev/anon/novatv/core/entitlement/OpenEntitlements.kt`
- Create: `core/entitlement/src/test/kotlin/dev/anon/novatv/core/entitlement/ProLimitsTest.kt`

**Interfaces:**
- Produces: `interface Entitlements { val pro: StateFlow<Boolean>; val state: StateFlow<PurchaseState>; suspend fun refresh(); fun purchase(activity: Activity); fun restore() }`
- Produces: `sealed interface PurchaseState { Loading; Free; data class Offer(val price: String?); Purchasing; Pro; data class Error(val message: String) }`
- Produces: `object ProLimits { const val FREE_SOURCES = 1; const val FREE_PROFILES = 1; fun canAddSource(pro, sourceCount): Boolean; fun canAddProfile(pro, profileCount): Boolean; fun canUseMultiwall(pro): Boolean; fun canRecord(pro): Boolean }`
- Produces: `class OpenEntitlements : Entitlements` (`pro = true`, `state = Pro`).
- Produces: `const val PRO_PRODUCT_ID = "zemberek_pro_lifetime"` — ad bilerek
  `lifetime`: destek ürünleri (`zemberek_support_*`, consumable) ve yıllık
  abonelik (`zemberek_pro_year`) aynı listede yan yana duracak (tasarım §17.3).

- [ ] **Step 1: Modül iskeleti**

`settings.gradle.kts` içine `":core:entitlement"` ekle. `build.gradle.kts`:
`android.library`, `kotlin.android`, `compileSdk 36`, `minSdk 23`,
`namespace "dev.anon.novatv.core.entitlement"`, `jvmToolchain(21)`,
`testOptions.unitTests.isIncludeAndroidResources = true`.
Bağımlılıklar: `implementation(libs.kotlinx.coroutines.android)`,
`testImplementation(libs.junit)`, `testImplementation(libs.kotlinx.coroutines.test)`.
Bu görevde Compose bağımlılığı yok; upsell ekranı Task 5'te eklenecek.

- [ ] **Step 2: Kırmızı test**

```kotlin
class ProLimitsTest {
    @Test fun `ucretsizde ikinci kaynak kilitli`() =
        assertFalse(ProLimits.canAddSource(pro = false, sourceCount = 1))

    @Test fun `ilk kaynak her zaman serbest`() =
        assertTrue(ProLimits.canAddSource(pro = false, sourceCount = 0))

    @Test fun `pro ikinci kaynagi acar`() =
        assertTrue(ProLimits.canAddSource(pro = true, sourceCount = 7))

    @Test fun `ucretsizde tek profil ve onun duzenlemesi serbest`() {
        assertTrue(ProLimits.canAddProfile(pro = false, profileCount = 0))
        assertFalse(ProLimits.canAddProfile(pro = false, profileCount = 1))
    }

    @Test fun `coklu ekran ve kayit pro ister`() {
        assertFalse(ProLimits.canUseMultiwall(pro = false))
        assertFalse(ProLimits.canRecord(pro = false))
        assertTrue(ProLimits.canUseMultiwall(pro = true))
        assertTrue(ProLimits.canRecord(pro = true))
    }

    @Test fun `open entitlement pro verir`() = runTest {
        val e = OpenEntitlements()
        assertEquals(true, e.pro.value)
        assertEquals(PurchaseState.Pro, e.state.value)
        e.refresh()
        assertTrue(e.pro.value)
    }
}
```

- [ ] **Step 3: Kırmızıyı gör, sonra yaz**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:entitlement:testDebugUnitTest --max-workers=2`
Expected: FAIL — unresolved.

`ProLimits` yukarıdaki imzayla; `canUseMultiwall` ve `canRecord` yalnız `pro`
döndürür. `OpenEntitlements`, `MutableStateFlow(true)` / `Pro` taşır;
`purchase` ve `restore` boş gövde.

- [ ] **Step 4: Yeşili gör**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:entitlement:testDebugUnitTest --max-workers=2`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat(entitlement): Pro sinirlari ve entitlement arayuzu"
```

---

### Task 3: `BillingEntitlements` — sahte backend ile test edilen durum makinesi

**Files:**
- Create: `core/entitlement/src/main/kotlin/dev/anon/novatv/core/entitlement/BillingBackend.kt`
- Create: `core/entitlement/src/main/kotlin/dev/anon/novatv/core/entitlement/BillingEntitlements.kt`
- Create: `core/entitlement/src/test/kotlin/dev/anon/novatv/core/entitlement/BillingEntitlementsTest.kt`

**Interfaces:**
- Produces: `data class ProductOffer(val productId: String, val offerToken: String, val price: String?)`
- Produces: `sealed interface PurchaseOutcome { data class Purchased(val token: String) : PurchaseOutcome; data object Cancelled : PurchaseOutcome; data class Failed(val message: String) : PurchaseOutcome }`
- Produces: `interface BillingBackend { suspend fun offer(productId: String): ProductOffer?; suspend fun ownsProduct(productId: String): Boolean; suspend fun acknowledge(token: String): Boolean; fun launch(activity: Activity, offer: ProductOffer, onOutcome: (PurchaseOutcome) -> Unit) }`
- Produces: `class BillingEntitlements(backend: BillingBackend, scope: CoroutineScope, productId: String = PRO_PRODUCT_ID) : Entitlements`

**Davranış (testlerin kilitleyeceği):**

1. `refresh()`: `ownsProduct` true → `Pro`, `pro = true`.
2. `ownsProduct` false + `offer` var → `Offer(price)`; `offer` yok → `Free`
   (Play yok veya ürün tanımsız; oynatmayı asla engellemez, hata göstermez).
3. `purchase()`: `Offer` yoksa hiç başlamaz. Varsa `Purchasing`; backend
   `Purchased` → `acknowledge` → `Pro`. `acknowledge` false olsa da `Pro`
   (satın alma geri alınmaz; bir sonraki `refresh` onayı yeniden dener).
4. `Cancelled` → önceki duruma (`Offer`) döner, hata yok.
5. `Failed(mesaj)` → `Error(mesaj)`, `pro` değişmez.
6. `restore()` = `refresh()`; yeni telefonda satın alma `queryPurchases`'tan
   gelir, ayrı sunucu yok.
7. `refresh()` fırlatırsa → `Error("Satın alma durumu okunamadı")`, `pro`
   korunur (çevrimdışıyken Pro kaybolmaz).

`BillingBackend` ürün kimliğini **parametre** olarak alır. Destek ürünleri
(consumable) veya yıllık abonelik eklendiğinde değişen yalnız backend'in ürün
listesi ve `ProductType`'ı olur; `ProLimits` ve ekranlar aynı kalır (tasarım §17.3).

- [ ] **Step 1: Sahte backend + kırmızı testler**

```kotlin
private class FakeBackend(
    var owned: Boolean = false,
    var offer: ProductOffer? = ProductOffer("zemberek_pro_lifetime", "tok", "₺149,99"),
    var ack: Boolean = true,
) : BillingBackend {
    var acknowledgeCount = 0
    var outcome: PurchaseOutcome = PurchaseOutcome.Purchased("purchase-token")
    override suspend fun offer(productId: String) = offer
    override suspend fun ownsProduct(productId: String) = owned
    override suspend fun acknowledge(token: String): Boolean {
        acknowledgeCount++
        return ack
    }
    override fun launch(activity: Activity, offer: ProductOffer, onOutcome: (PurchaseOutcome) -> Unit) =
        onOutcome(outcome)
}
```

Testler `runTest` + `StandardTestDispatcher` ile; `Activity` gerekmediği için
`purchase` çağrısında `mockk` yok — `purchase(activity: Activity)` imzası
Android'e bağlı olduğu için testte `Robolectric` yerine **imzası `Activity`
alan çağrıyı hiç kullanmayan** bir yardımcı ekle:

```kotlin
// BillingEntitlements içinde, testin çağıracağı iç giriş noktası
internal fun purchaseForTest() = purchaseInternal()
```

`purchase(activity)` yalnız `backend.launch(activity, …)` satırında activity
kullanır; `purchaseForTest` aynı yolu activity'siz sürer (test backend'i
activity'yi okumaz). Üretimde `purchase(activity)` kullanılır.

Testler: yukarıdaki 1–7'nin her biri ayrı `@Test`; ayrıca
`acknowledge çağrılmadan pro olunmaz` (ack false → `acknowledgeCount == 1`,
`pro == true` — geri alma yok) ve `ikinci refresh acknowledge tekrarlamaz`
(owned true iken ack çağrılmaz).

- [ ] **Step 2: Kırmızıyı gör**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:entitlement:testDebugUnitTest --tests '*BillingEntitlementsTest*' --max-workers=2`
Expected: FAIL — `BillingEntitlements` yok.

- [ ] **Step 3: Yaz**

`BillingEntitlements`, `scope.launch` içinde sıralı işler; `_state` ve `_pro`
`MutableStateFlow`. `purchase`/`restore` aynı `Mutex` ile serileşir; ikinci
dokunuş satın almayı iki kez başlatmaz.

- [ ] **Step 4: Yeşili gör**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:entitlement:testDebugUnitTest --max-workers=2`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat(entitlement): Play Billing durum makinesi ve testleri"
```

---

### Task 4: Ürün çeşnileri + Play Billing adaptörü

**Files:**
- Modify: `gradle/libs.versions.toml` (`billing = "9.1.0"`, `billing-ktx`)
- Modify: `mobile/build.gradle.kts` (`flavorDimensions`, `productFlavors`,
  `playImplementation`, `githubImplementation`, `implementation(":core:entitlement")`)
- Create: `mobile/src/main/java/com/zemberek/player/MobileApplication.kt` (entitlement alanı)
- Create: `mobile/src/play/java/com/zemberek/player/EntitlementsFactory.kt`
- Create: `mobile/src/github/java/com/zemberek/player/EntitlementsFactory.kt`
- Create: `mobile/src/play/java/com/zemberek/player/PlayBillingBackend.kt`
- Modify: `mobile/src/main/java/com/zemberek/player/MobileMainActivity.kt`
- Modify: `mobile/src/main/java/com/zemberek/player/MobileNavHost.kt` (imza)

**Interfaces:**
- Produces: `object EntitlementsFactory { fun create(app: Application, scope: CoroutineScope): Entitlements }` — her çeşnide aynı FQN, farklı gövde.
- Produces: `MobileApplication.entitlements: Entitlements`
- Produces: `fun MobileNavHost(graph: NovaGraph, entitlements: Entitlements)`

- [ ] **Step 1: Çeşnileri tanımla**

```kotlin
flavorDimensions += "store"
productFlavors {
    create("play") { dimension = "store"; versionNameSuffix = "" }
    create("github") { dimension = "store"; versionNameSuffix = "" }
}
```

`signingConfigs.release` her iki çeşnide de `buildTypes.release`'a bağlanır
(mevcut blok aynen kalır; AGP çeşni başına imzalar).

Bağımlılıklar:
`implementation(project(":core:entitlement"))`;
`playImplementation(libs.billing.ktx)`.
`core:update` bu görevde henüz yerinde; Task 6'da `githubImplementation` olur.

- [ ] **Step 2: GitHub ve Play fabrikaları**

```kotlin
// src/play/java/com/zemberek/player/EntitlementsFactory.kt
object EntitlementsFactory {
    fun create(app: Application, scope: CoroutineScope): Entitlements =
        BillingEntitlements(PlayBillingBackend(app), scope)
}

// src/github/java/com/zemberek/player/EntitlementsFactory.kt
object EntitlementsFactory {
    fun create(app: Application, scope: CoroutineScope): Entitlements = OpenEntitlements()
}
```

`MobileApplication`:

```kotlin
class MobileApplication : NovaApplication() {
    private val entitlementScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val entitlements: Entitlements by lazy {
        EntitlementsFactory.create(this, entitlementScope)
    }
}
```

`MobileMainActivity`: `MobileNavHost(graph, (application as MobileApplication).entitlements)`.
`MobileNavHost`: `entitlements.refresh()` bir kez `LaunchedEffect(Unit)` ile
(açılışta Pro geri gelsin), `LifecycleResumeEffect` ile dönüşte tekrar.

- [ ] **Step 3: `PlayBillingBackend`**

`BillingClient` KTX 9.1.0:

```kotlin
BillingClient.newBuilder(context)
    .setListener { result, purchases -> /* pending callback'e yönlendir */ }
    .enablePendingPurchases(
        PendingPurchasesParams.newBuilder().enableOneTimeProducts().build(),
    )
    .build()
```

- `connect()`: `startConnection` köprüsü `suspendCancellableCoroutine` +
  `withTimeoutOrNull(5_000)`; bağlanamazsa `offer`/`owns` `null`/`false`
  döner (uygulama çevrimdışı açılır).
- `offer()`: `QueryProductDetailsParams` + `ProductType.INAPP`; ilk
  `productDetails`; teklif `oneTimePurchaseOfferDetailsList` ilk elemanı
  (yoksa `oneTimePurchaseOfferDetails`), `price` = `formattedPrice`.
- `ownsProduct()`: `queryPurchasesAsync` (`ProductType.INAPP`), `purchase.products`
  içinde ürün kimliği + `purchaseState == PURCHASED`.
- `acknowledge()`: `AcknowledgePurchaseParams`, `isAcknowledged` zaten true ise
  `true`; değilse `acknowledgePurchase` sonucu `OK`.
- `launch()`: `BillingFlowParams.ProductDetailsParams.setOfferToken`,
  `launchBillingFlow(activity, …)`; `PurchasesUpdatedListener` sonucu:
  `OK` + satın alma → `Purchased(token)`, `USER_CANCELED` → `Cancelled`, diğer
  → `Failed("Satın alma tamamlanamadı (kod N)")`. Eşzamanlı ikinci akış
  reddedilir (`pending != null` → `Failed`).
- Tüm ağ çağrıları `Dispatchers.IO`; `BillingClient` yanıtları ana iş
  parçacığına kendisi getirir, `StateFlow` güncellemesi güvenli.

- [ ] **Step 4: Derle ve doğrula**

Run:
```
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :mobile:compilePlayDebugKotlin :mobile:compileGithubDebugKotlin --max-workers=2
```
Expected: BUILD SUCCESSFUL. Hata varsa yalnız çeşni kaynak kümesi yollarını
kontrol et (`src/play/java`, `src/github/java`).

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat(mobil): play ve github cesnileri, Play Billing adaptoru"
```

---

### Task 5: Upsell ekranı, Pro satırı ve kapılar

**Files:**
- Modify: `core/entitlement/build.gradle.kts` (Compose + `:ui` bağımlılığı)
- Create: `core/entitlement/src/main/kotlin/dev/anon/novatv/core/entitlement/ProUpsellScreen.kt`
- Create: `core/entitlement/src/main/kotlin/dev/anon/novatv/core/entitlement/ProRoutes.kt`
- Modify: `mobile/src/main/java/com/zemberek/player/MobileMoreScreen.kt`
- Modify: `mobile/src/main/java/com/zemberek/player/MobileNavHost.kt`
- Create: `mobile/src/test/kotlin/com/zemberek/player/ProGateWiringTest.kt`

**Interfaces:**
- Produces: `object ProRoutes { const val ROUTE = "pro-upsell" }`
- Produces: `@Composable fun ProUpsellScreen(state: PurchaseState, onBuy: () -> Unit, onRestore: () -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier)`
- Produces: `MobileMoreScreen(..., showPro: Boolean, onPro: () -> Unit, ...)`

**Ekran (mürekkep/krem/kırmızı, yeni renk yok):**

```
[label] ZEMBEREK PRO
[başlık] Tek seferlik, hesap gerekmez
   · Sınırsız kaynak
   · Ek profiller (PIN ve yaş sınırı her profilde)
   · Çoklu ekran ve kayıtlar
[fiyat] PurchaseState.Offer(price) → price ?: "Play'de görünecek"
[SATIN AL]  (NovaPill, accent, testTag "upsell-buy", Purchasing iken kapalı)
[Satın almaları geri yükle] (testTag "upsell-restore")
[Kapat] (testTag "upsell-back", 56 dp)
[not] Yedek al / geri yükle ve tek profil her zaman ücretsiz.
```

`Error` durumunda fiyatın altında `NovaType.Small` + `NovaColors.Danger` ile
mesaj (`testTag "upsell-error"`). `Free` durumunda `SATIN AL` kapalı ve alt
metin "Satın alma şu anda kullanılamıyor".

**Kapı kuralları (`MobileNavHost`):**

- `val pro by entitlements.pro.collectAsStateWithLifecycle()`.
- `onAdd` (kaynaklar): `state.items.size >= 1 && !ProLimits.canAddSource(pro, state.items.size)` → `navigate(ProRoutes.ROUTE)`, değilse `form()`.
  `SourceOnboardingGate`'in "Kaynak ekle" düğmesi **her zaman** doğrudan forma
  gider (0 kaynakta kilit yok).
- `onAdd` (profiller): `!ProLimits.canAddProfile(pro, state.profiles.size)` →
  upsell. Mevcut profili düzenleme/PIN/silme kilitlenmez.
- Çoklu ekran: `LiveScreen.onOpenMultiwall` ve `MobileMoreScreen.onMultiwall`
  → `if (ProLimits.canUseMultiwall(pro)) navigate(...) else upsell`.
- Kayıt: `EpgScreen.onToggleRecording` → `if (ProLimits.canRecord(pro)) viewModel.toggleRecording(...) else upsell`.
  Aynı geri çağrı iptali de yürüttüğü için ücretsiz kullanıcı **mevcut bir
  planı iptal edemez**; ücretsiz kullanıcı zaten plan oluşturamadığından bu
  yalnız "Pro iken planla, sonra iade al" durumunda görülür. Kabul edilen
  davranış; istenirse `EpgViewModel`'e varsayılanı `null` bir `recordingGate`
  eklenip iptal serbest bırakılır (TV çağrısı parametreyi geçmez).
- `composable(ProRoutes.ROUTE)`: `ProUpsellScreen(state, onBuy = { entitlements.purchase(activity); }, onRestore = entitlements::restore, onBack = { navController.popBackStack() })`.
  `activity` = `LocalContext.current.findActivity()` (küçük yardımcı; `ContextWrapper` zincirini yürür).
- Pro iken upsell rotası açılırsa (geri yığında kalmışsa) `LaunchedEffect(pro)`
  ile `popBackStack()`.
- `MobileMoreScreen`: `showPro = !pro`. Pro satırı "Daha" ekranının **en
  altında**, Güncelleme bölümünden önce: etiket `Zemberek Pro`, alt yazı
  `Sınırsız kaynak · ek profiller · çoklu ekran · kayıtlar`, sağda `KEŞFET`,
  `testTag "more-pro"`, 56 dp.

**Test (kapı kararları saf fonksiyon üzerinden):**

```kotlin
class ProGateWiringTest {
    @Test fun `ikinci kaynak Pro ister`() {
        assertFalse(ProLimits.canAddSource(pro = false, sourceCount = 1))
        assertTrue(ProLimits.canAddSource(pro = false, sourceCount = 0))
        assertTrue(ProLimits.canAddSource(pro = true, sourceCount = 2))
    }
    @Test fun `ebeveyn kilidi ucretsiz katmanda kalir`() {
        // Tek profil her zaman eklenebilir; PIN/yaş sınırı ayrı kapı değildir.
        assertTrue(ProLimits.canAddProfile(pro = false, profileCount = 0))
    }
}
```

Bu test `:mobile` yerine `:core:entitlement` içinde yaşayabilir; `:mobile`
testi yalnız `ProRoutes.ROUTE`'un `tabForRoute`'da `null` döndürdüğünü doğrular:

```kotlin
@Test fun `upsell sekme degil alt ekran`() {
    assertNull(tabForRoute(ProRoutes.ROUTE))
}
```

`tabForRoute` şu an `private`; `internal` yap (aynı modülde test erişimi).

- [ ] **Step 1: Modüle Compose'u aç, testleri yaz, kırmızıyı gör**

`core/entitlement/build.gradle.kts`: `alias(libs.plugins.kotlin.compose)`
ekle; `implementation(platform(libs.androidx.compose.bom))`,
`implementation(libs.androidx.compose.ui)`,
`implementation(libs.androidx.compose.foundation)`,
`implementation(libs.androidx.tv.material)`,
`implementation(project(":ui"))`,
`debugImplementation(libs.androidx.compose.ui.test.manifest)`.
Bu bölümde Compose derlemesi olduğu için lint'in `ExperimentalTvMaterial3Api`
uyarısı `@OptIn` ile karşılanır (diğer ekranlarla aynı desen).
Ardından `ProGateWiringTest` ve `tabForRoute` testi yazılır; kırmızı görünür.
- [ ] **Step 2: Ekranı ve satırı yaz**
- [ ] **Step 3: Kapıları bağla**
- [ ] **Step 4: Yeşili gör**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:entitlement:testDebugUnitTest :mobile:testGithubDebugUnitTest --max-workers=2`

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat(mobil): Pro upsell ekrani ve ozellik kapilari"
```

---

### Task 6: Güncelleme akışını `github` çeşnisine taşı, Play manifestini temizle

**Files:**
- Move: `mobile/src/main/java/com/zemberek/player/MobileUpdateViewModel.kt` → `mobile/src/github/java/com/zemberek/player/MobileUpdateViewModel.kt`
- Move: `mobile/src/main/java/com/zemberek/player/MobileUpdateSection.kt` → `mobile/src/github/java/com/zemberek/player/MobileUpdateSection.kt`
- Create: `mobile/src/github/java/com/zemberek/player/MoreUpdate.kt`
- Create: `mobile/src/play/java/com/zemberek/player/MoreUpdate.kt`
- Modify: `mobile/src/main/java/com/zemberek/player/MobileMoreScreen.kt`
- Modify: `mobile/src/main/java/com/zemberek/player/MobileNavHost.kt`
- Modify: `mobile/src/main/AndroidManifest.xml`
- Move: `mobile/src/main/res/xml/update_paths.xml` → `mobile/src/github/res/xml/update_paths.xml`
- Create: `mobile/src/github/AndroidManifest.xml`
- Modify: `mobile/build.gradle.kts` (`githubImplementation(project(":core:update"))`, `playImplementation` kaldır)
- Modify: `feature/settings/src/main/kotlin/dev/anon/novatv/feature/settings/SettingsScreen.kt`
- Modify: `feature/settings/src/main/kotlin/dev/anon/novatv/feature/settings/CompactSettings.kt`
- Modify: `docs/superpowers/specs/2026-11-25-play-saf-oynatici-design.md` (§15 düzeltmesi)

**Interfaces:**
- Produces: `@Composable fun MoreUpdate(modifier: Modifier = Modifier)` — `github`: sürüm + denetle + indir/kur; `play`: boş gövde. Aynı FQN, çeşniye göre.
- Produces: `SettingsScreen(..., showAutoStart: Boolean = true, ...)`.

- [ ] **Step 1: `MoreUpdate` ayır**

`github` sürümü: mevcut `MobileNavHost`'un `MORE_ROUTE` bloğundaki
`MobileUpdateViewModel` kurulumu, `LaunchedEffect(Unit) { check() }`,
`LifecycleResumeEffect { resumeInstall() }` ve `MobileMoreScreen`'e geçirilen
`updateState/versionName/onCheckUpdate/onInstallUpdate` parametreleri buraya
taşınır. `MobileMoreScreen` imzasından bu dört parametre silinir; gövdesinde
`MobileUpdateSection(...)` yerine en sonda `MoreUpdate()` çağrılır.
`play` sürümü: `@Composable fun MoreUpdate(modifier: Modifier = Modifier) {}`
(yorum: Play kanalında kendi kendine kurulum yok).

`MobileNavHost`'un `MORE_ROUTE` bloğu artık güncelleme VM'i kurmaz; yalnız
yedek/geri yükleme ve menü çağrılarını bağlar. `MobileMoreScreen`'in
`versionName` parametresi de kalkar.

- [ ] **Step 2: Manifestleri böl**

`src/main/AndroidManifest.xml`:
- `REQUEST_INSTALL_PACKAGES` ve `FileProvider` bloğu **silinir**.
- `<application>` içine:
  ```xml
  <receiver
      android:name="dev.anon.novatv.app.common.AutoStartReceiver"
      tools:node="remove" />
  ```
- `<manifest>` içine:
  ```xml
  <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" tools:node="remove" />
  ```
- `RECEIVE_BOOT_COMPLETED`'a **dokunulmaz** (plan kararı).

`src/github/AndroidManifest.xml`:

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />
    <application>
        <provider
            android:name="androidx.core.content.FileProvider"
            android:authorities="${applicationId}.updates"
            android:exported="false"
            android:grantUriPermissions="true">
            <meta-data
                android:name="android.support.FILE_PROVIDER_PATHS"
                android:resource="@xml/update_paths" />
        </provider>
    </application>
</manifest>
```

`src/play/AndroidManifest.xml` yalnız yorum taşıyan boş `<manifest>` olur
("Play kanalı: kurulum izni ve FileProvider yok; izinler main'den gelir").
`update_paths.xml` github kaynak kümesine taşınır.

- [ ] **Step 3: Ayarlar satırını mobilde gizle**

`SettingsScreen` ve `CompactSettings` imzalarına `showAutoStart: Boolean = true`
ekle; "Açılışta başlat" `CompactSettingPill`'i, overlay uyarısı
(`settings-autostart-hint`) ve `TvSettings`'teki karşılığı `if (showAutoStart)`
ile sar. TV çağrıları parametreyi geçmez (varsayılan true).
`MobileNavHost`: `showAutoStart = false`; `onAutoStart` artık
`viewModel::setAutoStart` (overlay izni açma bloğu ve `Settings` importu
mobil dosyadan kalkar).

- [ ] **Step 4: Tasarım §15'i doğrula**

`RECEIVE_BOOT_COMPLETED`'ın **kaldığı**, gerekçesinin kayıt ve hatırlatıcı
kurtarma olduğu tasarım dosyasına önceden işlendi; kod bu kararla uyuşuyor mu
kontrol et (izin silinmedi, `AutoStartReceiver` + `SYSTEM_ALERT_WINDOW` çıktı).
Uyuşmuyorsa kodu düzelt, tasarımı değil.

- [ ] **Step 5: Derle ve izinleri doğrula**

```
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :mobile:assemblePlayDebug :mobile:assembleGithubDebug --max-workers=2
```
Sonra birleşik manifestlere bak:

```bash
grep -c REQUEST_INSTALL_PACKAGES mobile/build/intermediates/merged_manifests/playDebug/processPlayDebugManifest/AndroidManifest.xml   # 0 beklenir
grep -c REQUEST_INSTALL_PACKAGES mobile/build/intermediates/merged_manifests/githubDebug/processGithubDebugManifest/AndroidManifest.xml # 1 beklenir
grep -c SYSTEM_ALERT_WINDOW      mobile/build/intermediates/merged_manifests/playDebug/processPlayDebugManifest/AndroidManifest.xml   # 0
grep -c AutoStartReceiver        mobile/build/intermediates/merged_manifests/playDebug/processPlayDebugManifest/AndroidManifest.xml   # 0
grep -c RECEIVE_BOOT_COMPLETED   mobile/build/intermediates/merged_manifests/playDebug/processPlayDebugManifest/AndroidManifest.xml   # 1
```

Yol adları AGP sürümünde farklıysa `find mobile/build/intermediates -name AndroidManifest.xml -path '*playDebug*'` ile bul.

- [ ] **Step 6: Commit**

```bash
git add -A && git commit -m "feat(mobil): guncelleme yalniz github cesnisinde, Play manifesti temiz"
```

---

### Task 7: Sürüm, yayın çıktıları ve mağaza metinleri

**Files:**
- Modify: `mobile/build.gradle.kts` (sürüm Task 1'de yükseltildi; burada çıktı adı doğrulanır)
- Modify: `README.md` (Play AAB + GitHub APK akışı)
- Create: `docs/store/2026-11-25-play-listing.md`
- Create: `docs/store/2026-11-25-privacy-policy.md`

- [ ] **Step 1: İki çıktıyı üret**

```
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :mobile:bundlePlayRelease :mobile:assembleGithubRelease --max-workers=2
```

Beklenen:
- `mobile/build/outputs/bundle/playRelease/mobile-play-release.aab`
- `mobile/build/outputs/apk/github/release/mobile-github-release.apk`

Yayın adlandırması (README'ye bu komut girer):

```bash
mkdir -p ~/Downloads/zemberek
cp mobile/build/outputs/apk/github/release/mobile-github-release.apk \
   ~/Downloads/zemberek/Zemberek-Mobil-0.2.0-release.apk
cd ~/Downloads/zemberek && sha256sum Zemberek-Mobil-0.2.0-release.apk > SHA256SUMS.txt
```

- [ ] **Step 2: APK'yı doğrula**

```bash
apksigner verify --print-certs ~/Downloads/zemberek/Zemberek-Mobil-0.2.0-release.apk | head -2
"$ANDROID_HOME/build-tools/35.0.0/aapt2" dump badging \
  ~/Downloads/zemberek/Zemberek-Mobil-0.2.0-release.apk | grep -E "package:|application-label:|uses-permission"
```

Beklenen: `package: name='com.zemberek.player'`, `application-label:'Zemberek'`,
`REQUEST_INSTALL_PACKAGES` var, `SYSTEM_ALERT_WINDOW` yok.

- [ ] **Step 3: Mağaza metni**

`docs/store/2026-11-25-play-listing.md`: kısa açıklama (80 karakter),
tam açıklama, kategori (Video Oynatıcılar), iletişim, veri güvenliği
yanıtları. Kurallar: "IPTV", "kanal paketi", "binlerce kanal" **yok**;
"kendi kaynağınızı ekleyin, uygulama içerik sunmaz" çerçevesi; ekran
görüntüleri yalnız boş durum + kullanıcının kendi kaynağıyla çekilir, demo
veri mağazaya gitmez. İngilizce kısa/tam açıklama da aynı dosyada.
Veri güvenliği: uygulama kaynak adresi/kullanıcı adı/şifreyi cihazda tutar,
sunucuya göndermez; satın alma verisi Google Play tarafından işlenir;
tanılama/analitik yok.

Aynı dosyaya **keşfedilebilirlik planı** da yazılır (tasarım §17.1):
mağaza dilinde yasak kelimeler olmadan aranabilir olmak için başlık/açıklama
"m3u oynatıcı", "xtream player", "playlist player", "stream player" gibi
terimleri taşır; ilk ayların kurulumu Play aramasından değil GitHub deposu,
kısa video anlatımı ve forum gönderilerinden beklenir. Fiyat çapası: tek
seferlik 4,99 USD; indirim/kampanya yok (fiyat istikrarı güven verir).

`docs/store/2026-11-25-privacy-policy.md`: yayımlanabilir gizlilik politikası
metni (cihazda saklanan veriler, şifreleme, üçüncü taraf yok, iletişim
adresi). URL kullanıcı tarafından yayımlanacak.

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "docs(store): Play listeleme, gizlilik metni ve yayin ciktilari"
```

---

### Task 8: Cihazda doğrulama (GitHub + Play debug)

**Ön koşullar:** `emulator-5554` açık, `adb reverse tcp:8089 tcp:8089`,
mock sunucu `node tools/mock-server/server.mjs` çalışıyor.

- [ ] **Step 1: Eski paketi kaldır, GitHub sürümünü kur**

```bash
adb uninstall dev.anon.novatv.mobile
adb uninstall com.zemberek.player
adb install ~/Downloads/zemberek/Zemberek-Mobil-0.2.0-release.apk
adb shell dumpsys package com.zemberek.player | grep -E "versionName|versionCode"
```

Beklenen: `0.2.0` / `3`; başlatıcıda ad **Zemberek**.

- [ ] **Step 2: GitHub davranışı**

`uiautomator dump` ile doğrula:
- "Daha" ekranında `more-update` var, "Sürüm 0.2.0" yazıyor.
- `more-pro` **yok** (GitHub'da Pro açık).
- Ayarlar'da `settings-autostart` **yok**; `Ayarlar` ekranı açılıyor.
- İkinci kaynak eklenebiliyor (kilit yok): kaynak formundan ikinci kez kaydet,
  mock sunucu 3 kanal döndürsün.
- Çoklu ekran açılıyor (kilit yok).

- [ ] **Step 3: Play debug sürümünü kur**

```bash
adb uninstall com.zemberek.player
adb install mobile/build/outputs/apk/play/debug/mobile-play-debug.apk
```

Emülatörde Play hizmeti yoksa satın alma `Free`/`Error` döner; bu beklenen.

- [ ] **Step 4: Play davranışı**

- "Daha" ekranında güncelleme bölümü **yok**, `more-pro` var.
- `more-pro` → upsell açılıyor; fiyat yoksa "Satın alma şu anda
  kullanılamıyor", çökme yok.
- Kaynak yokken "Kaynak ekle" formu doğrudan açılıyor; ilk kaynak kaydediliyor.
- İkinci kaynak denemesi upsell'e gidiyor; geri dönünce form verisi kaybolmuyor.
- Çoklu ekran ve rehberde kayıt denemesi upsell'e gidiyor.
- Profiller: tek profil düzenlenebiliyor, PIN eklenebiliyor; "Yeni profil"
  upsell'e gidiyor.
- Yedek al / geri yükle çalışıyor.

Kanıt: her adım için `uiautomator dump` çıktısından düğüm/`bounds`
satırları; ekran görüntüsü yalnız gerektiğinde.

- [ ] **Step 5: TV regresyonu**

```
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :app:assembleDebug --max-workers=2
```
Expected: BUILD SUCCESSFUL; `:app-common` diff'inde değişiklik yok
(`git diff --stat e08d6cd -- app app-common` boş).

- [ ] **Step 6: Commit (yalnız kod değiştiyse)**

Doğrulama sırasında düzeltme gerekirse ayrı küçük commit; yoksa bu adım boş.

---

### Task 9: Play Console kilometre taşı (kullanıcıya bağlı, kod dışı)

Bunlar geliştirici hesabı olmadan yapılamaz; kod bunları beklemez:

- [ ] Geliştirici hesabı + kimlik doğrulama.
- [ ] Play Console'da uygulama oluştur (`com.zemberek.player`), mağaza kaydı.
- [ ] `zemberek_pro_lifetime` uygulama içi ürününü tanımla (tek seferlik,
      4,99 USD karşılığı TL fiyat), lisansa test kullanıcısı ekle.
- [x] `targetSdk` kuralını doğrula. 26.11.2026'da okundu
      (`developer.android.com/google/play/requirements/target-sdk`): 31 Ağustos
      2026'dan sonra yeni uygulamalar **API 36** hedeflemek zorunda, uzatma 1
      Kasım 2026'da bitti. `:mobile` `targetSdk = 36` yapıldı (TV Play'e
      çıkmadığı ve eşiği API 34 olduğu için `:app` 35'te). Cihazda doğrulandı:
      kurulum, açılış, 3 kanallı liste, oynatıcı ve kapılar çalışıyor.
- [ ] İmzalama: mevcut `keystore.properties` yükleme anahtarı; Play App
      Signing'e kaydet ve parmak izini sakla.
- [ ] Dahili test kanalına AAB yükle; lisans test hesabıyla gerçek satın alma,
      uygulamayı kapat/aç, "geri yükle", yeni cihazda Pro.
- [ ] Veri güvenliği formu, içerik derecelendirmesi, gizlilik politikası URL'si.
- [ ] Üretim yayını; GitHub sürümünü aynı commit'ten yayımla ve uçtan uca
      güncelleme denetimini doğrula.

---

### Task 10: Sürdürülebilirlik ve gelir adımları (kod dışı, sıralı)

Bu iş "Play'e çıktı" ile bitmiyor; tek seferlik satın alma her ay yeni kurulum
ister (tasarım §17). Aşağıdakiler bu planın **dışında** ama kayıt altında;
her biri ayrı bir karar noktası:

- [ ] **3. ay:** Play Console'dan kurulum/kaldırma/gelir ve mağaza sayfası
      dönüşümünü oku. Eşik: ayda < 200 kurulum ve 0–2 satış → önce vitrin
      (ilk ekran görüntüsü + ilk cümle) ve dış kanal işi; kod değişmez.
- [ ] **6. ay:** ayda < 500 kurulum ve < 20 USD → fiyat kademesi ve ücretsiz
      sınırı yeniden konuş; **destek ürünleri** (`zemberek_support_*`,
      consumable) ekle. Kodda yalnız `BillingBackend`'e ürün tipi parametresi
      ve ürün kimlikleri eklenir; `ProGate` değişmez.
- [ ] **12. ay:** ayda < 500 kurulum ve < 50 USD → ürünü **bakım moduna** al
      (yalnız uyumluluk sürümleri), enerjiyi beyaz etiket/B2B veya ikinci
      mağazaya kaydır. GitHub kanalı açık kalır.
- [ ] Abonelik (`zemberek_pro_year`) yalnız "ömür boyu satın alma hacmi
      oturdu ve yıllık gelir gerekiyor" kararı verilirse: aynı ekranda iki
      seçenek, eski SKU kaybolmaz, abonelik `Entitlements.state`'e ikinci
      ürün olarak girer.
- [ ] İkinci mağaza (Galaxy Store / Amazon / AppGallery) yalnız ödeme
      adaptörü yazılarak eklenir (`EntitlementsFactory` zaten çeşni başına);
      Play dışı kanal aynı zamanda tek hesap riskine karşı sigorta.
- [ ] Reklam **yok**. Yeniden açılırsa yalnız kullanıcının başlattığı rewarded,
      Pro'yu açmayan, ayrı modüllü ve veri güvenliği formunu güncelleyen bir
      iş olarak; bu planın kapsamına girmez (tasarım §17.4).

---

## Doğrulama özeti (bitişte raporlanacak)

| Kontrol | Komut / kanıt |
|---|---|
| Entitlement mantığı | `:core:entitlement:testDebugUnitTest` |
| Güncelleme ayrıştırma | `:core:update:testDebugUnitTest` |
| Mobil birim testleri | `:mobile:testGithubDebugUnitTest`, `:mobile:testPlayDebugUnitTest` |
| GitHub APK | `:mobile:assembleGithubRelease` + `apksigner` + `aapt2 dump badging` |
| Play AAB | `:mobile:bundlePlayRelease` |
| Play manifest temizliği | birleşik manifestte `REQUEST_INSTALL_PACKAGES` = 0, `SYSTEM_ALERT_WINDOW` = 0 |
| GitHub manifest | `REQUEST_INSTALL_PACKAGES` = 1, `AutoStartReceiver` = 0 |
| TV dokunulmazlığı | `:app:assembleDebug` + `git diff e08d6cd -- app app-common` boş |
| Cihaz | Task 8 adımları, `uiautomator dump` kanıtı |

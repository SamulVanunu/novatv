# Mobil IPTV hissi + otomatik güncelleme — uygulama planı

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Telefon uygulamasında gezinme ikonlarını ve kanal öncelikli canlı
listeyi getirmek, kaynak formu ile çoklu ekranı 411 dp'de taşmadan çizmek ve
mobil için GitHub sürümlerinden SHA-256 doğrulamalı otomatik güncelleme
eklemek.

**Architecture:** Görsel değişiklikler paylaşılan `:ui` (yalnız mobil kabuk
kullanır) ve `feature:live` kompakt gövdesinde; rehber okuması `core:sync`
içindeki `EpgRepository`'ye eklenir ve `LiveScreen`'e varsayılanı `null` bir
parametreyle girer. Güncelleme ayrı bir `core:update` modülünde (sürüm
karşılaştırma, GitHub sürüm ayrıştırma, indirme + hash), kurulum akışı ve
arayüz `:mobile` içinde yaşar.

**Tech Stack:** Kotlin, Compose, Room, OkHttp, Coil, AndroidX Paging, JUnit4,
Robolectric, MockWebServer.

**Spec:** `docs/superpowers/specs/2026-11-12-mobil-iptv-hissi-design.md`

## Global Constraints

- TV gövdesi değişmez: `feature/*` TV dalları, `app/` kabuğu ve
  `NovaNavHost` dosyalarına dokunulmaz. Paylaşılan bileşenlere yalnız
  varsayılanlı parametre eklenir (`LiveScreen.nowNext = null`,
  `ChannelLogo.fallbackLabel = null`); TV çağrıları onları geçmez, TV
  görünümü bayt bayt aynı kalır.
- Mevcut `testTag`'ler korunur: `open-playlists`, `settings-afr`,
  `settings-autostart`, `multiwall-2`, `multiwall-4`, `player-root`,
  `tab-live`, `tab-guide`, `tab-library`, `tab-recordings`, `tab-more`,
  `multiwall-clear-N`, `multiwall-pane-N`, `channel-N`, `type-XTREAM`,
  `type-M3U`, `type-STALKER`.
- Dokunma hedefleri ≥48 dp.
- Kimlik: mürekkep `#0C0C0D`, krem `#F6F1E7`, tek kırmızı `#E8322A`
  (`NovaColors.Accent` yalnız damga/ilerleme).
- Yeni ikon kütüphanesi veya vektör varlık paketi eklenmez.
- Gizli bilgi yok: güncelleme uç noktası herkese açık depo, yetki başlığı
  kullanılmaz.
- Komutlar: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew … --max-workers=2`;
  aynı anda tek Gradle derlemesi.
- Türkçe metin, cümle düzeni ve noktalama mevcut ekranlarla aynı.

## Review Focus

- Rehber yokken satır: ikinci satır grup adına düşer, ilerleme çubuğu
  çizilmez (program `null` iken çökme yok).
- Program tam sınırda (`endAt == now`): "şimdi" boş, sıradaki gösterilir.
- GitHub API hata/hız sınırı veya bozuk JSON: denetim sessizce "güncelleme
  yok" döner, açılışı bekletmez.
- İndirme yarıda kesilir veya hash tutmaz: dosya silinir, "doğrulama
  başarısız" gösterilir, kurulum açılmaz.
- Sürümde yalnız TV APK'sı var (mobil varlık yok): güncelleme önerilmez.

---

### Task 1: Sekme ikonları ve etiket sığdırma

**Files:**
- Create: `ui/src/main/java/dev/anon/novatv/ui/layout/NovaGlyph.kt`
- Modify: `ui/src/main/java/dev/anon/novatv/ui/layout/NovaScaffold.kt:43` (`NovaTab`), `:122` (`GlyphSize` sabiti silinir), `:240-250` (`TabGlyph` yerine), `:260-270` (`TabLabel`), `:334`, `:349`
- Modify: `mobile/src/main/java/dev/anon/novatv/mobile/MobileNavHost.kt:141-145`
- Test: `ui/src/test/kotlin/dev/anon/novatv/ui/layout/NovaGlyphTest.kt`

**Interfaces:**
- Produces: `enum class NovaGlyph { Live, Guide, Library, Recordings, More }`
- Produces: `@Composable fun NovaGlyphIcon(glyph: NovaGlyph, selected: Boolean, contentColor: Color, modifier: Modifier = Modifier)`
- Produces: `data class NovaTab(val key: String, val label: String, val testTag: String, val glyph: NovaGlyph = NovaGlyph.More)`

- [ ] **Step 1: Write the failing test**

```kotlin
class NovaGlyphTest {
    @Test
    fun `her sekme farkli glif tasir`() {
        val tabs = listOf(
            NovaTab("live", "Canlı", "tab-live", NovaGlyph.Live),
            NovaTab("guide", "Rehber", "tab-guide", NovaGlyph.Guide),
            NovaTab("library", "Kütüphane", "tab-library", NovaGlyph.Library),
            NovaTab("recordings", "Kayıtlar", "tab-recordings", NovaGlyph.Recordings),
            NovaTab("more", "Daha", "tab-more", NovaGlyph.More),
        )
        assertEquals(5, tabs.map { it.glyph }.toSet().size)
    }

    @Test
    fun `glif varsayilani eskisi gibi derlenir`() {
        assertEquals(NovaGlyph.More, NovaTab("x", "X", "tab-x").glyph)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :ui:testDebugUnitTest --tests '*NovaGlyphTest*' --max-workers=2`
Expected: FAIL — `NovaGlyph` unresolved.

- [ ] **Step 3: Implement `NovaGlyph` ve çizim**

`NovaGlyph.kt`: enum + `NovaGlyphIcon`. `Canvas(Modifier.size(20.dp))`; çizgi
kalınlığı `1.6.dp`; renk `contentColor`; `selected` iken yol doldurulur
(`Fill`), değilse yalnız kontur (`Stroke`). Şekiller:

- `Live`: içi boş yayın dalgası — ortada 4 dp dolu daire, iki yanında yay.
- `Guide`: 3×2 ızgara, 1,6 dp kontur, üst sıra dolu.
- `Library`: film şeridi — yuvarlatılmış dikdörtgen + iki yan delik.
- `Recordings`: içi boş daire + ortada 5 dp dolu daire.
- `More`: üç 3 dp dolu daire, yatay.

`NovaScaffold.kt`: iki `TabGlyph(...)` çağrısını (ray ~:334, alt çubuk ~:349)
`NovaGlyphIcon(glyph = tab.glyph, selected = selected, contentColor = state.contentColor)`
ile değiştir; `TabGlyph` (~:242) ve `GlyphSize` (~:134) silinir. `TabLabel`
stili: `NovaType.Label.copy(fontSize = 10.sp, letterSpacing = 0.8.sp)`,
`maxLines = 1` (alt çubuk) — sığar, `overflow` `Clip` kalır. Ray iki satır
etiketini korur. `:ui` `foundation` zaten `api`, `Canvas` ek bağımlılık
istemez.

- [ ] **Step 4: Wire mobile tabs**

`MobileNavHost.kt` sekme listesi glifleri alır:

```kotlin
NovaTab(MobileTabs.LIVE, "Canlı", "tab-live", NovaGlyph.Live)
NovaTab(MobileTabs.GUIDE, "Rehber", "tab-guide", NovaGlyph.Guide)
NovaTab(MobileTabs.LIBRARY, "Kütüphane", "tab-library", NovaGlyph.Library)
NovaTab(MobileTabs.RECORDINGS, "Kayıtlar", "tab-recordings", NovaGlyph.Recordings)
NovaTab(MobileTabs.MORE, "Daha", "tab-more", NovaGlyph.More)
```

- [ ] **Step 5: Run tests and build**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :ui:testDebugUnitTest :mobile:assembleDebug --max-workers=2`
Expected: BUILD SUCCESSFUL; `NovaGlyphTest` 2 test geçer.

- [ ] **Step 6: Commit**

```bash
git add ui/src/main/java/dev/anon/novatv/ui/layout/NovaGlyph.kt ui/src/main/java/dev/anon/novatv/ui/layout/NovaScaffold.kt ui/src/test/kotlin/dev/anon/novatv/ui/layout/NovaGlyphTest.kt mobile/src/main/java/dev/anon/novatv/mobile/MobileNavHost.kt
git commit -m "feat(mobil): sekmelere gerçek ikonlar, etiketleri sığdır"
```

---

### Task 2: Rehber okuma sözleşmesi (`EpgNowNext`)

**Files:**
- Create: `core/sync/src/main/kotlin/dev/anon/novatv/core/sync/EpgNowNext.kt`
- Modify: `core/sync/src/main/kotlin/dev/anon/novatv/core/sync/EpgRepository.kt` (sınıf imzası + üye)
- Test: `core/sync/src/test/kotlin/dev/anon/novatv/core/sync/EpgNowNextTest.kt`

**Interfaces:**
- Produces: `data class NowNext(val now: EpgProgram?, val next: EpgProgram?)`
- Produces: `fun interface EpgNowNext { fun observe(channelId: Long, from: Long): Flow<NowNext> }`
- Produces: `internal fun nowNextAt(programs: List<EpgProgram>, at: Long): NowNext`
- Produces: `class EpgRepository(...) : EpgNowNext`

- [ ] **Step 1: Write the failing test**

```kotlin
class EpgNowNextTest {
    private fun program(start: Long, end: Long, title: String) = EpgProgram(
        epgChannelId = 1, channelId = 7, startAt = start, endAt = end, title = title,
    )

    @Test
    fun `sinirda biten program simdi degildir`() {
        val p = program(100, 200, "A")
        assertNull(nowNextAt(listOf(p), at = 200).now)
    }

    @Test
    fun `icerde olan program simdi, sonrakisi siradaki`() {
        val a = program(100, 300, "A")
        val b = program(300, 400, "B")
        assertEquals(NowNext(a, b), nowNextAt(listOf(a, b), at = 150))
    }

    @Test
    fun `rehber bossa ikisi de null`() {
        assertEquals(NowNext(null, null), nowNextAt(emptyList(), at = 150))
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:sync:testDebugUnitTest --tests '*EpgNowNextTest*' --max-workers=2`
Expected: FAIL — `nowNextAt` unresolved.

- [ ] **Step 3: Implement**

`EpgNowNext.kt`: model + arayüz + `nowNextAt` (sıralı listede
`startAt <= at && endAt > at` olan ilk program "şimdi"; `startAt > at` olan
ilk program "sıradaki"; liste sırasız gelebilir, `sortedBy { it.startAt }`).

`EpgRepository`: `class EpgRepository(...) : EpgNowNext` ve

```kotlin
override fun observe(channelId: Long, from: Long): Flow<NowNext> =
    db.epgDao().observeWindow(listOf(channelId), from, from + 4 * 60 * 60 * 1000L)
        .map { rows -> nowNextAt(rows.map { it.toModel() }, from) }
```

(`db.epgDao()` mevcut erişimcinin adı; `EpgDao.observeWindow` imzası
`(channelIds: List<Long>, from: Long, to: Long)`, dönüşü
`Flow<List<EpgProgramEntity>>`. `EpgProgramEntity.toModel()` zaten
`core/database/.../mapper/Mappers.kt` içinde var; `:core:database`
`core:sync`'te `api` kapsamında, ek bağımlılık gerekmez.)

- [ ] **Step 4: Run tests**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:sync:testDebugUnitTest --tests '*EpgNowNextTest*' --max-workers=2`
Expected: 3 test PASS.

- [ ] **Step 5: Commit**

```bash
git add core/sync/src/main/kotlin/dev/anon/novatv/core/sync/EpgNowNext.kt core/sync/src/main/kotlin/dev/anon/novatv/core/sync/EpgRepository.kt core/sync/src/test/kotlin/dev/anon/novatv/core/sync/EpgNowNextTest.kt
git commit -m "feat(rehber): kanal icin simdi/siradaki okuma sozlesmesi"
```

---

### Task 3: Kanal öncelikli canlı satır

**Files:**
- Modify: `feature/live/src/main/kotlin/dev/anon/novatv/feature/live/LiveScreen.kt:66-88` (parametre + kompakt çağrı)
- Modify: `feature/live/src/main/kotlin/dev/anon/novatv/feature/live/CompactLive.kt:72-86` (parametre), `:186-195` (satır çağrısı), `:398-500` (`CompactChannelRow`)
- Modify: `feature/live/src/main/kotlin/dev/anon/novatv/feature/live/ChannelRow.kt:244` (`ChannelLogo` + `LogoLetter`)
- Modify: `mobile/src/main/java/dev/anon/novatv/mobile/MobileNavHost.kt` (LiveScreen çağrısına `nowNext = graph.epg`)
- Test: `feature/live/src/test/kotlin/dev/anon/novatv/feature/live/LiveProgramTextTest.kt`

**Interfaces:**
- Consumes: `EpgNowNext`, `NowNext`, `EpgProgram` (Task 2)
- Produces: `internal fun programRange(startAt: Long, endAt: Long, zone: ZoneId = ZoneId.systemDefault()): String` → `"21:00–22:00"`
- Produces: `internal fun liveProgress(startAt: Long, endAt: Long, at: Long): Float` → `0f..1f`, sıfır uzunlukta `0f`
- Produces: `LiveScreen(..., nowNext: EpgNowNext? = null, ...)`

- [ ] **Step 1: Write the failing test**

```kotlin
class LiveProgramTextTest {
    private val zone = ZoneId.of("Europe/Istanbul")

    @Test
    fun `aralik iki saati de yazar`() {
        val start = 1_700_000_000_000L
        assertEquals(
            "01:13–02:13",
            programRange(start, start + 3_600_000, zone),
        )
    }

    @Test
    fun `ilerleme yarida`() {
        assertEquals(0.5f, liveProgress(0, 1000, 500), 0.001f)
    }

    @Test
    fun `sifir uzunluk sifir ilerleme`() {
        assertEquals(0f, liveProgress(10, 10, 10), 0.001f)
    }
}
```

(`1_700_000_000_000L` Europe/Istanbul'da 15 Kasım 2023, 01:13'tür; beklenen
değer bu sabitle hesaplanır.)

- [ ] **Step 2: Run test to verify it fails**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :feature:live:testDebugUnitTest --tests '*LiveProgramTextTest*' --max-workers=2`
Expected: FAIL — `programRange` unresolved.

- [ ] **Step 3: Implement row data**

`CompactLive`: `now` tiki

```kotlin
val now by produceState(System.currentTimeMillis()) {
    while (true) { delay(30_000); value = System.currentTimeMillis() }
}
```

`CompactLive` imzasına `nowNext: EpgNowNext?` eklenir ve her satıra
`nowNextSource = nowNext` ile geçirilir. `CompactChannelRow` içinde:

```kotlin
val nowNext by produceState<NowNext?>(null, channel.id, now) {
    if (nowNextSource != null) nowNextSource.observe(channel.id, now).collect { value = it }
}
```

Satır düzeni: en az 72 dp yükseklik, dikey ortalı; 34 dp numara sütunu
(`#12`, `NovaType.Number`, `NovaColors.TextDim`, sağa yaslı; numara yoksa
sütun boş kalır, ad kaymaz) → 40 dp
`ChannelLogo` → ağırlıklı sütun: ad (15 sp, tek satır) + program satırı.
Favori ve taşma düğmeleri (48 dp) sağda kalır. Program satırı:

- `nowNext?.now != null`: `"Şimdi · ${programRange(...)}"` (12 sp,
  `TextMuted`, tek satır) + 2 dp ilerleme çubuğu
  (`Box(Modifier.fillMaxWidth(fraction))`, `Accent.copy(alpha = 0.55f)`).
- Aksi halde `showGroup` ise grup adı (bugünkü 13 sp).
- `nowNext?.next != null`: program satırının sağında `"→ 22:00"`
  (11 sp, `TextDim`).
- Logo yoksa harf yerine numara: `ChannelLogo`'ya
  `fallbackLabel: String? = null` parametresi eklenir ve `LogoLetter`
  `fallbackLabel ?: name` alır (`null` → bugünkü harf davranışı, TV aynı
  kalır). Kompakt satır `fallbackLabel = channel.number?.let { "#$it" }`
  geçirir; numara da yoksa harf görünür.

- [ ] **Step 4: Wire LiveScreen + mobile**

`LiveScreen` imzasına `nowNext: EpgNowNext? = null` (mevcut `window`
parametresinden önce) ve `CompactLive(nowNext = nowNext, ...)`.
`MobileNavHost`'ta `LiveScreen(... nowNext = graph.epg ...)`.

- [ ] **Step 5: Run tests and build**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :feature:live:testDebugUnitTest :mobile:assembleDebug --max-workers=2`
Expected: BUILD SUCCESSFUL; 3 yeni test PASS; mevcut canlı testleri yeşil.

- [ ] **Step 6: Commit**

```bash
git add feature/live mobile/src/main/java/dev/anon/novatv/mobile/MobileNavHost.kt
git commit -m "feat(canli): kanal oncelikli satir, simdi/siradaki ve ilerleme"
```

---

### Task 4: Kaynak formunda tür seçici

**Files:**
- Modify: `feature/playlists/src/main/kotlin/dev/anon/novatv/feature/playlists/CompactPlaylistForm.kt:285-304` (`CompactTypeSelector`)

**Interfaces:**
- Consumes: `internal fun formTypeLabel(type: PlaylistType): String` (zaten `internal`, `PlaylistFormScreen.kt:404`)
- Produces: değişiklik yok — saf düzen, yeni fonksiyon yok.

> Bu görevde birim testi yok: değişen tek şey `Row` düzeni, saf fonksiyon
> eklenmiyor veya değişmiyor. `formTypeLabel` zaten `internal`; etiketler
> ("Xtream Codes", "M3U / M3U8", "Stalker Portal") 121 dp'lik çipe 12 sp'de
> sığar. Doğrulama derleme + cihaz turu.

- [ ] **Step 1: Implement**

`CompactTypeSelector` içindeki `Row`:

```kotlin
Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    PlaylistType.entries.forEach { entry ->
        NovaPill(
            label = formTypeLabel(entry),
            onClick = { onType(entry) },
            selected = type == entry,
            modifier = Modifier.weight(1f).heightIn(min = CompactControlHeight),
            testTag = "type-${entry.name}",
        )
    }
}
```

`horizontalScroll` ve `rememberScrollState` importu bu dosyada başka yerde
kullanılmıyorsa kaldırılır; `weight` için `RowScope` zaten kullanımda.

- [ ] **Step 2: Build**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :feature:playlists:testDebugUnitTest :mobile:assembleDebug --max-workers=2`
Expected: BUILD SUCCESSFUL; mevcut oyun listesi testleri yeşil kalır.

- [ ] **Step 3: Device check (yönetici ya da cihaz erişimi olan ajan)**

nova-tel'de Kaynaklar → Kaynak ekle: üç çip de tam görünür, kaydırma yok,
`type-XTREAM` / `type-M3U` / `type-STALKER` etiketleri duruyor.

- [ ] **Step 4: Commit**

```bash
git add feature/playlists/src/main/kotlin/dev/anon/novatv/feature/playlists/CompactPlaylistForm.kt
git commit -m "fix(kaynak): tur secicisini tek satira sigdir"
```

---

### Task 5: Çoklu ekran düzeni

**Files:**
- Modify: `feature/multiwall/src/main/kotlin/dev/anon/novatv/feature/multiwall/CompactMultiWall.kt:57-155` (gövde), `:166-275` (`CompactPane`)
- Test: `feature/multiwall/src/test/kotlin/dev/anon/novatv/feature/multiwall/PaneCaptionTest.kt`

**Interfaces:**
- Produces: `internal fun paneCaption(channelName: String?, index: Int): String` → `"TRT 1"` / `"Kutu 2 · boş"`. Odak noktası bu fonksiyonun parçası değil: `●` işareti ayrı 6 dp `Box` olarak çizilir, odaklı kutuda `NovaColors.Accent`, değilse `NovaColors.TextDim`.
- Korunur: `multiwall-2`, `multiwall-4`, `multiwall-pane-N`, `multiwall-clear-N`

- [ ] **Step 1: Write the failing test**

```kotlin
class PaneCaptionTest {
    @Test
    fun `bos kutu numarasini yazar`() {
        assertEquals("Kutu 2 · boş", paneCaption(null, 1))
    }

    @Test
    fun `dolu kutu kanal adini yazar`() {
        assertEquals("TRT 1", paneCaption("TRT 1", 0))
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :feature:multiwall:testDebugUnitTest --tests '*PaneCaptionTest*' --max-workers=2`
Expected: FAIL — `paneCaption` unresolved.

- [ ] **Step 3: Implement layout**

Gövdede:

- Kutular `Column(Modifier.weight(1f))` içinde `Modifier.weight(1f)`
  (aspectRatio kaldırılır); içeride `AndroidView` `fillMaxSize` +
  `RESIZE_MODE_FIT` (zaten böyle) — kutu alanı küçülünce video ortalanır.
- `state.layout == 4` iken rozet yerine tek satır caption:
  `"Telefonda iki kutu · 4'lü düzen TV'de"` (`NovaType.Small`,
  `NovaColors.Warning`), başlığın altında, düzeni itmeden.
- Dikey kaydırma (`verticalScroll`, `rememberScrollState`) kaldırılır.
- Üstteki `Text("Ses: ...")` başlığı korunur.
- `CompactPane`: üst şerit tek satır —

  ```kotlin
  Row(verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Box(Modifier.size(6.dp).background(
          if (focused) NovaColors.Accent else NovaColors.TextDim,
          RoundedCornerShape(50)))
      Text(paneCaption(channel?.name, index), style = NovaType.Small.copy(fontSize = 13.sp),
          maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
      if (channel != null) {
          CompactGlyphButton(glyph = "×", contentDescription = "Kanalı kaldır",
              onClick = { onClear(index) }, modifier = Modifier.size(48.dp),
              testTag = "multiwall-clear-$index")
      }
  }
  ```

  Sağdaki düğme için `:feature:multiwall` içinde yerel bir 48 dp
  `CompactGlyphButton` yazılır (`NovaTapSurface` + `Text`), çünkü
  `feature:live`'daki kopya `private`. "Ses açık" metni ve alttaki
  "Kanalı kaldır" çipi silinir.
- Program caption'ı bu görevde eklenmez (spec §5'te "rehber varsa"
  koşullu; çoklu ekrana rehber bağlamak ayrı iş); yalnız mevcut
  `state.message` satırı kalır.

- [ ] **Step 4: Run tests and build**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :feature:multiwall:testDebugUnitTest :mobile:assembleDebug --max-workers=2`
Expected: 2 yeni test PASS; mevcut `MultiWallStateTest` yeşil.

- [ ] **Step 5: Device check**

nova-tel dikey 411 dp: Çoklu ekran → iki kutu kaydırmasız, hiçbir yazı
binmiyor; `×` kutu boşaltıyor; 4'lü caption görünüyor.

- [ ] **Step 6: Commit**

```bash
git add feature/multiwall/src/main/kotlin/dev/anon/novatv/feature/multiwall/CompactMultiWall.kt feature/multiwall/src/test/kotlin/dev/anon/novatv/feature/multiwall/PaneCaptionTest.kt
git commit -m "fix(coklu-ekran): kutulari sigdir, yazilari cakistirmadan ayir"
```

---

### Task 6: Güncelleme çekirdeği (`core:update`)

**Files:**
- Create: `core/update/build.gradle.kts`
- Modify: `settings.gradle.kts` (`include(":core:update")`)
- Create: `core/update/src/main/kotlin/dev/anon/novatv/core/update/UpdateInfo.kt`
- Create: `core/update/src/main/kotlin/dev/anon/novatv/core/update/ReleaseJson.kt`
- Create: `core/update/src/main/kotlin/dev/anon/novatv/core/update/UpdateChecker.kt`
- Create: `core/update/src/main/kotlin/dev/anon/novatv/core/update/UpdateDownload.kt`
- Test: `core/update/src/test/kotlin/dev/anon/novatv/core/update/UpdateVersionTest.kt`
- Test: `core/update/src/test/kotlin/dev/anon/novatv/core/update/ReleaseJsonTest.kt`
- Test: `core/update/src/test/kotlin/dev/anon/novatv/core/update/UpdateDownloadTest.kt`

**Interfaces:**
- Produces: `data class UpdateInfo(val version: String, val publishedAt: String, val apkName: String, val apkUrl: String, val apkSize: Long, val sumsUrl: String?)`
- Produces: `fun isNewer(remote: String, current: String): Boolean`
- Produces: `object ReleaseJson { fun parse(body: String): UpdateInfo? }`
- Produces: `class UpdateChecker(private val http: OkHttpClient, private val endpoint: String = GITHUB_LATEST) { suspend fun latest(): UpdateInfo? }`
- Produces: `object Sha256 { fun expected(sums: String, apkName: String): String? }` (indirme akışta özetlediği için dosyadan yeniden okuma yok)
- Produces: `class UpdateDownloader(private val http: OkHttpClient) { suspend fun sums(info: UpdateInfo): String; suspend fun fetch(info: UpdateInfo, target: File, sums: String, onProgress: (Float) -> Unit = {}): File }`
- Produces: `const val GITHUB_LATEST = "https://api.github.com/repos/SamulVanunu/novatv/releases/latest"`

- [ ] **Step 1: Create module skeleton**

`core/update/build.gradle.kts` — `android.library` + `kotlin.android`,
`namespace = "dev.anon.novatv.core.update"`, `compileSdk 36`, `minSdk 23`,
`testOptions { unitTests.isIncludeAndroidResources = true }`, jvmToolchain 21,
`compileOptions` Java 21 (diğer modüllerle aynı).
Bağımlılıklar: `implementation(project(":core:network"))`
(OkHttp `api` kapsamında), `implementation(libs.kotlinx.coroutines.android)`,
`testImplementation(libs.junit)`, `testImplementation(libs.robolectric)`,
`testImplementation(libs.kotlinx.coroutines.test)`,
`testImplementation(libs.mockwebserver)`.

- [ ] **Step 2: Write the failing version test**

```kotlin
class UpdateVersionTest {
    @Test fun `yeni surum`() = assertTrue(isNewer("0.1.1", "0.1.0"))
    @Test fun `v oneki`() = assertTrue(isNewer("v0.2.0", "0.1.9"))
    @Test fun `esit surum`() = assertFalse(isNewer("0.1.1", "0.1.1"))
    @Test fun `cift hane`() = assertTrue(isNewer("0.10.0", "0.9.0"))
    @Test fun `bozuk surum guncelleme saymaz`() = assertFalse(isNewer("latest", "0.1.0"))
}
```

- [ ] **Step 3: Run it to fail**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:update:testDebugUnitTest --tests '*UpdateVersionTest*' --max-workers=2`
Expected: FAIL — `isNewer` unresolved.

- [ ] **Step 4: Implement `isNewer`**

`UpdateInfo.kt`: `isNewer` = iki tarafı `Regex("^v?(\\d+)\\.(\\d+)\\.(\\d+)$")`
ile ayrıştır; biri ayrışmıyorsa `false`; üçlüyü sayı olarak karşılaştır
(önce major, sonra minor, sonra patch).

- [ ] **Step 5: Write the failing parser test**

```kotlin
@RunWith(RobolectricTestRunner::class)
class ReleaseJsonTest {
    private val body = """
        {"tag_name":"v0.1.1","published_at":"2026-11-12T09:00:00Z",
         "assets":[
          {"name":"NovaTV-0.1.0-release.apk","size":1,"browser_download_url":"https://x/tv.apk"},
          {"name":"NovaTV-Mobil-0.1.1-release.apk","size":15229094,"browser_download_url":"https://x/m.apk"},
          {"name":"SHA256SUMS.txt","size":188,"browser_download_url":"https://x/sums.txt"}]}
    """.trimIndent()

    @Test fun `mobil apk secilir`() {
        val info = ReleaseJson.parse(body)!!
        assertEquals("0.1.1", info.version)
        assertEquals("NovaTV-Mobil-0.1.1-release.apk", info.apkName)
        assertEquals("https://x/m.apk", info.apkUrl)
        assertEquals("https://x/sums.txt", info.sumsUrl)
    }

    @Test fun `mobil varlik yoksa null`() {
        assertNull(ReleaseJson.parse("""{"tag_name":"v0.1.1","assets":[]}"""))
    }

    @Test fun `bozuk json null`() {
        assertNull(ReleaseJson.parse("{nope"))
    }
}
```

- [ ] **Step 6: Run it to fail, implement, run to pass**

Run: `… ./gradlew :core:update:testDebugUnitTest --tests '*ReleaseJsonTest*' --max-workers=2`
Expected önce: FAIL — `ReleaseJson` unresolved; uygulama sonrası: 3 PASS.
`ReleaseJson.parse`: `org.json.JSONObject`; `tag_name` `v` öneki atılır;
varlıklardan `name.startsWith("NovaTV-Mobil-") && name.endsWith(".apk")`
olan ilk; `SHA256SUMS.txt` varsa `sumsUrl`; herhangi bir istisna → `null`.

- [ ] **Step 7: Write the failing download/hash test**

```kotlin
@RunWith(RobolectricTestRunner::class)
class UpdateDownloadTest {
    @Test fun `hash tutmayinca dosya silinir`() = runTest {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("apk-bytes"))
        server.start()
        val target = File.createTempFile("nova", ".apk")
        val info = UpdateInfo("0.1.1", "", "m.apk", server.url("/m.apk").toString(), 9, null)
        val result = runCatching {
            UpdateDownloader(OkHttpClient()).fetch(info, target, "0000000000000000000000000000000000000000000000000000000000000000  m.apk")
        }
        assertTrue(result.isFailure)
        assertFalse(target.exists())
        server.shutdown()
    }

    @Test fun `sums satiri bulunur`() {
        val sums = "abc123  NovaTV-Mobil-0.1.1-release.apk\n"
        assertEquals("abc123", Sha256.expected(sums, "NovaTV-Mobil-0.1.1-release.apk"))
        assertNull(Sha256.expected(sums, "baska.apk"))
    }
}
```

- [ ] **Step 8: Run it to fail, implement, run to pass**

Run: `… ./gradlew :core:update:testDebugUnitTest --tests '*UpdateDownloadTest*' --max-workers=2`
Expected önce: FAIL; sonra 2 PASS. `UpdateDownloader.fetch`: GET → gövdeyi
`target`'a yazarken `MessageDigest` ile SHA-256 hesapla; her okunan parçadan
sonra `onProgress(downloaded.toFloat() / info.apkSize)` (boyut 0 ise
`Content-Length`, o da yoksa ilerleme bildirilmez). `Sha256.expected`
bulunamazsa veya özet eşleşmezse `target.delete()` +
`IOException("Doğrulama başarısız")`. `UpdateDownloader.sums(info)`:
`info.sumsUrl` `null` ise `IOException("Özet dosyası yok")`, değilse düz GET
gövdesi (GitHub `text/plain`).
`UpdateChecker.latest()`: `GET endpoint`, `Accept: application/vnd.github+json`,
`User-Agent: NovaTV`, 200 dışı veya istisna → `null`, gövde →
`ReleaseJson.parse`.

- [ ] **Step 9: Run the whole module**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:update:testDebugUnitTest --max-workers=2`
Expected: 10 test PASS.

- [ ] **Step 10: Commit**

```bash
git add settings.gradle.kts core/update
git commit -m "feat(guncelleme): surum denetimi, indirme ve sha256 dogrulamasi"
```

---

### Task 7: Mobil güncelleme arayüzü, izinler, tercih

**Files:**
- Modify: `mobile/build.gradle.kts` (bağımlılık `:core:update`)
- Modify: `mobile/src/main/AndroidManifest.xml` (`REQUEST_INSTALL_PACKAGES` + FileProvider)
- Create: `mobile/src/main/res/xml/update_paths.xml`
- Create: `mobile/src/main/java/dev/anon/novatv/mobile/MobileUpdateViewModel.kt`
- Create: `mobile/src/main/java/dev/anon/novatv/mobile/MobileUpdateSection.kt`
- Modify: `mobile/src/main/java/dev/anon/novatv/mobile/MobileMoreScreen.kt`
- Modify: `mobile/src/main/java/dev/anon/novatv/mobile/MobileNavHost.kt`
- Modify: `core/settings/src/main/kotlin/dev/anon/novatv/core/settings/PreferenceStore.kt`
- Test: `core/settings/src/test/kotlin/dev/anon/novatv/core/settings/PreferenceStoreTest.kt` (mevcut testi genişlet)

**Interfaces:**
- Consumes: `UpdateChecker`, `UpdateDownloader`, `UpdateInfo`, `Sha256` (Task 6)
- Produces: `sealed interface MobileUpdateState { data object Idle; data class Available(val info: UpdateInfo); data object Checking; data class Downloading(val fraction: Float); data object Installing; data class Failed(val message: String) }`
- Produces: `class MobileUpdateViewModel(app: Application, graph: NovaGraph) : AndroidViewModel` — `val state: StateFlow<MobileUpdateState>`, `fun check(force: Boolean = false)`, `fun install()`
- Produces: `@Composable fun MobileUpdateSection(state: MobileUpdateState, versionName: String, onCheck: () -> Unit, onInstall: () -> Unit)`

- [ ] **Step 1: Extend the failing preference test**

`PreferenceStoreTest`'e ekle:

```kotlin
@Test
fun guncellemeDamgasiYedegeGirmez() = runBlocking {
    store.setUpdateLastCheck(1_700_000_000_000L)
    assertEquals(1_700_000_000_000L, store.updateLastCheck.first())
    assertFalse(store.exportValues().containsKey("update_last_check"))
}
```

- [ ] **Step 2: Run it to fail**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:settings:testDebugUnitTest --tests '*PreferenceStoreTest*' --max-workers=2`
Expected: FAIL — `setUpdateLastCheck` unresolved.

- [ ] **Step 3: Implement preference**

`PreferenceStore`: `private val UPDATE_LAST_CHECK = longPreferencesKey("update_last_check")`,
`val updateLastCheck: Flow<Long?>`, `suspend fun setUpdateLastCheck(at: Long)`.
`BACKUP_KEYS`'e **eklenmez** (allowlist).

- [ ] **Step 4: Manifest + FileProvider**

```xml
<uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />
…
<provider
    android:name="androidx.core.content.FileProvider"
    android:authorities="${applicationId}.updates"
    android:exported="false"
    android:grantUriPermissions="true">
    <meta-data
        android:name="android.support.FILE_PROVIDER_PATHS"
        android:resource="@xml/update_paths" />
</provider>
```

`<provider>` bloğu `<application>` içine girer (mevcut `NovaApplication`
kaydının yanına). `update_paths.xml`: `<cache-path name="updates" path="updates/" />`.
İndirme hedefi `File(context.cacheDir, "updates")` altında olmalı, yoksa
FileProvider URI üretmez. `:mobile` zaten `androidx.core.ktx` taşıyor.

- [ ] **Step 5: ViewModel**

`MobileUpdateViewModel`:

- `check(force)`: `preferences.updateLastCheck.first()` son 24 saatteyse ve
  `force` değilse hiç ağa çıkmaz; `Checking` → `checker.latest()` →
  `isNewer(info.version, versionName)` ise `Available`, değilse `Idle`;
  her denetimden sonra (başarılı ya da değil) `setUpdateLastCheck(now)`.
  İstisna → `Idle` (sessiz, `Failed` değil: açılışta kullanıcıyı ağ hatasıyla
  karşılamayız).
- `install()`: `Downloading(0f)` → `downloader.sums(info)` →
  `downloader.fetch(info, cacheDir/updates/<apkName>, sums) { fraction -> … }`;
  sonra `Installing`; izin yoksa
  `Failed("Kurulum izni gerekli")` + `ACTION_MANAGE_UNKNOWN_APP_SOURCES`
  intent'i; izin varsa FileProvider URI + `ACTION_VIEW` intent'i.
  Doğrulanmış dosya `pendingApk` alanında tutulur: izin ekranından dönünce
  `install()` yeniden çağrılır, dosya varsa indirme atlanır (yeniden
  indirilmez, yeniden hash hesaplanmaz).
- `versionName` `PackageManager`'dan okunur (BuildConfig açılmaz).
- `NovaGraph`'ta paylaşılan bir `OkHttpClient` yok; ViewModel tek bir
  `private val http = OkHttpClient()` taşır ve `UpdateChecker` /
  `UpdateDownloader` onu paylaşır. Ağ ve dosya işleri
  `viewModelScope.launch { withContext(Dispatchers.IO) { … } }` içinde.

- [ ] **Step 6: UI**

`MobileUpdateSection`: bölüm başlığı "Güncelleme", satır "Sürüm X" + alt yazı
duruma göre ("Güncellemeyi denetle" / "0.1.1 hazır · 15,2 MB" /
"İndiriliyor %42" / "En son sürümdesin" / hata metni), sağda düğme
("Denetle" / "İndir ve kur"). `MobileMoreScreen` imzası `updateState: MobileUpdateState`,
`versionName: String`, `onCheckUpdate: () -> Unit`,
`onInstallUpdate: () -> Unit` alır; bölüm `Yedekleme`'den sonra
`Section("Güncelleme")` olarak eklenir. `MobileNavHost`: ViewModel'i
`viewModel(factory = …)` ile alır, `LaunchedEffect(Unit) { vm.check() }`;
`LifecycleResumeEffect` (veya `DisposableEffect` + `LifecycleEventObserver`)
ile ekrana dönüşte `vm.install()` tekrar denenir, böylece izin verildiyse
kurulum akışı kaldığı yerden sürer.

- [ ] **Step 7: Build + lint**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :core:settings:testDebugUnitTest :mobile:assembleDebug :mobile:lintDebug --max-workers=2`
Expected: BUILD SUCCESSFUL, yeni preference testi PASS.

- [ ] **Step 8: Commit**

```bash
git add mobile core/settings
git commit -m "feat(mobil): uygulama icinden guncelleme denetimi ve kurulum"
```

---

### Task 8: Sürüm 0.1.1, yayın ve cihaz doğrulaması

**Files:**
- Modify: `mobile/build.gradle.kts` (`versionCode = 2`, `versionName = "0.1.1"`)
- Modify: `README.md` (sürüm ve güncelleme satırı)

**Interfaces:**
- Consumes: everything above.

- [ ] **Step 1: Bump mobile version**

`mobile/build.gradle.kts`: `versionCode = 2`, `versionName = "0.1.1"`.
TV `app/build.gradle.kts` değişmez (`0.1.0`).

- [ ] **Step 2: Full test + builds**

Run: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew test :app:assembleRelease :mobile:assembleRelease :mobile:lintVitalRelease --max-workers=2`
Expected: BUILD SUCCESSFUL; test toplamı 401'den yüksek, 0 hata.

Sonra release APK'sını sürüm adıyla arşive kopyala:

```bash
mkdir -p ~/Downloads/novatv
cp mobile/build/outputs/apk/release/mobile-release.apk \
   ~/Downloads/novatv/NovaTV-Mobil-0.1.1-release.apk
apksigner verify --print-certs ~/Downloads/novatv/NovaTV-Mobil-0.1.1-release.apk | head -2
```

İmza `CN=NovaTV` olmalı (0.1.0 ile aynı anahtar; yoksa güncelleme
`INSTALL_FAILED_UPDATE_INCOMPATIBLE` verir).

- [ ] **Step 3: Device tour (nova-tel)**

Yeni mobil 0.1.1 APK'sını `adb install -r` ile kur (aynı anahtar, veri
korunur), uygulamayı aç:

- Alt çubuk: beş ikon, kesik etiket yok.
- Canlı: numara/logo/ad/şimdi-sıradaki/ilerleme.
- Kaynak formu: üç çip tam.
- Çoklu ekran: iki kutu kaydırmasız, yazı binmiyor.
- Daha → Güncelleme: "0.1.1 hazır" → "İndir ve kur" → sistem kurulum ekranı
  → 0.1.1 açılır; `dumpsys package dev.anon.novatv.mobile | grep versionName`
  `0.1.1` okur.

- [ ] **Step 4: TV regression (tv36)**

TV release APK'yı kur; Canlı, Rehber, oynatıcı OSD, BACK zinciri. Görünüm
değişmemiş olmalı; `:ui` değişiklikleri TV kabuğunda çizilmiyor.

- [ ] **Step 5: Release**

Sürüm notları `/tmp/opencode/release-0.1.1.md` dosyasına yazılır (mobil
değişiklikler, güncelleme akışı, hash, bilinen sınırlar). Sürüm başına ayrı
hash dosyası hazırlanır; `gh` varlık adını dosya adından alır, bu yüzden
dosyanın kendisi `SHA256SUMS.txt` olmalı:

```bash
mkdir -p /tmp/opencode/novatv-0.1.1
cp ~/Downloads/novatv/NovaTV-Mobil-0.1.1-release.apk /tmp/opencode/novatv-0.1.1/
cd /tmp/opencode/novatv-0.1.1
sha256sum NovaTV-Mobil-0.1.1-release.apk > SHA256SUMS.txt
gh release create v0.1.1 --target main --title "0.1.1 — Mobil IPTV hissi + otomatik güncelleme" \
  --notes-file /tmp/opencode/release-0.1.1.md \
  NovaTV-Mobil-0.1.1-release.apk SHA256SUMS.txt
```

Notlar: mobil değişiklikleri, güncelleme akışı, hash'ler, bilinen sınırlar.
Varlık adları tam olarak `NovaTV-Mobil-0.1.1-release.apk` ve
`SHA256SUMS.txt` olmalı (uygulama bu adları arar; TV APK'sı bu sürüme
yüklenmez).

- [ ] **Step 6: Verify from 0.1.0**

Cihaza `v0.1.0` sürümündeki mobil APK'yı kur (temiz kurulum: `adb uninstall
dev.anon.novatv.mobile` sonra `adb install`). Uygulamayı aç → Daha →
Güncelleme "0.1.1 hazır" → indir → hash doğrulanır → sistem kurulum ekranı →
0.1.1 açılır; `dumpsys package dev.anon.novatv.mobile | grep versionName`
`0.1.1` okur.

- [ ] **Step 7: Commit**

```bash
git add mobile/build.gradle.kts README.md
git commit -m "chore(mobil): 0.1.1 surumu"
```

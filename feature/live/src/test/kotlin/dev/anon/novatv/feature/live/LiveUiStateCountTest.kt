package dev.anon.novatv.feature.live

import dev.anon.novatv.core.sync.GroupItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LiveUiStateCountTest {

    private fun state(
        favoritesOnly: Boolean = false,
        selectedGroup: String? = null,
        favoriteIds: Set<Long> = emptySet(),
        query: String = "",
    ) = LiveUiState(
        groups = listOf(
            GroupItem(key = LiveUiState.ALL_GROUPS_KEY, label = "Tümü", count = 216),
            GroupItem(key = "Ulusal", label = "Ulusal", count = 37),
        ),
        selectedGroup = selectedGroup,
        query = query,
        favoritesOnly = favoritesOnly,
        favoriteIds = favoriteIds,
    )

    @Test
    fun `suzgecsiz baslik secili grubun sayisini yazar`() {
        assertEquals(216, state().visibleChannelCount)
        assertEquals(37, state(selectedGroup = "Ulusal").visibleChannelCount)
    }

    @Test
    fun `favori suzgecinde grup sayisi degil favori sayisi yazilir`() {
        // Eskiden "Favoriler" basligi altinda kaynagin tum kanallari yaziyordu.
        assertEquals(
            1,
            state(favoritesOnly = true, favoriteIds = setOf(42L)).visibleChannelCount,
        )
    }

    @Test
    fun `favori ve grup birlikte suzulunce sayi gosterilmez`() {
        // Tam sayiyi bilmeden yanlis sayi yazmaktansa hic yazmamak dogru.
        assertNull(
            state(favoritesOnly = true, selectedGroup = "Ulusal", favoriteIds = setOf(42L))
                .visibleChannelCount,
        )
    }

    @Test
    fun `arama sirasinda grup sayisi yazilmaz`() {
        // Cihazda görüldü: "haber" yazınca listede dört kanal kaldı, başlık
        // hâlâ "216 kanal" diyordu. Aramanın kaç sonuç verdiği başlıkta
        // tutulmadığı için sayı bu durumda gösterilmez.
        assertNull(state(query = "haber").visibleChannelCount)
        assertEquals(216, state(query = "  ").visibleChannelCount)
    }
}

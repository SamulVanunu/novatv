package dev.anon.novatv.feature.playlists

import dev.anon.novatv.core.model.PlaylistType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Kompakt tür çipleri üç eşit sütuna sığar: kısa etiket, tam addan farklı,
 * en çok 7 karakter. Uzun etiket çipte kesilirdi.
 */
class CompactTypeLabelTest {

    @Test
    fun `kisa etiketler essiz ve yedi karakteri asmaz`() {
        val labels = PlaylistType.entries.map { compactTypeLabel(it) }
        assertEquals(labels.size, labels.toSet().size)
        assertTrue(labels.all { it.length <= 7 })
    }

    @Test
    fun `stalker portal kisaltilir`() {
        assertEquals("Stalker", compactTypeLabel(PlaylistType.STALKER))
    }
}

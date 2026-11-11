package dev.anon.novatv.feature.multiwall

import org.junit.Assert.assertEquals
import org.junit.Test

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

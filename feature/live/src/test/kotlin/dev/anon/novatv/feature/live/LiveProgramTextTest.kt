package dev.anon.novatv.feature.live

import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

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

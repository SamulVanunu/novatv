package dev.anon.novatv.core.entitlement

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Ücret sınırının kararı: izlemeyi mümkün kılan her şey ücretsiz, para isteyen
 * şey çok kaynaklı kurulum, ek profil, çoklu ekran ve kayıtlar.
 */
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

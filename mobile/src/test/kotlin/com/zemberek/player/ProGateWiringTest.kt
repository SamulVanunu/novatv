package com.zemberek.player

import dev.anon.novatv.core.entitlement.ProLimits
import dev.anon.novatv.core.entitlement.ProRoutes
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Kapı kararları ve upsell rotasının gezinme davranışı.
 *
 * Kapıların kendisi `MobileNavHost`'un çağrı geri dönüşlerinde durur; burada
 * kilitlenen şey kararın kendisi ve rotanın sekme olmaması — sekme olsaydı
 * satın alma ekranı alt çubukta yer kaplardı.
 */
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

    @Test fun `ikinci profil Pro ister`() {
        assertFalse(ProLimits.canAddProfile(pro = false, profileCount = 1))
        assertTrue(ProLimits.canAddProfile(pro = true, profileCount = 1))
    }

    @Test fun `upsell sekme degil alt ekran`() {
        assertNull(tabForRoute(ProRoutes.ROUTE))
    }
}

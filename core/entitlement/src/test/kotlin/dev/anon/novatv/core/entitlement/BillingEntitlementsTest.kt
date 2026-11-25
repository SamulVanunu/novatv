package dev.anon.novatv.core.entitlement

import android.app.Activity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Satın alma durum makinesi: [BillingBackend] sahtesiyle, Play kütüphanesi
 * olmadan çalışır. Asıl `BillingClient` uyarlaması `:mobile` uygulamasının
 * `play` kaynak kümesinde ve burada test edilmez.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BillingEntitlementsTest {

    private class FakeBackend(
        var ownedToken: String? = null,
        var offer: ProductOffer? = ProductOffer(PRO_PRODUCT_ID, "offer-token", "₺149,99"),
        var ack: Boolean = true,
        var throwOnOwns: Boolean = false,
    ) : BillingBackend {
        var acknowledgeCount = 0
        var launchCount = 0
        var outcome: PurchaseOutcome = PurchaseOutcome.Purchased("purchase-token")

        override suspend fun offer(productId: String): ProductOffer? = offer

        override suspend fun ownsProduct(productId: String): String? {
            if (throwOnOwns) error("ağ yok")
            return ownedToken
        }

        override suspend fun acknowledge(token: String): Boolean {
            acknowledgeCount++
            return ack
        }

        override fun launch(
            activity: Activity,
            offer: ProductOffer,
            onOutcome: (PurchaseOutcome) -> Unit,
        ) {
            launchCount++
            onOutcome(outcome)
        }
    }

    /**
     * Test kapsamı: `runTest`'in dispatcher'ını paylaşır, böylece
     * `advanceUntilIdle()` onay gibi arka plan işlerini de sürükler.
     * (`backgroundScope` bu sürümde sürüklenniyor.)
     */
    private fun entitlements(backend: FakeBackend, context: kotlin.coroutines.CoroutineContext) =
        BillingEntitlements(backend, kotlinx.coroutines.CoroutineScope(context))

    @Test fun `refresh satinalmayi bulursa pro olur`() = runTest {
        val backend = FakeBackend(ownedToken = "token-1")
        val entitlements = entitlements(backend, coroutineContext)

        entitlements.refresh()
        advanceUntilIdle()

        assertTrue(entitlements.pro.value)
        assertEquals(PurchaseState.Pro, entitlements.state.value)
        // Geri yüklenen satın alma onaylanmazsa Play üç günde iade eder.
        assertEquals(1, backend.acknowledgeCount)
    }

    @Test fun `sahip degilse fiyatli teklif gelir`() = runTest {
        val backend = FakeBackend()
        val entitlements = entitlements(backend, coroutineContext)

        entitlements.refresh()
        advanceUntilIdle()

        assertFalse(entitlements.pro.value)
        assertEquals(PurchaseState.Offer("₺149,99"), entitlements.state.value)
    }

    @Test fun `urun tanimsizsa ucretsiz kalir, hata gostermez`() = runTest {
        val backend = FakeBackend(offer = null)
        val entitlements = entitlements(backend, coroutineContext)

        entitlements.refresh()
        advanceUntilIdle()

        assertFalse(entitlements.pro.value)
        assertEquals(PurchaseState.Free, entitlements.state.value)
    }

    @Test fun `satin alma pro yapar ve onaylar`() = runTest {
        val backend = FakeBackend()
        val entitlements = entitlements(backend, coroutineContext)
        entitlements.refresh()
        advanceUntilIdle()

        entitlements.purchaseWith { onOutcome -> onOutcome(PurchaseOutcome.Purchased("token-9")) }
        advanceUntilIdle()

        assertTrue(entitlements.pro.value)
        assertEquals(PurchaseState.Pro, entitlements.state.value)
        assertEquals(1, backend.acknowledgeCount)
    }

    @Test fun `onay basarisiz olsa da pro geri alinmaz`() = runTest {
        val backend = FakeBackend(ack = false)
        val entitlements = entitlements(backend, coroutineContext)
        entitlements.refresh()
        advanceUntilIdle()

        entitlements.purchaseWith { onOutcome -> onOutcome(PurchaseOutcome.Purchased("token-9")) }
        advanceUntilIdle()

        assertTrue(entitlements.pro.value)
        assertEquals(1, backend.acknowledgeCount)
    }

    @Test fun `onaylanan satin alma ikinci refresh te tekrar onaylanmaz`() = runTest {
        val backend = FakeBackend(ownedToken = "token-1")
        val entitlements = entitlements(backend, coroutineContext)

        entitlements.refresh()
        advanceUntilIdle()
        entitlements.refresh()
        advanceUntilIdle()

        assertEquals(1, backend.acknowledgeCount)
        assertTrue(entitlements.pro.value)
    }

    @Test fun `iptal edilen odeme teklife doner`() = runTest {
        val backend = FakeBackend()
        val entitlements = entitlements(backend, coroutineContext)
        entitlements.refresh()
        advanceUntilIdle()

        entitlements.purchaseWith { onOutcome -> onOutcome(PurchaseOutcome.Cancelled) }
        advanceUntilIdle()

        assertFalse(entitlements.pro.value)
        assertEquals(PurchaseState.Offer("₺149,99"), entitlements.state.value)
    }

    @Test fun `basarisiz odeme hata gosterir, pro degismez`() = runTest {
        val backend = FakeBackend()
        val entitlements = entitlements(backend, coroutineContext)
        entitlements.refresh()
        advanceUntilIdle()

        entitlements.purchaseWith { onOutcome ->
            onOutcome(PurchaseOutcome.Failed("Satın alma tamamlanamadı (kod 6)"))
        }
        advanceUntilIdle()

        assertFalse(entitlements.pro.value)
        assertEquals(
            PurchaseState.Error("Satın alma tamamlanamadı (kod 6)"),
            entitlements.state.value,
        )
    }

    @Test fun `teklif yoksa satin alma baslamaz`() = runTest {
        val backend = FakeBackend(offer = null)
        val entitlements = entitlements(backend, coroutineContext)
        entitlements.refresh()
        advanceUntilIdle()

        var launches = 0
        entitlements.purchaseWith { onOutcome ->
            launches++
            onOutcome(PurchaseOutcome.Purchased("token"))
        }
        advanceUntilIdle()

        assertEquals(0, launches)
        assertFalse(entitlements.pro.value)
    }

    @Test fun `cift dokunma satin almayi iki kez baslatmaz`() = runTest {
        val backend = FakeBackend()
        val entitlements = entitlements(backend, coroutineContext)
        entitlements.refresh()
        advanceUntilIdle()

        // Odeme ekrani asynchronous: sonuc cagrisi sonraya birakiyor.
        val callbacks = mutableListOf<(PurchaseOutcome) -> Unit>()
        repeat(2) {
            entitlements.purchaseWith { onOutcome -> callbacks += onOutcome }
        }
        advanceUntilIdle()

        // Ikinci dokunuş ödeme ekranını yeniden açmaz.
        assertEquals(1, callbacks.size)
        callbacks.single()(PurchaseOutcome.Cancelled)
        assertEquals(PurchaseState.Offer("₺149,99"), entitlements.state.value)
    }

    @Test fun `restore yeni cihazda proyu geri getirir`() = runTest {
        val backend = FakeBackend(ownedToken = null)
        val entitlements = entitlements(backend, coroutineContext)
        entitlements.refresh()
        advanceUntilIdle()
        assertFalse(entitlements.pro.value)

        backend.ownedToken = "token-yeni-cihaz"
        entitlements.restore()
        advanceUntilIdle()

        assertTrue(entitlements.pro.value)
        assertEquals(1, backend.acknowledgeCount)
    }

    @Test fun `okuma hatasi Pro yu silmez`() = runTest {
        val backend = FakeBackend(ownedToken = "token-1")
        val entitlements = entitlements(backend, coroutineContext)
        entitlements.refresh()
        advanceUntilIdle()
        assertTrue(entitlements.pro.value)

        backend.throwOnOwns = true
        entitlements.refresh()
        advanceUntilIdle()

        assertTrue(entitlements.pro.value)
        assertEquals(PurchaseState.Error("Satın alma durumu okunamadı"), entitlements.state.value)
    }
}

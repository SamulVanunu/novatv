package dev.anon.novatv.core.entitlement

import android.app.Activity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Satın alma durum makinesi.
 *
 * Play Billing'i görmez; kararı [BillingBackend] arayüzü üzerinden verir.
 * Kurallar:
 *  1. Başlangıç [PurchaseState.Loading]; ekran bu durumda hiçbir şey satmaz.
 *  2. Satın alma varsa → [PurchaseState.Pro] ve onaylanır (onaylanmayan
 *     satın almayı Play üç günde geri alır).
 *  3. Satın alma yoksa, ürün tanımlıysa → fiyatlı teklif; tanımsızsa
 *     [PurchaseState.Free] (ör. ürün Console'da açılmamış).
 *  4. Onay başarısız olsa bile Pro geri alınmaz: kullanıcı ödemiş olur.
 *  5. Okuma hatası Pro'yu silmez — çevrimdışı cihazda Pro kaybolmaz.
 *
 * [scope] uygulama ömrüyle aynı kapsam; geri yükleme / yenileme orada sürer.
 */
class BillingEntitlements(
    private val backend: BillingBackend,
    private val scope: CoroutineScope,
    private val productId: String = PRO_PRODUCT_ID,
) : Entitlements {

    private val _pro = MutableStateFlow(false)
    override val pro: StateFlow<Boolean> = _pro.asStateFlow()

    private val _state = MutableStateFlow<PurchaseState>(PurchaseState.Loading)
    override val state: StateFlow<PurchaseState> = _state.asStateFlow()

    /** Son bilinen teklif; ödeme akışı bunu kullanır. */
    private var offer: ProductOffer? = null

    /** Onaylanmış jetonlar; aynı satın alma her yenilemede yeniden onaylanmaz. */
    private val acknowledged = mutableSetOf<String>()

    override suspend fun refresh() {
        val token = try {
            backend.ownsProduct(productId)
        } catch (e: Exception) {
            // Okuma yoksa satış da yok: eski Pro durumu korunur.
            _state.value = PurchaseState.Error("Satın alma durumu okunamadı")
            return
        }
        if (token != null) {
            _pro.value = true
            _state.value = PurchaseState.Pro
            acknowledge(token)
            return
        }
        offer = try {
            backend.offer(productId)
        } catch (e: Exception) {
            null
        }
        _pro.value = false
        _state.value = offer?.let { PurchaseState.Offer(it.price) } ?: PurchaseState.Free
    }

    override fun purchase(activity: Activity) {
        val current = offer ?: return
        purchaseWith { onOutcome -> backend.launch(activity, current, onOutcome) }
    }

    override fun restore() {
        scope.launch { refresh() }
    }

    /**
     * Ödeme akışını başlatır. [start] gerçek uygulamada Play ekranını açar;
     * testte sonucu doğrudan verir. Teklif yoksa hiçbir şey başlatmaz.
     * Test görünürlüğü: `internal` yerine public — Play adaptörü de çağırabilir.
     */
    fun purchaseWith(start: ((PurchaseOutcome) -> Unit) -> Unit) {
        if (offer == null) return
        if (_state.value == PurchaseState.Purchasing) return
        _state.value = PurchaseState.Purchasing
        start { outcome ->
            when (outcome) {
                is PurchaseOutcome.Purchased -> {
                    _pro.value = true
                    _state.value = PurchaseState.Pro
                    acknowledge(outcome.purchaseToken)
                }

                PurchaseOutcome.Cancelled -> {
                    val price = offer?.price
                    _state.value = if (price != null) PurchaseState.Offer(price) else PurchaseState.Free
                }

                is PurchaseOutcome.Failed -> _state.value = PurchaseState.Error(outcome.message)
            }
        }
    }

    private fun acknowledge(token: String) {
        if (token in acknowledged) return
        acknowledged += token
        scope.launch { backend.acknowledge(token) }
    }
}

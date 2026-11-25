package com.zemberek.player

import android.app.Activity
import android.app.Application
import android.os.Handler
import android.os.Looper
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import dev.anon.novatv.core.entitlement.BillingBackend
import dev.anon.novatv.core.entitlement.ProductOffer
import dev.anon.novatv.core.entitlement.PurchaseOutcome
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Play Billing 9 uyarlaması; yalnız `play` çeşnisinde derlenir.
 *
 * Üç kural:
 *  1. Play hizmeti yoksa (özel ROM, çevrimdışı, Play Store devre dışı) hiçbir
 *     çağrı istisna fırlatmaz: `null` döner, oynatıcı normal açılır ve
 *     kullanıcı izlemeye devam eder.
 *  2. Bağlantı beklemez: [connectionTimeoutMs] içinde kurulamazsa çağrı boş
 *     sonuçla döner.
 *  3. Ödeme ekranından dönen sonuç tek bir geri çağrıya gider; ikinci bir akış
 *     aynı anda açılmaz.
 *
 * Ödeme akışı `ProductDetails` nesnesi ister; o nesne [offer] çağrısında
 * önbelleğe alınır. Satın alma ekranı her açılışta `refresh()` çağırduğu için
 * önbellek kupkuru kalmaz.
 */
class PlayBillingBackend(app: Application) : BillingBackend {

    private val connectionTimeoutMs = 5_000L
    private val mainHandler = Handler(Looper.getMainLooper())

    private val connectMutex = Mutex()

    /** Ödeme ekranının beklediği geri çağrı; eşzamanlı ikinci akışı engeller. */
    @Volatile
    private var pendingOutcome: ((PurchaseOutcome) -> Unit)? = null

    @Volatile
    private var cachedDetails: ProductDetails? = null

    private val client: BillingClient = BillingClient.newBuilder(app)
        .setListener { result, purchases ->
            val callback = pendingOutcome
            pendingOutcome = null
            if (callback == null) return@setListener
            val code = result.responseCode
            when {
                code == BillingClient.BillingResponseCode.OK && !purchases.isNullOrEmpty() ->
                    callback(PurchaseOutcome.Purchased(purchases.last().purchaseToken))

                code == BillingClient.BillingResponseCode.USER_CANCELED ->
                    callback(PurchaseOutcome.Cancelled)

                code == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED ->
                    // Satın alma Play'de duruyor (ör. onaylanmamış); refresh çözer.
                    callback(PurchaseOutcome.Cancelled)

                else -> callback(
                    PurchaseOutcome.Failed("Satın alma tamamlanamadı (kod $code)"),
                )
            }
        }
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build(),
        )
        .build()

    /** Bağlıysa `true`; Play hizmeti ulaşılamıyorsa `false` (istisna yok). */
    private suspend fun connected(): Boolean = try {
        if (client.isReady) {
            true
        } else {
            connectMutex.withLock {
                if (client.isReady) return@withLock true
                withTimeoutOrNull(connectionTimeoutMs) { connectOnce() } ?: false
            }
        }
    } catch (e: Exception) {
        false
    }

    private suspend fun connectOnce(): Boolean = suspendCancellableCoroutine { cont ->
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (cont.isActive) cont.resume(result.responseCode == BillingClient.BillingResponseCode.OK)
            }

            // Bağlantı düştü: sonraki çağrı yeniden bağlanır; akış iptal edilmişse
            // devam eden bir dinleyici yok.
            override fun onBillingServiceDisconnected() = Unit
        })
    }

    override suspend fun offer(productId: String): ProductOffer? {
        if (!connected()) return null
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                ),
            )
            .build()
        val details = client.awaitProductDetails(params)?.firstOrNull() ?: return null
        cachedDetails = details
        val oneTime = details.oneTimePurchaseOfferDetailsList.orEmpty().firstOrNull()
            ?: details.oneTimePurchaseOfferDetails
            ?: return null
        return ProductOffer(
            productId = productId,
            offerToken = oneTime.offerToken.orEmpty(),
            price = oneTime.formattedPrice,
        )
    }

    override suspend fun ownsProduct(productId: String): String? {
        if (!connected()) return null
        val purchases = purchasedProducts() ?: return null
        return purchases.filter { productId in it.products }.lastOrNull()?.purchaseToken
    }

    override suspend fun acknowledge(token: String): Boolean {
        if (!connected()) return false
        val alreadyAcknowledged = purchasedProducts()?.any {
            it.purchaseToken == token && it.isAcknowledged
        } == true
        if (alreadyAcknowledged) return true
        val params = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(token).build()
        return acknowledgePurchase(params)
    }

    override fun launch(
        activity: Activity,
        offer: ProductOffer,
        onOutcome: (PurchaseOutcome) -> Unit,
    ) {
        if (pendingOutcome != null) {
            onOutcome(PurchaseOutcome.Failed("Satın alma zaten sürüyor"))
            return
        }
        val details = cachedDetails?.takeIf { it.productId == offer.productId }
        if (details == null) {
            onOutcome(PurchaseOutcome.Failed("Ürün bilgisi alınamadı"))
            return
        }
        pendingOutcome = onOutcome
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(details)
                        .setOfferToken(offer.offerToken)
                        .build(),
                ),
            )
            .build()
        // `launchBillingFlow` ana iş parçacığında çağrılmalıdır; ekran bunu
        // zaten ana iş parçacığından çağırır, yine de garanti altına alınıyor.
        mainHandler.post {
            val result = runCatching { client.launchBillingFlow(activity, params) }.getOrNull()
            if (result == null || result.responseCode != BillingClient.BillingResponseCode.OK) {
                val callback = pendingOutcome
                pendingOutcome = null
                val code = result?.responseCode
                callback?.invoke(
                    PurchaseOutcome.Failed("Ödeme ekranı açılamadı (kod $code)"),
                )
            }
        }
    }

    /** Kullanıcının sahip olduğu, tamamlanmış ve askıya alınmamış satın almalar. */
    private suspend fun purchasedProducts(): List<Purchase>? {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        return client.awaitPurchases(params)?.filter {
            it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isSuspended
        }
    }

    // --- BillingClient'ın geri çağrı köprüleri ---
    //
    // `billing-ktx` kullanılmıyor: dağıtılan bayt kodu Kotlin 2.2 metadata'sıyla
    // geliyor, proje 2.1 derliyor. Köprüler üç satır, davranış aynı.

    private suspend fun BillingClient.awaitProductDetails(
        params: QueryProductDetailsParams,
    ): List<ProductDetails>? = suspendCancellableCoroutine { cont ->
        queryProductDetailsAsync(params) { _, result ->
            if (cont.isActive) cont.resume(result.productDetailsList)
        }
    }

    private suspend fun BillingClient.awaitPurchases(
        params: QueryPurchasesParams,
    ): List<Purchase>? = suspendCancellableCoroutine { cont ->
        queryPurchasesAsync(params) { _, purchases ->
            if (cont.isActive) cont.resume(purchases)
        }
    }

    private suspend fun acknowledgePurchase(params: AcknowledgePurchaseParams): Boolean =
        suspendCancellableCoroutine { cont ->
            client.acknowledgePurchase(params) { result ->
                if (cont.isActive) {
                    cont.resume(result.responseCode == BillingClient.BillingResponseCode.OK)
                }
            }
        }
}

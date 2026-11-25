package dev.anon.novatv.core.entitlement

import android.app.Activity

/** Play'den okunan satın alınabilir ürün. */
data class ProductOffer(
    val productId: String,
    /** Ödeme akışını başlatmak gereken jeton (Play'in `offerToken`'ı). */
    val offerToken: String,
    /** Kullanıcıya gösterilecek yerel biçimli fiyat; okunamazsa `null`. */
    val price: String?,
)

/** Ödeme ekranından dönen sonuç. */
sealed interface PurchaseOutcome {
    data class Purchased(val purchaseToken: String) : PurchaseOutcome
    data object Cancelled : PurchaseOutcome
    data class Failed(val message: String) : PurchaseOutcome
}

/**
 * Play Billing'in dar yüzü.
 *
 * Asıl uygulama `:mobile` uygulamasının `play` kaynak kümesinde durur; burada
 * yalnız arayüz var, böylece karar makinesi [BillingEntitlements] birim
 * testlerinde Play kütüphanesi olmadan sınanabiliyor. Ürün kimliği
 * parametredir: destek ürünleri (tüketilebilir) veya yıllık abonelik
 * eklendiğinde değişen yalnız çağıranın verdiği kimlikler olur (tasarım §17.3).
 */
interface BillingBackend {
    /** Satın alınabilir ürün; ürün tanımsız veya Play yoksa `null`. */
    suspend fun offer(productId: String): ProductOffer?

    /** Kullanıcı ürüne sahipse satın alma jetonu, değilse `null`. */
    suspend fun ownsProduct(productId: String): String?

    /** Satın almayı onaylar. `false` dönüşünde Play üç günde iade edebilir. */
    suspend fun acknowledge(token: String): Boolean

    /** Play ödeme ekranını açar; sonuç [onOutcome] ile geri döner. */
    fun launch(activity: Activity, offer: ProductOffer, onOutcome: (PurchaseOutcome) -> Unit)
}

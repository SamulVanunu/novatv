package dev.anon.novatv.core.entitlement

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

/**
 * Ömür boyu Pro'nun ürün kimliği.
 *
 * Ad bilerek `lifetime`: destek ürünleri (`zemberek_support_*`, tüketilebilir)
 * ve yıllık abonelik (`zemberek_pro_year`) aynı üründe yan yana durabilecek;
 * kapılar yine yalnız [Entitlements.pro] okuyacak (tasarım §17.3).
 */
const val PRO_PRODUCT_ID = "zemberek_pro_lifetime"

/** Satın alma ekranının gördüğü durum. Kapılar [Entitlements.pro] akışını okur. */
sealed interface PurchaseState {
    /** İlk denetim sürüyor; ekran hiçbir şey satmaya çalışmaz. */
    data object Loading : PurchaseState

    /** Satın alınacak bir şey yok: Play yok, ürün tanımsız veya çevrimdışı. */
    data object Free : PurchaseState

    /** Satın alınabilir; [price] Play'in yerel biçimlendirilmiş fiyatı. */
    data class Offer(val price: String?) : PurchaseState

    /** Ödeme akışı açık (kullanıcı Play ekranında). */
    data object Purchasing : PurchaseState

    /** Pro açık. */
    data object Pro : PurchaseState

    /** Satın alma yolu hata verdi; oynatma etkilenmez, [pro]olduğu gibi kalır. */
    data class Error(val message: String) : PurchaseState
}

/**
 * Uygulamanın "bu kullanıcı Pro mu?" sorusuna tek cevap.
 *
 * Satın alma ayrıntısı (Play Billing, geri yükleme, onaylama) bu arayüzün
 * arkasında yaşar; hiçbir ekran `BillingClient` görmez.
 */
interface Entitlements {
    /** Özellik kapılarının okuduğu tek akış. */
    val pro: StateFlow<Boolean>

    /** Satın alma ekranının çizdiği durum. */
    val state: StateFlow<PurchaseState>

    /** Başlarken ve ödeme ekranına her girişte: satın almaları yeniden okur. */
    suspend fun refresh()

    /** Play ödeme ekranını açar; [activity] ödeme akışının sahibi. */
    fun purchase(activity: Activity)

    /** "Satın almaları geri yükle": yeni telefonda Pro'yu buradan geri alır. */
    fun restore()
}

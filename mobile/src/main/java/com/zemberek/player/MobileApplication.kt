package com.zemberek.player

import dev.anon.novatv.app.common.NovaApplication
import dev.anon.novatv.core.entitlement.Entitlements
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Telefon uygulamasının Application'ı: grafiği, kayıt kurtarmayı ve
 * WorkManager yapılandırmasını ortak sınıftan miras alır.
 */
class MobileApplication : NovaApplication() {

    /**
     * Satın alma durumu ekranlarla birlikte ölmez: Play'in geri çağrısı
     * kullanıcı ödeme ekranından döndükten sonra gelir.
     */
    private val entitlementScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /** Hangi kanalın kurulduğunu [EntitlementsFactory] belirler (çeşni seçimi). */
    val entitlements: Entitlements by lazy {
        EntitlementsFactory.create(this, entitlementScope)
    }
}

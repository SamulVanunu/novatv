package com.zemberek.player

import android.app.Application
import dev.anon.novatv.core.entitlement.Entitlements
import dev.anon.novatv.core.entitlement.OpenEntitlements
import kotlinx.coroutines.CoroutineScope

/**
 * GitHub kanalı: kendi dağıtımımız olduğu için Pro kapısı çalışmaz.
 *
 * `PlayBillingBackend` bu kaynak kümesinde derlenmez; APK'da Play Billing
 * sınıfı yoktur.
 */
object EntitlementsFactory {
    @Suppress("UNUSED_PARAMETER")
    fun create(app: Application, scope: CoroutineScope): Entitlements = OpenEntitlements()
}

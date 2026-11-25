package com.zemberek.player

import android.app.Application
import dev.anon.novatv.core.entitlement.BillingEntitlements
import dev.anon.novatv.core.entitlement.Entitlements
import kotlinx.coroutines.CoroutineScope

/**
 * Play kanalı: satın alma Play Billing üzerinden okunur.
 *
 * Aynı adlı `EntitlementsFactory` GitHub çeşnisinde `OpenEntitlements` verir;
 * hangisinin derleneceğine Gradle karar verir, kod içinde kanal kontrolü yok.
 */
object EntitlementsFactory {
    fun create(app: Application, scope: CoroutineScope): Entitlements =
        BillingEntitlements(PlayBillingBackend(app), scope)
}

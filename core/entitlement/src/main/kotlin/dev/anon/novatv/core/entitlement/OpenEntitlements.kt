package dev.anon.novatv.core.entitlement

import android.app.Activity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Satın almanın olmadığı kanal: GitHub sürümü.
 *
 * Kendi dağıtım kanalımız olduğu için Pro burada bilinçli olarak açık; Play
 * derlemesine sızmaması derleme çeşnisinden garantili (`OpenEntitlements` yalnız
 * `github` fabrikasında kurulur).
 */
class OpenEntitlements : Entitlements {

    private val _pro = MutableStateFlow(true)
    override val pro: StateFlow<Boolean> = _pro.asStateFlow()

    private val _state = MutableStateFlow<PurchaseState>(PurchaseState.Pro)
    override val state: StateFlow<PurchaseState> = _state.asStateFlow()

    override suspend fun refresh() = Unit

    override fun purchase(activity: Activity) = Unit

    override fun restore() = Unit
}

package dev.anon.novatv.core.sync

import dev.anon.novatv.core.database.NovaDatabase
import dev.anon.novatv.core.model.ParentalPolicy
import dev.anon.novatv.core.settings.PreferenceStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/**
 * Aktif profilin +18 süzgeci.
 *
 * Liste, rehber, arama ve kanal sırası aynı kararı verir: profil sınırı
 * 18'in altındaysa ya da profil çocuksa +18 kanallar hiçbir yerde görünmez.
 * Profil değiştiğinde akış kendini günceller; süzgeç SQL'de uygulandığı için
 * kanal sayıları da gizlenen içeriği içermez.
 */
class AdultFilter(
    private val db: NovaDatabase,
    private val preferences: PreferenceStore,
) {

    val hideAdult: Flow<Boolean> = preferences.activeProfileId.flatMapLatest { profileId ->
        db.profileDao().observeAll().map { profiles ->
            val profile = profiles.firstOrNull { it.id == profileId }
            ParentalPolicy.hidesAdult(profile?.maxRating, profile?.isKids == true)
        }
    }

    suspend fun now(): Boolean = hideAdult.first()
}

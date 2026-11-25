package dev.anon.novatv.core.entitlement

/**
 * Ücret sınırı.
 *
 * Ölçü: izlemeyi mümkün kılan her şey ücretsiz. Ebeveyn kilidi para ile
 * satılmaz — ücretsiz katmandaki tek profil PIN ve yaş sınırı taşır; Pro
 * *ek* profil sayısını satıyor. Yedek al / geri yükle de ücretsizdir (tasarım §7).
 */
object ProLimits {
    const val FREE_SOURCES = 1
    const val FREE_PROFILES = 1

    fun canAddSource(pro: Boolean, sourceCount: Int): Boolean =
        pro || sourceCount < FREE_SOURCES

    fun canAddProfile(pro: Boolean, profileCount: Int): Boolean =
        pro || profileCount < FREE_PROFILES

    fun canUseMultiwall(pro: Boolean): Boolean = pro

    fun canRecord(pro: Boolean): Boolean = pro
}

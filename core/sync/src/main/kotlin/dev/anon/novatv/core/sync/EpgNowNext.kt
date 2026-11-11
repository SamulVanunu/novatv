package dev.anon.novatv.core.sync

import kotlinx.coroutines.flow.Flow

/**
 * Kanal için şimdi/sıradaki program sağlayıcısı.
 */
fun interface EpgNowNext {
    /**
     * Kanal için şu an ve sıradaki programı döndürür.
     * Akış program değiştiğinde otomatik güncellenir.
     *
     * @param channelId kanal ID
     * @return [NowNext] akışı
     */
    fun nowNext(channelId: Long): Flow<NowNext>
}

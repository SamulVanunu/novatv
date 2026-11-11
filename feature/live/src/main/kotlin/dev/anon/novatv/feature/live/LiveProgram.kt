package dev.anon.novatv.feature.live

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.min

/**
 * Program aralığını `HH:mm–HH:mm` olarak yazar.
 *
 * Zaman damgaları veritabanındaki gibi epoch milisaniyedir; biçimlendirme
 * kullanıcının saat diliminde yapılır ki rehberdeki saat ile satırdaki saat
 * aynı görünsün.
 */
internal fun programRange(
    startAt: Long,
    endAt: Long,
    zone: ZoneId = ZoneId.systemDefault(),
): String {
    val formatter = DateTimeFormatter.ofPattern("HH:mm").withZone(zone)
    val start = formatter.format(Instant.ofEpochMilli(startAt))
    val end = formatter.format(Instant.ofEpochMilli(endAt))
    return "$start–$end"
}

/**
 * Tek bir zaman damgasını `HH:mm` olarak yazar ("sıradaki → 22:00").
 */
internal fun clockText(at: Long, zone: ZoneId = ZoneId.systemDefault()): String =
    DateTimeFormatter.ofPattern("HH:mm").withZone(zone).format(Instant.ofEpochMilli(at))

/**
 * Programın ne kadarının geçtiğini 0..1 arasında döndürür.
 *
 * Aralık dışındaki `at` değerleri kırpılır; sıfır veya negatif uzunlukta
 * çubuk çizilmesin diye `0f`.
 */
internal fun liveProgress(startAt: Long, endAt: Long, at: Long): Float {
    val total = endAt - startAt
    if (total <= 0L) return 0f
    val elapsed = at - startAt
    return max(0f, min(1f, elapsed.toFloat() / total.toFloat()))
}

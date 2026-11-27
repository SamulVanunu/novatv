package dev.anon.novatv.core.model

import java.util.Locale

/**
 * Kaynakların +18 içeriği nasıl işaretlediğini tanır.
 *
 * Xtream panelleri `is_adult` alanını gönderir; M3U listelerinde ise işaret
 * yoktur ve grup adı tek ipucudur. Bu yüzden grup adı tarafı sezgiseldir ve
 * yalnız açık işaretleri kabul eder: "18:00" gibi saatler +18 sayılmaz.
 */
object AdultMarker {

    /** Yalın yaş/yaş+ biçimleri; tek başına "18" (saat, sayı) kabul edilmez. */
    private val AGE_TAGS = setOf("+18", "18+", "+21", "21+")

    private val WORD_TAGS = setOf(
        "adult", "adults", "adultonly", "xxx", "xxxx", "porn", "porno", "erotic",
        "erotik", "seks", "sex", "yetiskin", "yetişkin", "buyuklere", "büyüklere",
        "onlyfans",
    )

    /** Grup adı +18 içeriği mi anlatıyor? */
    fun isAdultGroup(groupName: String): Boolean = tags(groupName).any { it in ADULT_TAGS }

    /** Panelin `is_adult` alanı: "1", "true" ya da "yes" ise +18. */
    fun isAdultFlag(raw: String?): Boolean {
        val value = raw?.trim()?.lowercase(Locale.ROOT) ?: return false
        return value == "1" || value == "true" || value == "yes"
    }

    /** Kanal adı ya da grup adı +18 mi? */
    fun isAdult(name: String, groupName: String): Boolean =
        isAdultGroup(groupName) || tags(name).any { it in ADULT_TAGS }

    private fun tags(value: String): List<String> =
        foldTr(value.lowercase(Locale.ROOT)).split(DELIMITER).filter { it.isNotEmpty() }

    /** Türkçe harfleri katlar, `+` işaretini korur (normalize `+`'ı atar). */
    private fun foldTr(input: String): String = buildString(input.length) {
        for (ch in input) {
            when {
                ch == '\u0307' -> Unit               // İ'nin lowercase artığı
                ch == 'ı' || ch == 'î' || ch == 'i' -> append('i')
                ch == 'ş' -> append('s')
                ch == 'ğ' -> append('g')
                ch == 'ü' || ch == 'û' -> append('u')
                ch == 'ö' -> append('o')
                ch == 'ç' -> append('c')
                ch == 'â' -> append('a')
                ch == '+' -> append('+')
                ch.isLetterOrDigit() -> append(ch)
                else -> append(' ')
            }
        }
    }

    private val ADULT_TAGS: Set<String> = AGE_TAGS + WORD_TAGS

    private val DELIMITER = Regex("[^0-9a-z+]+")
}

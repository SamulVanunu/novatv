package dev.anon.novatv.core.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParentalPolicyTest {

    @Test
    fun numericRatingsAboveTheLimitAreBlocked() {
        assertTrue(ParentalPolicy.isBlocked("18", "7"))
        assertTrue(ParentalPolicy.isBlocked("12+", "7"))
        assertFalse(ParentalPolicy.isBlocked("0", "7"))
        assertFalse(ParentalPolicy.isBlocked("7", "13"))
    }

    @Test
    fun missingRatingOrLimitNeverBlocks() {
        assertFalse(ParentalPolicy.isBlocked(null, "7"))
        assertFalse(ParentalPolicy.isBlocked("18", null))
        assertFalse(ParentalPolicy.isBlocked("", "7"))
        // Sınır "yok" ise her şey açık.
        assertFalse(ParentalPolicy.isBlocked("18", "Yok"))
    }

    @Test
    fun nonNumericRatingBlocksWhenLimitExists() {
        assertTrue(ParentalPolicy.isBlocked("PG-13", "7"))
        assertFalse(ParentalPolicy.isBlocked("PG-13", null))
    }

    @Test
    fun movieScoreUsesProfileCap() {
        assertTrue(ParentalPolicy.isMovieBlocked(8.4, "7", kids = false))
        assertFalse(ParentalPolicy.isMovieBlocked(6.1, "7", kids = false))
        assertTrue(ParentalPolicy.isMovieBlocked(8.0, null, kids = true))
        assertFalse(ParentalPolicy.isMovieBlocked(7.2, null, kids = true))
        assertFalse(ParentalPolicy.isMovieBlocked(null, "7", kids = false))
        assertFalse(ParentalPolicy.isMovieBlocked(9.9, null, kids = false))
    }

    @Test
    fun adultContentFollowsTheEighteenRule() {
        // +18 içerik 18 yaşındaki içerik gibidir: sınır 18 veya sınır yoksa görünür.
        assertFalse(ParentalPolicy.hidesAdult(limit = "18", kids = false))
        assertFalse(ParentalPolicy.hidesAdult(limit = null, kids = false))
        assertFalse(ParentalPolicy.hidesAdult(limit = "Yok", kids = false))
        // Sınır 18'in altındaysa +18 içerik gizlenir.
        assertTrue(ParentalPolicy.hidesAdult(limit = "7", kids = false))
        assertTrue(ParentalPolicy.hidesAdult(limit = "13", kids = false))
        // Çocuk profili sınırı 18 olsa bile +18 görmez.
        assertTrue(ParentalPolicy.hidesAdult(limit = "18", kids = true))
        assertTrue(ParentalPolicy.hidesAdult(limit = null, kids = true))
    }

    @Test
    fun adultChannelPlaybackFollowsTheSameRule() {
        assertFalse(ParentalPolicy.adultBlocked(isAdult = false, limit = "7", kids = false))
        assertTrue(ParentalPolicy.adultBlocked(isAdult = true, limit = "7", kids = false))
        assertFalse(ParentalPolicy.adultBlocked(isAdult = true, limit = null, kids = false))
        assertFalse(ParentalPolicy.adultBlocked(isAdult = true, limit = "18", kids = false))
        assertTrue(ParentalPolicy.adultBlocked(isAdult = true, limit = "18", kids = true))
    }

    @Test
    fun adultMarkerRecognisesCommonGroupNames() {
        assertTrue(AdultMarker.isAdultGroup("Yetişkin +18"))
        assertTrue(AdultMarker.isAdultGroup("TR ADULT"))
        assertTrue(AdultMarker.isAdultGroup("XXX | 24/7"))
        assertTrue(AdultMarker.isAdultGroup("+18 Erotik"))
        assertTrue(AdultMarker.isAdultGroup("18+"))
        assertTrue(AdultMarker.isAdultGroup("Büyüklere Özel"))
        assertFalse(AdultMarker.isAdultGroup("Ulusal"))
        assertFalse(AdultMarker.isAdultGroup("Haber 18:00"))
        assertFalse(AdultMarker.isAdultGroup("Çocuk"))
        assertFalse(AdultMarker.isAdultGroup("Sinema 21"))
        assertFalse(AdultMarker.isAdultGroup(""))
    }

    @Test
    fun kidsGenreFilterAllowsFamilyTitles() {
        assertTrue(ParentalPolicy.isKidsGenreAllowed(listOf("Animasyon")))
        assertTrue(ParentalPolicy.isKidsGenreAllowed(listOf("Çocuk", "Macera")))
        assertTrue(ParentalPolicy.isKidsGenreAllowed(emptyList()))
        assertFalse(ParentalPolicy.isKidsGenreAllowed(listOf("Korku", "Gerilim")))
    }
}

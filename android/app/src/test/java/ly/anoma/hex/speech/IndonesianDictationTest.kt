package ly.anoma.hex.speech

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/** Bahasa Indonesia: Whisper's "id", picked by Automatic on an Indonesian phone instead of English. No layout or
 * typing model: the English keys stand in, as for Polski. Its hesitations and explicit correction markers are
 * trimmed, but never "e" or "eh". */
class IndonesianDictationTest {
    private fun format(text: String, style: Style, clean: Boolean = true) = SpokenText.format(text,
        SpeechOptions(style, DictationLanguage.Indonesian, clean = clean, translate = false, formatLists = true, spokenPunctuation = true))

    @Test fun indonesianIsADictationLanguageWithoutALayout() {
        assertEquals(DictationLanguage.Indonesian, DictationLanguage.matching("id"))
        // A phone's language list can still carry Indonesian's old ISO 639 code.
        assertEquals(DictationLanguage.Indonesian, DictationLanguage.matching("in"))
        assertEquals("id", DictationLanguage.Indonesian.code)
        assertEquals("Bahasa Indonesia", DictationLanguage.Indonesian.label)
        assertNull(DictationLanguage.Indonesian.layout)
        assertNull(typingLayout(null, DictationLanguage.Indonesian))
        assertEquals("Bahasa Indonesia", swipeUnreadableIn(null, DictationLanguage.Indonesian))
        assertTrue(SpokenCleanup.supports("id"))
        assertTrue(SpokenCleanup.supports("id-ID"))
    }

    @Test fun automaticPicksIndonesianOnAnIndonesianPhone() {
        assertEquals(DictationLanguage.Indonesian, DictationLanguage.automatic(null, listOf("id", "en")))
        val phone = phoneLanguage(null, null, listOf(Locale.forLanguageTag("id-ID"), Locale.US))
        assertEquals(DictationLanguage.Indonesian, phone.spoken)
        assertNull(phone.unsupported)
        assertEquals(listOf(DictationLanguage.English), phone.others)
        assertEquals(listOf(DictationLanguage.Indonesian, DictationLanguage.English),
            DictationLanguage.candidates(DictationLanguage.Indonesian, listOf("id", "en"), null))
    }

    @Test fun indonesianTextFormatsLikeOtherLatinLanguages() {
        assertEquals("Saya mau pesan kopi.", format("saya mau pesan kopi", Style.Polished))
        assertEquals("Kamu sudah makan?", format("kamu sudah makan?", Style.Polished))
        assertEquals("saya mau pesan kopi", format("Saya mau pesan kopi.", Style.Casual))
        assertEquals("saya mau pesan kopi.", format("saya mau pesan kopi.", Style.Verbatim))
        // A segment's capital on a common word goes mid-sentence; a name keeps its own.
        assertEquals("saya mau pergi", SpokenText.continuing("Saya mau pergi", "dan", "id"))
        assertEquals("Jakarta besar", SpokenText.continuing("Jakarta besar", "dan", "id"))
    }

    @Test fun indonesianHesitationsAreTrimmedButShortWordsStay() {
        assertEquals("Saya mau pesan kopi.", format("eee saya mau pesan kopi", Style.Polished))
        assertEquals("Saya mau pesan kopi.", format("saya emm mau pesan kopi", Style.Polished))
        assertEquals("Saya mau pesan kopi.", format("hmm saya mau pesan kopi", Style.Polished))
        // The style trims them even with Clean up what I say off.
        assertEquals("Saya mau pesan kopi.", format("saya eee mau pesan kopi", Style.Polished, clean = false))
        // "eh" is an interjection, not a hesitation: it stays, with its comma.
        assertEquals("Eh, saya sudah makan.", format("eh, saya sudah makan", Style.Polished))
    }

    @Test fun cleanupRepairsIndonesianSelfCorrectionsAndKeepsNegations() {
        assertEquals("Ketemu Rabu.", SpokenCleanup.clean("Ketemu Selasa, maksud saya Rabu.", "id"))
        assertEquals("Ketemu Rabu.", SpokenCleanup.clean("Ketemu Selasa, maaf, Rabu.", "id"))
        assertEquals("Saya mau kopi.", SpokenCleanup.clean("Saya eee mau kopi.", "id"))
        assertEquals("Eh, saya sudah makan.", SpokenCleanup.clean("Eh, saya sudah makan.", "id"))
        assertEquals("Saya tidak mau kopi, tapi teh.", SpokenCleanup.clean("Saya tidak mau kopi, tapi teh.", "id"))
        assertEquals("Bukan kopi, tapi teh.", SpokenCleanup.clean("Bukan kopi, tapi teh.", "id"))
    }
}

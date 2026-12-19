package com.anywaa.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AnywaaDictionaryTest {

    @Test
    fun suggestWords_completesAnywaaPrefixesWithDiacritics() {
        val dict = AnywaaDictionary()
        val suggestions = dict.suggestWords(currentPrefix = "ny", maxResults = 3).map { it.word }
        assertTrue(suggestions.contains("nyilaal"))
    }

    @Test
    fun findAutoCorrectCandidate_restoresAnywaaDiacriticsAndSlashedO() {
        val dict = AnywaaDictionary()
        assertEquals("määthö", dict.findAutoCorrectCandidate("maatho"))
        assertEquals("Määthö", dict.findAutoCorrectCandidate("Maatho"))
        assertEquals("ngøm", dict.findAutoCorrectCandidate("ngom"))
        assertEquals("bëët", dict.findAutoCorrectCandidate("beet"))
        assertNull(dict.findAutoCorrectCandidate("määthö"))
    }

    @Test
    fun suggestWords_predictsNextLikelyWordFromPreviousWord() {
        val dict = AnywaaDictionary()
        val afterDha = dict.suggestWords(currentPrefix = "", previousWord = "Dha", maxResults = 3)
            .map { it.word }
        assertEquals("Anywaa", afterDha.first())

        val afterMaatho = dict.suggestWords(currentPrefix = "", previousWord = "määthö", maxResults = 3)
            .map { it.word }
        assertTrue(afterMaatho.contains("jï"))
    }

    @Test
    fun recordUserWord_learnsNextWordPatternsFromUserInput() {
        val dict = AnywaaDictionary()
        repeat(3) {
            dict.recordUserWord(word = "pääc", previousWord = "nyilaal")
        }
        val predicted = dict.suggestWords(currentPrefix = "", previousWord = "nyilaal", maxResults = 3)
            .map { it.word }
        assertEquals("pääc", predicted.first())
    }

    @Test
    fun userWordsBecomePrefixSuggestionsAndLearnNextWordInAnywaa() {
        val dict = AnywaaDictionary()

        dict.recordUserWord(
            word = "akïëc",
            previousWord = "Dha",
            language = KeyboardLanguage.ANYWAA
        )

        assertTrue(dict.suggest("ak", KeyboardLanguage.ANYWAA).contains("akïëc"))
        assertEquals(
            "akïëc",
            dict.suggestWords("", "Dha", KeyboardLanguage.ANYWAA).first().word
        )
    }

    @Test
    fun bundledEnglishAndAmharicWordsAreSuggestedFromPrefixes() {
        val dict = AnywaaDictionary()

        assertTrue(dict.suggest("hel", KeyboardLanguage.ENGLISH).contains("hello"))
        assertTrue(dict.suggest("ሰ", KeyboardLanguage.AMHARIC).contains("ሰላም"))
    }

    @Test
    fun amharicOrdersIncludeRegularAndLabializedSeries() {
        assertEquals(
            listOf("ሀ", "ሁ", "ሂ", "ሃ", "ሄ", "ህ", "ሆ"),
            KeyboardLayouts.getAmharicSevenOrders("ሀ")
        )
        assertEquals(
            listOf("ቈ", "ቊ", "ቋ", "ቌ", "ቍ"),
            KeyboardLayouts.getAmharicSevenOrders("ቈ")
        )
    }
}

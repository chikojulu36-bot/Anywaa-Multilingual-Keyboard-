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
}

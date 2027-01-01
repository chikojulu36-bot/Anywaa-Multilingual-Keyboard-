
package com.anywaa.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardLayoutsTest {

    @Test
    fun anywaaLayout_containsAllRequiredLettersAndDigraphs() {
        val expected = listOf(
            "a", "ä", "b", "c", "d", "dh", "e", "ë", "g",
            "i", "ï", "j", "k", "l", "m", "n", "ng", "nh", "ny",
            "o", "ö", "ø", "p", "r", "t", "th", "u", "w", "y"
        )

        val rows = KeyboardLayouts.getRows(
            language = KeyboardLanguage.ANYWAA,
            layer = KeyboardLayer.LETTERS,
            amharicPageTwo = false,
            enterLabel = "↵"
        )

        val keys = rows.flatten().map { it.primary }.toSet()

        for (letter in expected) {
            assertTrue(
                "Missing Anywaa key: $letter",
                keys.contains(letter)
            )
        }
    }

    @Test
    fun anywaaDigraphs_capitalizeCorrectlyForShiftAndCapsLock() {
        val rows = KeyboardLayouts.getRows(
            language = KeyboardLanguage.ANYWAA,
            layer = KeyboardLayer.LETTERS,
            amharicPageTwo = false,
            enterLabel = "↵"
        )

        val dhKey = rows.flatten().first { it.primary == "dh" }

        assertEquals("dh", dhKey.resolveText(ShiftState.OFF))
        assertEquals("Dh", dhKey.resolveText(ShiftState.ON))
        assertEquals("DH", dhKey.resolveText(ShiftState.CAPS_LOCK))

        val slashedOKey = rows.flatten().first { it.primary == "ø" }

        assertEquals("ø", slashedOKey.resolveText(ShiftState.OFF))
        assertEquals("Ø", slashedOKey.resolveText(ShiftState.ON))
        assertEquals("Ø", slashedOKey.resolveText(ShiftState.CAPS_LOCK))
    }

    @Test
    fun amharicFidelOrders_containSevenPlusForms() {
        assertTrue(
            (KeyboardLayouts.amharicFidelOrders["ለ"]?.size ?: 0) >= 7
        )

        assertTrue(
            (KeyboardLayouts.amharicFidelOrders["አ"]?.size ?: 0) >= 7
        )
    }

    @Test
    fun unicodeNormalization_composesAnywaaDiacriticsToNfc() {
        val decomposed = "a\u0308 e\u0308 i\u0308 o\u0308 \u00f8 dh"

        val normalized =
            AnywaaInputMethodService.normalizeUnicodeForAndroid(decomposed)

        assertEquals("ä ë ï ö ø dh", normalized)
    }

    @Test
    fun anywaaLayout_usesPermanentNumberRowAndQwertyArrangement() {
        val rows = KeyboardLayouts.getRows(
            language = KeyboardLanguage.ANYWAA,
            layer = KeyboardLayer.LETTERS,
            amharicPageTwo = false,
            enterLabel = "↵"
        )

        // Permanent number row
        assertEquals(
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
            rows[0].map { it.primary }
        )

        // First Anywaa letter row
        assertEquals(
            listOf("w", "e", "r", "t", "y", "u", "i", "o", "p"),
            rows[2].map { it.primary }
        )

        // Second Anywaa letter row
        // Apostrophe and hyphen are intentionally removed.
        assertEquals(
            listOf("a", "d", "g", "j", "k", "l"),
            rows[3].map { it.primary }
        )

        // Third Anywaa letter row
        // Shift and Backspace are not counted as character keys.
        assertEquals(
            listOf("c", "b", "n", "m"),
            rows[4]
                .filter { it.type == KeyType.CHARACTER }
                .map { it.primary }
        )
    }
}

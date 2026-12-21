
package com.anywaa.keyboard

object KeyboardLayouts {

    val amharicFidelOrders: Map<String, List<String>> = mapOf(
        "ሀ" to listOf("ሀ", "ሁ", "ሂ", "ሃ", "ሄ", "ህ", "ሆ"),
        "ለ" to listOf("ለ", "ሉ", "ሊ", "ላ", "ሌ", "ል", "ሎ", "ሏ"),
        "ሐ" to listOf("ሐ", "ሑ", "ሒ", "ሓ", "ሔ", "ሕ", "ሖ", "ሗ"),
        "መ" to listOf("መ", "ሙ", "ሚ", "ማ", "ሜ", "ም", "ሞ", "ሟ"),
        "ሠ" to listOf("ሠ", "ሡ", "ሢ", "ሣ", "ሤ", "ሥ", "ሦ", "ሧ"),
        "ረ" to listOf("ረ", "ሩ", "ሪ", "ራ", "ሬ", "ር", "ሮ", "ሯ"),
        "ሰ" to listOf("ሰ", "ሱ", "ሲ", "ሳ", "ሴ", "ስ", "ሶ", "ሷ"),
        "ሸ" to listOf("ሸ", "ሹ", "ሺ", "ሻ", "ሼ", "ሽ", "ሾ", "ሿ"),
        "ቀ" to listOf("ቀ", "ቁ", "ቂ", "ቃ", "ቄ", "ቅ", "ቆ", "ቈ", "ቋ"),
        "በ" to listOf("በ", "ቡ", "ቢ", "ባ", "ቤ", "ብ", "ቦ", "ቧ"),
        "ቨ" to listOf("ቨ", "ቩ", "ቪ", "ቫ", "ቬ", "ቭ", "ቮ", "ቯ"),
        "ተ" to listOf("ተ", "ቱ", "ቲ", "ታ", "ቴ", "ት", "ቶ", "ቷ"),
        "ቸ" to listOf("ቸ", "ቹ", "ቺ", "ቻ", "ቼ", "ች", "ቾ", "ቿ"),
        "ኀ" to listOf("ኀ", "ኁ", "ኂ", "ኃ", "ኄ", "ኅ", "ኆ", "ኈ"),
        "ነ" to listOf("ነ", "ኑ", "ኒ", "ና", "ኔ", "ን", "ኖ", "ኗ"),
        "ኘ" to listOf("ኘ", "ኙ", "ኚ", "ኛ", "ኜ", "ኝ", "ኞ", "ኟ"),
        "አ" to listOf("አ", "ኡ", "ኢ", "ኣ", "ኤ", "እ", "ኦ", "ኧ"),
        "ከ" to listOf("ከ", "ኩ", "ኪ", "ካ", "ኬ", "ክ", "ኮ", "ኰ", "ኳ"),
        "ኸ" to listOf("ኸ", "ኹ", "ኺ", "ኻ", "ኼ", "ኽ", "ኾ"),
        "ወ" to listOf("ወ", "ዉ", "ዊ", "ዋ", "ዌ", "ው", "ዎ"),
        "ዐ" to listOf("ዐ", "ዑ", "ዒ", "ዓ", "ዔ", "ዕ", "ዖ"),
        "ዘ" to listOf("ዘ", "ዙ", "ዚ", "ዛ", "ዜ", "ዝ", "ዞ", "ዟ"),
        "ዠ" to listOf("ዠ", "ዡ", "ዢ", "ዣ", "ዤ", "ዥ", "ዦ", "ዧ"),
        "የ" to listOf("የ", "ዩ", "ዪ", "ያ", "ዬ", "ይ", "ዮ"),
        "ደ" to listOf("ደ", "ዱ", "ዲ", "ዳ", "ዴ", "ድ", "ዶ", "ዷ"),
        "ጀ" to listOf("ጀ", "ጁ", "ጂ", "ጃ", "ጄ", "ጅ", "ጆ", "ጇ"),
        "ገ" to listOf("ገ", "ጉ", "ጊ", "ጋ", "ጌ", "ግ", "ጎ", "ጐ", "ጓ"),
        "ጠ" to listOf("ጠ", "ጡ", "ጢ", "ጣ", "ጤ", "ጥ", "ጦ", "ጧ"),
        "ጨ" to listOf("ጨ", "ጩ", "ጪ", "ጫ", "ጬ", "ጭ", "ጮ", "ጯ"),
        "ጰ" to listOf("ጰ", "ጱ", "ጲ", "ጳ", "ጴ", "ጵ", "ጶ", "ጷ"),
        "ጸ" to listOf("ጸ", "ጹ", "ጺ", "ጻ", "ጼ", "ጽ", "ጾ", "ጿ"),
        "ፀ" to listOf("ፀ", "ፁ", "ፂ", "ፃ", "ፄ", "ፅ", "ፆ"),
        "ፈ" to listOf("ፈ", "ፉ", "ፊ", "ፋ", "ፌ", "ፍ", "ፎ", "ፏ"),
        "ፐ" to listOf("ፐ", "ፑ", "ፒ", "ፓ", "ፔ", "ፕ", "ፖ", "ፗ")
    )

    fun getAmharicSevenOrders(base: String): List<String> =
        amharicFidelOrders[base] ?: when (base) {
            "ቈ" -> listOf("ቈ", "ቊ", "ቋ", "ቌ", "ቍ")
            "ኰ" -> listOf("ኰ", "ኲ", "ኳ", "ኴ", "ኵ")
            "ጐ" -> listOf("ጐ", "ጒ", "ጓ", "ጔ", "ጕ")
            else -> listOf(base)
        }

    private fun numberRow(): List<KeySpec> =
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
            .map { KeySpec(it, it, it) }

    fun getRows(
        language: KeyboardLanguage,
        layer: KeyboardLayer,
        amharicPageTwo: Boolean,
        enterLabel: String
    ): List<List<KeySpec>> {

        return when (layer) {
            KeyboardLayer.SYMBOLS_1 ->
                symbolsPageOne(language, enterLabel)

            KeyboardLayer.SYMBOLS_2 ->
                symbolsPageTwo(language, enterLabel)

            KeyboardLayer.LETTERS -> {
                val rows = when (language) {
                    KeyboardLanguage.ANYWAA -> anywaaRows(enterLabel)
                    KeyboardLanguage.ENGLISH -> englishRows(enterLabel)
                    KeyboardLanguage.AMHARIC ->
                        amharicRows(amharicPageTwo, enterLabel)
                }

                listOf(numberRow()) + rows
            }
        }
    }

    private fun anywaaRows(enterLabel: String): List<List<KeySpec>> {

        val row1 = listOf(
            KeySpec("ä", "Ä", "Ä", type = KeyType.SPECIAL_ANYWAA,
                longPressOptions = listOf("ä", "Ä", "á", "à", "â")),
            KeySpec("ë", "Ë", "Ë", type = KeyType.SPECIAL_ANYWAA,
                longPressOptions = listOf("ë", "Ë", "é", "è", "ê")),
            KeySpec("ï", "Ï", "Ï", type = KeyType.SPECIAL_ANYWAA,
                longPressOptions = listOf("ï", "Ï", "í", "ì", "î")),
            KeySpec("ö", "Ö", "Ö", type = KeyType.SPECIAL_ANYWAA,
                longPressOptions = listOf("ö", "Ö", "ó", "ò", "ô")),
            KeySpec("ø", "Ø", "Ø", type = KeyType.SPECIAL_ANYWAA,
                longPressOptions = listOf("ø", "Ø", "ö", "Ö")),
            KeySpec("dh", "Dh", "DH", type = KeyType.SPECIAL_ANYWAA,
                longPressOptions = listOf("dh", "Dh", "DH")),
            KeySpec("th", "Th", "TH", type = KeyType.SPECIAL_ANYWAA,
                longPressOptions = listOf("th", "Th", "TH")),
            KeySpec("ny", "Ny", "NY", type = KeyType.SPECIAL_ANYWAA,
                longPressOptions = listOf("ny", "Ny", "NY")),
            KeySpec("nh", "Nh", "NH", type = KeyType.SPECIAL_ANYWAA,
                longPressOptions = listOf("nh", "Nh", "NH")),
            KeySpec("ng", "Ng", "NG", type = KeyType.SPECIAL_ANYWAA,
                longPressOptions = listOf("ŋ", "Ŋ", "ng", "Ng", "NG"),
                longPressHint = "ŋ")
        )

        val row2 = listOf(
            KeySpec("w", "W", "W", longPressOptions = listOf("v", "V"), longPressHint = "v"),
            KeySpec("e", "E", "E", longPressOptions = listOf("ë", "Ë", "é", "è", "ê"), longPressHint = "ë"),
            KeySpec("r", "R", "R"),
            KeySpec("t", "T", "T", longPressOptions = listOf("th", "Th", "TH"), longPressHint = "th"),
            KeySpec("y", "Y", "Y"),
            KeySpec("u", "U", "U", longPressOptions = listOf("ü", "ú", "ù", "û"), longPressHint = "ü"),
            KeySpec("i", "I", "I", longPressOptions = listOf("ï", "Ï", "í", "ì", "î"), longPressHint = "ï"),
            KeySpec("o", "O", "O", longPressOptions = listOf("ö", "ø", "Ö", "Ø", "ó", "ò"), longPressHint = "ö"),
            KeySpec("p", "P", "P")
        )

        val row3 = listOf(
            KeySpec("a", "A", "A", longPressOptions = listOf("ä", "Ä", "á", "à", "@"), longPressHint = "ä"),
            KeySpec("d", "D", "D", longPressOptions = listOf("dh", "Dh", "DH"), longPressHint = "dh"),
            KeySpec("g", "G", "G", longPressOptions = listOf("ng", "ŋ", "Ng", "NG"), longPressHint = "ng"),
            KeySpec("j", "J", "J", longPressOptions = listOf("z", "Z"), longPressHint = "z"),
            KeySpec("k", "K", "K", longPressOptions = listOf("q", "Q"), longPressHint = "q"),
            KeySpec("l", "L", "L"),
            KeySpec("'", "'", "'", longPressOptions = listOf("\"", "ʼ", "‘", "’"), longPressHint = "\""),
            KeySpec("-", "-", "-", longPressOptions = listOf("_", "–", "—", "/"), longPressHint = "_")
        )

        val row4 = listOf(
            KeySpec("", labelOverride = "⇧", type = KeyType.SHIFT, weight = 1.55f),
            KeySpec("c", "C", "C", weight = 1.15f,
                longPressOptions = listOf("x", "X", "ç"), longPressHint = "x"),
            KeySpec("b", "B", "B", weight = 1.15f),
            KeySpec("n", "N", "N", weight = 1.15f,
                longPressOptions = listOf("ny", "nh", "ng", "ŋ", "Ny", "Nh", "Ng"), longPressHint = "ny"),
            KeySpec("m", "M", "M", weight = 1.15f),
            KeySpec("", labelOverride = "⌫", type = KeyType.BACKSPACE, weight = 1.55f)
        )

        return listOf(
            row1,
            row2,
            row3,
            row4,
            bottomRow(KeyboardLanguage.ANYWAA.spaceLabel, ",", ".", enterLabel)
        )
    }

    private fun englishRows(enterLabel: String): List<List<KeySpec>> {

        val row1 = listOf(
            KeySpec("q", "Q", "Q"),
            KeySpec("w", "W", "W"),
            KeySpec("e", "E", "E", longPressOptions = listOf("ë", "é", "è", "ê", "ē"), longPressHint = "é"),
            KeySpec("r", "R", "R"),
            KeySpec("t", "T", "T"),
            KeySpec("y", "Y", "Y"),
            KeySpec("u", "U", "U", longPressOptions = listOf("ü", "ú", "ù", "û", "ū"), longPressHint = "ü"),
            KeySpec("i", "I", "I", longPressOptions = listOf("ï", "í", "ì", "î", "ī"), longPressHint = "í"),
            KeySpec("o", "O", "O", longPressOptions = listOf("ö", "ó", "ò", "ô", "ø"), longPressHint = "ó"),
            KeySpec("p", "P", "P")
        )

        val row2 = listOf(
            KeySpec("a", "A", "A", longPressOptions = listOf("ä", "á", "à", "â", "@"), longPressHint = "á"),
            KeySpec("s", "S", "S", longPressOptions = listOf("\$", "ß", "š"), longPressHint = "\$"),
            KeySpec("d", "D", "D"),
            KeySpec("f", "F", "F"),
            KeySpec("g", "G", "G"),
            KeySpec("h", "H", "H"),
            KeySpec("j", "J", "J"),
            KeySpec("k", "K", "K"),
            KeySpec("l", "L", "L")
        )

        val row3 = listOf(
            KeySpec("", labelOverride = "⇧", type = KeyType.SHIFT, weight = 1.4f),
            KeySpec("z", "Z", "Z"),
            KeySpec("x", "X", "X"),
            KeySpec("c", "C", "C", longPressOptions = listOf("ç", "č"), longPressHint = "ç"),
            KeySpec("v", "V", "V"),
            KeySpec("b", "B", "B"),
            KeySpec("n", "N", "N", longPressOptions = listOf("ñ", "ŋ"), longPressHint = "ñ"),
            KeySpec("m", "M", "M"),
            KeySpec("", labelOverride = "⌫", type = KeyType.BACKSPACE, weight = 1.4f)
        )

        return listOf(
            row1,
            row2,
            row3,
            bottomRow(KeyboardLanguage.ENGLISH.spaceLabel, ",", ".", enterLabel)
        )
    }

    private fun amharicRows(
        pageTwo: Boolean,
        enterLabel: String
    ): List<List<KeySpec>> {

        val pageOneBases = listOf(
            "ሀ", "ለ", "መ", "ሰ", "ረ", "ሸ",
            "ቀ", "በ", "ተ", "ቸ", "ነ", "ኘ",
            "አ", "ከ", "ወ", "ዘ", "የ"
        )

        // Six characters moved to the fourth Amharic row.
        val restoredRowFour = listOf(
            "ደ", "ጀ", "ገ", "ጠ", "ፈ", "ፐ"
        )

        val pageTwoRemainingBases = listOf(
            "ሐ", "ሠ", "ቨ", "ኀ", "ኸ", "ዐ",
            "ዠ", "ጨ", "ጰ", "ጸ", "ፀ"
        )

        val bases = if (pageTwo) {
            pageTwoRemainingBases
        } else {
            pageOneBases
        }

        fun makeKey(base: String): KeySpec =
            KeySpec(
                base,
                base,
                base,
                longPressOptions = getAmharicSevenOrders(base)
            )

        val row1 = bases.take(if (pageTwo) 6 else 9).map(::makeKey)

        val row2 = bases.drop(if (pageTwo) 6 else 9).map(::makeKey)

        // No shift key and no unwanted ። key.
        val pageToggle = KeySpec(
            "",
            labelOverride = if (pageTwo) "◀" else "▶",
            type = KeyType.AMHARIC_PAGE_TOGGLE
        )

        val row3 = listOf(
            pageToggle,
            makeKey("፡"),
            makeKey("፣"),
            makeKey("፤"),
            makeKey("፥"),
            makeKey("፦"),
            KeySpec("", labelOverride = "⌫", type = KeyType.BACKSPACE)
        )

        // Restored fourth row.
        val row4 = restoredRowFour.map(::makeKey)

        return listOf(
            row1,
            row2,
            row3,
            row4,
            bottomRow(
                KeyboardLanguage.AMHARIC.spaceLabel,
                "፣",
                "።",
                enterLabel
            )
        )
    }

    private fun symbolsPageOne(
        language: KeyboardLanguage,
        enterLabel: String
    ): List<List<KeySpec>> {

        val row1 = listOf(
            "1", "2", "3", "4", "5", "6", "7", "8", "9", "0"
        ).map { KeySpec(it, it, it) }

        val row2 = listOf(
            "@", "#", "\$", "%", "&", "-", "+", "(", ")", "/"
        ).map { KeySpec(it, it, it) }

        val row3 = listOf(
            "*", "\"", "'", ":", ";", "!", "?", "=", "_"
        ).map { KeySpec(it, it, it) }

        // Page switch and wider backspace only.
        val row4 = listOf(
            KeySpec(
                "",
                labelOverride = "=\\<",
                type = KeyType.SHIFT,
                weight = 2.0f
            ),
            KeySpec(
                "",
                labelOverride = "⌫",
                type = KeyType.BACKSPACE,
                weight = 1.5f
            )
        )

        return listOf(
            row1,
            row2,
            row3,
            row4,
            bottomRow(language.spaceLabel, ",", ".", enterLabel, symbolsMode = true)
        )
    }

    private fun symbolsPageTwo(
        language: KeyboardLanguage,
        enterLabel: String
    ): List<List<KeySpec>> {

        val row1 = listOf(
            "~", "`", "|", "•", "√", "π", "÷", "×", "¶", "∆"
        ).map { KeySpec(it, it, it) }

        val row2 = listOf(
            "£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\"
        ).map { KeySpec(it, it, it) }

        val row3 = listOf(
            "[", "]", "<", ">", "©", "®", "™", "✓", "∞"
        ).map { KeySpec(it, it, it) }

        // Return to the first symbols page.
        val row4 = listOf(
            KeySpec(
                "",
                labelOverride = "123",
                type = KeyType.SHIFT,
                weight = 2.0f
            ),
            KeySpec(
                "",
                labelOverride = "⌫",
                type = KeyType.BACKSPACE,
                weight = 1.5f
            )
        )

        return listOf(
            row1,
            row2,
            row3,
            row4,
            bottomRow(language.spaceLabel, ",", ".", enterLabel, symbolsMode = true)
        )
    }

    private fun bottomRow(
        spaceLabel: String,
        leftPunct: String,
        rightPunct: String,
        enterLabel: String,
        symbolsMode: Boolean = false
    ): List<KeySpec> {

        return listOf(
            KeySpec(
                "",
                labelOverride = if (symbolsMode) "ABC" else "#+=",
                type = KeyType.SYMBOLS_TOGGLE,
                weight = 1.35f
            ),
            KeySpec(leftPunct, leftPunct, leftPunct),
            KeySpec(
                "",
                labelOverride = "🌐",
                type = KeyType.LANGUAGE_SWITCH,
                weight = 1.15f
            ),
            KeySpec(
                " ",
                labelOverride = spaceLabel,
                type = KeyType.SPACE,
                weight = 4.0f
            ),
            KeySpec(rightPunct, rightPunct, rightPunct),
            KeySpec(
                "",
                labelOverride = enterLabel,
                type = KeyType.ENTER,
                weight = 1.5f
            )
        )
    }
}

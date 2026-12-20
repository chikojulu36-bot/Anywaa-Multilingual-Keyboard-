
package com.anywaa.keyboard

object KeyboardLayouts {

    /**
     * Full Amharic (Ethiopic Fidel) 7-order map plus labialized forms.
     */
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

    // Permanent compact number row for all three languages.
    private fun numberRow(): List<KeySpec> =
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map {
            KeySpec(it, it, it)
        }

    fun getRows(
        language: KeyboardLanguage,
        layer: KeyboardLayer,
        amharicPageTwo: Boolean,
        enterLabel: String
    ): List<List<KeySpec>> {
        return when (layer) {
            KeyboardLayer.SYMBOLS_1 -> symbolsPageOne(language, enterLabel)
            KeyboardLayer.SYMBOLS_2 -> symbolsPageTwo(language, enterLabel)
            KeyboardLayer.LETTERS -> {
                val letterRows = when (language) {
                    KeyboardLanguage.ANYWAA -> anywaaRows(enterLabel)
                    KeyboardLanguage.ENGLISH -> englishRows(enterLabel)
                    KeyboardLanguage.AMHARIC -> amharicRows(amharicPageTwo, enterLabel)
                }
                listOf(numberRow()) + letterRows
            }
        }
    }

    private fun anywaaRows(enterLabel: String): List<List<KeySpec>> {
        val row1Special = listOf(
            KeySpec("ä", "Ä", "Ä", type = KeyType.SPECIAL_ANYWAA, longPressOptions = listOf("ä", "Ä", "á", "à", "â")),
            KeySpec("ë", "Ë", "Ë", type = KeyType.SPECIAL_ANYWAA, longPressOptions = listOf("ë", "Ë", "é", "è", "ê")),
            KeySpec("ï", "Ï", "Ï", type = KeyType.SPECIAL_ANYWAA, longPressOptions = listOf("ï", "Ï", "í", "ì", "î")),
            KeySpec("ö", "Ö", "Ö", type = KeyType.SPECIAL_ANYWAA, longPressOptions = listOf("ö", "Ö", "ó", "ò", "ô")),
            KeySpec("ø", "Ø", "Ø", type = KeyType.SPECIAL_ANYWAA, longPressOptions = listOf("ø", "Ø", "ö", "Ö")),
            KeySpec("dh", "Dh", "DH", type = KeyType.SPECIAL_ANYWAA, longPressOptions = listOf("dh", "Dh", "DH")),
            KeySpec("th", "Th", "TH", type = KeyType.SPECIAL_ANYWAA, longPressOptions = listOf("th", "Th", "TH")),
            KeySpec("ny", "Ny", "NY", type = KeyType.SPECIAL_ANYWAA, longPressOptions = listOf("ny", "Ny", "NY")),
            KeySpec("nh", "Nh", "NH", type = KeyType.SPECIAL_ANYWAA, longPressOptions = listOf("nh", "Nh", "NH")),
            KeySpec("ng", "Ng", "NG", type = KeyType.SPECIAL_ANYWAA, longPressOptions = listOf("ng", "Ng", "NG", "ŋ"))
        )

        val row2 = listOf(
            KeySpec("w", "W", "W", longPressOptions = listOf("1", "w", "W"), longPressHint = "1"),
            KeySpec("e", "E", "E", longPressOptions = listOf("ë", "Ë", "2", "é", "è"), longPressHint = "ë"),
            KeySpec("r", "R", "R", longPressOptions = listOf("3", "r", "R"), longPressHint = "3"),
            KeySpec("t", "T", "T", longPressOptions = listOf("th", "Th", "4"), longPressHint = "th"),
            KeySpec("y", "Y", "Y", longPressOptions = listOf("5", "y", "Y"), longPressHint = "5"),
            KeySpec("u", "U", "U", longPressOptions = listOf("6", "ü", "ú", "ù"), longPressHint = "6"),
            KeySpec("i", "I", "I", longPressOptions = listOf("ï", "Ï", "7", "í", "ì"), longPressHint = "ï"),
            KeySpec("o", "O", "O", longPressOptions = listOf("ö", "ø", "Ö", "Ø", "8", "ó", "ò"), longPressHint = "ö"),
            KeySpec("p", "P", "P", longPressOptions = listOf("9", "0", "p", "P"), longPressHint = "9")
        )

        val row3 = listOf(
            KeySpec("a", "A", "A", longPressOptions = listOf("ä", "Ä", "á", "à", "@"), longPressHint = "ä"),
            KeySpec("d", "D", "D", longPressOptions = listOf("dh", "Dh", "DH"), longPressHint = "dh"),
            KeySpec("g", "G", "G", longPressOptions = listOf("ng", "Ng", "NG"), longPressHint = "ng"),
            KeySpec("j", "J", "J", longPressOptions = listOf("j", "J")),
            KeySpec("k", "K", "K", longPressOptions = listOf("k", "K")),
            KeySpec("l", "L", "L", longPressOptions = listOf("l", "L")),
            KeySpec("'", "'", "'", longPressOptions = listOf("'", "\"", "ʼ"), longPressHint = "\""),
            KeySpec("-", "-", "-", longPressOptions = listOf("-", "–", "_"), longPressHint = "_")
        )

        val row4 = listOf(
            KeySpec("", labelOverride = "⇧", type = KeyType.SHIFT, weight = 1.55f),
            KeySpec("c", "C", "C", weight = 1.15f, longPressOptions = listOf("c", "C", "ç")),
            KeySpec("b", "B", "B", weight = 1.15f, longPressOptions = listOf("b", "B")),
            KeySpec("n", "N", "N", weight = 1.15f, longPressOptions = listOf("ny", "nh", "ng", "Ny", "Nh", "Ng"), longPressHint = "ny"),
            KeySpec("m", "M", "M", weight = 1.15f, longPressOptions = listOf("m", "M")),
            KeySpec("", labelOverride = "⌫", type = KeyType.BACKSPACE, weight = 1.55f)
        )

        val row5 = bottomRow(
            spaceLabel = KeyboardLanguage.ANYWAA.spaceLabel,
            leftPunct = ",",
            rightPunct = ".",
            enterLabel = enterLabel
        )

        return listOf(row1Special, row2, row3, row4, row5)
    }

    private fun englishRows(enterLabel: String): List<List<KeySpec>> {
        val row1 = listOf(
            KeySpec("q", "Q", "Q", longPressOptions = listOf("1"), longPressHint = "1"),
            KeySpec("w", "W", "W", longPressOptions = listOf("2"), longPressHint = "2"),
            KeySpec("e", "E", "E", longPressOptions = listOf("3", "ë", "é", "è"), longPressHint = "3"),
            KeySpec("r", "R", "R", longPressOptions = listOf("4"), longPressHint = "4"),
            KeySpec("t", "T", "T", longPressOptions = listOf("5"), longPressHint = "5"),
            KeySpec("y", "Y", "Y", longPressOptions = listOf("6"), longPressHint = "6"),
            KeySpec("u", "U", "U", longPressOptions = listOf("7", "ü", "ú"), longPressHint = "7"),
            KeySpec("i", "I", "I", longPressOptions = listOf("8", "ï", "í"), longPressHint = "8"),
            KeySpec("o", "O", "O", longPressOptions = listOf("9", "ö", "ó"), longPressHint = "9"),
            KeySpec("p", "P", "P", longPressOptions = listOf("0"), longPressHint = "0")
        )

        val row2 = listOf(
            KeySpec("a", "A", "A", longPressOptions = listOf("ä", "á", "à", "@")),
            KeySpec("s", "S", "S", longPressOptions = listOf("$", "ß")),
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
            KeySpec("c", "C", "C", longPressOptions = listOf("ç")),
            KeySpec("v", "V", "V"),
            KeySpec("b", "B", "B"),
            KeySpec("n", "N", "N", longPressOptions = listOf("ñ")),
            KeySpec("m", "M", "M"),
            KeySpec("", labelOverride = "⌫", type = KeyType.BACKSPACE, weight = 1.4f)
        )

        val row4 = bottomRow(
            spaceLabel = KeyboardLanguage.ENGLISH.spaceLabel,
            leftPunct = ",",
            rightPunct = ".",
            enterLabel = enterLabel
        )

        return listOf(row1, row2, row3, row4)
    }

    private fun amharicRows(pageTwo: Boolean, enterLabel: String): List<List<KeySpec>> {
        if (!pageTwo) {
            val row1 = listOf("ሀ", "ለ", "መ", "ሰ", "ረ", "ሸ", "ቀ", "በ", "ተ").map { base ->
                KeySpec(base, base, base, longPressOptions = amharicFidelOrders[base].orEmpty())
            }
            val row2 = listOf("ቸ", "ነ", "ኘ", "አ", "ከ", "ወ", "ዘ", "የ").map { base ->
                KeySpec(base, base, base, longPressOptions = amharicFidelOrders[base].orEmpty())
            }
            val row3 = listOf(
                KeySpec("", labelOverride = "ገጽ 2", type = KeyType.AMHARIC_PAGE_TOGGLE, weight = 1.4f),
                KeySpec("ደ", "ደ", "ደ", longPressOptions = amharicFidelOrders["ደ"].orEmpty()),
                KeySpec("ጀ", "ጀ", "ጀ", longPressOptions = amharicFidelOrders["ጀ"].orEmpty()),
                KeySpec("ገ", "ገ", "ገ", longPressOptions = amharicFidelOrders["ገ"].orEmpty()),
                KeySpec("ጠ", "ጠ", "ጠ", longPressOptions = amharicFidelOrders["ጠ"].orEmpty()),
                KeySpec("ፈ", "ፈ", "ፈ", longPressOptions = amharicFidelOrders["ፈ"].orEmpty()),
                KeySpec("ፐ", "ፐ", "ፐ", longPressOptions = amharicFidelOrders["ፐ"].orEmpty()),
                KeySpec("", labelOverride = "⌫", type = KeyType.BACKSPACE, weight = 1.4f)
            )
            val row4 = bottomRow(
                spaceLabel = KeyboardLanguage.AMHARIC.spaceLabel,
                leftPunct = "፡",
                rightPunct = "።",
                enterLabel = enterLabel
            )
            return listOf(row1, row2, row3, row4)
        } else {
            val row1 = listOf("ሐ", "ሠ", "ኀ", "ኸ", "ዐ", "ዠ", "ጨ", "ጰ", "ጸ").map { base ->
                KeySpec(base, base, base, longPressOptions = amharicFidelOrders[base].orEmpty())
            }
            val row2 = listOf(
                KeySpec("ፀ", "ፀ", "ፀ", longPressOptions = amharicFidelOrders["ፀ"].orEmpty()),
                KeySpec("ቨ", "ቨ", "ቨ", longPressOptions = amharicFidelOrders["ቨ"].orEmpty()),
                KeySpec("ቈ", "ቈ", "ቈ", longPressOptions = listOf("ቈ", "ቊ", "ቋ", "ቌ", "ቍ")),
                KeySpec("ኰ", "ኰ", "ኰ", longPressOptions = listOf("ኰ", "ኲ", "ኳ", "ኴ", "ኵ")),
                KeySpec("ጐ", "ጐ", "ጐ", longPressOptions = listOf("ጐ", "ጒ", "ጓ", "ጔ", "ጕ")),
                KeySpec("፣", "፣", "፣"),
                KeySpec("፤", "፤", "፤"),
                KeySpec("፦", "፦", "፦")
            )
            val row3 = listOf(
                KeySpec("", labelOverride = "ገጽ 1", type = KeyType.AMHARIC_PAGE_TOGGLE, weight = 1.4f),
                KeySpec("፥", "፥", "፥"),
                KeySpec("፧", "፧", "፧"),
                KeySpec("፨", "፨", "፨"),
                KeySpec("፩", "፩", "፩", longPressOptions = listOf("፩", "፪", "፫", "፬", "፭")),
                KeySpec("፮", "፮", "፮", longPressOptions = listOf("፮", "፯", "፰", "፱", "፲")),
                KeySpec("?", "?", "?"),
                KeySpec("", labelOverride = "⌫", type = KeyType.BACKSPACE, weight = 1.4f)
            )
            val row4 = bottomRow(
                spaceLabel = KeyboardLanguage.AMHARIC.spaceLabel,
                leftPunct = "፡",
                rightPunct = "።",
                enterLabel = enterLabel
            )
            return listOf(row1, row2, row3, row4)
        }
    }

    private fun symbolsPageOne(language: KeyboardLanguage, enterLabel: String): List<List<KeySpec>> {
        val row1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map {
            KeySpec(it, it, it)
        }
        val row2 = listOf("@", "#", "$", "%", "&", "-", "+", "(", ")", "/").map {
            KeySpec(it, it, it)
        }
        val row3 = listOf(
            KeySpec("", labelOverride = "=\\<", type = KeyType.SHIFT, weight = 1.4f),
            KeySpec("*", "*", "*"),
            KeySpec("\"", "\"", "\""),
            KeySpec("'", "'", "'"),
            KeySpec(":", ":", ":"),
            KeySpec(";", ";", ";"),
            KeySpec("!", "!", "!"),
            KeySpec("?", "?", "?"),
            KeySpec("", labelOverride = "⌫", type = KeyType.BACKSPACE, weight = 1.4f)
        )
        val row4 = bottomRow(
            spaceLabel = language.spaceLabel,
            leftPunct = ",",
            rightPunct = ".",
            enterLabel = enterLabel,
            isSymbols = true
        )
        return listOf(row1, row2, row3, row4)
    }

    private fun symbolsPageTwo(language: KeyboardLanguage, enterLabel: String): List<List<KeySpec>> {
        val row1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "∆").map {
            KeySpec(it, it, it)
        }
        val row2 = listOf("£", "€", "¥", "¢", "^", "°", "=", "{", "}", "\\").map {
            KeySpec(it, it, it)
        }
        val row3 = listOf(
            KeySpec("", labelOverride = "123", type = KeyType.SHIFT, weight = 1.4f),
            KeySpec("_", "_", "_"),
            KeySpec("[", "[", "["),
            KeySpec("]", "]", "]"),
            KeySpec("<", "<", "<"),
            KeySpec(">", ">", ">"),
            KeySpec("«", "«", "«"),
            KeySpec("»", "»", "»"),
            KeySpec("", labelOverride = "⌫", type = KeyType.BACKSPACE, weight = 1.4f)
        )
        val row4 = bottomRow(
            spaceLabel = language.spaceLabel,
            leftPunct = ",",
            rightPunct = ".",
            enterLabel = enterLabel,
            isSymbols = true
        )
        return listOf(row1, row2, row3, row4)
    }

    private fun bottomRow(
        spaceLabel: String,
        leftPunct: String,
        rightPunct: String,
        enterLabel: String,
        isSymbols: Boolean = false
    ): List<KeySpec> {
        return listOf(
            KeySpec(
                primary = "",
                labelOverride = if (isSymbols) "ABC" else "?123",
                type = KeyType.SYMBOLS_TOGGLE,
                weight = 1.35f
            ),
            KeySpec(
                primary = leftPunct,
                shifted = leftPunct,
                capsLock = leftPunct,
                weight = 0.8f,
                longPressOptions = listOf(",", ";", ":", "፡")
            ),
            KeySpec(
                primary = "",
                labelOverride = "🌐",
                type = KeyType.LANGUAGE_SWITCH,
                weight = 1.0f
            ),
            KeySpec(
                primary = " ",
                labelOverride = spaceLabel,
                type = KeyType.SPACE,
                weight = 3.7f
            ),
            KeySpec(
                primary = rightPunct,
                shifted = rightPunct,
                capsLock = rightPunct,
                weight = 0.8f,
                longPressOptions = listOf(".", "?", "!", "…", "።")
            ),
            KeySpec(
                primary = "",
                labelOverride = enterLabel,
                type = KeyType.ENTER,
                weight = 1.45f
            )
        )
    }
}

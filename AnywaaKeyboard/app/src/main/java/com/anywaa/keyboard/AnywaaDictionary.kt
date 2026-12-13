package com.anywaa.keyboard

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

data class AnywaaSuggestion(
    val word: String,
    val isAutoCorrect: Boolean = false
)

data class PersonalWordEntry(
    val word: String,
    val note: String
)

/**
 * Lightweight, 100% on-device Anywaa dictionary and bigram pattern predictor.
 * Supports:
 * 1. Prefix completion for Anywaa words (including ä, ë, ï, ö, ø, dh, th, nh, ng, ny, j).
 * 2. Diacritic-tolerant and edit-distance auto-correction when users type plain ASCII
 *    approximations (e.g., "maatho" -> "määthö", "ngom" -> "ngøm", "beet" -> "bëët").
 * 3. Next-word prediction from curated Anywaa phrases + local user input patterns.
 * 4. On-device personal dictionary persistence synced with assets/anywaa_app_data.json.
 */
class AnywaaDictionary {

    data class WordEntry(
        val word: String,
        val baseRank: Int
    ) {
        val folded: String = foldToPlainLatin(word)
        val normalizedLower: String = normalizeLower(word)
    }

    companion object {
        private const val KEY_USER_DICTIONARY = "personal_dictionary_json"
        private const val KEY_BUNDLE_SEEDED = "bundle_asset_seeded_v1"

        fun normalizeLower(raw: String): String {
            return Normalizer.normalize(raw.trim(), Normalizer.Form.NFC)
                .lowercase(Locale.ROOT)
        }

        fun foldToPlainLatin(raw: String): String {
            val nfc = normalizeLower(raw)
            val sb = StringBuilder(nfc.length)
            for (ch in nfc) {
                when (ch) {
                    'ä' -> sb.append('a')
                    'ë' -> sb.append('e')
                    'ï' -> sb.append('i')
                    'ö', 'ø' -> sb.append('o')
                    else -> sb.append(ch)
                }
            }
            return sb.toString()
        }

        fun levenshteinDistance(a: String, b: String): Int {
            if (a == b) return 0
            if (a.isEmpty()) return b.length
            if (b.isEmpty()) return a.length
            if (abs(a.length - b.length) > 3) return 4

            var prev = IntArray(b.length + 1) { it }
            var curr = IntArray(b.length + 1)

            for (i in 1..a.length) {
                curr[0] = i
                for (j in 1..b.length) {
                    val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                    curr[j] = min(
                        min(curr[j - 1] + 1, prev[j] + 1),
                        prev[j - 1] + cost
                    )
                }
                val tmp = prev
                prev = curr
                curr = tmp
            }
            return prev[b.length]
        }

        val builtInWords: List<String> = listOf(
            "Anywaa", "Dha", "Køø", "Bëëttö", "Määt", "Wëël", "Lïng", "Mana", "Beer",
            "Jøøk", "Nyikang", "Gilo", "Baro", "Akobo", "Alwero", "Gambella", "Piny",
            "Kwaaro", "Nyieya", "Cïëng", "Othoo", "Këël", "Bääng", "Dïïl", "Gøøc",
            "Këëc", "Lëëc", "Mëëc", "Ngaat", "Nhiaal", "Nyïïr", "Thøøth", "Wïïc",
            "Yïïth", "Abïï", "Adøøng", "Agwäät", "Akëël", "Alëëng", "Amääl", "Apäät",
            "Atëëk", "Awäät", "Ayïïm", "Bäät", "Cääng", "Cïïth", "Dääng", "Dhääng",
            "Dhøøk", "Dïïr", "Gäät", "Gïïr", "Jääng", "Jïïr", "Kääl", "Kïïr",
            "Läät", "Lïïr", "Määng", "Mïïr", "Nääng", "Ngäät", "Nhääng", "Nyääng",
            "Päät", "Pïïr", "Räät", "Rïïr", "Täät", "Thääng", "Thïïr", "Wäät", "Yäät"
        )

        val longPressMap: Map<String, List<String>> = mapOf(
            "a" to listOf("ä", "á", "à", "â", "æ"),
            "ä" to listOf("a", "á", "à"),
            "e" to listOf("ë", "é", "è", "ê"),
            "ë" to listOf("e", "é", "è"),
            "i" to listOf("ï", "í", "ì", "î"),
            "ï" to listOf("i", "í", "ì"),
            "o" to listOf("ö", "ø", "ó", "ò", "ô"),
            "ö" to listOf("o", "ø", "ó"),
            "ø" to listOf("o", "ö", "ó"),
            "u" to listOf("ü", "ú", "ù", "û"),
            "d" to listOf("dh", "đ"),
            "dh" to listOf("d", "ð"),
            "t" to listOf("th", "þ"),
            "th" to listOf("t", "þ"),
            "n" to listOf("ng", "nh", "ny", "ñ"),
            "ng" to listOf("n", "nh", "ny"),
            "nh" to listOf("n", "ng", "ny"),
            "ny" to listOf("n", "ng", "nh"),
            "c" to listOf("ç", "č"),
            "s" to listOf("š", "ß"),
            "." to listOf(",", "?", "!", "'", "\"", ":", ";", "-", "/")
        )

        val amharicFamilies: Map<String, List<String>> = linkedMapOf(
            "ሀ" to listOf("ሀ", "ሁ", "ሂ", "ሃ", "ሄ", "ህ", "ሆ"),
            "ለ" to listOf("ለ", "ሉ", "ሊ", "ላ", "ሌ", "ል", "ሎ"),
            "ሐ" to listOf("ሐ", "ሑ", "ሒ", "ሓ", "ሔ", "ሕ", "ሖ"),
            "መ" to listOf("መ", "ሙ", "ሚ", "ማ", "ሜ", "ም", "ሞ"),
            "ሠ" to listOf("ሠ", "ሡ", "ሢ", "ሣ", "ሤ", "ሥ", "ሦ"),
            "ረ" to listOf("ረ", "ሩ", "ሪ", "ራ", "ሬ", "ር", "ሮ"),
            "ሰ" to listOf("ሰ", "ሱ", "ሲ", "ሳ", "ሴ", "ስ", "ሶ"),
            "ሸ" to listOf("ሸ", "ሹ", "ሺ", "ሻ", "ሼ", "ሽ", "ሾ"),
            "ቀ" to listOf("ቀ", "ቁ", "ቂ", "ቃ", "ቄ", "ቅ", "ቆ"),
            "በ" to listOf("በ", "ቡ", "ቢ", "ባ", "ቤ", "ብ", "ቦ"),
            "ቨ" to listOf("ቨ", "ቩ", "ቪ", "ቫ", "ቬ", "ቭ", "ቮ"),
            "ተ" to listOf("ተ", "ቱ", "ቲ", "ታ", "ቴ", "ት", "ቶ"),
            "ቸ" to listOf("ቸ", "ቹ", "ቺ", "ቻ", "ቼ", "ች", "ቾ"),
            "ኀ" to listOf("ኀ", "ኁ", "ኂ", "ኃ", "ኄ", "ኅ", "ኆ"),
            "ነ" to listOf("ነ", "ኑ", "ኒ", "ና", "ኔ", "ን", "ኖ"),
            "ኘ" to listOf("ኘ", "ኙ", "ኚ", "ኛ", "ኜ", "ኝ", "ኞ"),
            "አ" to listOf("አ", "ኡ", "ኢ", "ኣ", "ኤ", "እ", "ኦ"),
            "ከ" to listOf("ከ", "ኩ", "ኪ", "ካ", "ኬ", "ክ", "ኮ"),
            "ኸ" to listOf("ኸ", "ኹ", "ኺ", "ኻ", "ኼ", "ኽ", "ኾ"),
            "ወ" to listOf("ወ", "ዉ", "ዊ", "ዋ", "ዌ", "ው", "ዎ"),
            "ዐ" to listOf("ዐ", "ዑ", "ዒ", "ዓ", "ዔ", "ዕ", "ዖ"),
            "ዘ" to listOf("ዘ", "ዙ", "ዚ", "ዛ", "ዜ", "ዝ", "ዞ"),
            "ዠ" to listOf("ዠ", "ዡ", "ዢ", "ዣ", "ዤ", "ዥ", "ዦ"),
            "የ" to listOf("የ", "ዩ", "ዪ", "ያ", "ዬ", "ይ", "ዮ"),
            "ደ" to listOf("ደ", "ዱ", "ዲ", "ዳ", "ዴ", "ድ", "ዶ"),
            "ጀ" to listOf("ጀ", "ጁ", "ጂ", "ጃ", "ጄ", "ጅ", "ጆ"),
            "ገ" to listOf("ገ", "ጉ", "ጊ", "ጋ", "ጌ", "ግ", "ጎ"),
            "ጠ" to listOf("ጠ", "ጡ", "ጢ", "ጣ", "ጤ", "ጥ", "ጦ"),
            "ጨ" to listOf("ጨ", "ጩ", "ጪ", "ጫ", "ጬ", "ጭ", "ጮ"),
            "ጰ" to listOf("ጰ", "ጱ", "ጲ", "ጳ", "ጴ", "ጵ", "ጶ"),
            "ጸ" to listOf("ጸ", "ጹ", "ጺ", "ጻ", "ጼ", "ጽ", "ጾ"),
            "ፀ" to listOf("ፀ", "ፁ", "ፂ", "ፃ", "ፄ", "ፅ", "ፆ"),
            "ፈ" to listOf("ፈ", "ፉ", "ፊ", "ፋ", "ፌ", "ፍ", "ፎ"),
            "ፐ" to listOf("ፐ", "ፑ", "ፒ", "ፓ", "ፔ", "ፕ", "ፖ")
        )

        fun getSuggestions(prefix: String, customWords: List<String> = emptyList()): List<String> {
            val clean = prefix.trim()
            if (clean.isEmpty()) return listOf("Dha Anywaa", "Bëëttö", "Määt")

            val allWords = (customWords + builtInWords).distinctBy { it.lowercase(Locale.ROOT) }
            val matches = allWords.filter { it.startsWith(clean, ignoreCase = true) }
                .sortedWith(compareBy({ !it.equals(clean, ignoreCase = true) }, { it.length }))
                .take(3)
                .map { match ->
                    when {
                        clean.all { it.isUpperCase() } && clean.length > 1 -> match.uppercase(Locale.ROOT)
                        clean.first().isUpperCase() -> match.replaceFirstChar { it.titlecase(Locale.ROOT) }
                        else -> match
                    }
                }

            return matches.ifEmpty { listOf(clean) }
        }

        private val PRIMARY_CORE_WORDS: List<WordEntry> = listOf(
            "määthö", "Dha", "Anywaa", "bëët", "dhano", "nyilaal", "nyïm", "nhiääl",
            "ngøm", "øt", "pï", "cääm", "køø", "jï", "wää", "yï", "yïn", "an",
            "en", "wö", "gï", "mër", "nëën", "kää", "bøøt", "pääc", "cëëng",
            "piny", "tëëng", "dïër", "gøø", "lääm", "mar", "jök", "bä", "nø",
            "dhö", "thö", "ngää", "kï", "tïï", "wël", "kïï", "døø", "bøø",
            "lëë", "rëë", "møø", "pøø", "tøø", "wëë", "nyøø", "nhøø", "dhøø",
            "thøø", "gïï", "jïï", "akïëc", "acïël", "arïëw", "adäk", "angwëën",
            "abïïc", "abïcïël", "abïrïëw", "abïdäk", "abïngwëën", "apä̈r",
            "määc", "bëër", "cwïï", "dïït", "lëëc", "nyïï", "thïï", "ngïï",
            "wïï", "yïï", "rïï", "kïr", "pïï", "øø", "mïï"
        ).mapIndexed { idx, w ->
            WordEntry(word = Normalizer.normalize(w, Normalizer.Form.NFC), baseRank = 100 - idx)
        }

        private val CORE_WORDS: List<WordEntry> = (
            PRIMARY_CORE_WORDS + builtInWords.map { w ->
                WordEntry(word = Normalizer.normalize(w, Normalizer.Form.NFC), baseRank = 10)
            }
        ).distinctBy { it.folded }

        private val NEXT_WORD_PATTERNS: Map<String, List<String>> = mapOf(
            "määthö" to listOf("jï", "bëët", "dhano", "Anywaa"),
            "dha" to listOf("Anywaa", "määthö", "pääc", "mar"),
            "anywaa" to listOf("bëët", "pääc", "køø", "lääm"),
            "an" to listOf("mër", "køø", "nëën", "cääm"),
            "yïn" to listOf("bëët", "køø", "nëën", "mër"),
            "en" to listOf("bëët", "køø", "cääm", "øt"),
            "wö" to listOf("wää", "køø", "bëët", "pääc"),
            "køø" to listOf("bëët", "pï", "cääm", "øt"),
            "wää" to listOf("pääc", "øt", "kää", "cääm"),
            "dhano" to listOf("bëët", "mër", "Anywaa", "pääc"),
            "nyilaal" to listOf("bëët", "køø", "nëën", "cääm"),
            "bëët" to listOf("pääc", "dhano", "määthö", "piny"),
            "jï" to listOf("yïn", "bëët", "Anywaa", "dhano"),
            "mër" to listOf("pääc", "dhano", "Anywaa", "bëët")
        )

        private val DEFAULT_STARTERS = listOf("Määthö", "Dha", "Anywaa")
    }

    private val entriesByFolded = CORE_WORDS.associateBy { it.folded }.toMutableMap()
    private val wordFrequency = mutableMapOf<String, Int>()
    private val bigramCounts = mutableMapOf<String, MutableMap<String, Int>>()
    private val personalEntries = mutableListOf<PersonalWordEntry>()

    /**
     * Loads unified initial settings & personal dictionary entries from assets/anywaa_app_data.json
     * into private SharedPreferences on first run, and merges saved user words into memory.
     */
    fun loadOnDeviceStore(context: Context) {
        val prefs = context.getSharedPreferences(AnywaaInputMethodService.PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_BUNDLE_SEEDED, false)) {
            seedFromBundledAsset(context, prefs)
        }
        reloadPersonalEntries(context)
    }

    private fun seedFromBundledAsset(context: Context, prefs: android.content.SharedPreferences) {
        try {
            val raw = context.assets.open("anywaa_app_data.json").bufferedReader().use { it.readText() }
            val root = JSONObject(raw)
            val editor = prefs.edit()

            val settings = root.optJSONObject("settings")
            if (settings != null) {
                settings.optString("activeLanguage").takeIf { it.isNotBlank() }?.let {
                    editor.putString(AnywaaInputMethodService.KEY_LANGUAGE, it)
                }
                settings.optString("keyboardTheme").takeIf { it.isNotBlank() }?.let {
                    editor.putString(AnywaaInputMethodService.KEY_THEME, it)
                }
                if (settings.has("keyLabelFontSizePx")) {
                    editor.putInt(
                        AnywaaInputMethodService.KEY_FONT_SIZE_SP,
                        settings.optInt("keyLabelFontSizePx", 15).coerceIn(12, 22)
                    )
                }
                if (settings.has("hapticEnabled")) {
                    editor.putBoolean(AnywaaInputMethodService.KEY_HAPTIC, settings.optBoolean("hapticEnabled", true))
                }
                settings.optString("hapticIntensity").takeIf { it.isNotBlank() }?.let {
                    editor.putString(AnywaaInputMethodService.KEY_HAPTIC_INTENSITY, it)
                }
                if (settings.has("clickSoundEnabled")) {
                    editor.putBoolean(AnywaaInputMethodService.KEY_CLICK_SOUND, settings.optBoolean("clickSoundEnabled", true))
                }
            }

            val dictArray = root.optJSONArray("personalDictionary")
            if (dictArray != null) {
                editor.putString(KEY_USER_DICTIONARY, dictArray.toString())
            }
            editor.putBoolean(KEY_BUNDLE_SEEDED, true)
            editor.apply()
        } catch (_: Exception) {
            prefs.edit().putBoolean(KEY_BUNDLE_SEEDED, true).apply()
        }
    }

    fun reloadPersonalEntries(context: Context) {
        val prefs = context.getSharedPreferences(AnywaaInputMethodService.PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_USER_DICTIONARY, "[]") ?: "[]"
        personalEntries.clear()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val word = Normalizer.normalize(obj.optString("word").trim(), Normalizer.Form.NFC)
                val note = obj.optString("note", "Custom word")
                if (word.isNotEmpty()) {
                    personalEntries.add(PersonalWordEntry(word, note))
                    registerCustomTokens(word)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun registerCustomTokens(phrase: String) {
        for (token in phrase.split(Regex("\\s+"))) {
            val clean = Normalizer.normalize(token.trim(), Normalizer.Form.NFC)
            if (clean.length >= 2) {
                entriesByFolded[foldToPlainLatin(clean)] = WordEntry(word = clean, baseRank = 140)
            }
        }
    }

    fun getPersonalEntries(): List<PersonalWordEntry> = personalEntries.toList()

    fun addPersonalEntry(context: Context, word: String, note: String = "Custom local word") {
        val clean = Normalizer.normalize(word.trim(), Normalizer.Form.NFC)
        if (clean.isEmpty()) return
        val cleanNote = note.trim().ifEmpty { "Custom local word" }

        personalEntries.removeAll { normalizeLower(it.word) == normalizeLower(clean) }
        personalEntries.add(0, PersonalWordEntry(clean, cleanNote))
        registerCustomTokens(clean)
        savePersonalEntries(context)
    }

    fun removePersonalEntry(context: Context, word: String) {
        personalEntries.removeAll { normalizeLower(it.word) == normalizeLower(word) }
        savePersonalEntries(context)
    }

    private fun savePersonalEntries(context: Context) {
        val arr = JSONArray()
        for (entry in personalEntries) {
            arr.put(JSONObject().apply {
                put("word", entry.word)
                put("note", entry.note)
            })
        }
        context.getSharedPreferences(AnywaaInputMethodService.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_DICTIONARY, arr.toString())
            .apply()
    }

    /**
     * Records a committed word and optional preceding word purely in memory on-device
     * to adapt next-word suggestions to the speaker's own vocabulary and phrasing.
     */
    fun recordUserWord(word: String, previousWord: String? = null) {
        val clean = Normalizer.normalize(word.trim(), Normalizer.Form.NFC)
        if (clean.length < 2) return
        val lower = normalizeLower(clean)
        wordFrequency[lower] = (wordFrequency[lower] ?: 0) + 1

        val folded = foldToPlainLatin(clean)
        if (!entriesByFolded.containsKey(folded)) {
            entriesByFolded[folded] = WordEntry(word = clean, baseRank = 20)
        }

        val prevLower = previousWord?.let { normalizeLower(it) }?.takeIf { it.length >= 2 }
        if (prevLower != null) {
            val followers = bigramCounts.getOrPut(prevLower) { mutableMapOf() }
            followers[clean] = (followers[clean] ?: 0) + 1
        }
    }

    /**
     * Returns up to [maxResults] Anywaa suggestions.
     */
    fun suggestWords(
        currentPrefix: String,
        previousWord: String? = null,
        maxResults: Int = 3
    ): List<AnywaaSuggestion> {
        val prefixTrimmed = Normalizer.normalize(currentPrefix.trim(), Normalizer.Form.NFC)
        if (prefixTrimmed.isEmpty()) {
            return suggestNextWords(previousWord, maxResults)
        }

        val prefixLower = normalizeLower(prefixTrimmed)
        val prefixFolded = foldToPlainLatin(prefixTrimmed)

        data class ScoredCandidate(val word: String, val score: Int, val isCorrection: Boolean)

        val candidates = mutableListOf<ScoredCandidate>()
        for (entry in entriesByFolded.values) {
            val freqBoost = (wordFrequency[entry.normalizedLower] ?: 0) * 18
            val nextBoost = if (previousWord != null &&
                NEXT_WORD_PATTERNS[normalizeLower(previousWord)]?.any {
                    normalizeLower(it) == entry.normalizedLower
                } == true
            ) 25 else 0

            when {
                entry.normalizedLower == prefixLower -> {
                    candidates.add(ScoredCandidate(entry.word, 1000 + entry.baseRank + freqBoost, false))
                }
                entry.folded == prefixFolded -> {
                    candidates.add(ScoredCandidate(entry.word, 950 + entry.baseRank + freqBoost + nextBoost, true))
                }
                entry.normalizedLower.startsWith(prefixLower) -> {
                    candidates.add(ScoredCandidate(entry.word, 800 + entry.baseRank + freqBoost + nextBoost, false))
                }
                entry.folded.startsWith(prefixFolded) -> {
                    candidates.add(ScoredCandidate(entry.word, 720 + entry.baseRank + freqBoost + nextBoost, true))
                }
                prefixFolded.length >= 3 -> {
                    val dist = levenshteinDistance(prefixFolded, entry.folded)
                    val maxAllowed = if (prefixFolded.length >= 5) 2 else 1
                    if (dist in 1..maxAllowed) {
                        val score = 500 - (dist * 110) + entry.baseRank + freqBoost + nextBoost
                        candidates.add(ScoredCandidate(entry.word, score, true))
                    }
                }
            }
        }

        return candidates
            .sortedByDescending { it.score }
            .distinctBy { normalizeLower(it.word) }
            .take(maxResults)
            .map { cand ->
                AnywaaSuggestion(
                    word = matchCasing(cand.word, prefixTrimmed),
                    isAutoCorrect = cand.isCorrection
                )
            }
    }

    /**
     * Finds a single high-confidence Anywaa auto-correction when the user finishes a word
     * with Space or punctuation. Returns null if the word is already valid or ambiguous.
     */
    fun findAutoCorrectCandidate(typedWord: String, previousWord: String? = null): String? {
        val clean = Normalizer.normalize(typedWord.trim(), Normalizer.Form.NFC)
        if (clean.length < 2) return null

        val lower = normalizeLower(clean)
        val folded = foldToPlainLatin(clean)

        if (entriesByFolded.values.any { it.normalizedLower == lower }) {
            return null
        }

        val diacriticMatch = entriesByFolded[folded]
        if (diacriticMatch != null && diacriticMatch.normalizedLower != lower) {
            return matchCasing(diacriticMatch.word, clean)
        }

        if (folded.length >= 4) {
            val bestFuzzy = suggestWords(clean, previousWord, maxResults = 1)
                .firstOrNull { suggestion ->
                    suggestion.isAutoCorrect &&
                        levenshteinDistance(folded, foldToPlainLatin(suggestion.word)) <= 1
                }
            if (bestFuzzy != null && normalizeLower(bestFuzzy.word) != lower) {
                return bestFuzzy.word
            }
        }

        return null
    }

    private fun suggestNextWords(previousWord: String?, maxResults: Int): List<AnywaaSuggestion> {
        val ordered = linkedSetOf<String>()
        val prevLower = previousWord?.let { normalizeLower(it) }

        if (prevLower != null) {
            val learnedFollowers = bigramCounts[prevLower]
            if (learnedFollowers != null) {
                learnedFollowers.entries
                    .sortedByDescending { it.value }
                    .forEach { ordered.add(it.key) }
            }

            NEXT_WORD_PATTERNS[prevLower]?.forEach { ordered.add(it) }

            val prevFolded = foldToPlainLatin(prevLower)
            NEXT_WORD_PATTERNS.entries
                .firstOrNull { foldToPlainLatin(it.key) == prevFolded }
                ?.value
                ?.forEach { ordered.add(it) }
        }

        wordFrequency.entries
            .sortedByDescending { it.value }
            .forEach { (w, _) ->
                val canonical = entriesByFolded[foldToPlainLatin(w)]?.word ?: w
                ordered.add(canonical)
            }

        DEFAULT_STARTERS.forEach { ordered.add(it) }
        CORE_WORDS.take(6).forEach { ordered.add(it.word) }

        return ordered
            .filter { normalizeLower(it) != prevLower }
            .take(maxResults)
            .map { AnywaaSuggestion(word = it, isAutoCorrect = false) }
    }

    private fun matchCasing(target: String, sample: String): String {
        if (sample.isEmpty()) return target
        val firstChar = sample.first()
        val isAllUpper = sample.length > 1 && sample.all { !it.isLetter() || it.isUpperCase() }
        return when {
            isAllUpper -> target.uppercase(Locale.ROOT)
            firstChar.isUpperCase() -> target.replaceFirstChar { it.titlecase(Locale.ROOT) }
            else -> target
        }
    }
}

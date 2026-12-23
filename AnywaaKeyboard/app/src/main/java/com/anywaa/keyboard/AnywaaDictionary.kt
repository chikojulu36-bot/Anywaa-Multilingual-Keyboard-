
package com.anywaa.keyboard

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.Normalizer

data class WordSuggestion(
    val word: String,
    val language: KeyboardLanguage? = null
)

class AnywaaDictionary(private val context: Context? = null) {

    private val indexedWords =
        mutableMapOf<KeyboardLanguage, Map<Char, List<String>>>()

    private val userLearned =
        mutableMapOf<KeyboardLanguage, MutableMap<String, Int>>()

    private val nextWordPatterns =
        mutableMapOf<KeyboardLanguage, MutableMap<String, MutableMap<String, Int>>>()

    private val suggestionCache =
        linkedMapOf<String, List<WordSuggestion>>()

    init {
        indexedWords[KeyboardLanguage.ANYWAA] =
            fallbackAnywaaWords.groupBy { it.first().lowercaseChar() }

        indexedWords[KeyboardLanguage.ENGLISH] =
            fallbackEnglishWords.groupBy { it.first().lowercaseChar() }

        indexedWords[KeyboardLanguage.AMHARIC] =
            fallbackAmharicWords.groupBy { it.first().lowercaseChar() }

        KeyboardLanguage.entries.forEach { language ->
            userLearned[language] = loadLearnedWords(language)

            userLearned[language].orEmpty().keys.forEach { word ->
                addToIndex(word, language)
            }
        }

        KeyboardLanguage.entries.forEach(::loadNextWordPatterns)
    }

    /**
     * Loads bundled dictionaries and combines them with learned words.
     */
    suspend fun initialize() = withContext(Dispatchers.IO) {
        val loaded = mapOf(
            KeyboardLanguage.ANYWAA to
                loadAndIndex("anywaa_words.txt", fallbackAnywaaWords),

            KeyboardLanguage.ENGLISH to
                loadAndIndex("english_words.txt", fallbackEnglishWords),

            KeyboardLanguage.AMHARIC to
                loadAndIndex("amharic_words.txt", fallbackAmharicWords)
        )

        synchronized(this@AnywaaDictionary) {
            suggestionCache.clear()

            indexedWords.putAll(loaded)

            KeyboardLanguage.entries.forEach { language ->
                userLearned[language].orEmpty().keys.forEach { word ->
                    addToIndex(word, language)
                }
            }
        }
    }

    private fun normalizeWord(word: String): String {
        return Normalizer.normalize(word, Normalizer.Form.NFC)
    }

    private fun loadAndIndex(
        assetFile: String,
        fallback: List<String>
    ): Map<Char, List<String>> {

        val lines = context?.let { appContext ->
            runCatching {
                appContext.assets.open(assetFile)
                    .bufferedReader(Charsets.UTF_8)
                    .useLines { sequence ->
                        sequence
                            .map { normalizeWord(it.trim()) }
                            .filter {
                                it.isNotEmpty() && !it.startsWith("#")
                            }
                            .toList()
                    }
            }.getOrElse { fallback }
        } ?: fallback

        val combined = (fallback + lines)
            .map(::normalizeWord)
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }

        return combined.groupBy {
            it.first().lowercaseChar()
        }
    }

    /**
     * Prefix suggestions for the requested language.
     */
    fun suggest(
        currentWord: String,
        language: KeyboardLanguage,
        maxResults: Int = 3
    ): List<String> {
        return suggestWords(
            currentPrefix = currentWord,
            language = language,
            maxResults = maxResults
        ).map { it.word }
    }

    /**
     * Suggests words using the active language.
     *
     * Anywaa is the default for compatibility with existing Anywaa tests.
     * The keyboard should explicitly pass its selected language.
     */
    @Synchronized
    fun suggestWords(
        currentPrefix: String,
        previousWord: String? = null,
        language: KeyboardLanguage = KeyboardLanguage.ANYWAA,
        maxResults: Int = 3
    ): List<WordSuggestion> {

        if (maxResults <= 0) return emptyList()

        val cleanPrefix = normalizeWord(currentPrefix.trim())
        val isEmpty = cleanPrefix.isEmpty()

        val normalizedPrevious = normalizeWord(
            previousWord.orEmpty().trim()
        ).lowercase()

        val cacheKey =
            "${language.name}|$normalizedPrevious|$cleanPrefix|$maxResults"

        suggestionCache[cacheKey]?.let { return it }

        // Predict the next word when the input field is empty.
        if (isEmpty && normalizedPrevious.isNotEmpty()) {

            val learned = nextWordPatterns[language]
                ?.get(normalizedPrevious)
                ?.entries
                ?.sortedWith(
                    compareByDescending<Map.Entry<String, Int>> { it.value }
                        .thenBy { it.key }
                )
                ?.map {
                    WordSuggestion(it.key, language)
                }
                .orEmpty()

            if (learned.isNotEmpty()) {
                val result = learned.take(maxResults)
                cacheSuggestionResult(cacheKey, result)
                return result
            }

            val defaultPredictions =
                defaultNextWordSuggestions[language].orEmpty()

            defaultPredictions[normalizedPrevious]?.let { prediction ->
                val result = listOf(
                    WordSuggestion(prediction, language)
                ).take(maxResults)

                cacheSuggestionResult(cacheKey, result)
                return result
            }
        }

        if (isEmpty) {
            cacheSuggestionResult(cacheKey, emptyList())
            return emptyList()
        }

        val firstChar = cleanPrefix.first().lowercaseChar()

        // Only search the currently selected language.
        val candidates = indexedWords[language]
            ?.get(firstChar)
            .orEmpty()

        val isCapitalized = cleanPrefix.first().isUpperCase()

        val result = candidates
            .filter { word ->
                word.startsWith(cleanPrefix, ignoreCase = true) &&
                    !word.equals(cleanPrefix, ignoreCase = true)
            }
            .distinctBy { it.lowercase() }
            .sortedWith(
                compareByDescending<String> { word ->
                    userLearned[language]?.get(word.lowercase()) ?: 0
                }.thenBy {
                    it.lowercase()
                }
            )
            .take(maxResults)
            .map { word ->
                val displayWord =
                    if (
                        isCapitalized &&
                        language != KeyboardLanguage.AMHARIC
                    ) {
                        word.replaceFirstChar { it.uppercase() }
                    } else {
                        word
                    }

                WordSuggestion(displayWord, language)
            }

        cacheSuggestionResult(cacheKey, result)

        return result
    }

    private fun cacheSuggestionResult(
        key: String,
        result: List<WordSuggestion>
    ) {
        if (suggestionCache.size >= MAX_SUGGESTION_CACHE_ENTRIES) {
            suggestionCache.entries.firstOrNull()?.let {
                suggestionCache.remove(it.key)
            }
        }

        suggestionCache[key] = result
    }

    /**
     * Restores supported Anywaa spellings from common typed alternatives.
     */
    fun findAutoCorrectCandidate(word: String): String? {

        val normalized = normalizeWord(word)

        val mappings = mapOf(
            "maatho" to "määthö",
            "beet" to "bëët",
            "ngom" to "ngøm"
        )

        val mapped = mappings[normalized.lowercase()] ?: return null

        return if (normalized.firstOrNull()?.isUpperCase() == true) {
            mapped.replaceFirstChar { it.uppercase() }
        } else {
            mapped
        }
    }

    fun recordCommittedWord(
        word: String,
        language: KeyboardLanguage = KeyboardLanguage.ANYWAA
    ) {
        recordUserWord(word, "", language)
    }

    /**
     * Learns words and word sequences separately for each language.
     */
    @Synchronized
    fun recordUserWord(
        word: String,
        previousWord: String,
        language: KeyboardLanguage = KeyboardLanguage.ANYWAA
    ) {

        val clean = normalizeWord(word.trim())

        if (clean.length < 2 || clean.none { it.isLetter() }) {
            return
        }

        suggestionCache.clear()

        val key = clean.lowercase()

        val learned = userLearned.getOrPut(language) {
            mutableMapOf()
        }

        learned[key] = (learned[key] ?: 0) + 1

        if (learned.size > MAX_LEARNED_WORDS) {
            val leastUsed = learned.minByOrNull {
                it.value
            }?.key

            if (leastUsed != null) {
                learned.remove(leastUsed)
            }
        }

        // Add the new word immediately to the active language index.
        addToIndex(clean, language)

        saveLearnedWords(language, learned)

        // Learn which words commonly follow previous words.
        val previous = normalizeWord(
            previousWord.trim()
        ).lowercase()

        if (previous.isNotEmpty()) {

            val languagePatterns = nextWordPatterns.getOrPut(language) {
                mutableMapOf()
            }

            val patterns = languagePatterns.getOrPut(previous) {
                mutableMapOf()
            }

            patterns[key] = (patterns[key] ?: 0) + 1

            if (patterns.size > MAX_NEXT_WORDS_PER_CONTEXT) {
                patterns.minByOrNull {
                    it.value
                }?.key?.let(patterns::remove)
            }

            if (languagePatterns.size > MAX_LEARNED_WORDS) {
                languagePatterns.keys.firstOrNull()?.let {
                    languagePatterns.remove(it)
                }
            }

            saveNextWordPatterns(language)
        }
    }

    private fun addToIndex(
        word: String,
        language: KeyboardLanguage
    ) {
        val clean = normalizeWord(word.trim())

        if (clean.isBlank()) return

        val key = clean.first().lowercaseChar()

        val index = indexedWords[language]
            .orEmpty()
            .toMutableMap()

        val words = index[key].orEmpty()

        if (words.none { it.equals(clean, ignoreCase = true) }) {
            index[key] = words + clean
            indexedWords[language] = index
        }
    }

    private fun loadLearnedWords(
        language: KeyboardLanguage
    ): MutableMap<String, Int> {

        val raw = learningPrefs()?.getString(
            learnedWordsKey(language),
            null
        ) ?: return mutableMapOf()

        return runCatching {
            val json = JSONObject(raw)
            val words = mutableMapOf<String, Int>()

            json.keys().asSequence().forEach { word ->
                val count = json.optInt(word, 0)

                if (word.length >= 2 && count > 0) {
                    words[normalizeWord(word)] = count
                }
            }

            words.entries
                .sortedByDescending { it.value }
                .take(MAX_LEARNED_WORDS)
                .associateTo(mutableMapOf()) {
                    it.key to it.value
                }

        }.getOrElse {
            mutableMapOf()
        }
    }

    private fun saveLearnedWords(
        language: KeyboardLanguage,
        words: Map<String, Int>
    ) {
        val prefs = learningPrefs() ?: return
        val json = JSONObject()

        words.forEach { (word, count) ->
            json.put(word, count)
        }

        prefs.edit()
            .putString(learnedWordsKey(language), json.toString())
            .apply()
    }

    private fun loadNextWordPatterns(
        language: KeyboardLanguage
    ) {

        val raw = learningPrefs()?.getString(
            nextWordPatternsKey(language),
            null
        ) ?: return

        runCatching {
            val root = JSONObject(raw)

            val languagePatterns =
                mutableMapOf<String, MutableMap<String, Int>>()

            root.keys().asSequence().forEach { previous ->

                val nextWords = root.optJSONObject(previous)
                    ?: return@forEach

                val patterns = mutableMapOf<String, Int>()

                nextWords.keys().asSequence().forEach { next ->
                    val count = nextWords.optInt(next, 0)

                    if (next.isNotBlank() && count > 0) {
                        patterns[normalizeWord(next)] = count
                    }
                }

                if (patterns.isNotEmpty()) {
                    languagePatterns[normalizeWord(previous).lowercase()] =
                        patterns
                }
            }

            if (languagePatterns.isNotEmpty()) {
                nextWordPatterns[language] = languagePatterns
            }
        }
    }

    private fun saveNextWordPatterns(
        language: KeyboardLanguage
    ) {
        val prefs = learningPrefs() ?: return
        val root = JSONObject()

        nextWordPatterns[language].orEmpty().forEach { (previous, nextWords) ->

            val words = JSONObject()

            nextWords.forEach { (word, count) ->
                words.put(word, count)
            }

            root.put(previous, words)
        }

        prefs.edit()
            .putString(nextWordPatternsKey(language), root.toString())
            .apply()
    }

    private fun learningPrefs() =
        context?.getSharedPreferences(
            LEARNING_PREFERENCES,
            Context.MODE_PRIVATE
        )

    private fun learnedWordsKey(language: KeyboardLanguage) =
        "words_${language.name.lowercase()}"

    private fun nextWordPatternsKey(language: KeyboardLanguage) =
        "next_word_patterns_${language.name.lowercase()}"

    companion object {

        private const val LEARNING_PREFERENCES =
            "anywaa_keyboard_learning"

        private const val MAX_LEARNED_WORDS = 2_000
        private const val MAX_NEXT_WORDS_PER_CONTEXT = 12
        private const val MAX_SUGGESTION_CACHE_ENTRIES = 512

        private val defaultNextWordSuggestions =
            mapOf(
                KeyboardLanguage.ANYWAA to mapOf(
                    "dha" to "Anywaa",
                    "määthö" to "jï",
                    "nyilaal" to "pääc"
                ),

                KeyboardLanguage.ENGLISH to emptyMap(),

                KeyboardLanguage.AMHARIC to mapOf(
                    "ሰላም" to "እንዴት"
                )
            )

        private val fallbackAnywaaWords = listOf(
            "Anywaa", "Dha", "mathi", "yïï", "køør",
            "nyilaal", "nyïï", "ngøø", "dhano", "piny",
            "ceng", "pïï", "møø", "nywøøl", "dhøøk",
            "kwac", "gøø", "wïï", "nøø", "tyel",
            "cwiny", "kany", "bëër", "rac", "duøng",
            "thïïn", "nïïnø", "caam", "maadh", "wëër",
            "nyïm", "Gambella", "Abobo", "Gog", "Jor",
            "Dimma", "Itang"
        )

        private val fallbackEnglishWords = listOf(
            "the", "be", "to", "of", "and", "a", "in",
            "that", "have", "I", "it", "for", "not",
            "on", "with", "hello", "thank", "please",
            "keyboard", "Anywaa", "English", "Amharic"
        )

        private val fallbackAmharicWords = listOf(
            "ሰላም", "እንዴት", "ነህ", "ነሽ", "ናችሁ",
            "አመሰግናለሁ", "እሺ", "አዎ", "አይ", "ምን",
            "እንደምን", "ጤና", "ይስጥልኝ", "ቤት",
            "ሰው", "ቀን", "ዛሬ", "ነገ", "ትላንት",
            "ውሃ", "እንጀራ", "ቡና", "ሀገር",
            "ኢትዮጵያ", "ጋምቤላ", "ፍቅር", "ስራ",
            "ትምህርት", "ጊዜ", "ሁሉ"
        )
    }
}

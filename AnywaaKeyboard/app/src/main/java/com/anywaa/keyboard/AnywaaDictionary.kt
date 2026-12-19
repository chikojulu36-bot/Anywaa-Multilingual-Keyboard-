package com.anywaa.keyboard

import android.content.Context
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class WordSuggestion(val word: String, val language: KeyboardLanguage? = null)

class AnywaaDictionary(private val context: Context? = null) {

    private val indexedWords = mutableMapOf<KeyboardLanguage, Map<Char, List<String>>>()
    private val userLearned = mutableMapOf<KeyboardLanguage, MutableMap<String, Int>>()
    private val nextWordPatterns =
        mutableMapOf<KeyboardLanguage, MutableMap<String, MutableMap<String, Int>>>()
    private val suggestionCache =
        linkedMapOf<String, List<WordSuggestion>>()

    init {
        indexedWords[KeyboardLanguage.ANYWAA] = fallbackAnywaaWords.groupBy { it.first().lowercaseChar() }
        indexedWords[KeyboardLanguage.ENGLISH] = fallbackEnglishWords.groupBy { it.first().lowercaseChar() }
        indexedWords[KeyboardLanguage.AMHARIC] = fallbackAmharicWords.groupBy { it.first().lowercaseChar() }
        KeyboardLanguage.entries.forEach { language ->
            userLearned[language] = loadLearnedWords(language)
            userLearned[language].orEmpty().keys.forEach { addToIndex(it, language) }
        }
        KeyboardLanguage.entries.forEach(::loadNextWordPatterns)
    }

    suspend fun initialize() = withContext(Dispatchers.IO) {
        val loaded = mapOf(
            KeyboardLanguage.ANYWAA to loadAndIndex("anywaa_words.txt", fallbackAnywaaWords),
            KeyboardLanguage.ENGLISH to loadAndIndex("english_words.txt", fallbackEnglishWords),
            KeyboardLanguage.AMHARIC to loadAndIndex("amharic_words.txt", fallbackAmharicWords)
        )
        synchronized(this@AnywaaDictionary) {
            suggestionCache.clear()
            indexedWords.putAll(loaded)
            KeyboardLanguage.entries.forEach { language ->
                userLearned[language].orEmpty().keys.forEach { addToIndex(it, language) }
            }
        }
    }

    private fun loadAndIndex(assetFile: String, fallback: List<String>): Map<Char, List<String>> {
        val lines = context?.let { appContext ->
            runCatching {
                appContext.assets.open(assetFile).bufferedReader(Charsets.UTF_8).useLines { seq ->
                    seq.map { it.trim() }
                        .filter { it.isNotEmpty() && !it.startsWith("#") }
                        .distinct()
                        .toList()
                }
            }.getOrElse { fallback }
        } ?: fallback
        val combined = (fallback + lines).distinct()
        return combined.groupBy { it.first().lowercaseChar() }
    }

    fun suggest(
        currentWord: String,
        language: KeyboardLanguage,
        maxResults: Int = 3
    ): List<String> = suggestWords(currentWord, null, language, maxResults).map { it.word }

    @Synchronized
    fun suggestWords(
        currentPrefix: String,
        previousWord: String? = null,
        language: KeyboardLanguage = KeyboardLanguage.ENGLISH,
        maxResults: Int = 3
    ): List<WordSuggestion> {
        val cleanPrefix = currentPrefix.trim()
        val isEmpty = cleanPrefix.isEmpty()
        val cacheKey = "${language.name}|${previousWord.orEmpty()}|$cleanPrefix|$maxResults"
        suggestionCache[cacheKey]?.let { return it }

        if (isEmpty && !previousWord.isNullOrBlank()) {
            val key = previousWord.lowercase()
            val learned = nextWordPatterns[language]?.get(key)
                ?.entries
                ?.sortedByDescending { it.value }
                ?.map { WordSuggestion(it.key) }
                .orEmpty()
            if (learned.isNotEmpty()) {
                val result = learned.take(maxResults)
                cacheSuggestionResult(cacheKey, result)
                return result
            }

            val normalizedPrevious = previousWord.lowercase()
            val phraseMap = mapOf(
                "dha" to "Anywaa",
                "määthö" to "jï",
                "nyilaal" to "pääc",
                "ሰላም" to "እንዴት"
            )
            phraseMap[normalizedPrevious]?.let {
                val result = listOf(WordSuggestion(it))
                cacheSuggestionResult(cacheKey, result)
                return result
            }
        }

        if (isEmpty) {
            cacheSuggestionResult(cacheKey, emptyList())
            return emptyList()
        }

        val firstChar = cleanPrefix.first().lowercaseChar()
        val candidates = linkedMapOf<String, KeyboardLanguage>()

        indexedWords[language]?.get(firstChar)?.forEach { candidates[it] = language }
        KeyboardLanguage.entries.forEach { otherLanguage ->
            indexedWords[otherLanguage]?.get(firstChar)?.forEach { candidate ->
                candidates.putIfAbsent(candidate, otherLanguage)
            }
        }

        val isCapitalized = cleanPrefix.first().isUpperCase()
        val result = candidates.entries
            .filter { (word, _) ->
                word.startsWith(cleanPrefix, ignoreCase = true) &&
                    !word.equals(cleanPrefix, ignoreCase = true)
            }
            .sortedWith(
                compareByDescending<Map.Entry<String, KeyboardLanguage>> { (word, wordLanguage) ->
                    userLearned[wordLanguage]?.get(word.lowercase()) ?: 0
                }.thenBy { (_, wordLanguage) -> if (wordLanguage == language) 0 else 1 }
            )
            .take(maxResults)
            .map { (word, wordLanguage) ->
                val displayWord = if (isCapitalized && wordLanguage != KeyboardLanguage.AMHARIC) {
                    word.replaceFirstChar { it.uppercase() }
                } else word
                WordSuggestion(displayWord, wordLanguage)
            }
        cacheSuggestionResult(cacheKey, result)
        return result
    }

    private fun cacheSuggestionResult(key: String, result: List<WordSuggestion>) {
        if (suggestionCache.size >= MAX_SUGGESTION_CACHE_ENTRIES) {
            suggestionCache.entries.firstOrNull()?.let { suggestionCache.remove(it.key) }
        }
        suggestionCache[key] = result
    }

    fun findAutoCorrectCandidate(word: String): String? {
        val mappings = mapOf(
            "maatho" to "määthö",
            "beet" to "bëët",
            "ngom" to "ngøm"
        )
        val mapped = mappings[word.lowercase()] ?: return null
        return if (word.firstOrNull()?.isUpperCase() == true) {
            mapped.replaceFirstChar { it.uppercase() }
        } else mapped
    }

    fun recordCommittedWord(word: String, language: KeyboardLanguage = KeyboardLanguage.ANYWAA) {
        recordUserWord(word, "", language)
    }

    @Synchronized
    fun recordUserWord(
        word: String,
        previousWord: String,
        language: KeyboardLanguage = KeyboardLanguage.ANYWAA
    ) {
        val clean = word.trim()
        if (clean.length < 2 || clean.none { it.isLetter() }) return
        suggestionCache.clear()
        val key = clean.lowercase()
        val learned = userLearned.getOrPut(language) { mutableMapOf() }
        learned[key] = (learned[key] ?: 0) + 1
        if (learned.size > MAX_LEARNED_WORDS) {
            val leastUsed = learned.minByOrNull { it.value }?.key
            if (leastUsed != null) learned.remove(leastUsed)
        }
        addToIndex(clean, language)
        saveLearnedWords(language, learned)

        val previous = previousWord.trim().lowercase()
        if (previous.isNotEmpty() && clean.isNotEmpty()) {
            val languagePatterns = nextWordPatterns.getOrPut(language) { mutableMapOf() }
            val patterns = languagePatterns.getOrPut(previous) { mutableMapOf() }
            patterns[clean] = (patterns[clean] ?: 0) + 1
            if (patterns.size > MAX_NEXT_WORDS_PER_CONTEXT) {
                patterns.minByOrNull { it.value }?.key?.let(patterns::remove)
            }
            if (languagePatterns.size > MAX_LEARNED_WORDS) {
                languagePatterns.keys.firstOrNull()?.let(languagePatterns::remove)
            }
            saveNextWordPatterns(language)
        }
    }

    private fun addToIndex(word: String, language: KeyboardLanguage) {
        if (word.isBlank()) return
        val key = word.first().lowercaseChar()
        val index = indexedWords[language].orEmpty().toMutableMap()
        val words = index[key].orEmpty()
        if (words.none { it.equals(word, ignoreCase = true) }) {
            index[key] = words + word
            indexedWords[language] = index
        }
    }

    private fun loadLearnedWords(language: KeyboardLanguage): MutableMap<String, Int> {
        val raw = learningPrefs()?.getString(learnedWordsKey(language), null) ?: return mutableMapOf()
        return runCatching {
            val json = JSONObject(raw)
            val words = mutableMapOf<String, Int>()
            json.keys().asSequence().forEach { word ->
                val count = json.optInt(word, 0)
                if (word.length >= 2 && count > 0) words[word] = count
            }
            words.entries
                .sortedByDescending { it.value }
                .take(MAX_LEARNED_WORDS)
                .associateTo(mutableMapOf()) { it.key to it.value }
        }.getOrElse { mutableMapOf() }
    }

    private fun saveLearnedWords(language: KeyboardLanguage, words: Map<String, Int>) {
        val prefs = learningPrefs() ?: return
        val json = JSONObject()
        words.forEach { (word, count) -> json.put(word, count) }
        prefs.edit().putString(learnedWordsKey(language), json.toString()).apply()
    }

    private fun loadNextWordPatterns(language: KeyboardLanguage) {
        val raw = learningPrefs()?.getString(nextWordPatternsKey(language), null) ?: return
        runCatching {
            val root = JSONObject(raw)
            val languagePatterns = mutableMapOf<String, MutableMap<String, Int>>()
            root.keys().asSequence().forEach { previous ->
                val nextWords = root.optJSONObject(previous) ?: return@forEach
                val patterns = mutableMapOf<String, Int>()
                nextWords.keys().asSequence().forEach { next ->
                    val count = nextWords.optInt(next, 0)
                    if (next.isNotBlank() && count > 0) patterns[next] = count
                }
                if (patterns.isNotEmpty()) languagePatterns[previous] = patterns
            }
            if (languagePatterns.isNotEmpty()) nextWordPatterns[language] = languagePatterns
        }
    }

    private fun saveNextWordPatterns(language: KeyboardLanguage) {
        val prefs = learningPrefs() ?: return
        val root = JSONObject()
        nextWordPatterns[language].orEmpty().forEach { (previous, nextWords) ->
            val words = JSONObject()
            nextWords.forEach { (word, count) -> words.put(word, count) }
            root.put(previous, words)
        }
        prefs.edit().putString(nextWordPatternsKey(language), root.toString()).apply()
    }

    private fun learningPrefs() =
        context?.getSharedPreferences(LEARNING_PREFERENCES, Context.MODE_PRIVATE)

    private fun learnedWordsKey(language: KeyboardLanguage) = "words_${language.name.lowercase()}"
    private fun nextWordPatternsKey(language: KeyboardLanguage) =
        "next_word_patterns_${language.name.lowercase()}"

    companion object {
        private const val LEARNING_PREFERENCES = "anywaa_keyboard_learning"
        private const val MAX_LEARNED_WORDS = 2_000
        private const val MAX_NEXT_WORDS_PER_CONTEXT = 12
        private const val MAX_SUGGESTION_CACHE_ENTRIES = 512

        private val fallbackAnywaaWords = listOf(
            "Anywaa", "Dha", "mathi", "yïï", "køør", "nyilaal", "nyïï",
            "ngøø", "dhano", "piny", "ceng", "pïï", "møø", "nywøøl",
            "dhøøk", "kwac", "gøø", "wïï", "nøø", "tyel", "cwiny", "kany",
            "bëër", "rac", "duøng", "thïïn", "nïïnø", "caam", "maadh",
            "wëër", "nyïm", "Gambella", "Abobo", "Gog", "Jor", "Dimma", "Itang"
        )
        private val fallbackEnglishWords = listOf(
            "the", "be", "to", "of", "and", "a", "in", "that", "have", "I",
            "it", "for", "not", "on", "with", "hello", "thank", "please",
            "keyboard", "Anywaa", "English", "Amharic"
        )
        private val fallbackAmharicWords = listOf(
            "ሰላም", "እንዴት", "ነህ", "ነሽ", "ናችሁ", "አመሰግናለሁ", "እሺ",
            "አዎ", "አይ", "ምን", "እንደምን", "ጤና", "ይስጥልኝ", "ቤት",
            "ሰው", "ቀን", "ዛሬ", "ነገ", "ትላንት", "ውሃ", "እንጀራ", "ቡና",
            "ሀገር", "ኢትዮጵያ", "ጋምቤላ", "ፍቅር", "ስራ", "ትምህርት", "ጊዜ", "ሁሉ"
        )
    }
}

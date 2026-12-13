package com.anywaa.keyboard

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AnywaaDictionary(private val context: Context) {

    private val indexedWords = mutableMapOf<KeyboardLanguage, Map<Char, List<String>>>()
    private val userLearned = mutableMapOf<String, Int>()

    suspend fun initialize() = withContext(Dispatchers.IO) {
        indexedWords[KeyboardLanguage.ANYWAA] = loadAndIndex("anywaa_words.txt")
        indexedWords[KeyboardLanguage.ENGLISH] = loadAndIndex("english_words.txt")
        indexedWords[KeyboardLanguage.AMHARIC] = loadAndIndex("amharic_words.txt")
    }

    private fun loadAndIndex(assetFile: String): Map<Char, List<String>> {
        val lines = runCatching {
            context.assets.open(assetFile).bufferedReader(Charsets.UTF_8).useLines { seq ->
                seq.map { it.trim() }
                    .filter { it.isNotEmpty() && !it.startsWith("#") }
                    .distinct()
                    .toList()
            }
        }.getOrDefault(emptyList())

        return lines.groupBy { it.first().lowercaseChar() }
    }

    fun suggest(
        currentWord: String,
        language: KeyboardLanguage,
        maxResults: Int = 3
    ): List<String> {
        val clean = currentWord.trim()
        if (clean.isEmpty()) return emptyList()

        val firstChar = clean.first().lowercaseChar()
        val bucket = indexedWords[language]?.get(firstChar).orEmpty()
        val isCapitalized = clean.first().isUpperCase()

        return bucket
            .filter { it.startsWith(clean, ignoreCase = true) && !it.equals(clean, ignoreCase = true) }
            .sortedByDescending { userLearned[it.lowercase()] ?: 0 }
            .take(maxResults)
            .map { suggestion ->
                if (isCapitalized && language != KeyboardLanguage.AMHARIC) {
                    suggestion.replaceFirstChar { it.uppercase() }
                } else {
                    suggestion
                }
            }
    }

    fun recordCommittedWord(word: String) {
        val clean = word.trim()
        if (clean.length >= 2) {
            val key = clean.lowercase()
            userLearned[key] = (userLearned[key] ?: 0) + 1
        }
    }
}

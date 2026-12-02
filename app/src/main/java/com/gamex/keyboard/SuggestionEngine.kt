
package com.gamex.keyboard

object SuggestionEngine {

    private val words = listOf(
        "the", "and", "you", "that", "this", "have", "for", "with",
        "your", "hello", "good", "great", "what", "when", "where",
        "which", "there", "their", "they", "them", "then", "think",
        "know", "want", "like", "love", "time", "today", "tomorrow",
        "please", "thanks", "thank", "sorry", "help", "home", "work",
        "make", "just", "from", "about", "because", "people", "friend",
        "beautiful", "keyboard", "phone", "computer", "message", "typing",
        "write", "word", "words", "goodbye", "yes", "no", "not", "can",
        "could", "would", "should", "will", "are", "was", "were", "is",
        "am", "be", "been", "being", "do", "does", "did", "done",
        "go", "goes", "going", "get", "gets", "got", "come", "comes",
        "coming", "see", "look", "watch", "play", "read", "learn",
        "study", "school", "student", "teacher", "family", "water",
        "food", "goodnight", "morning", "evening", "night", "day",
        "happy", "sad", "best", "better", "more", "most", "new",
        "first", "last", "after", "before", "please", "always"
    ).distinct()

    /**
     * Returns up to [limit] suggestions for the currently typed word.
     */
    fun suggest(input: String, limit: Int = 3): List<String> {
        val query = input.trim().lowercase()

        if (query.isEmpty() || limit <= 0) return emptyList()

        val prefixMatches = words.filter { it.startsWith(query) }

        if (prefixMatches.isNotEmpty()) {
            return prefixMatches.take(limit)
        }

        val maxDistance = allowedDistance(query.length)

        return words.mapNotNull { word ->
            val distance = editDistance(query, word)
            if (distance <= maxDistance) word to distance else null
        }.sortedBy { it.second }
            .take(limit)
            .map { it.first }
    }

    /**
     * Returns a correction only when there is one clear closest match.
     * Returns null when the spelling is unknown or ambiguous.
     */
    fun autoCorrect(input: String): String? {
        val query = input.trim().lowercase()

        if (query.isEmpty() || query in words) return null

        val maxDistance = allowedDistance(query.length)

        val matches = words.mapNotNull { word ->
            val distance = editDistance(query, word)
            if (distance <= maxDistance) word to distance else null
        }

        if (matches.isEmpty()) return null

        val bestDistance = matches.minOf { it.second }
        val bestMatches = matches.filter { it.second == bestDistance }

        return if (bestMatches.size == 1) {
            bestMatches.first().first
        } else {
            null
        }
    }

    private fun allowedDistance(length: Int): Int {
        return if (length <= 4) 1 else 2
    }

    private fun editDistance(first: String, second: String): Int {
        val previous = IntArray(second.length + 1) { it }

        for (i in first.indices) {
            val current = IntArray(second.length + 1)
            current[0] = i + 1

            for (j in second.indices) {
                val cost = if (first[i] == second[j]) 0 else 1

                current[j + 1] = minOf(
                    current[j] + 1,
                    previous[j + 1] + 1,
                    previous[j] + cost
                )
            }

            for (j in previous.indices) {
                previous[j] = current[j]
            }
        }

        return previous[second.length]
    }
}

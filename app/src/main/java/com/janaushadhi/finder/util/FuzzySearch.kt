package com.janaushadhi.finder.util

import kotlin.math.max
import kotlin.math.min

/**
 * Fuzzy matching for medicine names. Handles small spelling mistakes (Levenshtein),
 * partial substrings, and word-prefix matches. Higher score = better match.
 */
object FuzzySearch {

    fun score(query: String, target: String): Int {
        if (query.isBlank()) return 0
        val q = query.trim().lowercase()
        val t = target.trim().lowercase()
        if (q == t) return 1000
        if (t.startsWith(q)) return 800 - (t.length - q.length).coerceAtMost(50)
        if (t.contains(q)) return 600 - (t.length - q.length).coerceAtMost(50)

        // word-prefix: any word in target starts with query
        val words = t.split(' ', '+', '/', '-')
        for (w in words) {
            if (w.startsWith(q)) return 500
        }

        // edit distance — only consider it close if cost is small relative to query length
        val ed = editDistance(q, t.take(q.length + 4))
        val tolerance = when {
            q.length <= 3 -> 1
            q.length <= 6 -> 2
            else -> 3
        }
        return if (ed <= tolerance) 300 - ed * 30 else 0
    }

    private fun editDistance(a: String, b: String): Int {
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val prev = IntArray(b.length + 1) { it }
        val curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
            }
            for (j in 0..b.length) prev[j] = curr[j]
        }
        return prev[b.length]
    }

    fun bestScore(query: String, vararg fields: String): Int {
        var best = 0
        for (f in fields) {
            best = max(best, score(query, f))
        }
        return best
    }
}

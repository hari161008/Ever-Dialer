package com.coolappstore.everdialer.by.svhp.controller.util

import java.text.Normalizer
import java.util.Locale
import kotlin.math.abs

/**
 * Normalizes text for search: strips Latin diacritics (accents) and lowercases using [Locale.ROOT].
 * Uses an ASCII fast path so the common case allocates no [Normalizer] or regex objects.
 */
fun normalizeSearchText(input: String): String {
    if (input.isEmpty()) return ""
    var allAscii = true
    for (i in 0 until input.length) {
        if (input[i].code >= 128) {
            allAscii = false
            break
        }
    }
    if (allAscii) return input.lowercase(Locale.ROOT)

    val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
    val sb = StringBuilder(decomposed.length)
    for (i in 0 until decomposed.length) {
        val ch = decomposed[i]
        if (Character.getType(ch) != Character.NON_SPACING_MARK.toInt()) {
            sb.append(ch)
        }
    }
    return sb.toString().lowercase(Locale.ROOT)
}

/**
 * Splits normalized text into alphanumeric tokens without regex allocations.
 */
private fun splitAlnumTokens(normalized: String): List<String> {
    val tokens = ArrayList<String>(4)
    var start = -1
    for (i in 0 until normalized.length) {
        if (normalized[i].isLetterOrDigit()) {
            if (start == -1) start = i
        } else if (start != -1) {
            tokens.add(normalized.substring(start, i))
            start = -1
        }
    }
    if (start != -1) {
        tokens.add(normalized.substring(start))
    }
    return tokens
}

/**
 * Concatenates only letters and digits from normalized text.
 */
private fun collapseAlnum(normalized: String): String {
    val sb = StringBuilder(normalized.length)
    for (i in 0 until normalized.length) {
        val ch = normalized[i]
        if (ch.isLetterOrDigit()) sb.append(ch)
    }
    return sb.toString()
}

data class IndexedSearchText(
    val norm: String,
    val collapsed: String,
    val tokens: List<String>
)

fun precomputeSearchText(text: String): IndexedSearchText {
    val norm = normalizeSearchText(text).trim()
    return IndexedSearchText(
        norm = norm,
        collapsed = collapseAlnum(norm),
        tokens = splitAlnumTokens(norm)
    )
}

data class IndexedSearchQuery(
    val rawTrimmed: String,
    val norm: String,
    val collapsed: String,
    val tokens: List<String>,
    val isPureDigitsCollapsed: Boolean,
    val isPhoneLike: Boolean,
    val phoneDigitsOnly: String,
    val phoneCleanWithPlus: String
)

fun precomputeSearchQuery(query: String): IndexedSearchQuery {
    val raw = query.trim()
    val norm = normalizeSearchText(raw).trim()
    val collapsed = collapseAlnum(norm)
    val tokens = splitAlnumTokens(norm)
    val phoneLike = isPhoneQueryLike(raw)
    return IndexedSearchQuery(
        rawTrimmed = raw,
        norm = norm,
        collapsed = collapsed,
        tokens = tokens,
        isPureDigitsCollapsed = collapsed.isNotEmpty() && collapsed.all { it.isDigit() },
        isPhoneLike = phoneLike,
        phoneDigitsOnly = if (phoneLike) normalizePhoneDigitsOnly(raw) else "",
        phoneCleanWithPlus = if (phoneLike) normalizePhoneCleanWithPlus(raw) else ""
    )
}

/**
 * Optimal String Alignment (restricted Damerau-Levenshtein) distance.
 * Adjacent character transpositions (e.g. "jhon" <-> "john", "saerch" <-> "search")
 * count as edit distance 1 rather than 2.
 */
fun damerauLevenshteinDistance(s1: String, s2: String): Int {
    if (s1 == s2) return 0
    val len1 = s1.length
    val len2 = s2.length
    if (len1 == 0) return len2
    if (len2 == 0) return len1

    val d = Array(len1 + 1) { IntArray(len2 + 1) }
    for (i in 0..len1) d[i][0] = i
    for (j in 0..len2) d[0][j] = j

    for (i in 1..len1) {
        val c1 = s1[i - 1]
        for (j in 1..len2) {
            val c2 = s2[j - 1]
            val cost = if (c1 == c2) 0 else 1
            var best = minOf(
                d[i - 1][j] + 1,
                d[i][j - 1] + 1,
                d[i - 1][j - 1] + cost
            )
            if (i > 1 && j > 1 && c1 == s2[j - 2] && s1[i - 2] == c2) {
                best = minOf(best, d[i - 2][j - 2] + 1)
            }
            d[i][j] = best
        }
    }
    return d[len1][len2]
}

private fun sharesStartOrSwap(a: String, b: String): Boolean {
    if (a.isEmpty() || b.isEmpty()) return false
    if (a[0] == b[0]) return true
    return a.length >= 2 && b.length >= 2 && a[0] == b[1] && a[1] == b[0]
}

/**
 * Scores how well a single target token [tTok] matches a single query token [qTok].
 * Returns `null` if they do not match.
 */
private fun scoreSingleTokenMatch(tTok: String, qTok: String): Int? {
    if (tTok == qTok) return 8_200
    if (tTok.startsWith(qTok)) {
        return 7_600 - (tTok.length - qTok.length).coerceAtMost(300)
    }
    val subIdx = tTok.indexOf(qTok)
    if (subIdx >= 0) {
        return 6_000 - subIdx.coerceAtMost(100) * 5 - (tTok.length - qTok.length).coerceAtMost(200)
    }

    // Do not fuzz purely numeric tokens into different numbers.
    if (qTok.all { it.isDigit() }) return null

    val qLen = qTok.length
    val tLen = tTok.length
    if (qLen <= 2) return null

    if (qLen == 3) {
        // Allow 1 typo on 3-char query only when target token is short (3..4) and starts
        // similarly (catches "jon"/"jhn" -> "john", "alx" -> "alex", "sma" -> "sam" without
        // spamming unrelated 3-letter words like "sam" -> "pam"/"ram"/"tam").
        if (tLen in 3..4 && sharesStartOrSwap(tTok, qTok)) {
            val dist = damerauLevenshteinDistance(tTok, qTok)
            if (dist <= 1) return 3_400 - abs(tLen - qLen) * 100
        }
        return null
    }

    val maxDist = if (qLen <= 6) 1 else 2

    // Full token edit-distance check
    if (abs(tLen - qLen) <= maxDist) {
        val dist = damerauLevenshteinDistance(tTok, qTok)
        if (dist <= maxDist) {
            return 4_000 - dist * 800 - abs(tLen - qLen) * 50
        }
    }

    // Prefix typo check on longer target tokens (e.g. "alxe" -> "alexander", "vibart" -> "vibration")
    if (tLen > qLen && tLen <= 48 && (qLen >= 5 || sharesStartOrSwap(tTok, qTok))) {
        val minPref = (qLen - maxDist).coerceAtLeast(1)
        val maxPref = (qLen + maxDist).coerceAtMost(tLen - 1)
        var bestPrefixScore: Int? = null
        for (prefLen in minPref..maxPref) {
            val pref = tTok.substring(0, prefLen)
            val dist = damerauLevenshteinDistance(pref, qTok)
            if (dist <= maxDist) {
                val score = 3_200 - dist * 800 - (tLen - prefLen).coerceAtMost(20) * 15
                if (bestPrefixScore == null || score > bestPrefixScore) {
                    bestPrefixScore = score
                }
            }
        }
        if (bestPrefixScore != null) return bestPrefixScore
    }

    return null
}

/**
 * Computes a relevance score (higher = more relevant) for [target] matching [query],
 * or `null` if [target] does not match [query].
 */
fun fuzzySearchScore(target: String, query: String): Int? {
    if (query.isBlank() || target.isBlank()) return null
    return fuzzySearchScore(precomputeSearchText(target), precomputeSearchQuery(query))
}

fun fuzzySearchScore(target: IndexedSearchText, query: IndexedSearchQuery): Int? {
    if (query.norm.isEmpty() || target.norm.isEmpty()) return null

    // Non-alphanumeric query fallback (e.g. "*#06#" or "+")
    if (query.collapsed.isEmpty()) {
        return if (target.norm.contains(query.norm)) 5_000 else null
    }

    // 1. Exact full match
    if (target.norm == query.norm) return 10_000
    if (target.collapsed == query.collapsed) return 9_500

    // 2. Full string prefix match (with bonus if first token is an exact word match)
    if (target.norm.startsWith(query.norm)) {
        val exactWordBonus = if (target.tokens.firstOrNull() == query.norm) 250 else 0
        return 9_000 + exactWordBonus - (target.norm.length - query.norm.length).coerceAtMost(400)
    }
    if (target.collapsed.startsWith(query.collapsed)) {
        return 8_500 - (target.collapsed.length - query.collapsed.length).coerceAtMost(400)
    }

    val tTokens = target.tokens
    val qTokens = query.tokens
    if (qTokens.isEmpty() || tTokens.isEmpty()) return null

    var bestScore: Int? = null
    fun consider(score: Int?) {
        if (score != null && (bestScore == null || score > bestScore!!)) {
            bestScore = score
        }
    }

    if (qTokens.size == 1) {
        val qTok = qTokens[0]
        for (i in tTokens.indices) {
            val tokScore = scoreSingleTokenMatch(tTokens[i], qTok)
            if (tokScore != null) {
                val posBonus = if (i == 0) 200 else -(i.coerceAtMost(10) * 30)
                consider(tokScore + posBonus)
            }
        }
        // Fallback: substring across token boundaries (e.g. "n s" inside "john smith")
        val normIdx = target.norm.indexOf(query.norm)
        if (normIdx >= 0) {
            consider(6_300 - normIdx.coerceAtMost(100) * 5)
        }
        val colIdx = target.collapsed.indexOf(query.collapsed)
        if (colIdx >= 0) {
            consider(6_000 - colIdx.coerceAtMost(100) * 5)
        }
    } else {
        // Direct phrase substring match across tokens
        val normIdx = target.norm.indexOf(query.norm)
        if (normIdx >= 0) {
            val boundaryBonus = if (normIdx == 0 || !target.norm[normIdx - 1].isLetterOrDigit()) 1_200 else 0
            consider(7_000 + boundaryBonus - normIdx.coerceAtMost(100) * 5)
        }
        val colIdx = target.collapsed.indexOf(query.collapsed)
        if (colIdx >= 0) {
            consider(6_700 - colIdx.coerceAtMost(100) * 5)
        }

        // Token-by-token matching (handles reordered words, skipped middle names, and per-word typos)
        val matchedIndices = IntArray(qTokens.size) { -1 }
        var minTokScore = Int.MAX_VALUE
        var sumTokScore = 0
        var allMatched = true
        val usedIndices = HashSet<Int>(qTokens.size)

        for (qi in qTokens.indices) {
            val qTok = qTokens[qi]
            var bestTokScore = -1
            var bestTi = -1
            for (ti in tTokens.indices) {
                val s = scoreSingleTokenMatch(tTokens[ti], qTok) ?: continue
                // Slightly prefer unused tokens so repeated words match distinct tokens
                val adjusted = if (ti in usedIndices) s - 200 else s
                if (adjusted > bestTokScore) {
                    bestTokScore = adjusted
                    bestTi = ti
                }
            }
            if (bestTi == -1) {
                allMatched = false
                break
            }
            usedIndices.add(bestTi)
            matchedIndices[qi] = bestTi
            if (bestTokScore < minTokScore) minTokScore = bestTokScore
            sumTokScore += bestTokScore
        }

        if (allMatched) {
            var inOrder = true
            for (i in 1 until matchedIndices.size) {
                if (matchedIndices[i] <= matchedIndices[i - 1]) {
                    inOrder = false
                    break
                }
            }
            val avg = sumTokScore / qTokens.size
            val orderBonus = if (inOrder) 500 else 0
            val combined = ((minTokScore * 6L + avg * 4L) / 10L).toInt() + orderBonus
            consider(combined)
        }
    }

    // Collapsed typo fallback: catches missing/extra space + typo (e.g. "jhonsmith" -> "John Smith",
    // or "jo hm" -> "John").
    if (bestScore == null && !query.isPureDigitsCollapsed && query.collapsed.length >= 4 && target.collapsed.length <= 48) {
        val qCol = query.collapsed
        val tCol = target.collapsed
        val maxDist = if (qCol.length <= 6) 1 else 2
        if (abs(tCol.length - qCol.length) <= maxDist) {
            val dist = damerauLevenshteinDistance(tCol, qCol)
            if (dist <= maxDist) {
                consider(3_800 - dist * 800 - abs(tCol.length - qCol.length) * 30)
            }
        } else if (tCol.length > qCol.length && qCol.length >= 5 && sharesStartOrSwap(tCol, qCol)) {
            val minPref = (qCol.length - maxDist).coerceAtLeast(1)
            val maxPref = (qCol.length + maxDist).coerceAtMost(tCol.length - 1)
            for (prefLen in minPref..maxPref) {
                val dist = damerauLevenshteinDistance(tCol.substring(0, prefLen), qCol)
                if (dist <= maxDist) {
                    consider(2_900 - dist * 700 - (tCol.length - prefLen).coerceAtMost(20) * 15)
                }
            }
        }
    }

    return bestScore
}

/**
 * Scores a note / SMS snippet body against [query].
 * Supports multi-word queries in any order, punctuation-insensitive matching, and small typos
 * on non-numeric words without performing expensive whole-body edit-distance checks.
 */
fun scoreNoteOrSnippet(text: String, query: IndexedSearchQuery): Int? {
    if (text.isBlank() || query.norm.isEmpty()) return null
    val indexed = precomputeSearchText(text)
    if (indexed.norm.isEmpty()) return null

    // Direct phrase match
    val directIdx = indexed.norm.indexOf(query.norm)
    if (directIdx >= 0) {
        val boundaryBonus = if (directIdx == 0 || !indexed.norm[directIdx - 1].isLetterOrDigit()) 1_000 else 0
        return 7_500 + boundaryBonus - directIdx.coerceAtMost(200) * 2
    }

    val qTokens = query.tokens
    val tTokens = indexed.tokens
    if (qTokens.isEmpty()) return null
    if (tTokens.isEmpty()) return null

    var minScore = Int.MAX_VALUE
    var sumScore = 0
    for (qTok in qTokens) {
        var bestTok: Int? = null
        for (tTok in tTokens) {
            val s = scoreSingleTokenMatch(tTok, qTok)
            if (s != null && (bestTok == null || s > bestTok)) {
                bestTok = s
            }
        }
        if (bestTok == null) return null
        if (bestTok < minScore) minScore = bestTok
        sumScore += bestTok
    }

    val avg = sumScore / qTokens.size
    return ((minScore * 6L + avg * 4L) / 10L).toInt()
}

/**
 * Returns true if [query] looks like a phone number / dial string rather than a text/name query.
 * Prevents queries like "alice1" from stripping letters and matching every phone number with '1'.
 */
fun isPhoneQueryLike(query: String): Boolean {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return false
    var hasDigit = false
    for (i in 0 until trimmed.length) {
        val ch = trimmed[i]
        when {
            ch.isDigit() -> hasDigit = true
            ch == '+' || ch == '-' || ch == '(' || ch == ')' || ch == '.' || ch == ' ' || ch == '*' || ch == '#' -> {}
            else -> return false
        }
    }
    return hasDigit
}

fun normalizePhoneDigitsOnly(number: String): String {
    if (number.isEmpty()) return ""
    val sb = StringBuilder(number.length)
    for (i in 0 until number.length) {
        val ch = number[i]
        if (ch.isDigit() || ch == '*' || ch == '#') sb.append(ch)
    }
    return sb.toString()
}

fun normalizePhoneCleanWithPlus(number: String): String {
    if (number.isEmpty()) return ""
    val sb = StringBuilder(number.length)
    for (i in 0 until number.length) {
        val ch = number[i]
        if (ch.isDigit() || ch == '*' || ch == '#' || (ch == '+' && sb.isEmpty())) {
            sb.append(ch)
        }
    }
    return sb.toString()
}

/**
 * Scores a phone number against a phone-like query (or already-normalized query digits).
 */
fun scorePhoneNumberMatch(
    phoneDigitsOnly: String,
    phoneCleanWithPlus: String,
    query: IndexedSearchQuery
): Int? {
    if (!query.isPhoneLike || phoneDigitsOnly.isEmpty()) return null
    val qPlus = query.phoneCleanWithPlus
    val qDigits = query.phoneDigitsOnly
    if (qDigits.isEmpty()) return null

    if (qPlus.startsWith("+")) {
        if (phoneCleanWithPlus == qPlus) return 9_800
        if (phoneCleanWithPlus.startsWith(qPlus)) return 8_700
        val idx = phoneCleanWithPlus.indexOf(qPlus)
        if (idx >= 0) return 6_600 - idx.coerceAtMost(30) * 20
        return null
    }

    if (phoneDigitsOnly == qDigits) return 9_800
    if (qDigits.length >= 7 && phoneDigitsOnly.endsWith(qDigits)) return 9_200
    if (phoneDigitsOnly.startsWith(qDigits)) return 8_500
    if (phoneDigitsOnly.endsWith(qDigits)) return 7_500
    val idx = phoneDigitsOnly.indexOf(qDigits)
    if (idx >= 0) return 6_500 - idx.coerceAtMost(30) * 20

    // Trunk-zero fallback: e.g. user dials "0987654321" while contact is "+91 987654321"
    if (qDigits.startsWith("0") && qDigits.length >= 4) {
        val noTrunk = qDigits.dropWhile { it == '0' }
        if (noTrunk.isNotEmpty()) {
            if (phoneDigitsOnly == noTrunk) return 8_900
            if (phoneDigitsOnly.endsWith(noTrunk) && noTrunk.length >= 7) return 8_600
            if (phoneDigitsOnly.startsWith(noTrunk)) return 7_800
            val idx2 = phoneDigitsOnly.indexOf(noTrunk)
            if (idx2 >= 0) return 6_100 - idx2.coerceAtMost(30) * 20
        }
    }
    return null
}

fun scorePhoneNumberMatch(phoneNumber: String, query: IndexedSearchQuery): Int? {
    if (!query.isPhoneLike || phoneNumber.isBlank()) return null
    return scorePhoneNumberMatch(
        phoneDigitsOnly = normalizePhoneDigitsOnly(phoneNumber),
        phoneCleanWithPlus = normalizePhoneCleanWithPlus(phoneNumber),
        query = query
    )
}

fun t9DigitForChar(ch: Char): Char = when (ch) {
    'a', 'b', 'c', 'A', 'B', 'C',
    'а', 'б', 'в', 'г', 'А', 'Б', 'В', 'Г',
    'أ', 'ا', 'ب', 'ت', 'ث', 'پ' -> '2'
    'd', 'e', 'f', 'D', 'E', 'F',
    'д', 'е', 'ё', 'ж', 'з', 'Д', 'Е', 'Ё', 'Ж', 'З',
    'ج', 'چ', 'ح', 'خ', 'د', 'ٹ' -> '3'
    'g', 'h', 'i', 'G', 'H', 'I',
    'и', 'й', 'к', 'л', 'И', 'Й', 'К', 'Л',
    'ذ', 'ر', 'ز', 'س', 'ڈ' -> '4'
    'j', 'k', 'l', 'J', 'K', 'L',
    'м', 'н', 'о', 'п', 'М', 'Н', 'О', 'П',
    'ش', 'ص', 'ض', 'ط', 'ژ', 'ڑ' -> '5'
    'm', 'n', 'o', 'M', 'N', 'O',
    'р', 'с', 'т', 'у', 'Р', 'С', 'Т', 'У',
    'ظ', 'ع', 'غ', 'ف' -> '6'
    'p', 'q', 'r', 's', 'P', 'Q', 'R', 'S',
    'ф', 'х', 'ц', 'ч', 'Ф', 'Х', 'Ц', 'Ч',
    'ق', 'ک', 'ك', 'ل', 'م' -> '7'
    't', 'u', 'v', 'T', 'U', 'V',
    'ш', 'щ', 'ъ', 'ы', 'Ш', 'Щ', 'Ъ', 'Ы',
    'ن', 'ه', 'و', 'ي', 'ی', 'گ' -> '8'
    'w', 'x', 'y', 'z', 'W', 'X', 'Y', 'Z',
    'ь', 'э', 'ю', 'я', 'Ь', 'Э', 'Ю', 'Я',
    'ء', 'آ', 'ة', 'ى', 'ہ' -> '9'
    in '0'..'9' -> ch
    else -> '0'
}

fun convertTextToT9Digits(text: String): String {
    val norm = normalizeSearchText(text)
    val sb = StringBuilder(norm.length)
    for (i in 0 until norm.length) {
        sb.append(t9DigitForChar(norm[i]))
    }
    return sb.toString()
}

data class PrecomputedT9Index(
    val wordT9s: List<String>,
    val collapsedT9: String
)

fun precomputeT9Index(name: String): PrecomputedT9Index {
    val norm = normalizeSearchText(name)
    val tokens = splitAlnumTokens(norm)
    val wordT9s = tokens.map { tok ->
        val sb = StringBuilder(tok.length)
        for (i in 0 until tok.length) {
            sb.append(t9DigitForChar(tok[i]))
        }
        sb.toString()
    }
    val collapsedT9 = wordT9s.joinToString("")
    return PrecomputedT9Index(wordT9s = wordT9s, collapsedT9 = collapsedT9)
}

/**
 * Scores how well a contact's T9 name representation matches [digitQuery] (digits 0-9).
 * Returns `null` if there is no match.
 */
fun scoreT9Match(t9Index: PrecomputedT9Index, digitQuery: String): Int? {
    if (digitQuery.isEmpty() || t9Index.collapsedT9.isEmpty()) return null
    if (!digitQuery.all { it in '0'..'9' }) return null

    if (t9Index.collapsedT9 == digitQuery) return 9_500
    val firstWord = t9Index.wordT9s.firstOrNull()
    if (firstWord != null) {
        if (firstWord == digitQuery) return 9_100
        if (firstWord.startsWith(digitQuery)) {
            return 8_700 - (firstWord.length - digitQuery.length).coerceAtMost(200)
        }
    }
    if (t9Index.collapsedT9.startsWith(digitQuery)) {
        return 7_600 - (t9Index.collapsedT9.length - digitQuery.length).coerceAtMost(200)
    }

    var bestScore: Int? = null
    for (i in t9Index.wordT9s.indices) {
        val w = t9Index.wordT9s[i]
        val score = when {
            w == digitQuery -> 8_300 - i.coerceAtMost(10) * 30
            w.startsWith(digitQuery) -> 7_700 - i.coerceAtMost(10) * 30 - (w.length - digitQuery.length).coerceAtMost(200)
            else -> {
                val idx = w.indexOf(digitQuery)
                if (idx >= 0) 5_600 - i.coerceAtMost(10) * 30 - idx.coerceAtMost(50) * 10 else null
            }
        }
        if (score != null && (bestScore == null || score > bestScore)) {
            bestScore = score
        }
    }
    if (bestScore != null) return bestScore

    val colIdx = t9Index.collapsedT9.indexOf(digitQuery)
    if (colIdx >= 0) {
        return 5_000 - colIdx.coerceAtMost(50) * 10
    }
    return null
}

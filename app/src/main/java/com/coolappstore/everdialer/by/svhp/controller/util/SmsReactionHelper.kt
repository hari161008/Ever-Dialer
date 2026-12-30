package com.coolappstore.everdialer.by.svhp.controller.util

import com.coolappstore.everdialer.by.svhp.modal.data.SmsMessage

/**
 * Formats and parses SMS reaction fallback messages (e.g. `Reacted ❤️ to "Hello"`)
 * so emoji reactions work over standard SMS/MMS with Google Messages, iOS, and Ever Dialer.
 */
object SmsReactionHelper {

    data class ParsedThreadReactions(
        val displayMessages: List<SmsMessage>,
        val reactionByMessageKey: Map<Long, String>
    )

    private sealed interface ParsedAction {
        data class Set(val emoji: String, val snippet: String?, val isAttachment: Boolean) : ParsedAction
        data class Remove(val snippet: String?, val isAttachment: Boolean) : ParsedAction
    }

    private val reactedTextRegex = Regex("""^Reacted\s+(.+?)\s+to\s+"([\s\S]+)"$""")
    private val reactedAttachRegex = Regex("""^Reacted\s+(.+?)\s+to\s+an\s+attachment$""")
    private val removedTextRegex = Regex("""^Removed\s+(.+?)\s+from\s+"([\s\S]+)"$""")
    private val removedAttachRegex = Regex("""^Removed\s+(.+?)\s+from\s+an\s+attachment$""")

    private val iosTapbackMap = mapOf(
        "Loved" to "❤️",
        "Liked" to "👍",
        "Disliked" to "👎",
        "Laughed at" to "😂",
        "Emphasized" to "‼️",
        "Questioned" to "❓"
    )
    private val iosSetRegex = Regex("""^(Loved|Liked|Disliked|Laughed at|Emphasized|Questioned)\s+"([\s\S]+)"$""")
    private val iosRemoveRegex = Regex("""^Removed\s+(?:a heart|a like|a dislike|a laugh|an emphasis|a question mark)\s+from\s+"([\s\S]+)"$""")

    fun messageKey(message: SmsMessage): Long = if (message.isMms) -message.id - 1L else message.id

    fun formatReactionSms(emoji: String, target: SmsMessage): String {
        val snippet = buildSnippet(target.body)
        return if (snippet != null) {
            "Reacted $emoji to \"$snippet\""
        } else {
            "Reacted $emoji to an attachment"
        }
    }

    fun formatRemoveReactionSms(emoji: String, target: SmsMessage): String {
        val snippet = buildSnippet(target.body)
        return if (snippet != null) {
            "Removed $emoji from \"$snippet\""
        } else {
            "Removed $emoji from an attachment"
        }
    }

    fun parseThreadReactions(messages: List<SmsMessage>): ParsedThreadReactions {
        if (messages.isEmpty()) return ParsedThreadReactions(messages, emptyMap())

        val display = ArrayList<SmsMessage>(messages.size)
        val reactions = HashMap<Long, String>()

        for (msg in messages) {
            val action = if (!msg.isMms) parseAction(msg.body) else null
            if (action == null) {
                display.add(msg)
                continue
            }

            val target = findTargetMessage(display, action)
            if (target == null) {
                // Keep unmatched text visible so nothing is silently dropped
                display.add(msg)
                continue
            }

            val key = messageKey(target)
            when (action) {
                is ParsedAction.Set -> reactions[key] = action.emoji
                is ParsedAction.Remove -> reactions.remove(key)
            }
        }

        return ParsedThreadReactions(displayMessages = display, reactionByMessageKey = reactions)
    }

    private fun buildSnippet(rawBody: String): String? {
        val normalized = rawBody.trim().replace(Regex("""\s+"""), " ")
        if (normalized.isEmpty()) return null
        return if (normalized.length > 100) {
            normalized.take(99).trimEnd() + "…"
        } else {
            normalized
        }
    }

    private fun parseAction(rawBody: String): ParsedAction? {
        val body = rawBody.trim()
        if (body.isEmpty()) return null

        reactedTextRegex.matchEntire(body)?.let { m ->
            val emoji = m.groupValues[1].trim()
            val snippet = m.groupValues[2]
            if (emoji.isNotEmpty()) return ParsedAction.Set(emoji, snippet, isAttachment = false)
        }
        reactedAttachRegex.matchEntire(body)?.let { m ->
            val emoji = m.groupValues[1].trim()
            if (emoji.isNotEmpty()) return ParsedAction.Set(emoji, snippet = null, isAttachment = true)
        }
        removedTextRegex.matchEntire(body)?.let { m ->
            return ParsedAction.Remove(snippet = m.groupValues[2], isAttachment = false)
        }
        removedAttachRegex.matchEntire(body)?.let {
            return ParsedAction.Remove(snippet = null, isAttachment = true)
        }
        iosSetRegex.matchEntire(body)?.let { m ->
            val emoji = iosTapbackMap[m.groupValues[1]]
            if (emoji != null) {
                return ParsedAction.Set(emoji, snippet = m.groupValues[2], isAttachment = false)
            }
        }
        iosRemoveRegex.matchEntire(body)?.let { m ->
            return ParsedAction.Remove(snippet = m.groupValues[1], isAttachment = false)
        }
        return null
    }

    private fun findTargetMessage(candidates: List<SmsMessage>, action: ParsedAction): SmsMessage? {
        val isAttachment = when (action) {
            is ParsedAction.Set -> action.isAttachment
            is ParsedAction.Remove -> action.isAttachment
        }
        if (isAttachment) {
            return candidates.lastOrNull { it.isMms }
        }
        val rawSnippet = when (action) {
            is ParsedAction.Set -> action.snippet
            is ParsedAction.Remove -> action.snippet
        } ?: return null

        val normSnippet = normalizeForMatch(rawSnippet)
        if (normSnippet.isEmpty()) return null

        val isTruncated = normSnippet.endsWith("…") || normSnippet.endsWith("...")
        val prefix = when {
            normSnippet.endsWith("…") -> normSnippet.dropLast(1).trimEnd()
            normSnippet.endsWith("...") -> normSnippet.dropLast(3).trimEnd()
            else -> normSnippet
        }

        return candidates.lastOrNull { candidate ->
            val normBody = normalizeForMatch(candidate.body)
            if (normBody.isEmpty()) false
            else if (isTruncated) normBody.startsWith(prefix)
            else normBody == normSnippet
        }
    }

    private fun normalizeForMatch(text: String): String =
        text.trim().replace(Regex("""\s+"""), " ")
}

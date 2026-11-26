package com.vrtualmilitia.vrtual

import org.json.JSONObject

data class ChatMessage(
    val platform: String,
    val sender: String,
    val text: String,
    val isPrivileged: Boolean = false
)

object ChatParsers {

    fun extractYouTubeVideoId(input: String): String {
        val value = input.trim()
        if (Regex("^[A-Za-z0-9_-]{11}$").matches(value)) return value

        val patterns = listOf(
            Regex("""(?:v=|/live/|youtu\.be/|/shorts/)([A-Za-z0-9_-]{11})"""),
            Regex("""youtube\.com/embed/([A-Za-z0-9_-]{11})""")
        )
        for (pattern in patterns) {
            val match = pattern.find(value)
            if (match != null) return match.groupValues[1]
        }
        return ""
    }

    fun parseTwitchIrcLine(rawLine: String, channelOwner: String): ChatMessage? {
        if (!rawLine.contains(" PRIVMSG ")) return null

        val tagSection = if (rawLine.startsWith("@")) rawLine.substringBefore(" ") else ""
        val tags = tagSection.removePrefix("@")
            .split(";")
            .mapNotNull { item ->
                val pair = item.split("=", limit = 2)
                if (pair.size == 2) pair[0] to pair[1] else null
            }.toMap()

        val ircLine = if (rawLine.startsWith("@")) rawLine.substringAfter(" ") else rawLine
        val senderFromPrefix = ircLine.substringAfter(":", "")
            .substringBefore("!")
            .takeIf { it.isNotBlank() }
            ?: return null

        val displayName = tags["display-name"]
            ?.replace("\\s", " ")
            ?.takeIf { it.isNotBlank() }
            ?: senderFromPrefix

        val message = ircLine.substringAfter(" PRIVMSG ", "")
            .substringAfter(" :", "")
            .trim()
        if (message.isBlank()) return null

        val badges = tags["badges"].orEmpty()
        val privileged = badges.contains("broadcaster/") ||
            badges.contains("moderator/") ||
            tags["mod"] == "1" ||
            senderFromPrefix.equals(channelOwner, ignoreCase = true) ||
            displayName.equals(channelOwner, ignoreCase = true)

        return ChatMessage(
            platform = "Twitch",
            sender = displayName,
            text = message,
            isPrivileged = privileged
        )
    }

    fun parseTikTokBridgeJson(jsonText: String, channelOwner: String): ChatMessage? {
        return try {
            val root = JSONObject(jsonText)
            val data = root.optJSONObject("data") ?: root
            val eventType = root.optString("event", root.optString("type", "chat"))
            val isChat = eventType.isBlank() ||
                eventType.equals("chat", ignoreCase = true) ||
                eventType.equals("WebcastChatMessage", ignoreCase = true)
            if (!isChat) return null

            val sender = data.optString("nickname")
                .ifBlank { data.optString("uniqueId") }
                .ifBlank { data.optString("user") }
                .ifBlank { "Viewer" }

            val message = data.optString("comment")
                .ifBlank { data.optString("message") }
                .ifBlank { data.optString("text") }
                .trim()
            if (message.isBlank()) return null

            val privileged = data.optBoolean("isModerator", false) ||
                data.optBoolean("isOwner", false) ||
                sender.equals(channelOwner, ignoreCase = true)

            ChatMessage("TikTok", sender, message, privileged)
        } catch (_: Exception) {
            null
        }
    }

    fun sanitizeForTts(rawText: String, enableSpamFilter: Boolean): String {
        var cleaned = rawText
            .replace(Regex("""https?://\S+""", RegexOption.IGNORE_CASE), "link")
            .replace(Regex("""www\.\S+""", RegexOption.IGNORE_CASE), "link")
            .trim()

        if (!enableSpamFilter) return cleaned

        cleaned = cleaned.replace(Regex("""(.)\1{4,}"""), "$1$1$1")
        val words = cleaned.split(Regex("""\s+""")).filter { it.isNotBlank() }
        val deduped = mutableListOf<String>()
        var previous = ""
        var repeats = 0
        for (word in words) {
            if (word.equals(previous, ignoreCase = true)) {
                repeats++
                if (repeats < 2) deduped.add(word)
            } else {
                previous = word
                repeats = 0
                deduped.add(word)
            }
        }
        cleaned = deduped.joinToString(" ")
        if (cleaned.length > 180) cleaned = cleaned.take(177) + "..."
        return cleaned
    }
}

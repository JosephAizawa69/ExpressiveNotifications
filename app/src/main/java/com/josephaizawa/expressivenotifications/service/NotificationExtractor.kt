package com.josephaizawa.expressivenotifications.service

import com.josephaizawa.expressivenotifications.data.ConversationType

data class RawMessage(
    val sender: String?,
    val text: String?,
    val timestamp: Long?,
)

data class ExtractedMessage(
    val title: String,
    val text: String,
    val postTime: Long,
    val threadKey: String,
    val threadTitle: String,
    val senderName: String,
    val conversationType: ConversationType,
)

/**
 * Pure Kotlin helper for extracting single or stacked MessagingStyle messages
 * and classifying them into People, Groups, Channels, or Other.
 */
object NotificationExtractor {

    private val channelKeywords = listOf(
        "channel",
        "newsletter",
        "broadcast",
        "announcement",
        "updates_feed",
        "public_feed",
    )

    fun extractMessages(
        packageName: String,
        appName: String,
        defaultPostTime: Long,
        channelId: String?,
        shortcutId: String?,
        category: String?,
        isGroupConversation: Boolean?,
        title: String?,
        titleBig: String?,
        conversationTitle: String?,
        text: String?,
        bigText: String?,
        textLines: List<String>?,
        messagingMessages: List<RawMessage>?,
        subText: String?,
    ): List<ExtractedMessage> {
        val cleanTitle = listOfNotNull(
            title?.trim()?.takeIf { it.isNotEmpty() },
            titleBig?.trim()?.takeIf { it.isNotEmpty() },
        ).firstOrNull().orEmpty()

        val cleanConvTitle = conversationTitle?.trim()?.takeIf { it.isNotEmpty() }.orEmpty()
        val cleanSub = subText?.trim()?.takeIf { it.isNotEmpty() }.orEmpty()

        val validMessages = messagingMessages
            .orEmpty()
            .mapNotNull { msg ->
                val body = msg.text?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                val sender = msg.sender?.trim()?.takeIf { it.isNotEmpty() } ?: cleanTitle
                val time = msg.timestamp?.takeIf { it > 0L } ?: defaultPostTime
                Triple(sender, body, time)
            }

        val distinctSenders = validMessages.map { it.first }.filter { it.isNotEmpty() }.toSet()
        val type = classifyConversationType(
            channelId = channelId,
            category = category,
            isGroupConversation = isGroupConversation,
            conversationTitle = cleanConvTitle,
            subText = cleanSub,
            distinctSenderCount = distinctSenders.size,
            hasMessagingStyle = validMessages.isNotEmpty(),
        )

        val threadTitle = when {
            cleanConvTitle.isNotEmpty() -> cleanConvTitle
            cleanTitle.isNotEmpty() -> cleanTitle
            validMessages.isNotEmpty() && validMessages.last().first.isNotEmpty() -> validMessages.last().first
            else -> appName
        }

        val threadKey = buildThreadKey(
            shortcutId = shortcutId,
            threadTitle = threadTitle,
            fallback = packageName,
        )

        if (validMessages.isNotEmpty()) {
            return validMessages.map { (sender, body, time) ->
                ExtractedMessage(
                    title = threadTitle,
                    text = body,
                    postTime = time,
                    threadKey = threadKey,
                    threadTitle = threadTitle,
                    senderName = sender.ifBlank { threadTitle },
                    conversationType = type,
                )
            }
        }

        val cleanBig = bigText?.trim()?.takeIf { it.isNotEmpty() }
        val cleanText = text?.trim()?.takeIf { it.isNotEmpty() }
        val cleanLines = textLines
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.takeIf { it.isNotEmpty() }
            ?.joinToString(separator = "\n")

        val resolvedText = when {
            cleanBig != null && (cleanText == null || cleanBig.length >= cleanText.length) -> cleanBig
            cleanText != null -> cleanText
            cleanLines != null -> cleanLines
            cleanSub.isNotEmpty() -> cleanSub
            else -> ""
        }

        if (threadTitle.isEmpty() && resolvedText.isEmpty()) return emptyList()
        if (cleanTitle.isEmpty() && cleanConvTitle.isEmpty() && resolvedText.isEmpty()) return emptyList()

        return listOf(
            ExtractedMessage(
                title = cleanTitle.ifBlank { threadTitle },
                text = resolvedText,
                postTime = defaultPostTime,
                threadKey = threadKey,
                threadTitle = threadTitle,
                senderName = cleanTitle.ifBlank { threadTitle },
                conversationType = type,
            ),
        )
    }

    fun classifyConversationType(
        channelId: String?,
        category: String?,
        isGroupConversation: Boolean?,
        conversationTitle: String?,
        subText: String?,
        distinctSenderCount: Int,
        hasMessagingStyle: Boolean,
    ): ConversationType {
        val haystack = listOfNotNull(channelId, subText)
            .joinToString(" ")
            .lowercase()

        if (channelKeywords.any { haystack.contains(it) }) {
            return ConversationType.CHANNEL
        }

        if (isGroupConversation == true) {
            return ConversationType.GROUP
        }

        if (hasMessagingStyle && distinctSenderCount > 1) {
            return ConversationType.GROUP
        }

        if (isGroupConversation == false || hasMessagingStyle) {
            return ConversationType.PERSON
        }

        val isMsgCategory = category == "msg" || category == "social" || category == "call"
        if (isMsgCategory) {
            return if (!conversationTitle.isNullOrBlank()) ConversationType.GROUP else ConversationType.PERSON
        }

        return ConversationType.OTHER
    }

    fun buildThreadKey(shortcutId: String?, threadTitle: String, fallback: String): String {
        val shortcut = shortcutId?.trim()?.takeIf { it.isNotEmpty() }
        if (shortcut != null) return "sc:$shortcut"
        val normalized = threadTitle.trim().lowercase().replace(Regex("\\s+"), " ")
        return if (normalized.isNotEmpty()) "t:$normalized" else "pkg:$fallback"
    }

    fun shouldRecordFlags(flags: Int, ongoingFlagMask: Int, groupSummaryFlagMask: Int): Boolean {
        if ((flags and ongoingFlagMask) != 0) return false
        if ((flags and groupSummaryFlagMask) != 0) return false
        return true
    }
}

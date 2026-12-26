package com.josephaizawa.expressivenotifications.data

enum class ConversationType(val storageKey: String, val badgeLabel: String, val filterLabel: String) {
    PERSON("person", "Person", "People"),
    GROUP("group", "Group", "Groups"),
    CHANNEL("channel", "Channel", "Channels"),
    OTHER("other", "Other", "Other");

    companion object {
        fun fromKey(key: String?): ConversationType {
            return entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: OTHER
        }
    }
}

data class NotificationRecord(
    val id: Long = 0L,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postTime: Long,
    val threadKey: String = title.ifBlank { packageName },
    val threadTitle: String = title.ifBlank { appName },
    val senderName: String = "",
    val conversationType: ConversationType = ConversationType.OTHER,
    val notificationKey: String? = null,
    val category: String? = null,
)

data class NotificationThread(
    val packageName: String,
    val appName: String,
    val threadKey: String,
    val threadTitle: String,
    val conversationType: ConversationType,
    val latestPostTime: Long,
    val latestSender: String,
    val latestText: String,
    val messages: List<NotificationRecord>,
) {
    val stackKey: String get() = "$packageName::$threadKey"
    val messageCount: Int get() = messages.size
}

package com.josephaizawa.expressivenotifications.data

/**
 * Pure Kotlin grouper turning flat notification records into stacked conversation threads.
 */
object ThreadGrouper {
    fun groupIntoThreads(records: List<NotificationRecord>): List<NotificationThread> {
        if (records.isEmpty()) return emptyList()

        return records
            .groupBy { "${it.packageName}::${it.threadKey}" }
            .values
            .map { group ->
                val chronological = group.sortedWith(compareBy<NotificationRecord> { it.postTime }.thenBy { it.id })
                val latest = chronological.last()
                val title = latest.threadTitle.ifBlank { latest.title.ifBlank { latest.appName } }
                NotificationThread(
                    packageName = latest.packageName,
                    appName = latest.appName,
                    threadKey = latest.threadKey,
                    threadTitle = title,
                    conversationType = latest.conversationType,
                    latestPostTime = latest.postTime,
                    latestSender = latest.senderName.ifBlank { latest.title },
                    latestText = latest.text.ifBlank { latest.title },
                    messages = chronological,
                )
            }
            .sortedByDescending { it.latestPostTime }
    }
}

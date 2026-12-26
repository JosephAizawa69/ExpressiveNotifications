package com.josephaizawa.expressivenotifications.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Coordinates SQLite reads/writes and pushes live updates to the UI while the app is open.
 * Saves all notifications indefinitely with no cap or auto-deletion.
 */
class NotificationRepository(
    private val dbHelper: NotificationDbHelper,
    val preferencesStore: PreferencesStore,
) {
    private val lock = Any()

    private val _records = MutableStateFlow<List<NotificationRecord>>(emptyList())
    val records: StateFlow<List<NotificationRecord>> = _records.asStateFlow()

    fun refresh() {
        val loaded = synchronized(lock) { dbHelper.getAllRecords() }
        _records.value = loaded
    }

    fun recordNotifications(
        batch: List<NotificationRecord>,
        dedupeWindowMs: Long = DEFAULT_DEDUPE_WINDOW_MS,
    ): Int {
        if (batch.isEmpty()) return 0
        var insertedCount = 0
        synchronized(lock) {
            batch.forEach { record ->
                if (!dbHelper.isDuplicateInThread(
                        packageName = record.packageName,
                        threadKey = record.threadKey,
                        senderName = record.senderName,
                        text = record.text,
                        postTime = record.postTime,
                        windowMs = dedupeWindowMs,
                    )
                ) {
                    if (dbHelper.insertRecord(record) != -1L) {
                        insertedCount++
                    }
                }
            }
        }
        if (insertedCount > 0) {
            refresh()
        }
        return insertedCount
    }

    fun deleteRecord(id: Long) {
        synchronized(lock) { dbHelper.deleteById(id) }
        refresh()
    }

    fun deleteThread(packageName: String, threadKey: String) {
        synchronized(lock) { dbHelper.deleteByThread(packageName, threadKey) }
        refresh()
    }

    fun deleteByPackage(packageName: String) {
        synchronized(lock) { dbHelper.deleteByPackage(packageName) }
        refresh()
    }

    fun clearAll() {
        synchronized(lock) { dbHelper.deleteAll() }
        refresh()
    }

    companion object {
        const val DEFAULT_DEDUPE_WINDOW_MS = 3_000L
    }
}

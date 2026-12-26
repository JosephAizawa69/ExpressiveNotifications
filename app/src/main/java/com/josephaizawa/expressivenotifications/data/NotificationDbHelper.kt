package com.josephaizawa.expressivenotifications.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class NotificationDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_NOTIFICATIONS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PACKAGE_NAME TEXT NOT NULL,
                $COL_APP_NAME TEXT NOT NULL,
                $COL_TITLE TEXT NOT NULL,
                $COL_TEXT TEXT NOT NULL,
                $COL_POST_TIME INTEGER NOT NULL,
                $COL_THREAD_KEY TEXT NOT NULL DEFAULT '',
                $COL_THREAD_TITLE TEXT NOT NULL DEFAULT '',
                $COL_SENDER_NAME TEXT NOT NULL DEFAULT '',
                $COL_CONVERSATION_TYPE TEXT NOT NULL DEFAULT 'other',
                $COL_NOTIFICATION_KEY TEXT,
                $COL_CATEGORY TEXT
            )
            """.trimIndent(),
        )
        createIndexes(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Non-destructive upgrade preserving existing saved history
            db.execSQL("ALTER TABLE $TABLE_NOTIFICATIONS ADD COLUMN $COL_THREAD_KEY TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE $TABLE_NOTIFICATIONS ADD COLUMN $COL_THREAD_TITLE TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE $TABLE_NOTIFICATIONS ADD COLUMN $COL_SENDER_NAME TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE $TABLE_NOTIFICATIONS ADD COLUMN $COL_CONVERSATION_TYPE TEXT NOT NULL DEFAULT 'other'")
            db.execSQL(
                """
                UPDATE $TABLE_NOTIFICATIONS
                SET $COL_THREAD_KEY = CASE WHEN $COL_TITLE != '' THEN lower(trim($COL_TITLE)) ELSE $COL_PACKAGE_NAME END,
                    $COL_THREAD_TITLE = CASE WHEN $COL_TITLE != '' THEN $COL_TITLE ELSE $COL_APP_NAME END,
                    $COL_SENDER_NAME = $COL_TITLE
                """.trimIndent(),
            )
            createIndexes(db)
        }
    }

    private fun createIndexes(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS idx_notifications_post_time ON $TABLE_NOTIFICATIONS ($COL_POST_TIME DESC)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS idx_notifications_package ON $TABLE_NOTIFICATIONS ($COL_PACKAGE_NAME)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS idx_notifications_thread ON $TABLE_NOTIFICATIONS ($COL_PACKAGE_NAME, $COL_THREAD_KEY)",
        )
    }

    fun insertRecord(record: NotificationRecord): Long {
        val values = ContentValues().apply {
            put(COL_PACKAGE_NAME, record.packageName)
            put(COL_APP_NAME, record.appName)
            put(COL_TITLE, record.title)
            put(COL_TEXT, record.text)
            put(COL_POST_TIME, record.postTime)
            put(COL_THREAD_KEY, record.threadKey)
            put(COL_THREAD_TITLE, record.threadTitle)
            put(COL_SENDER_NAME, record.senderName)
            put(COL_CONVERSATION_TYPE, record.conversationType.storageKey)
            put(COL_NOTIFICATION_KEY, record.notificationKey)
            put(COL_CATEGORY, record.category)
        }
        return writableDatabase.insert(TABLE_NOTIFICATIONS, null, values)
    }

    fun isDuplicateInThread(
        packageName: String,
        threadKey: String,
        senderName: String,
        text: String,
        postTime: Long,
        windowMs: Long,
    ): Boolean {
        val minTime = postTime - windowMs
        val maxTime = postTime + windowMs
        val cursor = readableDatabase.rawQuery(
            """
            SELECT 1 FROM $TABLE_NOTIFICATIONS
            WHERE $COL_PACKAGE_NAME = ?
              AND $COL_THREAD_KEY = ?
              AND $COL_SENDER_NAME = ?
              AND $COL_TEXT = ?
              AND $COL_POST_TIME >= ?
              AND $COL_POST_TIME <= ?
            LIMIT 1
            """.trimIndent(),
            arrayOf(packageName, threadKey, senderName, text, minTime.toString(), maxTime.toString()),
        )
        cursor.use {
            return it.moveToFirst()
        }
    }

    fun getAllRecords(): List<NotificationRecord> {
        val results = ArrayList<NotificationRecord>()
        val cursor = readableDatabase.query(
            TABLE_NOTIFICATIONS,
            null,
            null,
            null,
            null,
            null,
            "$COL_POST_TIME DESC, $COL_ID DESC",
            null,
        )
        cursor.use { c ->
            val idIdx = c.getColumnIndexOrThrow(COL_ID)
            val pkgIdx = c.getColumnIndexOrThrow(COL_PACKAGE_NAME)
            val appIdx = c.getColumnIndexOrThrow(COL_APP_NAME)
            val titleIdx = c.getColumnIndexOrThrow(COL_TITLE)
            val textIdx = c.getColumnIndexOrThrow(COL_TEXT)
            val timeIdx = c.getColumnIndexOrThrow(COL_POST_TIME)
            val threadKeyIdx = c.getColumnIndexOrThrow(COL_THREAD_KEY)
            val threadTitleIdx = c.getColumnIndexOrThrow(COL_THREAD_TITLE)
            val senderIdx = c.getColumnIndexOrThrow(COL_SENDER_NAME)
            val typeIdx = c.getColumnIndexOrThrow(COL_CONVERSATION_TYPE)
            val keyIdx = c.getColumnIndexOrThrow(COL_NOTIFICATION_KEY)
            val catIdx = c.getColumnIndexOrThrow(COL_CATEGORY)

            while (c.moveToNext()) {
                val pkg = c.getString(pkgIdx)
                val app = c.getString(appIdx)
                val title = c.getString(titleIdx)
                val rawThreadKey = c.getString(threadKeyIdx)
                val rawThreadTitle = c.getString(threadTitleIdx)
                results.add(
                    NotificationRecord(
                        id = c.getLong(idIdx),
                        packageName = pkg,
                        appName = app,
                        title = title,
                        text = c.getString(textIdx),
                        postTime = c.getLong(timeIdx),
                        threadKey = rawThreadKey.ifBlank { title.lowercase().ifBlank { pkg } },
                        threadTitle = rawThreadTitle.ifBlank { title.ifBlank { app } },
                        senderName = c.getString(senderIdx),
                        conversationType = ConversationType.fromKey(c.getString(typeIdx)),
                        notificationKey = if (c.isNull(keyIdx)) null else c.getString(keyIdx),
                        category = if (c.isNull(catIdx)) null else c.getString(catIdx),
                    ),
                )
            }
        }
        return results
    }

    fun deleteById(id: Long): Int {
        return writableDatabase.delete(
            TABLE_NOTIFICATIONS,
            "$COL_ID = ?",
            arrayOf(id.toString()),
        )
    }

    fun deleteByThread(packageName: String, threadKey: String): Int {
        return writableDatabase.delete(
            TABLE_NOTIFICATIONS,
            "$COL_PACKAGE_NAME = ? AND $COL_THREAD_KEY = ?",
            arrayOf(packageName, threadKey),
        )
    }

    fun deleteByPackage(packageName: String): Int {
        return writableDatabase.delete(
            TABLE_NOTIFICATIONS,
            "$COL_PACKAGE_NAME = ?",
            arrayOf(packageName),
        )
    }

    fun deleteAll(): Int {
        return writableDatabase.delete(TABLE_NOTIFICATIONS, null, null)
    }

    companion object {
        private const val DATABASE_NAME = "expressive_notifications.db"
        private const val DATABASE_VERSION = 2

        private const val TABLE_NOTIFICATIONS = "notifications"
        private const val COL_ID = "id"
        private const val COL_PACKAGE_NAME = "package_name"
        private const val COL_APP_NAME = "app_name"
        private const val COL_TITLE = "title"
        private const val COL_TEXT = "text"
        private const val COL_POST_TIME = "post_time"
        private const val COL_THREAD_KEY = "thread_key"
        private const val COL_THREAD_TITLE = "thread_title"
        private const val COL_SENDER_NAME = "sender_name"
        private const val COL_CONVERSATION_TYPE = "conversation_type"
        private const val COL_NOTIFICATION_KEY = "notification_key"
        private const val COL_CATEGORY = "category"
    }
}

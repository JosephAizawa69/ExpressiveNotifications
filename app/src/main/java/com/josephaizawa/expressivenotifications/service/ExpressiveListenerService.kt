package com.josephaizawa.expressivenotifications.service

import android.app.Notification
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.josephaizawa.expressivenotifications.ExpressiveApp
import com.josephaizawa.expressivenotifications.data.NotificationRecord
import java.util.concurrent.Executors

class ExpressiveListenerService : NotificationListenerService() {

    private val executor = Executors.newSingleThreadExecutor()

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val app = application as? ExpressiveApp ?: return
        val pkg = sbn.packageName ?: return

        // Never record our own notifications
        if (pkg == packageName) return

        // Manual app allow-list (always active when Notification Access is granted)
        if (!app.preferencesStore.isPackageSelected(pkg)) return

        val notification = sbn.notification ?: return
        if (!NotificationExtractor.shouldRecordFlags(
                flags = notification.flags,
                ongoingFlagMask = Notification.FLAG_ONGOING_EVENT,
                groupSummaryFlagMask = Notification.FLAG_GROUP_SUMMARY,
            )
        ) {
            return
        }

        val extras = notification.extras ?: Bundle.EMPTY
        val postTime = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis()
        val channelId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) notification.channelId else null
        val shortcutId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) notification.shortcutId else null
        val isGroupConv = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            extras.containsKey(Notification.EXTRA_IS_GROUP_CONVERSATION)
        ) {
            extras.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION)
        } else {
            null
        }

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val titleBig = extras.getCharSequence(Notification.EXTRA_TITLE_BIG)?.toString()
        val conversationTitle = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()
        val textLines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.mapNotNull { it?.toString() }
        val messagingMessages = extractAllMessages(extras)

        val key = sbn.key
        val category = notification.category

        executor.execute {
            val appName = app.installedAppsProvider.getAppName(pkg)
            val extracted = NotificationExtractor.extractMessages(
                packageName = pkg,
                appName = appName,
                defaultPostTime = postTime,
                channelId = channelId,
                shortcutId = shortcutId,
                category = category,
                isGroupConversation = isGroupConv,
                title = title,
                titleBig = titleBig,
                conversationTitle = conversationTitle,
                text = text,
                bigText = bigText,
                textLines = textLines,
                messagingMessages = messagingMessages,
                subText = subText,
            )

            val records = extracted
                .filter { app.preferencesStore.shouldRecordType(it.conversationType) }
                .map { msg ->
                    NotificationRecord(
                        packageName = pkg,
                        appName = appName,
                        title = msg.title,
                        text = msg.text,
                        postTime = msg.postTime,
                        threadKey = msg.threadKey,
                        threadTitle = msg.threadTitle,
                        senderName = msg.senderName,
                        conversationType = msg.conversationType,
                        notificationKey = key,
                        category = category,
                    )
                }

            if (records.isNotEmpty()) {
                app.repository.recordNotifications(records)
            }
        }
    }

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }

    private fun extractAllMessages(extras: Bundle): List<RawMessage>? {
        val messages: Array<out Parcelable>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelableArray(Notification.EXTRA_MESSAGES, Parcelable::class.java)
        } else {
            @Suppress("DEPRECATION")
            extras.getParcelableArray(Notification.EXTRA_MESSAGES)
        }
        if (messages.isNullOrEmpty()) return null

        return messages.mapNotNull { parcel ->
            val bundle = parcel as? Bundle ?: return@mapNotNull null
            val text = bundle.getCharSequence("text")?.toString()
            val sender = bundle.getCharSequence("sender")?.toString()
                ?: extractSenderPersonName(bundle)
            val timestamp = bundle.getLong("time", 0L).takeIf { it > 0L }
            RawMessage(sender = sender, text = text, timestamp = timestamp)
        }.takeIf { it.isNotEmpty() }
    }

    private fun extractSenderPersonName(bundle: Bundle): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val person = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                bundle.getParcelable("sender_person", android.app.Person::class.java)
            } else {
                @Suppress("DEPRECATION")
                bundle.getParcelable<android.app.Person>("sender_person")
            }
            return person?.name?.toString()
        }
        return null
    }
}

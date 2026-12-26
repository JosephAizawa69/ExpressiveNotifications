package com.josephaizawa.expressivenotifications

import com.josephaizawa.expressivenotifications.data.ConversationType
import com.josephaizawa.expressivenotifications.service.NotificationExtractor
import com.josephaizawa.expressivenotifications.service.RawMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationExtractorTest {

    @Test
    fun classifiesGroupConversationAndExtractsAllMessages() {
        val result = NotificationExtractor.extractMessages(
            packageName = "org.telegram.messenger",
            appName = "Telegram",
            defaultPostTime = 1_000L,
            channelId = "groups_messages",
            shortcutId = "grp_42",
            category = "msg",
            isGroupConversation = true,
            title = "Alex",
            titleBig = null,
            conversationTitle = "Weekend Crew",
            text = "On my way!",
            bigText = null,
            textLines = null,
            messagingMessages = listOf(
                RawMessage(sender = "Sam", text = "Anyone free at 4?", timestamp = 900L),
                RawMessage(sender = "Alex", text = "On my way!", timestamp = 1_000L),
            ),
            subText = null,
        )

        assertEquals(2, result.size)
        assertEquals(ConversationType.GROUP, result[0].conversationType)
        assertEquals("sc:grp_42", result[0].threadKey)
        assertEquals("Weekend Crew", result[0].threadTitle)
        assertEquals("Sam", result[0].senderName)
        assertEquals("Alex", result[1].senderName)
    }

    @Test
    fun classifiesDirectPersonConversation() {
        val result = NotificationExtractor.extractMessages(
            packageName = "com.whatsapp",
            appName = "WhatsApp",
            defaultPostTime = 2_000L,
            channelId = "chat_messages",
            shortcutId = null,
            category = "msg",
            isGroupConversation = false,
            title = "Maya",
            titleBig = null,
            conversationTitle = null,
            text = "Hey!",
            bigText = null,
            textLines = null,
            messagingMessages = listOf(
                RawMessage(sender = "Maya", text = "Hey!", timestamp = 2_000L),
            ),
            subText = null,
        )

        assertEquals(1, result.size)
        assertEquals(ConversationType.PERSON, result[0].conversationType)
        assertEquals("t:maya", result[0].threadKey)
    }

    @Test
    fun classifiesChannelByChannelIdHint() {
        val result = NotificationExtractor.extractMessages(
            packageName = "org.telegram.messenger",
            appName = "Telegram",
            defaultPostTime = 3_000L,
            channelId = "channel_updates_1",
            shortcutId = null,
            category = "msg",
            isGroupConversation = true,
            title = "Android Design Drop",
            titleBig = null,
            conversationTitle = "Android Design Drop",
            text = "New update available",
            bigText = null,
            textLines = null,
            messagingMessages = null,
            subText = null,
        )

        assertEquals(1, result.size)
        assertEquals(ConversationType.CHANNEL, result[0].conversationType)
    }

    @Test
    fun classifiesNonMessagingAlertAsOtherAndPrefersBigText() {
        val result = NotificationExtractor.extractMessages(
            packageName = "com.delivery.app",
            appName = "Deliveries",
            defaultPostTime = 4_000L,
            channelId = "order_status",
            shortcutId = null,
            category = "status",
            isGroupConversation = null,
            title = "Order #123",
            titleBig = null,
            conversationTitle = null,
            text = "Arriving...",
            bigText = "Arriving today between 2 PM and 5 PM.",
            textLines = null,
            messagingMessages = null,
            subText = null,
        )

        assertEquals(1, result.size)
        assertEquals(ConversationType.OTHER, result[0].conversationType)
        assertEquals("Arriving today between 2 PM and 5 PM.", result[0].text)
    }

    @Test
    fun returnsEmptyWhenAllContentIsBlank() {
        val result = NotificationExtractor.extractMessages(
            packageName = "com.example",
            appName = "Example",
            defaultPostTime = 5_000L,
            channelId = null,
            shortcutId = null,
            category = null,
            isGroupConversation = null,
            title = "  ",
            titleBig = null,
            conversationTitle = null,
            text = "",
            bigText = null,
            textLines = emptyList(),
            messagingMessages = null,
            subText = null,
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun filtersOngoingAndGroupSummaryFlags() {
        val ongoing = 0x00000002
        val groupSummary = 0x00000200

        assertTrue(NotificationExtractor.shouldRecordFlags(0, ongoing, groupSummary))
        assertFalse(NotificationExtractor.shouldRecordFlags(ongoing, ongoing, groupSummary))
        assertFalse(NotificationExtractor.shouldRecordFlags(groupSummary, ongoing, groupSummary))
    }
}

package com.josephaizawa.expressivenotifications

import com.josephaizawa.expressivenotifications.data.ConversationType
import com.josephaizawa.expressivenotifications.data.NotificationRecord
import com.josephaizawa.expressivenotifications.data.ThreadGrouper
import org.junit.Assert.assertEquals
import org.junit.Test

class ThreadGrouperTest {

    @Test
    fun stacksMessagesFromSamePersonOrGroupAndOrdersByLatest() {
        val records = listOf(
            NotificationRecord(
                id = 1,
                packageName = "org.telegram.messenger",
                appName = "Telegram",
                title = "Weekend Crew",
                text = "Anyone free?",
                postTime = 1_000L,
                threadKey = "sc:grp1",
                threadTitle = "Weekend Crew",
                senderName = "Sam",
                conversationType = ConversationType.GROUP,
            ),
            NotificationRecord(
                id = 2,
                packageName = "com.whatsapp",
                appName = "WhatsApp",
                title = "Maya",
                text = "See you tonight!",
                postTime = 2_000L,
                threadKey = "t:maya",
                threadTitle = "Maya",
                senderName = "Maya",
                conversationType = ConversationType.PERSON,
            ),
            NotificationRecord(
                id = 3,
                packageName = "org.telegram.messenger",
                appName = "Telegram",
                title = "Weekend Crew",
                text = "On my way!",
                postTime = 3_000L,
                threadKey = "sc:grp1",
                threadTitle = "Weekend Crew",
                senderName = "Alex",
                conversationType = ConversationType.GROUP,
            ),
        )

        val threads = ThreadGrouper.groupIntoThreads(records)
        assertEquals(2, threads.size)

        // Most recent thread first
        assertEquals("Weekend Crew", threads[0].threadTitle)
        assertEquals(2, threads[0].messageCount)
        assertEquals("Alex", threads[0].latestSender)
        assertEquals("On my way!", threads[0].latestText)
        assertEquals("Anyone free?", threads[0].messages.first().text)

        assertEquals("Maya", threads[1].threadTitle)
        assertEquals(1, threads[1].messageCount)
    }
}

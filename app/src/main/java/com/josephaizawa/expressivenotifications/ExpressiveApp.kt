package com.josephaizawa.expressivenotifications

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.service.notification.NotificationListenerService
import com.josephaizawa.expressivenotifications.data.InstalledAppsProvider
import com.josephaizawa.expressivenotifications.data.NotificationDbHelper
import com.josephaizawa.expressivenotifications.data.NotificationRepository
import com.josephaizawa.expressivenotifications.data.PreferencesStore
import com.josephaizawa.expressivenotifications.service.ExpressiveListenerService

class ExpressiveApp : Application() {

    lateinit var dbHelper: NotificationDbHelper
        private set

    lateinit var preferencesStore: PreferencesStore
        private set

    lateinit var installedAppsProvider: InstalledAppsProvider
        private set

    lateinit var repository: NotificationRepository
        private set

    override fun onCreate() {
        super.onCreate()
        dbHelper = NotificationDbHelper(this)
        preferencesStore = PreferencesStore(this)
        installedAppsProvider = InstalledAppsProvider(this)
        repository = NotificationRepository(dbHelper, preferencesStore)
        repository.refresh()
    }

    companion object {
        fun isNotificationAccessGranted(context: Context): Boolean {
            val enabledListeners = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners",
            ) ?: return false
            val target = ComponentName(context, ExpressiveListenerService::class.java).flattenToString()
            return enabledListeners.split(':').any { entry ->
                entry.equals(target, ignoreCase = true) ||
                    entry.contains(context.packageName)
            }
        }

        /**
         * Asks Android to rebind the notification listener on resume if an aggressive OEM killed it.
         */
        fun requestListenerRebindIfAllowed(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isNotificationAccessGranted(context)) {
                runCatching {
                    NotificationListenerService.requestRebind(
                        ComponentName(context, ExpressiveListenerService::class.java),
                    )
                }
            }
        }
    }
}

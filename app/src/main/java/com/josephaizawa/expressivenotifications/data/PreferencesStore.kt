package com.josephaizawa.expressivenotifications.data

import android.content.Context
import android.content.SharedPreferences
import com.josephaizawa.expressivenotifications.ui.theme.AppThemeMode
import com.josephaizawa.expressivenotifications.ui.theme.ReadabilitySettings
import com.josephaizawa.expressivenotifications.ui.theme.TextSizeScale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Stores manually selected package names, recording toggles, Theme mode, and Readability settings locally.
 * Starts with zero apps selected so the user picks every app manually.
 * People, Groups, Channels, and Other all start enabled for every selected app.
 */
class PreferencesStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _selectedPackages = MutableStateFlow(loadSelectedPackages())
    val selectedPackages: StateFlow<Set<String>> = _selectedPackages.asStateFlow()

    private val _showSystemApps = MutableStateFlow(prefs.getBoolean(KEY_SHOW_SYSTEM_APPS, false))
    val showSystemApps: StateFlow<Boolean> = _showSystemApps.asStateFlow()

    private val _themeMode = MutableStateFlow(AppThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, null)))
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _readability = MutableStateFlow(loadReadability())
    val readability: StateFlow<ReadabilitySettings> = _readability.asStateFlow()

    private val _recordPeople = MutableStateFlow(prefs.getBoolean(KEY_RECORD_PEOPLE, true))
    val recordPeople: StateFlow<Boolean> = _recordPeople.asStateFlow()

    private val _recordGroups = MutableStateFlow(prefs.getBoolean(KEY_RECORD_GROUPS, true))
    val recordGroups: StateFlow<Boolean> = _recordGroups.asStateFlow()

    private val _recordChannels = MutableStateFlow(prefs.getBoolean(KEY_RECORD_CHANNELS, true))
    val recordChannels: StateFlow<Boolean> = _recordChannels.asStateFlow()

    private val _recordOther = MutableStateFlow(prefs.getBoolean(KEY_RECORD_OTHER, true))
    val recordOther: StateFlow<Boolean> = _recordOther.asStateFlow()

    private fun loadSelectedPackages(): Set<String> {
        return prefs.getStringSet(KEY_SELECTED_PACKAGES, emptySet())?.toSet() ?: emptySet()
    }

    private fun loadReadability(): ReadabilitySettings {
        return ReadabilitySettings(
            textSize = TextSizeScale.fromKey(prefs.getString(KEY_TEXT_SIZE, null)),
            highContrast = prefs.getBoolean(KEY_HIGH_CONTRAST, false),
            boldText = prefs.getBoolean(KEY_BOLD_TEXT, false),
            reduceTransparency = prefs.getBoolean(KEY_REDUCE_TRANSPARENCY, false),
            reduceMotion = prefs.getBoolean(KEY_REDUCE_MOTION, false),
        )
    }

    fun isPackageSelected(packageName: String): Boolean = _selectedPackages.value.contains(packageName)

    fun shouldRecordType(type: ConversationType): Boolean {
        return when (type) {
            ConversationType.PERSON -> _recordPeople.value
            ConversationType.GROUP -> _recordGroups.value
            ConversationType.CHANNEL -> _recordChannels.value
            ConversationType.OTHER -> _recordOther.value
        }
    }

    fun setPackageSelected(packageName: String, selected: Boolean) {
        val updated = _selectedPackages.value.toMutableSet()
        if (selected) updated.add(packageName) else updated.remove(packageName)
        val immutable = updated.toSet()
        prefs.edit().putStringSet(KEY_SELECTED_PACKAGES, immutable).apply()
        _selectedPackages.value = immutable
    }

    fun setShowSystemApps(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_SYSTEM_APPS, show).apply()
        _showSystemApps.value = show
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.storageKey).apply()
        _themeMode.value = mode
    }

    fun setTextSize(scale: TextSizeScale) {
        prefs.edit().putString(KEY_TEXT_SIZE, scale.storageKey).apply()
        _readability.value = _readability.value.copy(textSize = scale)
    }

    fun setHighContrast(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HIGH_CONTRAST, enabled).apply()
        _readability.value = _readability.value.copy(highContrast = enabled)
    }

    fun setBoldText(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BOLD_TEXT, enabled).apply()
        _readability.value = _readability.value.copy(boldText = enabled)
    }

    fun setReduceTransparency(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REDUCE_TRANSPARENCY, enabled).apply()
        _readability.value = _readability.value.copy(reduceTransparency = enabled)
    }

    fun setReduceMotion(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REDUCE_MOTION, enabled).apply()
        _readability.value = _readability.value.copy(reduceMotion = enabled)
    }

    fun setRecordType(type: ConversationType, enabled: Boolean) {
        val key = when (type) {
            ConversationType.PERSON -> KEY_RECORD_PEOPLE
            ConversationType.GROUP -> KEY_RECORD_GROUPS
            ConversationType.CHANNEL -> KEY_RECORD_CHANNELS
            ConversationType.OTHER -> KEY_RECORD_OTHER
        }
        prefs.edit().putBoolean(key, enabled).apply()
        when (type) {
            ConversationType.PERSON -> _recordPeople.value = enabled
            ConversationType.GROUP -> _recordGroups.value = enabled
            ConversationType.CHANNEL -> _recordChannels.value = enabled
            ConversationType.OTHER -> _recordOther.value = enabled
        }
    }

    fun refreshFromDisk() {
        _selectedPackages.value = loadSelectedPackages()
        _themeMode.value = AppThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, null))
        _readability.value = loadReadability()
        _recordPeople.value = prefs.getBoolean(KEY_RECORD_PEOPLE, true)
        _recordGroups.value = prefs.getBoolean(KEY_RECORD_GROUPS, true)
        _recordChannels.value = prefs.getBoolean(KEY_RECORD_CHANNELS, true)
        _recordOther.value = prefs.getBoolean(KEY_RECORD_OTHER, true)
    }

    companion object {
        private const val PREFS_NAME = "expressive_notifications_prefs"
        private const val KEY_SELECTED_PACKAGES = "selected_packages"
        private const val KEY_SHOW_SYSTEM_APPS = "show_system_apps"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_TEXT_SIZE = "readability_text_size"
        private const val KEY_HIGH_CONTRAST = "readability_high_contrast"
        private const val KEY_BOLD_TEXT = "readability_bold_text"
        private const val KEY_REDUCE_TRANSPARENCY = "readability_reduce_transparency"
        private const val KEY_REDUCE_MOTION = "readability_reduce_motion"
        private const val KEY_RECORD_PEOPLE = "record_people"
        private const val KEY_RECORD_GROUPS = "record_groups"
        private const val KEY_RECORD_CHANNELS = "record_channels"
        private const val KEY_RECORD_OTHER = "record_other"
    }
}

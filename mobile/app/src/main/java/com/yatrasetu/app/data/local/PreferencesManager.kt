package com.yatrasetu.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.yatrasetu.app.config.AppConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.yatraPrefs: DataStore<Preferences> by preferencesDataStore(name = "yatrasetu_settings")

data class DemoSessionState(
    val isDemoSignedIn: Boolean = false,
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val homeStation: String = "Visakhapatnam (VSKP)"
)

data class AppUiSettings(
    val darkModeEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val accessibilityLargeText: Boolean = false,
    val incognitoModeEnabled: Boolean = false,
    val verifiedIdLabel: String = "Aadhaar **** 4821 · Verified",
    val favoriteTempleIdsCsv: String = "tirupati,golden_temple"
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val LAMBDA_URL_OVERRIDE = stringPreferencesKey("lambda_url_override")
        val DEMO_SIGNED_IN = booleanPreferencesKey("demo_signed_in")
        val DEMO_UID = stringPreferencesKey("demo_uid")
        val DEMO_NAME = stringPreferencesKey("demo_name")
        val DEMO_EMAIL = stringPreferencesKey("demo_email")
        val DEMO_HOME_STATION = stringPreferencesKey("demo_home_station")
        val DARK_MODE = booleanPreferencesKey("dark_mode_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val ACCESSIBILITY_LARGE_TEXT = booleanPreferencesKey("accessibility_large_text")
        val INCOGNITO_MODE = booleanPreferencesKey("incognito_mode_enabled")
        val VERIFIED_ID_LABEL = stringPreferencesKey("verified_id_label")
        val FAVORITE_TEMPLE_IDS = stringPreferencesKey("favorite_temple_ids")
        val COMMUNITY_CACHE_JSON = stringPreferencesKey("community_cache_json")
        val CART_CACHE_PREFIX = "cart_cache_json_"
        val AUTO_SEEDED_ONCE = booleanPreferencesKey("auto_seeded_once")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    }

    val languageCode: Flow<String> = context.yatraPrefs.data.map { prefs ->
        prefs[Keys.LANGUAGE] ?: "en"
    }

    val lambdaEndpointUrl: Flow<String> = context.yatraPrefs.data.map { prefs ->
        prefs[Keys.LAMBDA_URL_OVERRIDE]?.takeIf { it.isNotBlank() } ?: AppConfig.FULL_ENDPOINT_URL
    }

    val demoSession: Flow<DemoSessionState> = context.yatraPrefs.data.map { prefs ->
        DemoSessionState(
            isDemoSignedIn = prefs[Keys.DEMO_SIGNED_IN] ?: false,
            uid = prefs[Keys.DEMO_UID] ?: "",
            name = prefs[Keys.DEMO_NAME] ?: "",
            email = prefs[Keys.DEMO_EMAIL] ?: "",
            homeStation = prefs[Keys.DEMO_HOME_STATION] ?: "Visakhapatnam (VSKP)"
        )
    }

    val appUiSettings: Flow<AppUiSettings> = context.yatraPrefs.data.map { prefs ->
        AppUiSettings(
            darkModeEnabled = prefs[Keys.DARK_MODE] ?: false,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            accessibilityLargeText = prefs[Keys.ACCESSIBILITY_LARGE_TEXT] ?: false,
            incognitoModeEnabled = prefs[Keys.INCOGNITO_MODE] ?: false,
            verifiedIdLabel = prefs[Keys.VERIFIED_ID_LABEL] ?: "Aadhaar **** 4821 · Verified",
            favoriteTempleIdsCsv = prefs[Keys.FAVORITE_TEMPLE_IDS] ?: "tirupati,golden_temple"
        )
    }

    val communityCacheJson: Flow<String> = context.yatraPrefs.data.map { prefs ->
        prefs[Keys.COMMUNITY_CACHE_JSON].orEmpty()
    }

    fun cartCacheJson(uid: String): Flow<String> = context.yatraPrefs.data.map { prefs ->
        prefs[stringPreferencesKey("${Keys.CART_CACHE_PREFIX}$uid")].orEmpty()
    }

    val hasAutoSeededOnce: Flow<Boolean> = context.yatraPrefs.data.map { prefs ->
        prefs[Keys.AUTO_SEEDED_ONCE] ?: false
    }

    val hasCompletedOnboarding: Flow<Boolean> = context.yatraPrefs.data.map { prefs ->
        prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false
    }

    suspend fun setLanguage(code: String) {
        context.yatraPrefs.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setLambdaEndpointUrl(url: String) {
        context.yatraPrefs.edit { it[Keys.LAMBDA_URL_OVERRIDE] = url.trim() }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.yatraPrefs.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.yatraPrefs.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setAccessibilityLargeText(enabled: Boolean) {
        context.yatraPrefs.edit { it[Keys.ACCESSIBILITY_LARGE_TEXT] = enabled }
    }

    suspend fun setIncognitoMode(enabled: Boolean) {
        context.yatraPrefs.edit { it[Keys.INCOGNITO_MODE] = enabled }
    }

    suspend fun setVerifiedIdLabel(label: String) {
        context.yatraPrefs.edit { it[Keys.VERIFIED_ID_LABEL] = label.trim() }
    }

    suspend fun setCommunityCacheJson(json: String) {
        context.yatraPrefs.edit { it[Keys.COMMUNITY_CACHE_JSON] = json }
    }

    suspend fun setCartCacheJson(uid: String, json: String) {
        if (uid.isBlank()) return
        context.yatraPrefs.edit {
            it[stringPreferencesKey("${Keys.CART_CACHE_PREFIX}$uid")] = json
        }
    }

    suspend fun markAutoSeededOnce() {
        context.yatraPrefs.edit { it[Keys.AUTO_SEEDED_ONCE] = true }
    }

    suspend fun markOnboardingCompleted() {
        context.yatraPrefs.edit { it[Keys.HAS_COMPLETED_ONBOARDING] = true }
    }

    suspend fun updateDemoIdentity(name: String, email: String, homeStation: String) {
        context.yatraPrefs.edit {
            if (name.isNotBlank()) it[Keys.DEMO_NAME] = name.trim()
            if (email.isNotBlank()) it[Keys.DEMO_EMAIL] = email.trim()
            if (homeStation.isNotBlank()) it[Keys.DEMO_HOME_STATION] = homeStation.trim()
        }
    }

    suspend fun saveDemoSession(uid: String, name: String, email: String, homeStation: String) {
        context.yatraPrefs.edit {
            it[Keys.DEMO_SIGNED_IN] = true
            it[Keys.DEMO_UID] = uid
            it[Keys.DEMO_NAME] = name
            it[Keys.DEMO_EMAIL] = email
            it[Keys.DEMO_HOME_STATION] = homeStation
        }
    }

    suspend fun clearDemoSession() {
        context.yatraPrefs.edit {
            it[Keys.DEMO_SIGNED_IN] = false
            it[Keys.DEMO_UID] = ""
            it[Keys.DEMO_NAME] = ""
            it[Keys.DEMO_EMAIL] = ""
        }
    }
}

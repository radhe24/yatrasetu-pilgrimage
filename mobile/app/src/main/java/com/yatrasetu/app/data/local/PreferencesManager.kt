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

class PreferencesManager(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val LAMBDA_URL_OVERRIDE = stringPreferencesKey("lambda_url_override")
        val DEMO_SIGNED_IN = booleanPreferencesKey("demo_signed_in")
        val DEMO_UID = stringPreferencesKey("demo_uid")
        val DEMO_NAME = stringPreferencesKey("demo_name")
        val DEMO_EMAIL = stringPreferencesKey("demo_email")
        val DEMO_HOME_STATION = stringPreferencesKey("demo_home_station")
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

    suspend fun setLanguage(code: String) {
        context.yatraPrefs.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setLambdaEndpointUrl(url: String) {
        context.yatraPrefs.edit { it[Keys.LAMBDA_URL_OVERRIDE] = url.trim() }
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

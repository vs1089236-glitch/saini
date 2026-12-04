package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "toppay_session")

class SessionPreferences(private val context: Context) {
    private val activeMobileKey = stringPreferencesKey("active_mobile_number")
    private val isAdminSessionKey = booleanPreferencesKey("is_admin_session")

    val activeMobileFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[activeMobileKey]
    }

    val isAdminSessionFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[isAdminSessionKey] ?: false
    }

    suspend fun saveSession(mobileNumber: String) {
        context.dataStore.edit { prefs ->
            prefs[activeMobileKey] = mobileNumber
            prefs[isAdminSessionKey] = false
        }
    }

    suspend fun saveAdminSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(activeMobileKey)
            prefs[isAdminSessionKey] = true
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(activeMobileKey)
            prefs[isAdminSessionKey] = false
        }
    }
}

object PasswordHasher {
    fun hash(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

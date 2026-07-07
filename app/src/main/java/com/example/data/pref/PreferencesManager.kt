package com.example.data.pref

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "secure_dairy_prefs")

class PreferencesManager(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("manish_dairy_preferences", Context.MODE_PRIVATE)

    companion object {
        private val AUTH_TOKEN_KEY = stringPreferencesKey("auth_token")
    }

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("is_logged_in", false)
        set(value) = prefs.edit().putBoolean("is_logged_in", value).apply()

    var authToken: String?
        get() = runBlocking {
            context.dataStore.data.first()[AUTH_TOKEN_KEY]
        }
        set(value) = runBlocking {
            context.dataStore.edit { preferences ->
                if (value == null) {
                    preferences.remove(AUTH_TOKEN_KEY)
                } else {
                    preferences[AUTH_TOKEN_KEY] = value
                }
            }
        }

    var userName: String?
        get() = prefs.getString("user_name", "Dairy Manager")
        set(value) = prefs.edit().putString("user_name", value).apply()

    var userEmail: String?
        get() = prefs.getString("user_email", "admin@manishdairy.com")
        set(value) = prefs.edit().putString("user_email", value).apply()

    var userRole: String
        get() = prefs.getString("user_role", "Admin") ?: "Admin"
        set(value) = prefs.edit().putString("user_role", value).apply()

    var currentBranchId: String?
        get() = prefs.getString("current_branch_id", null)
        set(value) = prefs.edit().putString("current_branch_id", value).apply()

    var currentBranchName: String?
        get() = prefs.getString("current_branch_name", null)
        set(value) = prefs.edit().putString("current_branch_name", value).apply()

    var isDarkMode: Boolean
        get() = prefs.getBoolean("is_dark_mode", false)
        set(value) = prefs.edit().putBoolean("is_dark_mode", value).apply()

    var isOfflineMode: Boolean
        get() = prefs.getBoolean("is_offline_mode", false)
        set(value) = prefs.edit().putBoolean("is_offline_mode", value).apply()

    var printerSize: Int
        get() = prefs.getInt("printer_size", 58)
        set(value) = prefs.edit().putInt("printer_size", value).apply()

    var printerBluetoothAddress: String?
        get() = prefs.getString("printer_bluetooth_address", null)
        set(value) = prefs.edit().putString("printer_bluetooth_address", value).apply()

    fun logout() {
        authToken = null
        prefs.edit()
            .putBoolean("is_logged_in", false)
            .putString("current_branch_id", null)
            .putString("current_branch_name", null)
            .apply()
    }
}

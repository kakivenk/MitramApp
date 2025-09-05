package com.example.mitram

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Create a DataStore instance for auth preferences
val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class AuthDataStoreManager(private val context: Context) {

    private val userEmailKey = stringPreferencesKey("user_email")
    private val userPasswordKey = stringPreferencesKey("user_password")

    // Save the user's email and password
    suspend fun saveCredentials(email: String, password: String) {
        context.authDataStore.edit { preferences ->
            preferences[userEmailKey] = email
            preferences[userPasswordKey] = password
        }
    }

    // Read the user's email from DataStore
    val userEmail: Flow<String?> = context.authDataStore.data.map { preferences ->
        preferences[userEmailKey]
    }

    // Read the user's password from DataStore
    val userPassword: Flow<String?> = context.authDataStore.data.map { preferences ->
        preferences[userPasswordKey]
    }
}
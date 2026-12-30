package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smartprice_prefs")

class AppPreferences(private val context: Context) {
    private val keyLastEmail = stringPreferencesKey("last_email")
    private val keyCompactCards = booleanPreferencesKey("compact_cards")
    private val keyLastCategory = stringPreferencesKey("last_category")

    val lastEmail: Flow<String> = context.dataStore.data.map { it[keyLastEmail].orEmpty() }
    val compactCards: Flow<Boolean> = context.dataStore.data.map { it[keyCompactCards] ?: false }
    val lastCategory: Flow<String> = context.dataStore.data.map { it[keyLastCategory].orEmpty() }

    suspend fun saveLastEmail(email: String) {
        context.dataStore.edit { it[keyLastEmail] = email }
    }

    suspend fun setCompactCards(compact: Boolean) {
        context.dataStore.edit { it[keyCompactCards] = compact }
    }

    suspend fun setLastCategory(category: String) {
        context.dataStore.edit { it[keyLastCategory] = category }
    }
}

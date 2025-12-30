package com.example.fountofhopebible.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Use private property delegate inside Storage
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_storage")

object Storage {
    private val gson = Gson()

    // Remove inline and pass TypeToken as parameter
    suspend fun <T> getItem(context: Context, key: String, typeToken: TypeToken<T>): T? {
        return try {
            val json = context.dataStore.data
                .map { preferences ->
                    preferences[stringPreferencesKey(key)]
                }
                .first()
            json?.let {
                gson.fromJson(it, typeToken.type)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // For simple types, create helper functions
    suspend fun getString(context: Context, key: String): String? {
        return getItem(context, key, object : TypeToken<String>() {})
    }

    suspend fun getInt(context: Context, key: String): Int? {
        return getItem(context, key, object : TypeToken<Int>() {})
    }

    suspend fun getBoolean(context: Context, key: String): Boolean? {
        return getItem(context, key, object : TypeToken<Boolean>() {})
    }

    suspend fun getStringList(context: Context, key: String): List<String>? {
        return getItem(context, key, object : TypeToken<List<String>>() {})
    }

    suspend fun setItem(context: Context, key: String, value: Any) {
        try {
            val json = gson.toJson(value)
            context.dataStore.edit { settings ->
                settings[stringPreferencesKey(key)] = json
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun removeItem(context: Context, key: String) {
        try {
            context.dataStore.edit { settings ->
                settings.remove(stringPreferencesKey(key))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
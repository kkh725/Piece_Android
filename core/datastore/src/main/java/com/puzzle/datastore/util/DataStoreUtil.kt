package com.puzzle.datastore.util

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException


inline fun <reified T> Gson.fromJsonOrNull(json: String): T? {
    return try {
        val type = object : TypeToken<T>() {}.type
        fromJson<T>(json, type)
    } catch (e: JsonSyntaxException) {
        null
    } catch (e: Exception) {
        null
    }
}

internal fun <T> DataStore<Preferences>.getValue(
    key: Preferences.Key<T>,
    defaultValue: T
): Flow<T> =
    data.handleException()
        .map { preferences -> preferences[key] ?: defaultValue }

internal suspend fun <T> DataStore<Preferences>.setValue(
    key: Preferences.Key<T>,
    value: T,
) = edit { preferences -> preferences[key] = value }

internal suspend fun <T> DataStore<Preferences>.clear(
    key: Preferences.Key<T>
) = edit { preferences -> preferences.remove(key) }

private fun Flow<Preferences>.handleException(): Flow<Preferences> =
    this.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            Log.e("DataStoreException", "Error accessing DataStore", exception)
            throw exception
        }
    }

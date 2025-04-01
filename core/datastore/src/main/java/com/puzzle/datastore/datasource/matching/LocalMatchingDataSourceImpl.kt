package com.puzzle.datastore.datasource.matching

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.puzzle.datastore.util.getValue
import com.puzzle.datastore.util.setValue
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Named

class LocalMatchingDataSourceImpl @Inject constructor(
    @Named("matching") private val dataStore: DataStore<Preferences>,
) : LocalMatchingDataSource {
    override suspend fun consumeIsNewMatching(): Boolean {
        val current = dataStore.getValue(IS_NEW_MATCHING, true).first()
        if (current) dataStore.setValue(IS_NEW_MATCHING, false)
        return current
    }

    override suspend fun consumeIsFirstMatching(): Boolean {
        val current = dataStore.getValue(IS_FIRST_MATCHING, true).first()
        if (current) dataStore.setValue(IS_FIRST_MATCHING, false)
        return current
    }

    companion object {
        private val IS_NEW_MATCHING = booleanPreferencesKey("IS_NEW_MATCHING")
        private val IS_FIRST_MATCHING = booleanPreferencesKey("IS_FIRST_MATCHING")
    }
}

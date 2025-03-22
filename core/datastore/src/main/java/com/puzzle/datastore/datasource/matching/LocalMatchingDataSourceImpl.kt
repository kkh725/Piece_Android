package com.puzzle.datastore.datasource.matching

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import com.puzzle.datastore.util.getValue
import com.puzzle.datastore.util.setValue
import com.puzzle.domain.model.profile.OpponentProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Named

class LocalMatchingDataSourceImpl @Inject constructor(
    @Named("matching") private val dataStore: DataStore<Preferences>,
    private val gson: Gson,
) : LocalMatchingDataSource {
    override val opponentProfile: Flow<OpponentProfile?> = dataStore.getValue(OPPONENT_PROFILE, "")
        .map {
            try {
                gson.fromJson(it, OpponentProfile::class.java)
            } catch (e: Exception) {
                null
            }
        }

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

    override suspend fun setOpponentProfile(opponentProfile: OpponentProfile) {
        if (this.opponentProfile.first()?.matchId != opponentProfile.matchId) {
            Log.d("test", "초기화")
            dataStore.setValue(IS_FIRST_MATCHING, true)
            dataStore.setValue(IS_NEW_MATCHING, true)
        }

        val jsonString = gson.toJson(opponentProfile)
        dataStore.setValue(OPPONENT_PROFILE, jsonString)
    }

    override suspend fun clearOpponentProfile() {
        dataStore.edit { preferences -> preferences.remove(OPPONENT_PROFILE) }
    }

    companion object {
        private val OPPONENT_PROFILE = stringPreferencesKey("OPPONENT_PROFILE")
        private val IS_NEW_MATCHING = booleanPreferencesKey("IS_NEW_MATCHING")
        private val IS_FIRST_MATCHING = booleanPreferencesKey("IS_FIRST_MATCHING")
    }
}

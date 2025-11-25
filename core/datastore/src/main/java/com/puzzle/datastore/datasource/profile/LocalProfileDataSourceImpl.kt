package com.puzzle.datastore.datasource.profile

import androidx.datastore.core.DataStore
import com.puzzle.datastore.mapper.toMyValuePicks
import com.puzzle.datastore.mapper.toMyValueTalks
import com.puzzle.datastore.mapper.toProto
import com.puzzle.datastore.mapper.toValuePickQuestions
import com.puzzle.datastore.mapper.toValueTalkQuestions
import com.puzzle.datastore.proto.ProfileData
import com.puzzle.domain.model.profile.MyValuePick
import com.puzzle.domain.model.profile.MyValueTalk
import com.puzzle.domain.model.profile.ValuePickQuestion
import com.puzzle.domain.model.profile.ValueTalkQuestion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalProfileDataSourceImpl @Inject constructor(
    private val dataStore: DataStore<ProfileData>,
) : LocalProfileDataSource {

    override val myValuePicks: Flow<List<MyValuePick>?> = dataStore.data
        .map { it.toMyValuePicks() }

    override val myValueTalks: Flow<List<MyValueTalk>?> = dataStore.data
        .map { it.toMyValueTalks() }

    override val valuePickQuestions: Flow<List<ValuePickQuestion>?> = dataStore.data
        .map { it.toValuePickQuestions() }

    override val valueTalkQuestions: Flow<List<ValueTalkQuestion>?> = dataStore.data
        .map { it.toValueTalkQuestions() }

    override suspend fun setValuePickQuestions(valuePicks: List<ValuePickQuestion>) {
        dataStore.updateData { currentData ->
            currentData.toBuilder()
                .clearValuePickQuestions()
                .addAllValuePickQuestions(valuePicks.map { it.toProto() })
                .build()
        }
    }

    override suspend fun setValueTalkQuestions(valueTalks: List<ValueTalkQuestion>) {
        dataStore.updateData { currentData ->
            currentData.toBuilder()
                .clearValueTalkQuestions()
                .addAllValueTalkQuestions(valueTalks.map { it.toProto() })
                .build()
        }
    }

    override suspend fun setMyValuePicks(valuePicks: List<MyValuePick>) {
        dataStore.updateData { currentData ->
            currentData.toBuilder()
                .clearMyValuePicks()
                .addAllMyValuePicks(valuePicks.map { it.toProto() })
                .build()
        }
    }

    override suspend fun setMyValueTalks(valueTalks: List<MyValueTalk>) {
        dataStore.updateData { currentData ->
            currentData.toBuilder()
                .clearMyValueTalks()
                .addAllMyValueTalks(valueTalks.map { it.toProto() })
                .build()
        }
    }

    override suspend fun clearMyProfile() {
        dataStore.updateData { currentData ->
            currentData.toBuilder()
                .clearMyValueTalks()
                .clearMyValuePicks()
                .build()
        }
    }
}
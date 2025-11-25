package com.puzzle.datastore.datasource.term

import androidx.datastore.core.DataStore
import com.puzzle.datastore.mapper.toTermData
import com.puzzle.datastore.mapper.toTerms
import com.puzzle.datastore.proto.TermData
import com.puzzle.domain.model.terms.Term
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalTermDataSourceImpl @Inject constructor(
    private val dataStore: DataStore<TermData>,
) : LocalTermDataSource {

    override val terms: Flow<List<Term>?> = dataStore.data
        .map { it.toTerms() }

    override suspend fun setTerms(terms: List<Term>) {
        dataStore.updateData { terms.toTermData() }
    }

    override suspend fun clearTerms() {
        dataStore.updateData { TermData.getDefaultInstance() }
    }
}
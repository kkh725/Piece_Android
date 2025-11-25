package com.puzzle.data.repository

import com.puzzle.datastore.datasource.term.LocalTermDataSource
import com.puzzle.domain.model.terms.Term
import com.puzzle.domain.repository.TermsRepository
import com.puzzle.network.model.UNKNOWN_INT
import com.puzzle.network.source.term.TermDataSource
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Named

class TermsRepositoryImpl @Inject constructor(
    private val termDataSource: TermDataSource,
    private val localTermDataSource: LocalTermDataSource,
) : TermsRepository {
    override suspend fun getTerms(): List<Term> {
        val localTerms = localTermDataSource.terms.firstOrNull()
        return localTerms ?: loadTerms()
    }

    override suspend fun agreeTerms(ids: List<Int>) = termDataSource.agreeTerms(ids)

    override suspend fun loadTerms(): List<Term> {
        val terms = termDataSource.loadTerms()
            .toDomain()
            .filter { it.id != UNKNOWN_INT }

        localTermDataSource.setTerms(terms)
        return terms
    }
}

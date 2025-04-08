package com.puzzle.domain.repository

import com.puzzle.domain.model.terms.Term

interface TermsRepository {
    suspend fun getTerms(): Result<List<Term>>
    suspend fun loadTerms(): Result<List<Term>>
    suspend fun agreeTerms(ids: List<Int>): Result<Unit>
}

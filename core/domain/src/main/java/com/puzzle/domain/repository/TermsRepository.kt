package com.puzzle.domain.repository

import com.puzzle.domain.model.terms.Term

interface TermsRepository {
    suspend fun getTerms():List<Term>
    suspend fun loadTerms(): List<Term>
    suspend fun agreeTerms(ids: List<Int>)
}

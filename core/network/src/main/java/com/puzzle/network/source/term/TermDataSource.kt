package com.puzzle.network.source.term

import com.puzzle.network.model.terms.LoadTermsResponse

interface TermDataSource {
    suspend fun loadTerms(): LoadTermsResponse
    suspend fun agreeTerms(agreeTermsId: List<Int>)
}

package com.puzzle.data.source.term

import com.puzzle.network.model.terms.LoadTermsResponse
import com.puzzle.network.model.terms.TermResponse
import com.puzzle.network.source.term.TermDataSource

class FakeTermDataSource : TermDataSource {
    private var terms = listOf<TermResponse>()

    fun setTerms(newTerms: List<TermResponse>) {
        terms = newTerms
    }

    override suspend fun loadTerms(): LoadTermsResponse {
        return LoadTermsResponse(responses = terms)
    }

    override suspend fun agreeTerms(agreeTermsId: List<Int>) {}
}

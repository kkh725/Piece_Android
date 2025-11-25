package com.puzzle.data.source.term

import com.puzzle.network.model.terms.LoadTermsResponse
import com.puzzle.network.model.terms.TermResponse
import com.puzzle.network.source.term.TermDataSource

class FakeTermDataSource : TermDataSource {
    private var terms = listOf<TermResponse>()

    internal var loadTermsCallCount = 0

    internal fun setTerms(newTerms: List<TermResponse>) {
        terms = newTerms
    }

    override suspend fun loadTerms(): LoadTermsResponse {
        loadTermsCallCount++
        return LoadTermsResponse(responses = terms)
    }

    override suspend fun agreeTerms(agreeTermsId: List<Int>) {}

    companion object {
        val DUMMY_TERM_RESPONSE = TermResponse(
            termId = 1,
            title = "ㅁㄴㅇㄹ",
            content = "ㅁㄴㅇㄹ",
            required = false,
            startDate = ""
        )
    }
}
package com.puzzle.data

import com.puzzle.network.api.sse.SseClient
import com.puzzle.network.model.profile.SseAiSummaryResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeSseClient : SseClient {
    override val aiSummaryResponse: Flow<SseAiSummaryResponse> = flow { }
    override suspend fun connect() {}
    override suspend fun disconnect() {}
}

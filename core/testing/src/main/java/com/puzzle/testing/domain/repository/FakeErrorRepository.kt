package com.puzzle.testing.domain.repository

import com.puzzle.domain.repository.ErrorRepository

class FakeErrorRepository : ErrorRepository {
    override suspend fun logError(exception: Throwable) {}
    override suspend fun setUserId(userId: String) {}
    override suspend fun clearUserId() {}
}

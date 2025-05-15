package com.puzzle.data.source.matching

import com.puzzle.datastore.datasource.matching.LocalMatchingDataSource

class FakeLocalMatchingDataSource : LocalMatchingDataSource {
    override suspend fun consumeIsNewMatching(): Boolean = true
    override suspend fun consumeIsFirstMatching(): Boolean = true
}

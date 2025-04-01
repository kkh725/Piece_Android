package com.puzzle.datastore.datasource.matching

interface LocalMatchingDataSource {
    suspend fun consumeIsNewMatching(): Boolean
    suspend fun consumeIsFirstMatching(): Boolean
}

package com.puzzle.data.source.user

import com.puzzle.datastore.datasource.user.LocalUserDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeLocalUserDataSource : LocalUserDataSource {
    private var currentUserRole = ""

    override val userRole: Flow<String> get() = flowOf(currentUserRole)

    private var currentLastModalShownDate = ""
    override val lastMatchingPoolEmptyDialogShownDate: Flow<String> get() = flowOf(currentLastModalShownDate)

    override suspend fun setUserRole(userRole: String) {
        currentUserRole = userRole
    }

    override suspend fun clearUserRole() {
        currentUserRole = ""
    }

    override suspend fun setLastMatchingPoolEmptyDialogShownDate(dateString: String) {
        currentLastModalShownDate = dateString
    }

    override suspend fun clearLastMatchingPoolEmptyDialogShownDate() {
        currentLastModalShownDate = ""
    }
}

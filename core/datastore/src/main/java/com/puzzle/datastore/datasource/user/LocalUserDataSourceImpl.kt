package com.puzzle.datastore.datasource.user

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.puzzle.datastore.util.clear
import com.puzzle.datastore.util.getValue
import com.puzzle.datastore.util.setValue
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Named

class LocalUserDataSourceImpl @Inject constructor(
    @Named("user") private val dataStore: DataStore<Preferences>
) : LocalUserDataSource {
    override val userRole: Flow<String> = dataStore.getValue(USER_ROLE, "")
    override val lastMatchingPoolEmptyDialogShownDate: Flow<String> = dataStore.getValue(LAST_MODAL_SHOWN_DATE, "")

    override suspend fun setUserRole(userRole: String) {
        dataStore.setValue(USER_ROLE, userRole)
    }

    override suspend fun clearUserRole() {
        dataStore.clear(USER_ROLE)
    }

    override suspend fun setLastMatchingPoolEmptyDialogShownDate(dateString: String) {
        dataStore.setValue(LAST_MODAL_SHOWN_DATE, dateString)
    }

    override suspend fun clearLastMatchingPoolEmptyDialogShownDate() {
        dataStore.clear(LAST_MODAL_SHOWN_DATE)
    }

    companion object {
        private val USER_ROLE = stringPreferencesKey("USER_ROLE")
        private val LAST_MODAL_SHOWN_DATE = stringPreferencesKey("LAST_MODAL_SHOWN_DATE")
    }
}

package com.puzzle.domain.repository

import com.puzzle.domain.model.configure.ForceUpdate
import com.puzzle.domain.model.configure.MaintenancePeriod

interface ConfigureRepository {
    suspend fun getUpdateInfo(): ForceUpdate
    suspend fun getMaintenancePeriod(): MaintenancePeriod
}

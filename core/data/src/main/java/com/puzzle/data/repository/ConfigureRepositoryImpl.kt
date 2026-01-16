package com.puzzle.data.repository

import com.puzzle.domain.model.configure.ForceUpdate
import com.puzzle.domain.model.configure.MaintenancePeriod
import com.puzzle.domain.repository.ConfigureRepository
import com.puzzle.network.model.configure.GetForceUpdateInfoResponse
import com.puzzle.network.model.configure.GetMaintenancePeriodInfoResponse
import com.puzzle.network.source.configure.ConfigDataSource
import com.puzzle.network.source.configure.ConfigDataSource.Key
import javax.inject.Inject

class ConfigureRepositoryImpl @Inject constructor(
    private val configureDataSource: ConfigDataSource,
) : ConfigureRepository {
    override suspend fun getUpdateInfo(): ForceUpdate = configureDataSource.getReferenceType(
        key = Key.getKey(ConfigDataSource.FORCE_UPDATE),
        defaultValue = GetForceUpdateInfoResponse(),
    ).toDomain()

    override suspend fun getMaintenancePeriod(): MaintenancePeriod = configureDataSource.getReferenceType(
        key = Key.getKey(ConfigDataSource.MAINTENANCE_PERIOD),
        defaultValue = GetMaintenancePeriodInfoResponse(),
    ).toDomain()
}

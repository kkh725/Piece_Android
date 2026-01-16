package com.puzzle.network.model.configure

import com.puzzle.domain.model.configure.MaintenancePeriod
import kotlinx.serialization.Serializable

@Serializable
data class GetMaintenancePeriodInfoResponse(
    val maintenancePeriod: String = ""
) {
    fun toDomain() = MaintenancePeriod(
        maintenancePeriod = maintenancePeriod
    )
}

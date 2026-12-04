package com.kirkanos.ourspots.data

import com.kirkanos.ourspots.network.ApiClient
import com.kirkanos.ourspots.network.dto.AdminRolleInput
import com.kirkanos.ourspots.network.dto.AdminUserDto
import com.kirkanos.ourspots.network.dto.EinrichtungInput

/** Nutzerverwaltung und Ersteinrichtung – nur fuer Administratoren. */
class AdminRepository(private val api: ApiClient) {
    suspend fun einrichtungOffen(): Result<Boolean> =
        runCatching { api.adminApi.einrichtungStatus().offen }

    suspend fun beanspruchen(token: String): Result<Unit> =
        runCatching { api.adminApi.beanspruchen(EinrichtungInput(token)) }

    suspend fun users(): Result<List<AdminUserDto>> =
        runCatching { api.adminApi.users() }

    suspend fun setzeRolle(userId: String, role: String, canRenderVideo: Boolean): Result<List<AdminUserDto>> =
        runCatching { api.adminApi.setzeRolle(AdminRolleInput(userId, role, canRenderVideo)) }
}

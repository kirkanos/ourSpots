package com.kirkanos.ourspots.network

import com.kirkanos.ourspots.network.dto.AdminRolleInput
import com.kirkanos.ourspots.network.dto.AdminUserDto
import com.kirkanos.ourspots.network.dto.EinrichtungInput
import com.kirkanos.ourspots.network.dto.EinrichtungStatusDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Nutzerverwaltung und Ersteinrichtung – nur fuer Administratoren (AdminController in apps/api). */
interface AdminApi {
    @GET("admin/einrichtung")
    suspend fun einrichtungStatus(): EinrichtungStatusDto

    @POST("admin/einrichtung")
    suspend fun beanspruchen(@Body input: EinrichtungInput)

    @GET("admin/users")
    suspend fun users(): List<AdminUserDto>

    @POST("admin/users")
    suspend fun setzeRolle(@Body input: AdminRolleInput): List<AdminUserDto>
}

package com.sentia.api.apis

import com.sentia.api.infrastructure.CollectionFormats.*
import retrofit2.http.*
import retrofit2.Response
import okhttp3.RequestBody
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

import com.sentia.api.models.DeleteAccountDto
import com.sentia.api.models.ProfileDto
import com.sentia.api.models.UpdateProfileDto

interface MeApi {
    /**
     * DELETE v1/me/emergency-contact
     * 
     * 
     * Responses:
     *  - 204: 
     *
     * @return [Unit]
     */
    @DELETE("v1/me/emergency-contact")
    suspend fun meClearEmergencyContact(): Response<Unit>

    /**
     * GET v1/me/export
     * 
     * 
     * Responses:
     *  - 200: JSON con todos los datos guardados de la persona.
     *
     * @return [kotlin.collections.Map<kotlin.String, kotlin.Any>]
     */
    @GET("v1/me/export")
    suspend fun meExport(): Response<kotlin.collections.Map<kotlin.String, kotlin.Any>>

    /**
     * GET v1/me
     * 
     * 
     * Responses:
     *  - 200: 
     *
     * @return [ProfileDto]
     */
    @GET("v1/me")
    suspend fun meGet(): Response<ProfileDto>

    /**
     * DELETE v1/me
     * 
     * 
     * Responses:
     *  - 204: 
     *
     * @param deleteAccountDto 
     * @return [Unit]
     */
    @DELETE("v1/me")
    suspend fun meRemove(@Body deleteAccountDto: DeleteAccountDto): Response<Unit>

    /**
     * PATCH v1/me
     * 
     * 
     * Responses:
     *  - 200: 
     *
     * @param updateProfileDto 
     * @return [ProfileDto]
     */
    @PATCH("v1/me")
    suspend fun meUpdate(@Body updateProfileDto: UpdateProfileDto): Response<ProfileDto>

}

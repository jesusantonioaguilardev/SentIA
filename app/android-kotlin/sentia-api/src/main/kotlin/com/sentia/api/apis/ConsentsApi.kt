package com.sentia.api.apis

import com.sentia.api.infrastructure.CollectionFormats.*
import retrofit2.http.*
import retrofit2.Response
import okhttp3.RequestBody
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

import com.sentia.api.models.ConsentDocumentDto
import com.sentia.api.models.ConsentStatusDto
import com.sentia.api.models.RecordConsentDto

interface ConsentsApi {
    /**
     * GET v1/consents/current
     * 
     * 
     * Responses:
     *  - 200: 
     *
     * @return [kotlin.collections.List<ConsentDocumentDto>]
     */
    @GET("v1/consents/current")
    suspend fun consentCurrent(): Response<kotlin.collections.List<ConsentDocumentDto>>

    /**
     * GET v1/me/consents
     * 
     * 
     * Responses:
     *  - 200: 
     *
     * @return [kotlin.collections.List<ConsentStatusDto>]
     */
    @GET("v1/me/consents")
    suspend fun consentMine(): Response<kotlin.collections.List<ConsentStatusDto>>

    /**
     * POST v1/consents
     * 
     * 
     * Responses:
     *  - 204: 
     *
     * @param recordConsentDto 
     * @return [Unit]
     */
    @POST("v1/consents")
    suspend fun consentRecord(@Body recordConsentDto: RecordConsentDto): Response<Unit>

}

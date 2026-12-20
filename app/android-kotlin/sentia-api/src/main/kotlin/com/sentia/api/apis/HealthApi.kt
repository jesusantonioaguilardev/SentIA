package com.sentia.api.apis

import com.sentia.api.infrastructure.CollectionFormats.*
import retrofit2.http.*
import retrofit2.Response
import okhttp3.RequestBody
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

import com.sentia.api.models.HealthDto

interface HealthApi {
    /**
     * GET v1/health
     * 
     * 
     * Responses:
     *  - 200: 
     *  - 503: 
     *
     * @return [HealthDto]
     */
    @GET("v1/health")
    suspend fun healthCheck(): Response<HealthDto>

}

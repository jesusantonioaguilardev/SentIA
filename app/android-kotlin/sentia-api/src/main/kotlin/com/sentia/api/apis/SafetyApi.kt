package com.sentia.api.apis

import com.sentia.api.infrastructure.CollectionFormats.*
import retrofit2.http.*
import retrofit2.Response
import okhttp3.RequestBody
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

import com.sentia.api.models.SafetyResourceDto

interface SafetyApi {
    /**
     * GET v1/safety/resources
     * 
     * 
     * Responses:
     *  - 200: 
     *
     * @param country  (optional)
     * @return [kotlin.collections.List<SafetyResourceDto>]
     */
    @GET("v1/safety/resources")
    suspend fun safetyResources(@Query("country") country: kotlin.String? = null): Response<kotlin.collections.List<SafetyResourceDto>>

}

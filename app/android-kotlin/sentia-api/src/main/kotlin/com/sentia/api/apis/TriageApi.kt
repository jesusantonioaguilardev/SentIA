package com.sentia.api.apis

import com.sentia.api.infrastructure.CollectionFormats.*
import retrofit2.http.*
import retrofit2.Response
import okhttp3.RequestBody
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

import com.sentia.api.models.TriageRequestDto
import com.sentia.api.models.TriageResultDto

interface TriageApi {
    /**
     * POST v1/triage
     * 
     * 
     * Responses:
     *  - 200: 
     *
     * @param triageRequestDto 
     * @return [TriageResultDto]
     */
    @POST("v1/triage")
    suspend fun triageEvaluate(@Body triageRequestDto: TriageRequestDto): Response<TriageResultDto>

}

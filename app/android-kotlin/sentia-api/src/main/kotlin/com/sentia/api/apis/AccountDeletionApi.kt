package com.sentia.api.apis

import com.sentia.api.infrastructure.CollectionFormats.*
import retrofit2.http.*
import retrofit2.Response
import okhttp3.RequestBody
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

import com.sentia.api.models.AccountDeletionRequestDto
import com.sentia.api.models.ConfirmDeletionDto

interface AccountDeletionApi {
    /**
     * POST v1/account-deletion-requests/confirm
     * 
     * 
     * Responses:
     *  - 204: 
     *
     * @param confirmDeletionDto 
     * @return [Unit]
     */
    @POST("v1/account-deletion-requests/confirm")
    suspend fun accountDeletionConfirm(@Body confirmDeletionDto: ConfirmDeletionDto): Response<Unit>

    /**
     * POST v1/account-deletion-requests
     * 
     * 
     * Responses:
     *  - 204: Misma respuesta exista o no la cuenta.
     *
     * @param accountDeletionRequestDto 
     * @return [Unit]
     */
    @POST("v1/account-deletion-requests")
    suspend fun accountDeletionRequest(@Body accountDeletionRequestDto: AccountDeletionRequestDto): Response<Unit>

}

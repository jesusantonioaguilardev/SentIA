package com.sentia.api.apis

import com.sentia.api.infrastructure.CollectionFormats.*
import retrofit2.http.*
import retrofit2.Response
import okhttp3.RequestBody
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

import com.sentia.api.models.ChatEventsDoc
import com.sentia.api.models.ChatRequestDto

interface ChatApi {
    /**
     * POST v1/chat
     * 
     * 
     * Responses:
     *  - 200: Flujo SSE de eventos.
     *
     * @param chatRequestDto 
     * @return [ChatEventsDoc]
     */
    @POST("v1/chat")
    suspend fun chatSend(@Body chatRequestDto: ChatRequestDto): Response<ChatEventsDoc>

}

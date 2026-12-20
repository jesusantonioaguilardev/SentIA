package com.sentia.api.apis

import com.sentia.api.infrastructure.CollectionFormats.*
import retrofit2.http.*
import retrofit2.Response
import okhttp3.RequestBody
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

import com.sentia.api.models.ForgotPasswordDto
import com.sentia.api.models.LoginDto
import com.sentia.api.models.RefreshDto
import com.sentia.api.models.RegisterDto
import com.sentia.api.models.ResetPasswordDto
import com.sentia.api.models.TokenPairDto

interface AuthApi {
    /**
     * POST v1/auth/password/forgot
     * 
     * 
     * Responses:
     *  - 204: Misma respuesta (y mismo tiempo) exista o no la cuenta.
     *
     * @param forgotPasswordDto 
     * @return [Unit]
     */
    @POST("v1/auth/password/forgot")
    suspend fun authForgotPassword(@Body forgotPasswordDto: ForgotPasswordDto): Response<Unit>

    /**
     * POST v1/auth/login
     * 
     * 
     * Responses:
     *  - 200: 
     *
     * @param loginDto 
     * @return [TokenPairDto]
     */
    @POST("v1/auth/login")
    suspend fun authLogin(@Body loginDto: LoginDto): Response<TokenPairDto>

    /**
     * POST v1/auth/logout
     * 
     * 
     * Responses:
     *  - 204: 
     *
     * @param refreshDto 
     * @return [Unit]
     */
    @POST("v1/auth/logout")
    suspend fun authLogout(@Body refreshDto: RefreshDto): Response<Unit>

    /**
     * POST v1/auth/logout-all
     * 
     * 
     * Responses:
     *  - 204: 
     *
     * @return [Unit]
     */
    @POST("v1/auth/logout-all")
    suspend fun authLogoutAll(): Response<Unit>

    /**
     * POST v1/auth/refresh
     * 
     * 
     * Responses:
     *  - 200: 
     *
     * @param refreshDto 
     * @return [TokenPairDto]
     */
    @POST("v1/auth/refresh")
    suspend fun authRefresh(@Body refreshDto: RefreshDto): Response<TokenPairDto>

    /**
     * POST v1/auth/register
     * 
     * 
     * Responses:
     *  - 201: 
     *
     * @param registerDto 
     * @return [TokenPairDto]
     */
    @POST("v1/auth/register")
    suspend fun authRegister(@Body registerDto: RegisterDto): Response<TokenPairDto>

    /**
     * POST v1/auth/password/reset
     * 
     * 
     * Responses:
     *  - 204: 
     *
     * @param resetPasswordDto 
     * @return [Unit]
     */
    @POST("v1/auth/password/reset")
    suspend fun authResetPassword(@Body resetPasswordDto: ResetPasswordDto): Response<Unit>

}

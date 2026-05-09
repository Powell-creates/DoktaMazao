package com.example.doktamazao.network

import retrofit2.http.*

interface DarajaApiService {
    @GET("oauth/v1/generate?grant_type=client_credentials")
    suspend fun getAccessToken(
        @Header("Authorization") basicAuth: String
    ): AuthResponse

    @POST("mpesa/stkpush/v1/processrequest")
    suspend fun sendStkPush(
        @Header("Authorization") bearerToken: String,
        @Body request: StkPushRequest
    ): StkPushResponse

    @POST("mpesa/stkpushquery/v1/query")
    suspend fun queryTransactionStatus(
        @Header("Authorization") bearerToken: String,
        @Body request: TransactionStatusRequest
    ): TransactionStatusResponse
}
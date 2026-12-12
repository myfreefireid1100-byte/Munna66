package com.example.data.api

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

interface WebhookApi {

    @POST
    suspend fun postTransaction(
        @Url fullUrl: String,
        @Header("Authorization") authorization: String,
        @Header("X-Device-Id") deviceId: String,
        @Body payload: WebhookTransactionPayload
    ): Response<WebhookResponse>

    @GET
    suspend fun syncStatuses(
        @Url fullUrl: String,
        @Header("Authorization") authorization: String,
        @Header("X-Device-Id") deviceId: String,
        @Query("device_id") queryDeviceId: String,
        @Query("since") since: Long
    ): Response<StatusSyncResponse>

    @GET
    suspend fun testConnection(
        @Url fullUrl: String,
        @Header("Authorization") authorization: String,
        @Header("X-Device-Id") deviceId: String
    ): Response<ResponseBody>

    companion object {
        fun create(): WebhookApi {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl("https://api.example.com/") // Default base URL, overridden by @Url
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(WebhookApi::class.java)
        }
    }
}

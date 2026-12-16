package com.yatrasetu.app.data.remote

import com.yatrasetu.app.config.AppConfig
import com.yatrasetu.app.domain.model.LambdaPlanRequest
import com.yatrasetu.app.domain.model.LambdaPlanResponse
import com.yatrasetu.app.domain.model.LambdaRerouteRequest
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

interface TripPlannerApi {

    @POST
    suspend fun planYatra(
        @Url endpointUrl: String,
        @Body request: LambdaPlanRequest
    ): LambdaPlanResponse

    @POST
    suspend fun rerouteYatra(
        @Url endpointUrl: String,
        @Body request: LambdaRerouteRequest
    ): LambdaPlanResponse

    companion object {
        fun create(): TripPlannerApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(AppConfig.HTTP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(AppConfig.HTTP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(AppConfig.HTTP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(AppConfig.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(TripPlannerApi::class.java)
        }
    }
}

package com.vitalvoice.app.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object CrewRetrofitClient {

    // ── Change this to your PC's IP address when testing on physical device
    // For emulator use: http://10.0.2.2:8000/
    // For physical device use: http://YOUR_PC_IP:8000/
    // Find your PC IP by running 'ipconfig' in Command Prompt
    private const val BASE_URL = "http://10.57.157.130:8000"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)  // CrewAI takes time to process
        .readTimeout(120, TimeUnit.SECONDS)     // 4 agents need more time
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val instance: CrewApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CrewApiService::class.java)
    }
}
package com.vitalvoice.app.api

import retrofit2.http.Body
import retrofit2.http.POST

data class CrewRequest(
    val message : String,
    val module  : String = "general"
)

data class CrewResponse(
    val response : String,
    val blocked  : Boolean,
    val module   : String
)

interface CrewApiService {
    @POST("analyze")
    suspend fun analyze(@Body request: CrewRequest): CrewResponse
}
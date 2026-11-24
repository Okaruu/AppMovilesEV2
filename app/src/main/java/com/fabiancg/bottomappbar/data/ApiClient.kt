package com.fabiancg.bottomappbar.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class RemoteTicket(
    val id: Long,
    val titulo: String,
    val estado: String,
    val solicitanteId: Int,
    val datos: String
)

interface TicketApi {
    @GET("api/tickets")
    suspend fun listar(): List<RemoteTicket>

    @PUT("api/tickets/{id}")
    suspend fun guardar(@Path("id") id: Long, @Body t: RemoteTicket): RemoteTicket
}

object ApiClient {
    private const val BASE_URL = "http://10.0.2.2:8080/"

    private val client = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    val ticketApi: TicketApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TicketApi::class.java)
    }
}
package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.HapusResponse
import com.example.ternakku.modeldata.HewanListResponse
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.modeldata.HewanResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface HewanApiService {
    @GET("hewan")
    suspend fun getAll(): HewanListResponse

    @GET("hewan/{id}")
    suspend fun getById(@Path("id") id: Int): HewanResponse

    @POST("hewan")
    suspend fun create(@Body body: HewanRequest): HewanResponse

    @PUT("hewan/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: HewanRequest): HewanResponse

    @DELETE("hewan/{id}")
    suspend fun delete(@Path("id") id: Int): HapusResponse
}
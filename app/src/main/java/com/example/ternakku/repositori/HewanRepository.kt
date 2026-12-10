package com.example.ternakku.repositori

import com.example.ternakku.apiservice.HewanApiService
import com.example.ternakku.modeldata.HapusResponse
import com.example.ternakku.modeldata.HasilApi
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest
import kotlinx.serialization.json.Json

class HewanRepository(
    private val api: HewanApiService,
    private val json: Json
) {
    suspend fun daftar(): HasilApi<List<Hewan>> =
        panggilApi(json, periksaSesi = true) { api.getAll().data }

    suspend fun detail(id: Int): HasilApi<Hewan> =
        panggilApi(json, periksaSesi = true) { api.getById(id).data }

    suspend fun tambah(request: HewanRequest): HasilApi<Hewan> =
        panggilApi(json, periksaSesi = true) { api.create(request).data }

    suspend fun ubah(id: Int, request: HewanRequest): HasilApi<Hewan> =
        panggilApi(json, periksaSesi = true) { api.update(id, request).data }

    suspend fun hapus(id: Int): HasilApi<HapusResponse> =
        panggilApi(json, periksaSesi = true) { api.delete(id) }
}
package com.example.ternakku.repositori

import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.ternakku.apiservice.AuthApiService
import com.example.ternakku.apiservice.AuthInterceptor
import com.example.ternakku.apiservice.BASE_URL
import com.example.ternakku.apiservice.HewanApiService
import com.example.ternakku.apiservice.adalahEndpointAuth
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

class AppContainer(context: Context) {

    val tokenManager = TokenManager(context)

    private val _sesiBerakhir = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    val sesiBerakhir: SharedFlow<Unit> = _sesiBerakhir.asSharedFlow()

    private val json = Json { ignoreUnknownKeys = true }

    private val apakahDebug =
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager) { _sesiBerakhir.tryEmit(Unit) })
        .apply { if (apakahDebug) addInterceptor(buatInterceptorLog()) }
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val authRepository = AuthRepository(
        api = retrofit.create(AuthApiService::class.java),
        tokenManager = tokenManager,
        json = json
    )

    val hewanRepository = HewanRepository(
        api = retrofit.create(HewanApiService::class.java),
        json = json
    )

    private fun buatInterceptorLog(): Interceptor {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
            redactHeader("Authorization")
        }
        return Interceptor { chain ->
            if (chain.request().adalahEndpointAuth()) {
                chain.proceed(chain.request())
            } else {
                logging.intercept(chain)
            }
        }
    }
}
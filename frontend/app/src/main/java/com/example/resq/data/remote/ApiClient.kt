package com.example.resq.data.remote

import android.content.Context
import com.example.resq.BuildConfig
import com.example.resq.data.UserSessionManager
import com.google.gson.Gson
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response as OkHttpResponse
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response as RetrofitResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    private val gson = Gson()

    @Volatile
    private var apiServiceInstance: ResQApiService? = null

    fun getService(context: Context): ResQApiService {
        return apiServiceInstance ?: synchronized(this) {
            apiServiceInstance ?: buildService(context.applicationContext).also {
                apiServiceInstance = it
            }
        }
    }

    private fun buildService(appContext: Context): ResQApiService {
        val sessionManager = UserSessionManager(appContext)

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val token = sessionManager.accessToken
            val reqBuilder = original.newBuilder()
                .header("Accept", "application/json")
            if (!token.isNullOrBlank() && original.header("Authorization") == null) {
                reqBuilder.header("Authorization", "Bearer $token")
            }
            chain.proceed(reqBuilder.build())
        }

        // Bare Retrofit instance (no authenticator) used exclusively for /api/auth/refresh
        val refreshClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()

        val refreshService = Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(refreshClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ResQApiService::class.java)

        val tokenAuthenticator = object : Authenticator {
            override fun authenticate(route: Route?, response: OkHttpResponse): Request? {
                if (responseCount(response) >= 2) return null
                val path = response.request.url.encodedPath
                if (path.endsWith("/api/auth/login") ||
                    path.endsWith("/api/auth/register") ||
                    path.endsWith("/api/auth/refresh")
                ) {
                    return null
                }

                val currentRefresh = sessionManager.refreshToken ?: return null
                return synchronized(this) {
                    val latestAccess = sessionManager.accessToken
                    val failedAuthHeader = response.request.header("Authorization")
                    if (!latestAccess.isNullOrBlank() &&
                        failedAuthHeader != "Bearer $latestAccess"
                    ) {
                        return@synchronized response.request.newBuilder()
                            .header("Authorization", "Bearer $latestAccess")
                            .build()
                    }

                    try {
                        val refreshCall = kotlinx.coroutines.runBlocking {
                            refreshService.refreshToken(RefreshRequest(currentRefresh))
                        }
                        val newAccess = refreshCall.body()?.data?.accessToken
                        if (refreshCall.isSuccessful && !newAccess.isNullOrBlank()) {
                            sessionManager.accessToken = newAccess
                            response.request.newBuilder()
                                .header("Authorization", "Bearer $newAccess")
                                .build()
                        } else {
                            null
                        }
                    } catch (_: Exception) {
                        null
                    }
                }
            }
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .addInterceptor(loggingInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ResQApiService::class.java)
    }

    private fun responseCount(response: OkHttpResponse): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    /**
     * Parses backend error response `{ success: false, message: "...", errors: { field: msg } }`
     * into a human-readable message for Toast / Alert banners.
     */
    fun <T> parseErrorMessage(
        response: RetrofitResponse<T>,
        fallback: String = "Permintaan gagal (${response.code()})",
    ): String {
        return try {
            val raw = response.errorBody()?.string()
            if (raw.isNullOrBlank()) return fallback
            val err = gson.fromJson(raw, ApiErrorResponse::class.java)
            val firstFieldError = err?.errors?.values?.firstOrNull()
            when {
                !firstFieldError.isNullOrBlank() -> firstFieldError
                !err?.message.isNullOrBlank() -> err.message
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }
}

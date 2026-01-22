package com.opensociety.sparrow.api

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import android.util.Log
import com.opensociety.sparrow.Repository.UserSearchRepository
import com.opensociety.sparrow.inboxdata.LastMessage
import com.opensociety.sparrow.inboxdata.LastMessageAdapter
import com.opensociety.sparrow.tokens.RefreshTokenRequest
import com.google.gson.GsonBuilder
import com.opensociety.sparrow.Models.Timestamp
import com.opensociety.sparrow.utils.TimestampDeserializer
import java.util.concurrent.TimeUnit

//https://sparrow.theopensociety.in
@Module
@InstallIn(SingletonComponent::class)
object RetrofitInstance {
    private const val BASE_URL = "https://b033ad322ae0.ngrok-free.app"
    private const val JWT_HEADER = "Authorization"

    private val okHttpClient by lazy {
        OkHttpClient.Builder().apply {

            connectTimeout(60, TimeUnit.SECONDS)
            readTimeout(60, TimeUnit.SECONDS)
            writeTimeout(60, TimeUnit.SECONDS)
            retryOnConnectionFailure(true)

            addInterceptor { chain ->
                val original = chain.request()
                val currentToken = TokenManager.getToken()
                Log.d("RetrofitInstance", "Current JWT Token: $currentToken")

                val requestBuilder = original.newBuilder().apply {
                    header("x-sparrow-app", "true")
                    currentToken?.let { token ->
                        header(JWT_HEADER, "Bearer $token")
                    }
                    method(original.method, original.body)
                }

                val request = requestBuilder.build()
                var response = chain.proceed(request)

                Log.d("RetrofitInstance", "Response code: ${response.code}")

                if (response.code == 401 && !TokenManager.getToken().isNullOrEmpty()) {
                    synchronized(this) {
                        Log.d("RetrofitInstance", "Token expired. Attempting to refresh token.")
                        val newToken = runBlocking { refreshJwtToken() }
                        if (newToken != null) {
                            Log.d("RetrofitInstance", "New JWT Token: ${newToken.first}")
                            TokenManager.saveToken(newToken.first, newToken.second)


                            // Create a new request with the new token
                            val newRequest = original.newBuilder()
                                .header(JWT_HEADER, "Bearer ${newToken.first}")
                                .header("x-sparrow-app", "true")
                                .method(original.method, original.body)
                                .build()

                            // Proceed with new token
                            response = chain.proceed(newRequest)
                        } else {
                            Log.e("RetrofitInstance", "Token refresh failed.")
                        }
                    }
                }

                response
            }
        }.build()
    }

    val gson = GsonBuilder()
        .registerTypeAdapter(
            Timestamp::class.java,
            TimestampDeserializer()
        ) // Register custom deserializer
        .create()

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        val gson = GsonBuilder()
            .registerTypeAdapter(LastMessage::class.java, LastMessageAdapter())
            .create()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson)) // Custom Gson instance
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideUserSearchRepository(apiService: ApiService): UserSearchRepository {
        return UserSearchRepository(apiService)
    }

    private suspend fun refreshJwtToken(): Pair<String, String>? {
        return try {
            val refreshToken = TokenManager.getRefreshToken()
            Log.d(
                "RetrofitInstance",
                "Attempting to refresh JWT Token using Refresh Token: $refreshToken"
            )
            if (refreshToken != null) {
                val refreshRequest = RefreshTokenRequest(refreshToken)
                val response = provideApiService(provideRetrofit()).refreshToken(refreshRequest)

                if (response.isSuccessful && response.body()?.jwt != null) {
                    val newJwtToken = response.body()?.jwt ?: ""
                    val newRefreshToken = response.body()?.refreshToken ?: ""
                    Log.d(
                        "RetrofitInstance",
                        "Token refresh successful. New JWT Token: $newJwtToken, New Refresh Token: $newRefreshToken"
                    )
                    Pair(newJwtToken, newRefreshToken)
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    val headers = response.headers().toMultimap().toString()
                    val requestHeaders = response.raw().request.headers.toMultimap().toString()

                    Log.e(
                        "RetrofitInstance", """
                    Token refresh failed. 
                    Response Code: ${response.code()}
                    Error Body: $errorBody
                    Response Headers: $headers
                    Request Headers: $requestHeaders
                """.trimIndent()
                    )
                    null
                }
            } else {
                Log.e("RetrofitInstance", "No Refresh Token available.")
                null
            }
        } catch (e: Exception) {
            Log.e("RetrofitInstance", "Token refresh failed: ${e.localizedMessage}")
            null
        }
    }
}




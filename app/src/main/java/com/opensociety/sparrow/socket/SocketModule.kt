package com.opensociety.sparrow.socket

import android.util.Log
import com.opensociety.sparrow.api.TokenManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.socket.client.IO
import io.socket.client.Socket
import java.net.URISyntaxException
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SocketModule {

    @Provides
    @Singleton
    fun provideSocket(): Socket {
        val token = TokenManager.getToken() // Fetch the token
        Log.d("SocketModule", "Token obtained: $token")

        val opts = IO.Options().apply {
            auth = mapOf("token" to token) // Use the token for authentication
        }

        return try {
            IO.socket("https://sparrow.theopensociety.in", opts)

        } catch (e: URISyntaxException) {
            Log.e("SocketModule", "URISyntaxException during socket initialization: ${e.message}")
            throw e // Rethrow the exception after logging it
        }
    }
}


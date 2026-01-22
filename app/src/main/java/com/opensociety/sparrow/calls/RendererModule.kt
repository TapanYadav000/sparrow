package com.opensociety.sparrow.calls

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.webrtc.SurfaceViewRenderer
import android.content.Context

@Module
@InstallIn(SingletonComponent::class)
object RendererModule {

    @Provides
    fun provideSurfaceViewRenderer(context: Context): SurfaceViewRenderer {
        return SurfaceViewRenderer(context) // Initialize SurfaceViewRenderer with the context
    }
}

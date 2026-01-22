package com.opensociety.sparrow.utils

import android.app.Application
import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class) // This module will be available in the application scope
abstract class AppModule {

    @Binds
    abstract fun bindContext(app: Application): Context // Binds the Application context
}

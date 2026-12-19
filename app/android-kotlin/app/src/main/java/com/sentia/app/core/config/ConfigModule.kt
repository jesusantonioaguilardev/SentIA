package com.sentia.app.core.config

import com.sentia.app.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ConfigModule {
    @Provides
    @Singleton
    fun provideAppConfig(): AppConfig = AppConfig(
        flavor = AppConfig.flavorFrom(BuildConfig.FLAVOR),
        apiBaseUrl = BuildConfig.API_BASE_URL,
        appVersion = BuildConfig.VERSION_NAME,
    )
}

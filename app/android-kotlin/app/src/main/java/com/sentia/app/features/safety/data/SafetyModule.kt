package com.sentia.app.features.safety.data

import com.sentia.api.apis.SafetyApi
import com.sentia.app.features.safety.domain.SafetyRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SafetyModule {
    @Binds
    abstract fun bindSafetyRepository(impl: ApiSafetyRepository): SafetyRepository

    @Binds
    abstract fun bindSafetyResourceCache(impl: FileSafetyResourceCache): SafetyResourceCache

    companion object {
        @Provides
        @Singleton
        fun provideSafetyApi(retrofit: Retrofit): SafetyApi = retrofit.create(SafetyApi::class.java)
    }
}

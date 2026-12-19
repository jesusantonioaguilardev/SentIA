package com.sentia.app.features.status.data

import com.sentia.app.features.status.domain.StatusRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class StatusModule {
    @Binds
    abstract fun bindStatusRepository(impl: ApiStatusRepository): StatusRepository
}

package com.sentia.app.features.chat.data

import com.sentia.app.features.chat.domain.ChatRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class ChatModule {
    // TODO(etapa-2): enlazar el repositorio real del backend (#44).
    @Binds
    abstract fun bindChatRepository(impl: PreviewChatRepository): ChatRepository
}

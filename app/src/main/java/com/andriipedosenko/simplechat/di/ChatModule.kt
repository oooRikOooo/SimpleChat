package com.andriipedosenko.simplechat.di

import com.andriipedosenko.simplechat.data.repository.ChatRepository
import com.andriipedosenko.simplechat.data.repository.RoomChatRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ChatModule {

    @Binds
    abstract fun bindChatRepository(repository: RoomChatRepository): ChatRepository

    companion object {
        @Provides
        @Singleton
        fun provideClock(): Clock = Clock.systemDefaultZone()
    }
}

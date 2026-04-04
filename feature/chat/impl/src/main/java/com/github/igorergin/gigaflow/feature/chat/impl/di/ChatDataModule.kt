package com.github.igorergin.gigaflow.feature.chat.impl.di

import android.content.Context
import androidx.room.Room
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.ChatDatabase
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.dao.ChatDao
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.dao.MessageDao
import com.github.igorergin.gigaflow.feature.chat.impl.data.remote.GigaChatService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object ChatDataModule {


    @Provides
    @Singleton
    fun provideGigaChatService(retrofit: Retrofit): GigaChatService {
        return retrofit.create(GigaChatService::class.java)
    }


    @Provides
    @Singleton
    fun provideChatDatabase(@ApplicationContext context: Context): ChatDatabase {
        return Room.databaseBuilder(
            context,
            ChatDatabase::class.java,
            "gigaflow_chat_db"
        ).build()
    }

    @Provides
    fun provideChatDao(database: ChatDatabase): ChatDao = database.chatDao

    @Provides
    fun provideMessageDao(database: ChatDatabase): MessageDao = database.messageDao
}
package com.github.igorergin.gigaflow.feature.chat.impl.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.dao.ChatDao
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.dao.MessageDao
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.entity.ChatEntity
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.entity.MessageEntity

@Database(
    entities = [ChatEntity::class, MessageEntity::class],
    version = 1,
    exportSchema = false
)
internal abstract class ChatDatabase : RoomDatabase() {
    abstract val chatDao: ChatDao
    abstract val messageDao: MessageDao
}
package com.github.igorergin.gigaflow.feature.chat.impl.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "chats")
internal data class ChatEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val modelId: String
)
package com.github.igorergin.gigaflow.feature.chat.impl.data.mapper

import com.github.igorergin.gigaflow.feature.chat.api.domain.model.MessageRole
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.entity.MessageEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class ChatMappersTest {

    @Test
    fun `MessageEntity toDomain should correctly map roles`() {
        val entity = MessageEntity(
            id = "1",
            chatId = "c1",
            role = "assistant",
            content = "Hello",
            timestamp = 12345L
        )

        val domain = entity.toDomain()

        assertEquals(MessageRole.ASSISTANT, domain.role)
        assertEquals("Hello", domain.content)
        assertEquals(12345L, domain.createdAt)
    }

    @Test
    fun `MessageEntity with unknown role should default to USER`() {
        val entity = MessageEntity("1", "c1", "alien", "Hi", 0L)
        val domain = entity.toDomain()
        assertEquals(MessageRole.USER, domain.role)
    }
}
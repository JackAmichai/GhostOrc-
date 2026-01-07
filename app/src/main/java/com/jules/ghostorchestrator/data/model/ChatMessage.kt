package com.jules.ghostorchestrator.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // user, assistant, system
    val content: String,
    val timestamp: Long,
    val orchestratorId: String? = null, // e.g., "chatgpt", "claude"
    val status: String // sending, success, failed
)

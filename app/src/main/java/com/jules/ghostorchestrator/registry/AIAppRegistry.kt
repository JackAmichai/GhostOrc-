package com.jules.ghostorchestrator.registry

object AIAppRegistry {
    object CHATGPT {
        const val PACKAGE_NAME = "com.openai.chatgpt"
        const val launchDelayMs = 3000L
        val inputHints = listOf("Message", "Ask me anything", "Send a message")
        val sendButtonHints = listOf("Send", "Submit")
        const val responseDelayMs = 5000L
    }
}

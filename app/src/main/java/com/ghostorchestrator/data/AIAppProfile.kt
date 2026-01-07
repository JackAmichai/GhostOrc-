package com.ghostorchestrator.data

data class AIAppProfile(
    val packageName: String,
    val displayName: String,
    val inputHints: List<String>,           // Hints to find input field
    val sendButtonHints: List<String>,      // Hints to find send button
    val messageContainerClass: String?,     // RecyclerView class for messages
    val thinkingIndicators: List<String>,   // Text that indicates AI is thinking
    val launchDelayMs: Long = 3000,        // Wait time after launch
    val responseDelayMs: Long = 2500       // Wait time for stable response
)

object AIAppRegistry {

    val CHATGPT = AIAppProfile(
        packageName = "com.openai.chatgpt",
        displayName = "ChatGPT",
        inputHints = listOf(
            "message",
            "send a message",
            "ask me anything",
            "type a message",
            "chat"
        ),
        sendButtonHints = listOf(
            "send",
            "submit",
            "→",
            "➤",
            "arrow"
        ),
        messageContainerClass = "androidx.recyclerview.widget.RecyclerView",
        thinkingIndicators = listOf(
            "thinking",
            "...",
            "typing"
        ),
        launchDelayMs = 3500,
        responseDelayMs = 3000
    )

    val CLAUDE = AIAppProfile(
        packageName = "com.anthropic.claude",
        displayName = "Claude",
        inputHints = listOf(
            "message",
            "type here",
            "chat",
            "ask claude"
        ),
        sendButtonHints = listOf(
            "send",
            "submit",
            "→"
        ),
        messageContainerClass = "androidx.recyclerview.widget.RecyclerView",
        thinkingIndicators = listOf(
            "thinking",
            "..."
        ),
        launchDelayMs = 3000,
        responseDelayMs = 2500
    )

    val GEMINI = AIAppProfile(
        packageName = "com.google.android.apps.bard",
        displayName = "Gemini",
        inputHints = listOf(
            "message",
            "ask gemini",
            "chat"
        ),
        sendButtonHints = listOf(
            "send",
            "→"
        ),
        messageContainerClass = "androidx.recyclerview.widget.RecyclerView",
        thinkingIndicators = listOf(
            "generating",
            "..."
        ),
        launchDelayMs = 3000,
        responseDelayMs = 2500
    )

    // List of all supported AI apps
    val ALL_PROFILES = listOf(CHATGPT, CLAUDE, GEMINI)

    fun getProfileByPackage(packageName: String): AIAppProfile? {
        return ALL_PROFILES.find { it.packageName == packageName }
    }
}

package com.ghostorchestrator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

@Composable
fun GhostOrchestratorTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = lightColorScheme() // Simplified for now

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

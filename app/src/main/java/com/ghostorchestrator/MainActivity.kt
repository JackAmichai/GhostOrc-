package com.ghostorchestrator

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ghostorchestrator.ui.FloatingButtonService
import com.ghostorchestrator.ui.PermissionHelper
import com.ghostorchestrator.ui.theme.GhostOrchestratorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GhostOrchestratorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PermissionRequestScreen(
                        onPermissionsGranted = {
                            startFloatingButton()
                        },
                        onRequestOverlay = {
                            PermissionHelper.requestOverlayPermission(this)
                        }
                    )
                }
            }
        }
    }

    private fun startFloatingButton() {
        val intent = Intent(this, FloatingButtonService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

        // Minimize app
        moveTaskToBack(true)
    }
}

@Composable
fun PermissionRequestScreen(
    onPermissionsGranted: () -> Unit,
    onRequestOverlay: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Ghost Orchestrator Setup", style = MaterialTheme.typography.headlineMedium)

        Button(
            onClick = onRequestOverlay,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Grant Overlay Permission")
        }

        Button(
            onClick = onPermissionsGranted,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Start Service")
        }
    }
}

package com.jules.ghostorchestrator.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jules.ghostorchestrator.data.db.AppDatabase
import com.jules.ghostorchestrator.data.model.ChatMessage
import com.jules.ghostorchestrator.service.GhostAutomationService
import com.jules.ghostorchestrator.service.GhostTestExecutor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val chatDao = db.chatDao()

    val messages = chatDao.getAllMessages()

    private val _uiState = MutableStateFlow("Idle")
    val uiState: StateFlow<String> = _uiState

    fun sendMessage(text: String) {
        viewModelScope.launch {
            // 1. Save User Message
            val userMsg = ChatMessage(
                role = "user",
                content = text,
                timestamp = System.currentTimeMillis(),
                status = "sending"
            )
            chatDao.insertMessage(userMsg)

            // 2. Set State
            _uiState.value = "Orchestrating..."

            // 3. Trigger GhostExecutor
            val service = GhostAutomationService.getInstance()
            if (service == null) {
                // Handle service not ready
                 _uiState.value = "Service Not Enabled"
                 val errorMsg = ChatMessage(
                     role = "system",
                     content = "Ghost Automation Service is not enabled.",
                     timestamp = System.currentTimeMillis(),
                     status = "failed"
                 )
                 chatDao.insertMessage(errorMsg)
                return@launch
            }

            val executor = GhostTestExecutor(getApplication(), service) { response ->
                viewModelScope.launch {
                    val aiMsg = ChatMessage(
                        role = "assistant",
                        content = response,
                        timestamp = System.currentTimeMillis(),
                        orchestratorId = "chatgpt",
                        status = "success"
                    )
                    chatDao.insertMessage(aiMsg)
                    _uiState.value = "Idle"
                }
            }
            executor.executeGhostTest()
        }
    }
}

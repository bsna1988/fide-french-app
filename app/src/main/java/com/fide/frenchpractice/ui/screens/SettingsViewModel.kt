package com.fide.frenchpractice.ui.screens

import androidx.lifecycle.ViewModel
import com.fide.frenchpractice.AppContainer
import com.fide.frenchpractice.data.AiMode
import com.fide.frenchpractice.data.SettingsStore
import com.fide.frenchpractice.model.ModelManager
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    private val settings: SettingsStore = container.settings
    val modelManager: ModelManager = container.modelManager

    val wifiOnly: StateFlow<Boolean> = settings.wifiOnly
    val aiMode: StateFlow<AiMode> = settings.aiMode

    fun setWifiOnly(value: Boolean) = settings.setWifiOnly(value)
    fun setAiMode(mode: AiMode) = settings.setAiMode(mode)

    fun isModelDownloaded(): Boolean = modelManager.isModelDownloaded()
    fun downloadedBytes(): Long = modelManager.downloadedBytes()
    fun deleteModel() = modelManager.deleteModel()
}

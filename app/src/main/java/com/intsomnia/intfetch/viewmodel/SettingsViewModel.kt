package com.intsomnia.intfetch.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.intsomnia.intfetch.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SettingsRepository(application)
    
    private val _highQualityToggle = MutableStateFlow(true)
    val highQualityToggle: StateFlow<Boolean> = _highQualityToggle.asStateFlow()

    private val _downloadLocation = MutableStateFlow("/Storage/0/Download/IntFetch")
    val downloadLocation: StateFlow<String> = _downloadLocation.asStateFlow()

    init {
        viewModelScope.launch {
            repository.highQualityFlow.collectLatest {
                _highQualityToggle.value = it
            }
        }
        viewModelScope.launch {
            repository.downloadLocationFlow.collectLatest {
                _downloadLocation.value = it
            }
        }
    }

    fun setHighQualityToggle(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHighQuality(enabled)
        }
    }

    fun setDownloadLocation(location: String) {
        viewModelScope.launch {
            repository.setDownloadLocation(location)
        }
    }
}

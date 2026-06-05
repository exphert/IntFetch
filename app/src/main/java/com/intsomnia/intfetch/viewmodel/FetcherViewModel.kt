package com.intsomnia.intfetch.viewmodel

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.intsomnia.intfetch.download.DownloadHelper
import com.intsomnia.intfetch.network.ApiClient
import com.intsomnia.intfetch.repository.SettingsRepository
import com.intsomnia.intfetch.model.TikTokVideoData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FetcherViewModel(application: Application) : AndroidViewModel(application) {
    private val _urlText = MutableStateFlow("")
    val urlText: StateFlow<String> = _urlText.asStateFlow()

    private val _fetchedVideo = MutableStateFlow<TikTokVideoData?>(null)
    val fetchedVideo: StateFlow<TikTokVideoData?> = _fetchedVideo.asStateFlow()

    private val downloadHelper = DownloadHelper(application)
    private val settingsRepository = SettingsRepository(application)

    fun updateUrlText(newUrl: String) {
        _urlText.value = newUrl
    }

    fun clearUrlText() {
        _urlText.value = ""
    }

    fun fetchVideo() {
        val url = _urlText.value.trim()
        if (url.isEmpty()) return

        Toast.makeText(getApplication(), "Fetching video details...", Toast.LENGTH_SHORT).show()

        viewModelScope.launch {
            try {
                val response = ApiClient.apiService.fetchVideoDetails(url)
                if (response.status && response.data != null) {
                    _fetchedVideo.value = response.data
                } else {
                    Toast.makeText(getApplication(), "Failed to fetch video", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(getApplication(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun downloadFetchedVideo() {
        viewModelScope.launch {
            _fetchedVideo.value?.let { videoData ->
                val highQuality = settingsRepository.highQualityFlow.first()
                downloadHelper.startDownload(videoData, highQuality)
                Toast.makeText(getApplication(), "Download started", Toast.LENGTH_SHORT).show()
                _fetchedVideo.value = null
                clearUrlText()
            }
        }
    }

    fun clearFetchedVideo() {
        _fetchedVideo.value = null
    }
}

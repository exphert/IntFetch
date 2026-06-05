package com.intsomnia.intfetch.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.intsomnia.intfetch.db.AppDatabase
import com.intsomnia.intfetch.model.DownloadedVideo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SavedViewModel(application: Application) : AndroidViewModel(application) {
    private val videoDao = AppDatabase.getDatabase(application).videoDao()

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()

    private val _selectedVideoForDetail = MutableStateFlow<DownloadedVideo?>(null)
    val selectedVideoForDetail: StateFlow<DownloadedVideo?> = _selectedVideoForDetail.asStateFlow()

    private val _allVideos = MutableStateFlow<List<DownloadedVideo>>(emptyList())
    
    val savedVideos: StateFlow<List<DownloadedVideo>> = combine(_searchText, _allVideos) { text, videos ->
        if (text.isBlank()) {
            videos
        } else {
            videos.filter { 
                it.fileName.contains(text, ignoreCase = true) || 
                it.description.contains(text, ignoreCase = true) 
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            videoDao.getAllVideos().collectLatest { entities ->
                val list = entities.map { entity ->
                    DownloadedVideo(
                        videoId = entity.videoId,
                        fileName = entity.fileName,
                        thumbnailUrl = entity.thumbnailUrl,
                        fileSize = entity.fileSize,
                        downloadDate = entity.downloadDate,
                        downloadPath = entity.downloadPath,
                        description = entity.description,
                        originalUrl = entity.originalUrl
                    )
                }
                _allVideos.value = list
            }
        }
    }

    fun updateSearchText(text: String) {
        _searchText.value = text
    }

    fun clearSearchText() {
        _searchText.value = ""
    }

    fun selectVideo(video: DownloadedVideo?) {
        _selectedVideoForDetail.value = video
    }

    fun deleteVideo(video: DownloadedVideo) {
        viewModelScope.launch(Dispatchers.IO) {
            videoDao.deleteVideo(video.videoId)
            // Delete actual file from disk
            video.downloadPath?.let { path ->
                val file = java.io.File(path)
                if (file.exists()) {
                    file.delete()
                }
            }
        }
    }
}

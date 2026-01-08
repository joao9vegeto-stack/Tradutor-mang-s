package com.example.tradutormanga.presentation.viewmodel

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tradutormanga.data.models.ImageData
import com.example.tradutormanga.data.repository.ImageRepository
import com.example.tradutormanga.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val imageRepository: ImageRepository
) : ViewModel() {
    
    private val _loadingState = MutableLiveData<LoadingState>()
    val loadingState: LiveData<LoadingState> = _loadingState
    
    private val _imageDataList = MutableLiveData<List<Pair<ImageData, Bitmap>>>()
    val imageDataList: LiveData<List<Pair<ImageData, Bitmap>>> = _imageDataList
    
    private val _targetLanguage = MutableLiveData(Constants.DEFAULT_TARGET_LANGUAGE)
    val targetLanguage: LiveData<String> = _targetLanguage
    
    fun setTargetLanguage(language: String) {
        _targetLanguage.value = language
    }
    
    fun loadFromUrl(url: String) {
        viewModelScope.launch {
            _loadingState.value = LoadingState.Loading("Loading images from URL...")
            
            imageRepository.loadFromUrl(url).fold(
                onSuccess = { bitmaps ->
                    val imageDataList = bitmaps.mapIndexed { index, bitmap ->
                        val imageData = ImageData(
                            id = UUID.randomUUID().toString(),
                            url = url,
                            pageNumber = index,
                            width = bitmap.width,
                            height = bitmap.height
                        )
                        Pair(imageData, bitmap)
                    }
                    _imageDataList.value = imageDataList
                    _loadingState.value = LoadingState.Success("Loaded ${bitmaps.size} images")
                },
                onFailure = { error ->
                    _loadingState.value = LoadingState.Error(error.message ?: "Failed to load images")
                }
            )
        }
    }
    
    fun loadFromPdf(uri: Uri) {
        viewModelScope.launch {
            _loadingState.value = LoadingState.Loading("Converting PDF pages...")
            
            imageRepository.loadFromPdf(uri).fold(
                onSuccess = { bitmaps ->
                    val imageDataList = bitmaps.mapIndexed { index, bitmap ->
                        val imageData = ImageData(
                            id = UUID.randomUUID().toString(),
                            filePath = uri.toString(),
                            pageNumber = index,
                            width = bitmap.width,
                            height = bitmap.height
                        )
                        Pair(imageData, bitmap)
                    }
                    _imageDataList.value = imageDataList
                    _loadingState.value = LoadingState.Success("Loaded ${bitmaps.size} pages")
                },
                onFailure = { error ->
                    _loadingState.value = LoadingState.Error(error.message ?: "Failed to load PDF")
                }
            )
        }
    }
}

sealed class LoadingState {
    data class Loading(val message: String) : LoadingState()
    data class Success(val message: String) : LoadingState()
    data class Error(val message: String) : LoadingState()
}

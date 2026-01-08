package com.example.tradutormanga.presentation.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tradutormanga.data.models.BalloonData
import com.example.tradutormanga.data.models.ImageData
import com.example.tradutormanga.data.models.ProcessingStep
import com.example.tradutormanga.data.models.TranslationProgress
import com.example.tradutormanga.data.models.TranslationResult
import com.example.tradutormanga.domain.usecase.DetectBalloonsUseCase
import com.example.tradutormanga.domain.usecase.ExtractTextUseCase
import com.example.tradutormanga.domain.usecase.RenderTranslationUseCase
import com.example.tradutormanga.domain.usecase.TranslateTextUseCase
import com.example.tradutormanga.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TranslationViewModel @Inject constructor(
    private val detectBalloonsUseCase: DetectBalloonsUseCase,
    private val extractTextUseCase: ExtractTextUseCase,
    private val translateTextUseCase: TranslateTextUseCase,
    private val renderTranslationUseCase: RenderTranslationUseCase
) : ViewModel() {
    
    private val _translationResults = MutableLiveData<List<TranslationResult>>()
    val translationResults: LiveData<List<TranslationResult>> = _translationResults
    
    private val _progress = MutableLiveData<TranslationProgress>()
    val progress: LiveData<TranslationProgress> = _progress
    
    private val _showTranslation = MutableLiveData(true)
    val showTranslation: LiveData<Boolean> = _showTranslation
    
    private val _fontSize = MutableLiveData(Constants.DEFAULT_FONT_SIZE)
    val fontSize: LiveData<Float> = _fontSize
    
    fun toggleTranslation() {
        _showTranslation.value = !(_showTranslation.value ?: true)
    }
    
    fun setFontSize(size: Float) {
        _fontSize.value = size
        reRenderCurrentResults()
    }
    
    fun processImages(
        images: List<Pair<ImageData, Bitmap>>,
        targetLanguage: String
    ) {
        viewModelScope.launch {
            val results = mutableListOf<TranslationResult>()
            
            images.forEachIndexed { index, (imageData, bitmap) ->
                _progress.value = TranslationProgress(
                    currentPage = index + 1,
                    totalPages = images.size,
                    currentStep = ProcessingStep.DETECTING_BALLOONS,
                    message = "Processing page ${index + 1} of ${images.size}"
                )
                
                val result = processImage(bitmap, imageData, targetLanguage)
                results.add(result)
            }
            
            _translationResults.value = results
            _progress.value = TranslationProgress(
                currentPage = images.size,
                totalPages = images.size,
                currentStep = ProcessingStep.COMPLETE,
                message = "Processing complete!"
            )
        }
    }
    
    private suspend fun processImage(
        bitmap: Bitmap,
        imageData: ImageData,
        targetLanguage: String
    ): TranslationResult {
        val startTime = System.currentTimeMillis()
        
        _progress.value = _progress.value?.copy(
            currentStep = ProcessingStep.DETECTING_BALLOONS,
            message = "Detecting balloons..."
        )
        
        val balloonsResult = detectBalloonsUseCase(bitmap)
        val balloons = balloonsResult.getOrNull() ?: emptyList()
        
        val processedBalloons = mutableListOf<BalloonData>()
        
        for (balloon in balloons) {
            _progress.value = _progress.value?.copy(
                currentStep = ProcessingStep.PERFORMING_OCR,
                message = "Extracting text from balloon ${processedBalloons.size + 1}/${balloons.size}"
            )
            
            val textResult = extractTextUseCase(bitmap, balloon)
            val (originalText, detectedLanguage) = textResult.getOrNull() ?: continue
            
            _progress.value = _progress.value?.copy(
                currentStep = ProcessingStep.TRANSLATING,
                message = "Translating text..."
            )
            
            val translationResult = translateTextUseCase(
                originalText,
                targetLanguage,
                detectedLanguage
            )
            
            val translatedText = translationResult.getOrNull() ?: originalText
            
            processedBalloons.add(
                balloon.copy(
                    originalText = originalText,
                    translatedText = translatedText,
                    detectedLanguage = detectedLanguage,
                    targetLanguage = targetLanguage
                )
            )
        }
        
        _progress.value = _progress.value?.copy(
            currentStep = ProcessingStep.RENDERING,
            message = "Rendering translations..."
        )
        
        val processedBitmap = renderTranslationUseCase(
            bitmap = bitmap,
            balloons = processedBalloons,
            fontSize = _fontSize.value ?: Constants.DEFAULT_FONT_SIZE
        )
        
        val processingTime = System.currentTimeMillis() - startTime
        
        return TranslationResult(
            imageData = imageData,
            balloons = processedBalloons,
            processedBitmap = processedBitmap,
            processingTimeMs = processingTime
        )
    }
    
    private fun reRenderCurrentResults() {
        val results = _translationResults.value ?: return
        val newResults = results.map { result ->
            val newBitmap = renderTranslationUseCase(
                bitmap = result.processedBitmap ?: return@map result,
                balloons = result.balloons,
                fontSize = _fontSize.value ?: Constants.DEFAULT_FONT_SIZE
            )
            result.copy(processedBitmap = newBitmap)
        }
        _translationResults.value = newResults
    }
}

package com.example.tradutormanga.data.models

import android.graphics.Bitmap
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class TranslationResult(
    val imageData: ImageData,
    val balloons: List<BalloonData>,
    val processedBitmap: Bitmap? = null,
    val processingTimeMs: Long = 0
)

@Parcelize
data class ImageData(
    val id: String,
    val url: String? = null,
    val filePath: String? = null,
    val pageNumber: Int,
    val width: Int = 0,
    val height: Int = 0
) : Parcelable

data class TranslationProgress(
    val currentPage: Int,
    val totalPages: Int,
    val currentStep: ProcessingStep,
    val message: String
)

enum class ProcessingStep {
    LOADING,
    DETECTING_BALLOONS,
    PERFORMING_OCR,
    TRANSLATING,
    RENDERING,
    COMPLETE,
    ERROR
}

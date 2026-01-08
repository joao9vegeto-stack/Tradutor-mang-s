package com.example.tradutormanga.data.models

import android.graphics.Rect
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class BalloonData(
    val id: String,
    val boundingBox: Rect,
    val confidence: Float,
    val originalText: String? = null,
    val translatedText: String? = null,
    val detectedLanguage: String? = null,
    val targetLanguage: String? = null
) : Parcelable

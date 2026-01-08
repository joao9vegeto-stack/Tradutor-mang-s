package com.example.tradutormanga.ml

import android.graphics.Bitmap
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TextRecognizer @Inject constructor() {
    
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private val languageIdentifier = LanguageIdentification.getClient()
    
    suspend fun recognizeText(bitmap: Bitmap): Result<String> {
        return try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val result = recognizer.process(image).await()
            val text = result.text
            
            if (text.isBlank()) {
                Result.failure(Exception("No text detected"))
            } else {
                Result.success(text)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
    
    suspend fun detectLanguage(text: String): Result<String> {
        return try {
            if (text.isBlank()) {
                return Result.failure(Exception("Empty text"))
            }
            
            val languageCode = languageIdentifier.identifyLanguage(text).await()
            
            if (languageCode == "und") {
                Result.success("en")
            } else {
                Result.success(languageCode)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
    
    fun close() {
        recognizer.close()
        languageIdentifier.close()
    }
}

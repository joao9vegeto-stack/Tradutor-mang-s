package com.example.tradutormanga.data.repository

import com.example.tradutormanga.data.api.TranslationApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranslationRepository @Inject constructor(
    private val apiClient: TranslationApiClient
) {
    
    private val translationCache = mutableMapOf<String, String>()
    
    suspend fun translate(
        text: String,
        targetLanguage: String,
        sourceLanguage: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val cacheKey = "${text}_${sourceLanguage}_${targetLanguage}"
        
        translationCache[cacheKey]?.let {
            return@withContext Result.success(it)
        }
        
        val result = try {
            apiClient.translateWithGoogle(text, targetLanguage, sourceLanguage)
        } catch (e: Exception) {
            apiClient.translateWithDeepL(text, targetLanguage, sourceLanguage)
        }
        
        result.onSuccess { translatedText ->
            translationCache[cacheKey] = translatedText
        }
        
        result
    }
    
    fun clearCache() {
        translationCache.clear()
    }
}

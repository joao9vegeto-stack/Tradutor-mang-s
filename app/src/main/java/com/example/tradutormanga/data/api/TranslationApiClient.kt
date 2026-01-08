package com.example.tradutormanga.data.api

import com.example.tradutormanga.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranslationApiClient @Inject constructor() {
    
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        })
        .build()
    
    val googleTranslateApi: GoogleTranslateApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://translation.googleapis.com/language/translate/v2/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GoogleTranslateApi::class.java)
    }
    
    val deepLApi: DeepLApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api-free.deepl.com/v2/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DeepLApi::class.java)
    }
    
    suspend fun translateWithGoogle(
        text: String,
        targetLanguage: String,
        sourceLanguage: String? = null
    ): Result<String> {
        return try {
            if (BuildConfig.GOOGLE_TRANSLATE_API_KEY.isEmpty()) {
                return Result.failure(Exception("Google Translate API key not configured"))
            }
            
            val request = TranslateRequest(
                text = listOf(text),
                targetLanguage = targetLanguage,
                sourceLanguage = sourceLanguage
            )
            
            val response = googleTranslateApi.translate(
                apiKey = BuildConfig.GOOGLE_TRANSLATE_API_KEY,
                request = request
            )
            
            val translatedText = response.data.translations.firstOrNull()?.translatedText
            if (translatedText != null) {
                Result.success(translatedText)
            } else {
                Result.failure(Exception("Translation failed"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
    
    suspend fun translateWithDeepL(
        text: String,
        targetLanguage: String,
        sourceLanguage: String? = null
    ): Result<String> {
        return try {
            if (BuildConfig.DEEPL_API_KEY.isEmpty()) {
                return Result.failure(Exception("DeepL API key not configured"))
            }
            
            val response = deepLApi.translate(
                authKey = BuildConfig.DEEPL_API_KEY,
                text = text,
                targetLang = targetLanguage.uppercase(),
                sourceLang = sourceLanguage?.uppercase()
            )
            
            val translatedText = response.translations.firstOrNull()?.text
            if (translatedText != null) {
                Result.success(translatedText)
            } else {
                Result.failure(Exception("Translation failed"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}

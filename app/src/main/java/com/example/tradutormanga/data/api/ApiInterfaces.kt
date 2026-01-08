package com.example.tradutormanga.data.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface GoogleTranslateApi {
    @POST("translate")
    suspend fun translate(
        @Query("key") apiKey: String,
        @Body request: TranslateRequest
    ): TranslateResponse
}

data class TranslateRequest(
    @SerializedName("q") val text: List<String>,
    @SerializedName("target") val targetLanguage: String,
    @SerializedName("source") val sourceLanguage: String? = null,
    @SerializedName("format") val format: String = "text"
)

data class TranslateResponse(
    @SerializedName("data") val data: TranslateData
)

data class TranslateData(
    @SerializedName("translations") val translations: List<Translation>
)

data class Translation(
    @SerializedName("translatedText") val translatedText: String,
    @SerializedName("detectedSourceLanguage") val detectedSourceLanguage: String? = null
)

interface DeepLApi {
    @POST("translate")
    suspend fun translate(
        @Query("auth_key") authKey: String,
        @Query("text") text: String,
        @Query("target_lang") targetLang: String,
        @Query("source_lang") sourceLang: String? = null
    ): DeepLResponse
}

data class DeepLResponse(
    @SerializedName("translations") val translations: List<DeepLTranslation>
)

data class DeepLTranslation(
    @SerializedName("detected_source_language") val detectedSourceLanguage: String,
    @SerializedName("text") val text: String
)

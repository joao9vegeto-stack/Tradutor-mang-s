package com.example.tradutormanga.domain.usecase

import com.example.tradutormanga.data.repository.TranslationRepository
import javax.inject.Inject

class TranslateTextUseCase @Inject constructor(
    private val translationRepository: TranslationRepository
) {
    suspend operator fun invoke(
        text: String,
        targetLanguage: String,
        sourceLanguage: String? = null
    ): Result<String> {
        if (text.isBlank()) {
            return Result.failure(Exception("Empty text"))
        }
        
        return translationRepository.translate(text, targetLanguage, sourceLanguage)
    }
}

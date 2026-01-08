package com.example.tradutormanga.util

object Constants {
    const val MIN_BALLOON_CONFIDENCE = 0.5f
    const val MAX_IMAGE_DIMENSION = 2048
    const val CACHE_SIZE_MB = 100L
    
    const val DEFAULT_FONT_SIZE = 16f
    const val MIN_FONT_SIZE = 10f
    const val MAX_FONT_SIZE = 32f
    
    const val DEFAULT_BACKGROUND_OPACITY = 0.8f
    
    const val GOOGLE_TRANSLATE_BASE_URL = "https://translation.googleapis.com/language/translate/v2/"
    const val DEEPL_BASE_URL = "https://api-free.deepl.com/v2/"
    
    val SUPPORTED_LANGUAGES = listOf(
        Language("en", "English"),
        Language("pt", "Português"),
        Language("es", "Español"),
        Language("fr", "Français"),
        Language("de", "Deutsch"),
        Language("ja", "日本語"),
        Language("ko", "한국어")
    )
    
    const val PREFS_FONT_SIZE = "font_size"
    const val PREFS_BACKGROUND_COLOR = "background_color"
    const val PREFS_BACKGROUND_OPACITY = "background_opacity"
    const val PREFS_TEXT_COLOR = "text_color"
    const val PREFS_TARGET_LANGUAGE = "target_language"
    const val PREFS_AUTO_DETECT_LANGUAGE = "auto_detect_language"
    
    const val DEFAULT_TARGET_LANGUAGE = "pt"
}

data class Language(
    val code: String,
    val name: String
)

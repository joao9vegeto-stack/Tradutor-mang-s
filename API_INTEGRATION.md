# API Integration Guide

This document explains how to set up and use the translation APIs in Tradutor Mangás.

## Supported Translation APIs

### 1. Google Cloud Translation API

**Pricing**: Free tier available (500,000 characters/month), then pay-as-you-go

**Setup Steps**:

1. **Create a Google Cloud Project**
   - Go to [Google Cloud Console](https://console.cloud.google.com/)
   - Click "Select a project" → "New Project"
   - Enter project name: "manga-translator"
   - Click "Create"

2. **Enable Cloud Translation API**
   - In the left menu, go to "APIs & Services" → "Library"
   - Search for "Cloud Translation API"
   - Click on it and press "Enable"

3. **Create API Credentials**
   - Go to "APIs & Services" → "Credentials"
   - Click "Create Credentials" → "API Key"
   - Copy the generated API key
   - (Optional) Click "Restrict Key" to add security restrictions:
     - Application restrictions: Android apps
     - API restrictions: Cloud Translation API

4. **Add to Project**
   ```properties
   # gradle.properties
   GOOGLE_TRANSLATE_API_KEY=AIzaSyXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX
   ```

5. **Rebuild Project**
   ```bash
   ./gradlew clean build
   ```

**API Limits**:
- Free tier: 500,000 characters/month
- Rate limit: 1,000 requests/day (can be increased)
- Character limit per request: 30,000

**Cost Estimate**:
- Average manga page: ~200 characters
- 1,000 pages = 200,000 characters
- Monthly cost (after free tier): ~$4 per million characters

### 2. DeepL API

**Pricing**: Free tier available (500,000 characters/month), Pro plan available

**Setup Steps**:

1. **Sign Up**
   - Go to [DeepL API](https://www.deepl.com/pro-api)
   - Click "Sign up for free"
   - Choose "DeepL API Free" plan
   - Complete registration

2. **Get API Key**
   - Log in to your account
   - Go to "Account" → "API Keys"
   - Copy your authentication key

3. **Add to Project**
   ```properties
   # gradle.properties
   DEEPL_API_KEY=xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx:fx
   ```

4. **Rebuild Project**
   ```bash
   ./gradlew clean build
   ```

**API Limits**:
- Free tier: 500,000 characters/month
- Rate limit: Varies by plan
- Character limit per request: 50,000

**Supported Languages**:
- English (EN)
- German (DE)
- French (FR)
- Spanish (ES)
- Portuguese (PT)
- Italian (IT)
- Dutch (NL)
- Polish (PL)
- Russian (RU)
- Japanese (JA)
- Chinese (ZH)
- And more...

## How the App Uses APIs

### Translation Flow

```
User selects target language
    ↓
Balloon text extracted via OCR
    ↓
TranslationRepository.translate() called
    ↓
Try Google Translate API first
    ↓
If fails, fallback to DeepL API
    ↓
Return translated text
    ↓
Cache result to avoid duplicate API calls
```

### API Client Implementation

#### Google Translate

```kotlin
// Request
POST https://translation.googleapis.com/language/translate/v2/
{
    "q": ["Hello world"],
    "target": "pt",
    "source": "en",
    "format": "text"
}

// Response
{
    "data": {
        "translations": [{
            "translatedText": "Olá mundo",
            "detectedSourceLanguage": "en"
        }]
    }
}
```

#### DeepL

```kotlin
// Request
POST https://api-free.deepl.com/v2/translate
{
    "auth_key": "YOUR_KEY",
    "text": "Hello world",
    "target_lang": "PT",
    "source_lang": "EN"
}

// Response
{
    "translations": [{
        "detected_source_language": "EN",
        "text": "Olá mundo"
    }]
}
```

## Caching Strategy

The app implements a simple in-memory cache to reduce API calls:

```kotlin
private val translationCache = mutableMapOf<String, String>()

suspend fun translate(text: String, targetLang: String): Result<String> {
    val cacheKey = "${text}_${targetLang}"
    
    // Check cache first
    translationCache[cacheKey]?.let {
        return Result.success(it)
    }
    
    // Make API call
    val result = apiClient.translate(...)
    
    // Cache result
    result.onSuccess { translated ->
        translationCache[cacheKey] = translated
    }
    
    return result
}
```

## Error Handling

### Common Errors

1. **401 Unauthorized**
   - Cause: Invalid or missing API key
   - Solution: Verify API key in gradle.properties

2. **429 Too Many Requests**
   - Cause: Rate limit exceeded
   - Solution: Implement exponential backoff, reduce requests

3. **400 Bad Request**
   - Cause: Invalid language code or text format
   - Solution: Validate input before sending

4. **Network Timeout**
   - Cause: Slow connection
   - Solution: Increase timeout, retry failed requests

### Fallback Strategy

```kotlin
val result = try {
    translateWithGoogle(text, targetLang)
} catch (e: Exception) {
    // Fallback to DeepL if Google fails
    try {
        translateWithDeepL(text, targetLang)
    } catch (e2: Exception) {
        Result.failure(e2)
    }
}
```

## Best Practices

### 1. Batch Requests
Instead of translating each balloon separately, batch them:
```kotlin
val textsToTranslate = balloons.map { it.originalText }
val translatedTexts = apiClient.translateBatch(textsToTranslate, targetLang)
```

### 2. Respect Rate Limits
Implement rate limiting:
```kotlin
private val rateLimiter = RateLimiter(maxRequests = 10, perSeconds = 1)

suspend fun translate(...) {
    rateLimiter.acquire()
    // Make API call
}
```

### 3. Monitor Usage
Track API usage to avoid unexpected charges:
```kotlin
private var charactersTranslated = 0L

fun trackUsage(text: String) {
    charactersTranslated += text.length
    if (charactersTranslated > 400_000) {
        // Warn user approaching limit
    }
}
```

### 4. Optimize Text
Remove unnecessary whitespace and formatting:
```kotlin
fun optimizeText(text: String): String {
    return text.trim()
        .replace(Regex("\\s+"), " ")
        .replace(Regex("[\\n\\r]+"), " ")
}
```

## Testing with Mock APIs

For development without consuming API quota:

```kotlin
class MockTranslationApiClient : TranslationApiClient {
    override suspend fun translate(...): Result<String> {
        delay(500) // Simulate network delay
        return Result.success("Mocked translation of: $text")
    }
}
```

Use in Hilt module:
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object TestModule {
    @Provides
    @Singleton
    fun provideTranslationClient(): TranslationApiClient {
        return if (BuildConfig.DEBUG) {
            MockTranslationApiClient()
        } else {
            RealTranslationApiClient()
        }
    }
}
```

## Security Considerations

### 1. API Key Protection
- Never hardcode API keys in source code
- Use BuildConfig for compile-time injection
- Add gradle.properties to .gitignore

### 2. ProGuard Rules
Add to `proguard-rules.pro`:
```proguard
-keepclassmembers class com.example.tradutormanga.BuildConfig {
    public static <fields>;
}
```

### 3. Certificate Pinning (Optional)
For production apps:
```kotlin
val certificatePinner = CertificatePinner.Builder()
    .add("translation.googleapis.com", "sha256/XXXX...")
    .build()

val client = OkHttpClient.Builder()
    .certificatePinner(certificatePinner)
    .build()
```

## Monitoring and Analytics

Track API performance:
```kotlin
class TranslationAnalytics {
    fun trackApiCall(provider: String, success: Boolean, latencyMs: Long) {
        // Log to Firebase Analytics, Crashlytics, etc.
    }
}
```

## Alternative APIs

If Google and DeepL don't meet your needs:

### Microsoft Translator
- [Azure Cognitive Services](https://azure.microsoft.com/services/cognitive-services/translator/)
- Free tier: 2M characters/month
- Support for 100+ languages

### Amazon Translate
- [AWS Translate](https://aws.amazon.com/translate/)
- Pay-as-you-go pricing
- Real-time translation

### LibreTranslate
- [Open-source alternative](https://libretranslate.com/)
- Self-hostable
- Free API available

## Troubleshooting

### Problem: API calls returning empty translations
**Solution**: Check language code format (Google uses "pt", DeepL uses "PT")

### Problem: High API costs
**Solutions**:
- Implement better caching
- Pre-translate common phrases
- Use batch translation
- Compress/optimize text before sending

### Problem: Translation quality issues
**Solutions**:
- Switch between Google and DeepL
- Provide context to API
- Use formal/informal parameters
- Consider custom glossaries

## FAQ

**Q: Which API is better?**
A: DeepL generally has better quality for European languages, Google has wider language support.

**Q: Can I use offline translation?**
A: Not with these APIs. Consider ML Kit Translate for limited offline support.

**Q: How do I handle Japanese/Korean text?**
A: Both APIs support CJK languages well. Ensure proper OCR first.

**Q: Can I translate manga commercially?**
A: Check API terms of service and manga copyright laws in your region.

---

For more details, refer to:
- [Google Cloud Translation Documentation](https://cloud.google.com/translate/docs)
- [DeepL API Documentation](https://www.deepl.com/docs-api)

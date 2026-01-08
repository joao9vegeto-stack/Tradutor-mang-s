# Architecture Documentation

## Overview

This application follows **Clean Architecture** principles combined with **MVVM** (Model-View-ViewModel) pattern, ensuring separation of concerns, testability, and maintainability.

## Architecture Layers

```
┌─────────────────────────────────────────────────────────┐
│                   Presentation Layer                     │
│  (Activities, Fragments, ViewModels, Adapters)          │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│                    Domain Layer                          │
│        (Use Cases, Domain Models, Interfaces)            │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│                     Data Layer                           │
│   (Repositories, Data Sources, API Clients, Models)     │
└─────────────────────────────────────────────────────────┘
```

## Detailed Layer Breakdown

### 1. Presentation Layer

**Location**: `presentation/`

**Responsibility**: Handle UI, user interactions, and display data

**Components**:

#### Activities
- `MainActivity.kt`
  - Entry point of the app
  - Handles URL/PDF input
  - Language selection
  - Navigation to translation view

- `TranslationViewActivity.kt`
  - Displays translated pages
  - Manages RecyclerView
  - Handles zoom and scroll
  - Toggle translation visibility

- `SettingsActivity.kt`
  - User preferences
  - Font size adjustment
  - Background opacity
  - App information

#### ViewModels
- `MainViewModel.kt`
  - Manages main screen state
  - Loads images from URL/PDF
  - Handles target language selection
  - Exposes LiveData for UI observation

- `TranslationViewModel.kt`
  - Orchestrates translation pipeline
  - Manages processing progress
  - Handles balloon detection → OCR → translation → rendering
  - Exposes translation results

#### Adapters
- `TranslationAdapter.kt`
  - RecyclerView adapter for translated pages
  - Displays images with zoom capability
  - Shows page number and balloon count
  - Toggles translation overlay

#### Data Flow
```
User Action → Activity → ViewModel → Use Case → Repository → API/Database
     ↑                                                            │
     └────────────────── LiveData/StateFlow ←──────────────────┘
```

### 2. Domain Layer

**Location**: `domain/`

**Responsibility**: Business logic, use cases, domain models

**Components**:

#### Use Cases
Each use case represents a single business operation:

- `DetectBalloonsUseCase`
  - Input: Bitmap
  - Output: List<BalloonData>
  - Logic: Detect speech balloons in image

- `ExtractTextUseCase`
  - Input: Bitmap, BalloonData
  - Output: Pair<String, String> (text, language)
  - Logic: Crop balloon region, perform OCR, detect language

- `TranslateTextUseCase`
  - Input: String, target language, source language
  - Output: String (translated text)
  - Logic: Call translation API with caching

- `RenderTranslationUseCase`
  - Input: Bitmap, List<BalloonData>, rendering params
  - Output: Bitmap (with translations rendered)
  - Logic: Overlay translated text on balloons

#### Benefits
- Single Responsibility Principle
- Reusable across different ViewModels
- Easy to test in isolation
- Clear business logic separation

### 3. Data Layer

**Location**: `data/`

**Responsibility**: Data access, API communication, caching

**Components**:

#### Models
- `BalloonData`: Represents a detected balloon with coordinates and text
- `TranslationResult`: Complete result of page translation
- `ImageData`: Metadata about source image
- `TranslationProgress`: Progress state during processing

#### Repositories
- `ImageRepository`
  - Loads images from URL
  - Converts PDF to images
  - Handles image preprocessing

- `TranslationRepository`
  - Manages translation API calls
  - Implements caching strategy
  - Fallback between Google Translate and DeepL

#### API Clients
- `TranslationApiClient`
  - Retrofit configuration
  - Google Translate API interface
  - DeepL API interface
  - Request/response models

### 4. ML Layer

**Location**: `ml/`

**Responsibility**: Machine learning operations

**Components**:

- `BalloonDetector`
  - Custom algorithm for balloon detection
  - White region detection
  - Flood fill algorithm
  - Geometric validation

- `TextRecognizer`
  - ML Kit Text Recognition wrapper
  - Language identification
  - Async text extraction

### 5. Utility Layer

**Location**: `util/`

**Components**:

- `Constants`: App-wide constants and configurations
- `Extensions`: Kotlin extension functions
- `ImageProcessor`: Image manipulation utilities
- `PdfConverter`: PDF to bitmap conversion
- `UrlImageLoader`: Web scraping and image loading

## Dependency Injection

**Framework**: Hilt (Dagger)

**Location**: `di/AppModule.kt`

### Injection Scopes

```kotlin
@Singleton
class BalloonDetector @Inject constructor(context: Context)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val imageRepository: ImageRepository
) : ViewModel()
```

### Benefits
- Loose coupling
- Easy testing with mock dependencies
- Lifecycle-aware injection
- Compile-time validation

## Data Flow Examples

### Example 1: Load and Translate PDF

```
User selects PDF
    ↓
MainActivity.pdfPickerLauncher receives URI
    ↓
MainViewModel.loadFromPdf(uri)
    ↓
ImageRepository.loadFromPdf(uri)
    ↓
PdfConverter.convertPdfToBitmaps(uri)
    ↓
Return List<Bitmap> to ViewModel
    ↓
ViewModel updates imageDataList LiveData
    ↓
Activity observes change and navigates to TranslationViewActivity
    ↓
TranslationViewModel.processImages(images, targetLanguage)
    ↓
For each image:
    - DetectBalloonsUseCase
    - ExtractTextUseCase (for each balloon)
    - TranslateTextUseCase (for each text)
    - RenderTranslationUseCase
    ↓
Update translationResults LiveData
    ↓
TranslationAdapter displays results
```

### Example 2: Translation Pipeline

```
Bitmap
    ↓
[BalloonDetector.detectBalloons()]
    ↓
List<BalloonData> with coordinates
    ↓
For each balloon:
    [ImageProcessor.cropBitmap()]
        ↓
    Cropped balloon bitmap
        ↓
    [TextRecognizer.recognizeText()]
        ↓
    Original text string
        ↓
    [TextRecognizer.detectLanguage()]
        ↓
    Language code
        ↓
    [TranslationRepository.translate()]
        ↓
    Translated text string
        ↓
Update BalloonData with translated text
    ↓
[RenderTranslationUseCase.invoke()]
    ↓
Bitmap with translations overlaid
```

## State Management

### LiveData Pattern

```kotlin
// In ViewModel
private val _loadingState = MutableLiveData<LoadingState>()
val loadingState: LiveData<LoadingState> = _loadingState

// In Activity/Fragment
viewModel.loadingState.observe(this) { state ->
    when (state) {
        is LoadingState.Loading -> showProgress()
        is LoadingState.Success -> hideProgress()
        is LoadingState.Error -> showError()
    }
}
```

### Sealed Classes for State

```kotlin
sealed class LoadingState {
    data class Loading(val message: String) : LoadingState()
    data class Success(val message: String) : LoadingState()
    data class Error(val message: String) : LoadingState()
}
```

## Error Handling

### Result Pattern

```kotlin
suspend fun detectBalloons(bitmap: Bitmap): Result<List<BalloonData>> {
    return try {
        // Processing logic
        Result.success(balloons)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

// Usage
balloonDetector.detectBalloons(bitmap).fold(
    onSuccess = { balloons -> /* handle success */ },
    onFailure = { error -> /* handle error */ }
)
```

## Threading Model

### Coroutines

All heavy operations run on background dispatchers:

```kotlin
viewModelScope.launch {
    // UI thread
    
    withContext(Dispatchers.IO) {
        // I/O operations (network, file)
    }
    
    withContext(Dispatchers.Default) {
        // CPU-intensive operations (image processing)
    }
    
    // Back to UI thread
    updateUI()
}
```

## Testing Strategy

### Unit Tests
- Test use cases in isolation
- Mock repositories and dependencies
- Verify business logic

```kotlin
@Test
fun `translateText returns success when API call succeeds`() = runTest {
    // Given
    val mockRepo = mock<TranslationRepository>()
    whenever(mockRepo.translate(any(), any(), any()))
        .thenReturn(Result.success("translated"))
    
    val useCase = TranslateTextUseCase(mockRepo)
    
    // When
    val result = useCase("hello", "pt")
    
    // Then
    assertTrue(result.isSuccess)
    assertEquals("translated", result.getOrNull())
}
```

### Integration Tests
- Test ViewModel + Use Cases
- Verify state changes
- Test LiveData emissions

### UI Tests
- Test Activity navigation
- Verify UI updates
- Test user interactions

## Performance Considerations

### Image Processing
- Resize images before processing (MAX_IMAGE_DIMENSION = 2048)
- Process one page at a time
- Cache results in memory and disk

### Memory Management
- Use Bitmap.recycle() when appropriate
- Implement pagination in RecyclerView
- Clear caches periodically

### Network Optimization
- Cache translation results
- Batch API requests when possible
- Implement retry logic with exponential backoff

## Security

### API Key Management
- Store in BuildConfig (not source code)
- Keep gradle.properties out of version control
- Use ProGuard/R8 for release builds

### Network Security
- HTTPS only (usesCleartextTraffic=false)
- Certificate pinning (optional for production)
- Input validation for URLs

## Extensibility

### Adding a New Translation Provider

1. Create interface in `data/api/`:
```kotlin
interface NewTranslationApi {
    @POST("translate")
    suspend fun translate(...): Response
}
```

2. Add to `TranslationApiClient`:
```kotlin
val newTranslationApi: NewTranslationApi by lazy { ... }
```

3. Update `TranslationRepository`:
```kotlin
suspend fun translate(...): Result<String> {
    return try {
        apiClient.translateWithGoogle(...)
    } catch {
        apiClient.translateWithNewProvider(...)
    }
}
```

### Adding a Custom Balloon Detection Model

1. Place TFLite model in `app/src/main/assets/`
2. Update `BalloonDetector` to load model
3. Implement inference logic
4. Replace current algorithm

## Best Practices

### Code Organization
- One class per file
- Group related classes in packages
- Use meaningful package names

### Naming Conventions
- Activities: `*Activity.kt`
- Fragments: `*Fragment.kt`
- ViewModels: `*ViewModel.kt`
- Use Cases: `*UseCase.kt`
- Repositories: `*Repository.kt`

### Kotlin Style
- Use data classes for models
- Prefer `val` over `var`
- Use extension functions for utilities
- Leverage sealed classes for states

### Comments
- Add KDoc for public APIs
- Explain "why" not "what"
- Keep comments up to date

## Future Improvements

### Planned Features
- Custom TensorFlow Lite balloon detection model
- Offline translation support
- Camera-based real-time translation
- Export translated PDF
- Dark mode

### Technical Debt
- Add more unit test coverage
- Implement Room database for caching
- Add analytics
- Improve error messages
- Add crash reporting

---

**Last Updated**: January 2026

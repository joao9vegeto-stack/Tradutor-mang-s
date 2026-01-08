# Component Interaction Diagram

## System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           USER INTERFACE                                 │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                           │
│  ┌──────────────┐    ┌──────────────────┐    ┌──────────────────┐      │
│  │  MainActivity │───▶│ TranslationView  │    │ SettingsActivity │      │
│  │              │    │    Activity      │    │                  │      │
│  └──────┬───────┘    └────────┬─────────┘    └──────────────────┘      │
│         │                     │                                          │
│         │                     │                                          │
│         ▼                     ▼                                          │
│  ┌──────────────┐    ┌──────────────────┐                              │
│  │ MainViewModel│    │TranslationViewModel│                            │
│  └──────┬───────┘    └────────┬─────────┘                              │
└─────────┼─────────────────────┼───────────────────────────────────────┘
          │                     │
          │                     │
┌─────────┼─────────────────────┼───────────────────────────────────────┐
│         │    DOMAIN LAYER     │                                         │
├─────────┴─────────────────────┴───────────────────────────────────────┤
│                                                                           │
│         ┌───────────────────────────────────────┐                       │
│         │                                       │                       │
│         ▼                                       ▼                       │
│  ┌──────────────────┐                  ┌──────────────────┐            │
│  │ DetectBalloons   │                  │ ExtractText      │            │
│  │   UseCase        │                  │   UseCase        │            │
│  └──────┬───────────┘                  └────────┬─────────┘            │
│         │                                       │                       │
│         │                                       │                       │
│         ▼                                       ▼                       │
│  ┌──────────────────┐                  ┌──────────────────┐            │
│  │ TranslateText    │                  │ RenderTranslation│            │
│  │   UseCase        │                  │   UseCase        │            │
│  └──────┬───────────┘                  └────────┬─────────┘            │
└─────────┼─────────────────────────────────────┼──────────────────────┘
          │                                       │
          │                                       │
┌─────────┼───────────────────────────────────────┼──────────────────────┐
│         │      DATA LAYER                       │                       │
├─────────┴───────────────────────────────────────┴──────────────────────┤
│                                                                           │
│  ┌──────────────────┐    ┌──────────────────┐    ┌──────────────────┐  │
│  │  ImageRepository │    │ TranslationRepo  │    │  OcrRepository   │  │
│  └────────┬─────────┘    └────────┬─────────┘    └────────┬─────────┘  │
│           │                       │                        │             │
│           ▼                       ▼                        ▼             │
│  ┌──────────────────┐    ┌──────────────────┐    ┌──────────────────┐  │
│  │  UrlImageLoader  │    │TranslationApiClient│  │  TextRecognizer  │  │
│  │  PdfConverter    │    │                  │    │                  │  │
│  │  ImageProcessor  │    │  - Google API    │    │  - ML Kit OCR    │  │
│  └──────────────────┘    │  - DeepL API     │    │  - Language ID   │  │
│                          └──────────────────┘    └──────────────────┘  │
└───────────────────────────────────────────────────────────────────────┘
                                   │
                                   │
┌──────────────────────────────────┼───────────────────────────────────┐
│           ML/EXTERNAL SERVICES   │                                    │
├──────────────────────────────────┴───────────────────────────────────┤
│                                                                         │
│  ┌──────────────────┐    ┌──────────────────┐    ┌────────────────┐  │
│  │ BalloonDetector  │    │ Google Translate │    │  ML Kit Text   │  │
│  │  (Custom Algo)   │    │      API         │    │  Recognition   │  │
│  └──────────────────┘    └──────────────────┘    └────────────────┘  │
│                                                                         │
│  ┌──────────────────┐    ┌──────────────────┐                         │
│  │   DeepL API      │    │  PDFBox Android  │                         │
│  │   (Fallback)     │    │  (PDF Convert)   │                         │
│  └──────────────────┘    └──────────────────┘                         │
└───────────────────────────────────────────────────────────────────────┘
```

## Data Flow: Complete Translation Pipeline

```
START: User Action
    │
    ├─── Option A: URL Input
    │    │
    │    ├─▶ UrlImageLoader.extractComicReaderImages()
    │    │   └─▶ Jsoup web scraping
    │    │       └─▶ Extract image URLs
    │    │           └─▶ Download images
    │    │
    │    └─▶ List<Bitmap>
    │
    └─── Option B: PDF Input
         │
         ├─▶ PdfConverter.convertPdfToBitmaps()
         │   └─▶ PDFBox Android
         │       └─▶ Render pages to bitmaps
         │
         └─▶ List<Bitmap>
             │
             └─▶ For each Bitmap:
                 │
                 ├─▶ STEP 1: Detect Balloons
                 │   │
                 │   ├─▶ BalloonDetector.detectBalloons()
                 │   │   ├─▶ Find white regions (flood fill)
                 │   │   ├─▶ Validate geometry
                 │   │   └─▶ Filter by confidence
                 │   │
                 │   └─▶ List<BalloonData> with coordinates
                 │       │
                 │       └─▶ For each Balloon:
                 │           │
                 │           ├─▶ STEP 2: Extract Text (OCR)
                 │           │   │
                 │           │   ├─▶ ImageProcessor.cropBitmap()
                 │           │   │   └─▶ Extract balloon region
                 │           │   │
                 │           │   ├─▶ TextRecognizer.recognizeText()
                 │           │   │   └─▶ ML Kit Text Recognition
                 │           │   │       └─▶ Extract text
                 │           │   │
                 │           │   ├─▶ TextRecognizer.detectLanguage()
                 │           │   │   └─▶ ML Kit Language ID
                 │           │   │       └─▶ Detect source language
                 │           │   │
                 │           │   └─▶ Pair(originalText, language)
                 │           │       │
                 │           │       └─▶ STEP 3: Translate
                 │           │           │
                 │           │           ├─▶ Check cache
                 │           │           │   └─▶ If cached, return
                 │           │           │
                 │           │           ├─▶ TranslationApiClient.translate()
                 │           │           │   ├─▶ Try Google Translate
                 │           │           │   │   └─▶ HTTP POST request
                 │           │           │   │       └─▶ JSON response
                 │           │           │   │
                 │           │           │   └─▶ If fail, try DeepL
                 │           │           │       └─▶ HTTP POST request
                 │           │           │           └─▶ JSON response
                 │           │           │
                 │           │           └─▶ translatedText
                 │           │               │
                 │           │               └─▶ Update BalloonData
                 │           │
                 │           └─▶ BalloonData with translation
                 │
                 ├─▶ STEP 4: Render
                 │   │
                 │   ├─▶ RenderTranslationUseCase.invoke()
                 │   │   ├─▶ Create mutable bitmap copy
                 │   │   ├─▶ For each balloon:
                 │   │   │   ├─▶ Draw background rectangle
                 │   │   │   ├─▶ Calculate text size
                 │   │   │   ├─▶ Wrap text to fit
                 │   │   │   └─▶ Draw text centered
                 │   │   │
                 │   │   └─▶ Return processed bitmap
                 │   │
                 │   └─▶ Bitmap with translations
                 │
                 └─▶ TranslationResult
                     │
                     └─▶ Display in UI
                         │
                         └─▶ RecyclerView with PhotoView
                             └─▶ Zoom and scroll enabled

END: User views translated manga
```

## Component Dependencies

```
MainActivity
    └─▶ MainViewModel
        └─▶ ImageRepository
            ├─▶ UrlImageLoader
            │   └─▶ Jsoup
            ├─▶ PdfConverter
            │   └─▶ PDFBox Android
            └─▶ ImageProcessor

TranslationViewActivity
    └─▶ TranslationViewModel
        ├─▶ DetectBalloonsUseCase
        │   └─▶ BalloonDetector (Custom Algorithm)
        │
        ├─▶ ExtractTextUseCase
        │   ├─▶ ImageProcessor
        │   └─▶ TextRecognizer
        │       └─▶ ML Kit Text Recognition + Language ID
        │
        ├─▶ TranslateTextUseCase
        │   └─▶ TranslationRepository
        │       └─▶ TranslationApiClient
        │           ├─▶ Google Translate API (Retrofit)
        │           └─▶ DeepL API (Retrofit)
        │
        └─▶ RenderTranslationUseCase
            └─▶ Custom bitmap rendering
```

## Dependency Injection Graph (Hilt)

```
Application
    │
    └─▶ @HiltAndroidApp MangaTranslatorApplication
        │
        ├─▶ @Singleton Components
        │   │
        │   ├─▶ Context (provided by AppModule)
        │   │
        │   ├─▶ BalloonDetector
        │   │   └─▶ requires: Context
        │   │
        │   ├─▶ TextRecognizer
        │   │   └─▶ no dependencies
        │   │
        │   ├─▶ ImageProcessor
        │   │   └─▶ requires: Context
        │   │
        │   ├─▶ PdfConverter
        │   │   └─▶ requires: Context
        │   │
        │   ├─▶ UrlImageLoader
        │   │   └─▶ no dependencies
        │   │
        │   ├─▶ TranslationApiClient
        │   │   └─▶ no dependencies
        │   │
        │   ├─▶ ImageRepository
        │   │   └─▶ requires: ImageProcessor, PdfConverter, UrlImageLoader
        │   │
        │   └─▶ TranslationRepository
        │       └─▶ requires: TranslationApiClient
        │
        └─▶ @HiltViewModel Components
            │
            ├─▶ MainViewModel
            │   └─▶ requires: ImageRepository
            │
            └─▶ TranslationViewModel
                └─▶ requires: DetectBalloonsUseCase,
                              ExtractTextUseCase,
                              TranslateTextUseCase,
                              RenderTranslationUseCase
                    │
                    └─▶ Use Cases require:
                        ├─▶ BalloonDetector
                        ├─▶ TextRecognizer
                        ├─▶ ImageProcessor
                        └─▶ TranslationRepository
```

## Threading Model

```
Main Thread (UI)
    │
    └─▶ Activities & Fragments
        │
        └─▶ observe LiveData
            │
            └─▶ ViewModel
                │
                └─▶ viewModelScope.launch
                    │
                    ├─▶ Dispatchers.Main
                    │   └─▶ Update UI state
                    │
                    ├─▶ Dispatchers.IO
                    │   └─▶ Network requests
                    │       └─▶ File operations
                    │           └─▶ PDF conversion
                    │
                    └─▶ Dispatchers.Default
                        └─▶ Image processing
                            └─▶ Balloon detection
                                └─▶ Bitmap operations
```

## State Flow

```
User Input
    │
    └─▶ LoadingState.Loading
        │
        ├─▶ Success Path:
        │   │
        │   ├─▶ ProcessingStep.LOADING
        │   ├─▶ ProcessingStep.DETECTING_BALLOONS
        │   ├─▶ ProcessingStep.PERFORMING_OCR
        │   ├─▶ ProcessingStep.TRANSLATING
        │   ├─▶ ProcessingStep.RENDERING
        │   └─▶ ProcessingStep.COMPLETE
        │       │
        │       └─▶ LoadingState.Success
        │           │
        │           └─▶ Display Result
        │
        └─▶ Error Path:
            │
            └─▶ ProcessingStep.ERROR
                │
                └─▶ LoadingState.Error
                    │
                    └─▶ Show Error Message
```

## API Communication

```
App ←──────────────────────────────→ Google Translate API
 │                                      (Primary)
 │
 └─────────────────────────────────→ DeepL API
                                       (Fallback)

Request Flow:
    1. Build request (JSON)
    2. Add API key
    3. Send HTTP POST
    4. Receive response
    5. Parse JSON
    6. Cache result
    7. Return translated text

Error Handling:
    ┌─▶ Try Google API
    │   ├─▶ Success → Return
    │   └─▶ Fail ↓
    │
    └─▶ Try DeepL API
        ├─▶ Success → Return
        └─▶ Fail → Show Error
```

## Caching Strategy

```
Translation Request
    │
    ├─▶ Check Memory Cache
    │   ├─▶ Hit → Return cached
    │   └─▶ Miss ↓
    │
    └─▶ Make API Call
        │
        ├─▶ Success
        │   ├─▶ Store in cache
        │   └─▶ Return result
        │
        └─▶ Failure
            └─▶ Return error

Cache Key: "${text}_${sourceLanguage}_${targetLanguage}"
```

## Summary

This component diagram shows:
- **Layered architecture** with clear separation of concerns
- **Unidirectional data flow** from UI to data sources
- **Dependency injection** for loose coupling
- **Async operations** with Coroutines
- **Error handling** at each layer
- **Caching strategy** for performance
- **API integration** with fallback mechanism

All components work together to provide a seamless manga translation experience!

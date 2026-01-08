# Tradutor Mangás - Setup Guide

## Quick Start

### 1. Prerequisites

Ensure you have the following installed:
- **Android Studio**: Arctic Fox (2020.3.1) or later
- **JDK**: Version 17 or higher
- **Android SDK**: API Level 34
- **Gradle**: 8.2 (included via wrapper)

### 2. Clone and Open Project

```bash
git clone <repository-url>
cd tradutormanga
```

Open the project in Android Studio:
- File → Open → Select the project directory
- Wait for Gradle sync to complete

### 3. Configure API Keys

The application requires API keys for translation services. You have two options:

#### Option A: Google Translate API (Recommended)

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select an existing one
3. Enable the Cloud Translation API
4. Create credentials (API Key)
5. Copy your API key

#### Option B: DeepL API

1. Go to [DeepL API](https://www.deepl.com/pro-api)
2. Sign up for a free or pro account
3. Get your API key from the dashboard

#### Add API Keys to Project

Create or edit `gradle.properties` in the project root:

```properties
GOOGLE_TRANSLATE_API_KEY=your_actual_google_api_key_here
DEEPL_API_KEY=your_actual_deepl_api_key_here
```

⚠️ **Important**: Never commit `gradle.properties` to version control. It's already in `.gitignore`.

### 4. Build the Project

#### Via Android Studio
- Click "Build" → "Make Project" (Ctrl/Cmd + F9)
- Or click the "Run" button to build and run on a device/emulator

#### Via Command Line
```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run tests
./gradlew test

# Install on connected device
./gradlew installDebug
```

### 5. Run the Application

#### On Emulator
1. Create an AVD (Android Virtual Device) in Android Studio
   - Tools → Device Manager → Create Device
   - Recommended: Pixel 5, API 34
2. Click "Run" (Shift + F10)

#### On Physical Device
1. Enable Developer Options on your device
2. Enable USB Debugging
3. Connect via USB
4. Click "Run" and select your device

## Project Structure Overview

```
tradutormanga/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/tradutormanga/
│   │   │   │   ├── data/           # Data layer
│   │   │   │   ├── domain/         # Business logic
│   │   │   │   ├── presentation/   # UI layer
│   │   │   │   ├── ml/             # Machine learning
│   │   │   │   ├── util/           # Utilities
│   │   │   │   └── di/             # Dependency injection
│   │   │   ├── res/                # Resources (layouts, drawables)
│   │   │   └── AndroidManifest.xml
│   │   ├── test/                   # Unit tests
│   │   └── androidTest/            # Instrumentation tests
│   └── build.gradle                # App-level build config
├── gradle/                         # Gradle wrapper
├── build.gradle                    # Project-level build config
├── settings.gradle                 # Project settings
└── README.md                       # Project documentation
```

## Key Features Implemented

### ✅ Complete Implementation

1. **URL Image Loading**
   - Web scraping with Jsoup
   - Comic reader detection
   - Image extraction and loading

2. **PDF Processing**
   - PDF to image conversion
   - Page-by-page processing
   - Support for multi-page documents

3. **Balloon Detection**
   - Custom algorithm for detecting speech balloons
   - White region detection
   - Geometric validation

4. **OCR (Optical Character Recognition)**
   - ML Kit Text Recognition
   - Multi-language support
   - Language detection

5. **Translation**
   - Google Translate API integration
   - DeepL API as fallback
   - Caching for performance

6. **Intelligent Rendering**
   - Text overlay on balloons
   - Automatic font sizing
   - Word wrapping
   - Contrast-aware rendering

7. **User Interface**
   - Material Design 3
   - Responsive layouts
   - Settings screen
   - Progress indicators

## Troubleshooting

### Build Errors

#### "SDK location not found"
Create `local.properties` in the root directory:
```properties
sdk.dir=/path/to/your/Android/Sdk
```

#### "Unsupported Java version"
Ensure you're using JDK 17:
```bash
java -version
```

Update Android Studio: File → Settings → Build → Gradle → Gradle JDK

#### "Dependency resolution failed"
```bash
./gradlew clean build --refresh-dependencies
```

### Runtime Errors

#### "API Key not configured"
- Verify `gradle.properties` contains valid API keys
- Rebuild the project after adding keys
- Check BuildConfig.GOOGLE_TRANSLATE_API_KEY is not empty

#### "Out of Memory"
Reduce image dimensions in `util/Constants.kt`:
```kotlin
const val MAX_IMAGE_DIMENSION = 1024  // Reduced from 2048
```

#### "Permission denied"
- Ensure permissions are granted in app settings
- For Android 13+, use READ_MEDIA_IMAGES permission

### Performance Issues

#### Slow balloon detection
- Lower image resolution before processing
- Adjust `MIN_BALLOON_CONFIDENCE` in Constants
- Process fewer images at once

#### High memory usage
- Implement pagination in RecyclerView
- Clear bitmap cache periodically
- Use RGB_565 for bitmap config

## Testing

### Unit Tests
Located in `app/src/test/`:
```bash
./gradlew test
```

### UI Tests
Located in `app/src/androidTest/`:
```bash
./gradlew connectedAndroidTest
```

### Manual Testing Checklist

- [ ] Load images from URL
- [ ] Load PDF document
- [ ] Detect balloons accurately
- [ ] Extract text via OCR
- [ ] Translate text successfully
- [ ] Render translations correctly
- [ ] Zoom and scroll work properly
- [ ] Toggle translation on/off
- [ ] Change target language
- [ ] Adjust font size in settings
- [ ] Handle network errors gracefully
- [ ] Handle invalid URLs/PDFs

## Development Tips

### Code Style
- Follow Kotlin coding conventions
- Use meaningful variable names
- Keep functions small and focused
- Add KDoc comments for public APIs

### Architecture Guidelines
- Separate concerns (MVVM + Clean Architecture)
- Use dependency injection (Hilt)
- Keep ViewModels logic-free
- Use Kotlin Coroutines for async work

### Adding New Features

1. Create data models in `data/models/`
2. Add repository methods in `data/repository/`
3. Create use cases in `domain/usecase/`
4. Update ViewModel in `presentation/viewmodel/`
5. Modify UI in `presentation/` activities/fragments

## Deployment

### Debug Build
For testing:
```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

### Release Build
For production:

1. Create a keystore:
```bash
keytool -genkey -v -keystore release.keystore -alias tradutormanga -keyalg RSA -keysize 2048 -validity 10000
```

2. Add to `app/build.gradle`:
```groovy
android {
    signingConfigs {
        release {
            storeFile file("release.keystore")
            storePassword "your_password"
            keyAlias "tradutormanga"
            keyPassword "your_password"
        }
    }
    buildTypes {
        release {
            signingConfig signingConfigs.release
            minifyEnabled true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}
```

3. Build:
```bash
./gradlew assembleRelease
# APK: app/build/outputs/apk/release/app-release.apk
```

### Google Play Store

1. Create a developer account
2. Create app listing
3. Upload APK or App Bundle
4. Fill in store listing details
5. Set content rating
6. Set pricing & distribution
7. Submit for review

## Resources

### Documentation
- [Android Developer Guide](https://developer.android.com)
- [Kotlin Documentation](https://kotlinlang.org/docs)
- [ML Kit Documentation](https://developers.google.com/ml-kit)
- [Google Translate API](https://cloud.google.com/translate/docs)
- [DeepL API](https://www.deepl.com/docs-api)

### Community
- [Stack Overflow](https://stackoverflow.com/questions/tagged/android)
- [Reddit r/androiddev](https://reddit.com/r/androiddev)
- [Android Developers on Medium](https://medium.com/androiddevelopers)

## License

See LICENSE file for details.

## Support

For issues or questions:
1. Check this documentation
2. Search existing GitHub issues
3. Create a new issue with details:
   - Android version
   - Device model
   - Steps to reproduce
   - Error logs/screenshots

---

**Happy Coding! 🚀**

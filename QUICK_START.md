# Quick Start Guide - Tradutor Mangás

## 🚀 Get Started in 5 Minutes

### Step 1: Prerequisites ✅
Make sure you have:
- Android Studio Arctic Fox or later
- JDK 17
- An Android device or emulator (API 24+)

### Step 2: Get API Keys 🔑

You need at least ONE of these (Google Translate recommended):

#### Option A: Google Translate (Recommended)
1. Go to: https://console.cloud.google.com/
2. Create a new project
3. Enable "Cloud Translation API"
4. Create API Key (APIs & Services → Credentials → Create Credentials → API Key)
5. Copy the key (looks like: `AIzaSyXXXXXXXXXXXXXXXX`)

#### Option B: DeepL (Alternative)
1. Go to: https://www.deepl.com/pro-api
2. Sign up for free
3. Copy your API key

### Step 3: Configure the Project ⚙️

1. Clone the repository:
```bash
git clone <repository-url>
cd tradutormanga
```

2. Edit `gradle.properties` and add your API key(s):
```properties
GOOGLE_TRANSLATE_API_KEY=AIzaSyXXXXXXXXXXXXXXXX
DEEPL_API_KEY=xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx:fx
```

### Step 4: Build & Run 🏗️

#### Using Android Studio:
1. Open Android Studio
2. File → Open → Select the project folder
3. Wait for Gradle sync
4. Click the green "Run" button ▶️
5. Select your device/emulator

#### Using Command Line:
```bash
# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

### Step 5: Test the App 🧪

1. **Translate from URL**:
   - Click "Traduzir via URL"
   - Enter a manga reader URL (e.g., manga site chapter URL)
   - Select target language (e.g., Português)
   - Wait for processing
   - View translated pages!

2. **Translate from PDF**:
   - Click "Traduzir PDF"
   - Select a PDF file with comic pages
   - Select target language
   - Wait for processing
   - View translated pages!

## 📱 Usage Tips

### For Best Results:
- Use high-quality images (not too blurry)
- Ensure good contrast between text and balloon background
- White/light balloons work best
- Clear, readable fonts work best

### Supported Languages:
- 🇬🇧 English (EN)
- 🇧🇷 Português (PT)
- 🇪🇸 Español (ES)
- 🇫🇷 Français (FR)
- 🇩🇪 Deutsch (DE)
- 🇯🇵 日本語 (JA)
- 🇰🇷 한국어 (KO)

## ⚙️ Settings

Access via menu icon (⚙️) in the main screen:
- **Font Size**: Adjust translated text size (10-32)
- **Background Opacity**: Control text background transparency (0-1)

## 🎮 Controls

### In Translation View:
- **Pinch**: Zoom in/out on pages
- **Scroll**: Navigate between pages
- **Toggle Icon**: Show/hide translations
- **Back**: Return to main screen

## 🐛 Troubleshooting

### "No balloons detected"
- The image may not have clear white/light balloons
- Try adjusting image quality
- Check if balloons are visible and have good contrast

### "Translation failed"
- Check your API key is correct
- Ensure you have internet connection
- Verify API quota hasn't been exceeded (500K chars/month free)

### "Out of memory"
- The PDF/images might be too large
- Try with smaller files first
- Reduce image resolution if possible

### "Permission denied"
- Grant storage permission in app settings
- On Android 13+, grant media permissions

## 📊 Performance

### Processing Time (Approximate):
- **Loading**: 2-5 seconds per page
- **Balloon Detection**: 1-2 seconds per page
- **OCR**: 0.5-1 second per balloon
- **Translation**: 0.3-0.5 seconds per text
- **Rendering**: 0.2-0.5 seconds per page

**Total**: ~3-10 seconds per page (depends on complexity)

### API Usage:
- Average manga page: ~100-300 characters
- Free tier limit: 500,000 characters/month
- Approximate pages: 2,000-5,000 per month

## 📚 Documentation

For more details, see:
- **README.md** - Full project overview
- **SETUP.md** - Detailed setup instructions
- **ARCHITECTURE.md** - Technical architecture
- **API_INTEGRATION.md** - API configuration guide
- **PROJECT_SUMMARY.md** - Executive summary

## 🆘 Getting Help

1. Check the troubleshooting section above
2. Review the full documentation
3. Check error messages in the app
4. Create a GitHub issue with:
   - Error message
   - Steps to reproduce
   - Device/Android version
   - Screenshots (if applicable)

## 🎯 What This App Does

```
┌─────────────┐
│  Input URL  │
│   or PDF    │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  Load Pages │
│   (Images)  │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│   Detect    │
│  Balloons   │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  Extract    │
│ Text (OCR)  │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  Translate  │
│    Text     │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│   Render    │
│ Translation │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│   Display   │
│   Result    │
└─────────────┘
```

## ✨ Cool Features

- 🤖 **AI-Powered**: Uses Google ML Kit for OCR
- 🌍 **Multi-Language**: Supports 7 languages
- 📱 **Native Android**: Fast and efficient
- 🎨 **Smart Rendering**: Automatically fits text in balloons
- 💾 **Caching**: Faster repeated translations
- 📄 **PDF Support**: Works with PDF manga collections
- 🔍 **Zoom & Pan**: Easy navigation
- 🎛️ **Customizable**: Adjust font size and opacity

## 🎓 Learning

This project demonstrates:
- Clean Architecture
- MVVM pattern
- Hilt dependency injection
- ML Kit integration
- Retrofit networking
- Kotlin Coroutines
- LiveData/ViewModel
- Material Design 3

## 📄 License

MIT License - Free to use and modify

## 🙏 Credits

Built with:
- Android SDK
- Kotlin
- ML Kit (Google)
- Google Translate API
- DeepL API
- PDFBox Android
- Retrofit
- Hilt
- Material Components

---

**Ready to translate some manga? Let's go! 🚀**

For issues or questions, check the full documentation or create a GitHub issue.

package com.example.tradutormanga.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UrlImageLoader @Inject constructor() {
    
    suspend fun loadImagesFromUrl(url: String): Result<List<Bitmap>> = withContext(Dispatchers.IO) {
        try {
            if (!url.isValidUrl()) {
                return@withContext Result.failure(Exception("Invalid URL"))
            }
            
            val document = Jsoup.connect(url)
                .userAgent("Mozilla/5.0")
                .timeout(10000)
                .get()
            
            val imgElements = document.select("img")
            val bitmaps = mutableListOf<Bitmap>()
            
            for (img in imgElements) {
                val imgUrl = img.absUrl("src")
                if (imgUrl.isNotEmpty()) {
                    try {
                        val bitmap = loadImageFromUrl(imgUrl)
                        if (bitmap != null) {
                            bitmaps.add(bitmap.scaleBitmap(Constants.MAX_IMAGE_DIMENSION))
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            
            if (bitmaps.isEmpty()) {
                Result.failure(Exception("No images found on the page"))
            } else {
                Result.success(bitmaps)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
    
    suspend fun loadImageFromUrl(url: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val connection = URL(url).openConnection()
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            val inputStream = connection.getInputStream()
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    suspend fun extractComicReaderImages(url: String): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val document = Jsoup.connect(url)
                .userAgent("Mozilla/5.0")
                .timeout(10000)
                .get()
            
            val imageUrls = mutableListOf<String>()
            
            val selectors = listOf(
                "img.wp-manga-chapter-img",
                "img[data-src]",
                "div.reading-content img",
                "div.page-break img",
                "div#readerarea img",
                "div.chapter-content img"
            )
            
            for (selector in selectors) {
                val elements = document.select(selector)
                for (element in elements) {
                    val src = element.absUrl("src").takeIf { it.isNotEmpty() }
                        ?: element.absUrl("data-src")
                    if (src.isNotEmpty()) {
                        imageUrls.add(src)
                    }
                }
            }
            
            if (imageUrls.isEmpty()) {
                Result.failure(Exception("No comic images found"))
            } else {
                Result.success(imageUrls.distinct())
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}

package com.example.tradutormanga.data.repository

import android.graphics.Bitmap
import android.net.Uri
import com.example.tradutormanga.util.ImageProcessor
import com.example.tradutormanga.util.PdfConverter
import com.example.tradutormanga.util.UrlImageLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageRepository @Inject constructor(
    private val imageProcessor: ImageProcessor,
    private val pdfConverter: PdfConverter,
    private val urlImageLoader: UrlImageLoader
) {
    
    suspend fun loadFromPdf(uri: Uri): Result<List<Bitmap>> = withContext(Dispatchers.IO) {
        pdfConverter.convertPdfToBitmaps(uri)
    }
    
    suspend fun loadFromUrl(url: String): Result<List<Bitmap>> = withContext(Dispatchers.IO) {
        val comicImagesResult = urlImageLoader.extractComicReaderImages(url)
        
        comicImagesResult.fold(
            onSuccess = { imageUrls ->
                val bitmaps = mutableListOf<Bitmap>()
                for (imageUrl in imageUrls) {
                    val bitmap = urlImageLoader.loadImageFromUrl(imageUrl)
                    if (bitmap != null) {
                        bitmaps.add(bitmap)
                    }
                }
                if (bitmaps.isEmpty()) {
                    Result.failure(Exception("Failed to load images from URLs"))
                } else {
                    Result.success(bitmaps)
                }
            },
            onFailure = {
                urlImageLoader.loadImagesFromUrl(url)
            }
        )
    }
    
    suspend fun loadFromUri(uri: Uri): Result<Bitmap> = withContext(Dispatchers.IO) {
        imageProcessor.loadBitmapFromUri(uri)
    }
}

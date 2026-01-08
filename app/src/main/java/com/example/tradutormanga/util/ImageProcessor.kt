package com.example.tradutormanga.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageProcessor @Inject constructor(
    private val context: Context
) {
    
    suspend fun loadBitmapFromUri(uri: Uri): Result<Bitmap> = withContext(Dispatchers.IO) {
        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            
            if (bitmap != null) {
                Result.success(bitmap.scaleBitmap(Constants.MAX_IMAGE_DIMENSION))
            } else {
                Result.failure(IOException("Failed to decode bitmap"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun loadBitmapFromPath(path: String): Result<Bitmap> = withContext(Dispatchers.IO) {
        try {
            val bitmap = BitmapFactory.decodeFile(path)
            if (bitmap != null) {
                Result.success(bitmap.scaleBitmap(Constants.MAX_IMAGE_DIMENSION))
            } else {
                Result.failure(IOException("Failed to decode bitmap from path"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun preprocessImage(bitmap: Bitmap): Bitmap = withContext(Dispatchers.Default) {
        bitmap.scaleBitmap(Constants.MAX_IMAGE_DIMENSION)
    }
    
    fun cropBitmap(bitmap: Bitmap, x: Int, y: Int, width: Int, height: Int): Bitmap? {
        return try {
            if (x >= 0 && y >= 0 && x + width <= bitmap.width && y + height <= bitmap.height) {
                Bitmap.createBitmap(bitmap, x, y, width, height)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

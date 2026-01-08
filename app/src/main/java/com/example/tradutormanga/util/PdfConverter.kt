package com.example.tradutormanga.util

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.rendering.PDFRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PdfConverter @Inject constructor(
    private val context: Context
) {
    
    init {
        PDFBoxResourceLoader.init(context)
    }
    
    suspend fun convertPdfToBitmaps(uri: Uri): Result<List<Bitmap>> = withContext(Dispatchers.IO) {
        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            if (inputStream == null) {
                return@withContext Result.failure(Exception("Cannot open PDF file"))
            }
            
            val document = PDDocument.load(inputStream)
            val renderer = PDFRenderer(document)
            val bitmaps = mutableListOf<Bitmap>()
            
            for (pageIndex in 0 until document.numberOfPages) {
                val bitmap = renderer.renderImageWithDPI(pageIndex, 150f)
                bitmaps.add(bitmap.scaleBitmap(Constants.MAX_IMAGE_DIMENSION))
            }
            
            document.close()
            inputStream.close()
            
            Result.success(bitmaps)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
    
    suspend fun convertPdfPage(uri: Uri, pageIndex: Int): Result<Bitmap> = withContext(Dispatchers.IO) {
        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            if (inputStream == null) {
                return@withContext Result.failure(Exception("Cannot open PDF file"))
            }
            
            val document = PDDocument.load(inputStream)
            val renderer = PDFRenderer(document)
            
            if (pageIndex >= document.numberOfPages) {
                document.close()
                inputStream.close()
                return@withContext Result.failure(Exception("Page index out of bounds"))
            }
            
            val bitmap = renderer.renderImageWithDPI(pageIndex, 150f)
            val scaledBitmap = bitmap.scaleBitmap(Constants.MAX_IMAGE_DIMENSION)
            
            document.close()
            inputStream.close()
            
            Result.success(scaledBitmap)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
    
    suspend fun getPdfPageCount(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            if (inputStream == null) {
                return@withContext Result.failure(Exception("Cannot open PDF file"))
            }
            
            val document = PDDocument.load(inputStream)
            val pageCount = document.numberOfPages
            
            document.close()
            inputStream.close()
            
            Result.success(pageCount)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}

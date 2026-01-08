package com.example.tradutormanga.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import com.example.tradutormanga.data.models.BalloonData
import com.example.tradutormanga.util.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.min

@Singleton
class BalloonDetector @Inject constructor(
    private val context: Context
) {
    
    suspend fun detectBalloons(bitmap: Bitmap): Result<List<BalloonData>> = withContext(Dispatchers.Default) {
        try {
            val balloons = mutableListOf<BalloonData>()
            
            val regions = detectWhiteRegions(bitmap)
            
            for (region in regions) {
                if (isLikelyBalloon(region, bitmap)) {
                    val balloon = BalloonData(
                        id = UUID.randomUUID().toString(),
                        boundingBox = region,
                        confidence = 0.75f
                    )
                    balloons.add(balloon)
                }
            }
            
            Result.success(balloons)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
    
    private fun detectWhiteRegions(bitmap: Bitmap): List<Rect> {
        val regions = mutableListOf<Rect>()
        val width = bitmap.width
        val height = bitmap.height
        val visited = Array(height) { BooleanArray(width) }
        
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        
        for (y in 0 until height step 5) {
            for (x in 0 until width step 5) {
                if (!visited[y][x] && isWhitePixel(pixels[y * width + x])) {
                    val region = floodFill(pixels, visited, x, y, width, height)
                    if (region != null && isValidRegionSize(region, width, height)) {
                        regions.add(region)
                    }
                }
            }
        }
        
        return regions
    }
    
    private fun floodFill(
        pixels: IntArray,
        visited: Array<BooleanArray>,
        startX: Int,
        startY: Int,
        width: Int,
        height: Int
    ): Rect? {
        val stack = mutableListOf(Pair(startX, startY))
        var minX = startX
        var maxX = startX
        var minY = startY
        var maxY = startY
        var pixelCount = 0
        
        while (stack.isNotEmpty() && pixelCount < 10000) {
            val (x, y) = stack.removeLast()
            
            if (x < 0 || x >= width || y < 0 || y >= height || visited[y][x]) {
                continue
            }
            
            if (!isWhitePixel(pixels[y * width + x])) {
                continue
            }
            
            visited[y][x] = true
            pixelCount++
            
            minX = min(minX, x)
            maxX = max(maxX, x)
            minY = min(minY, y)
            maxY = max(maxY, y)
            
            if (pixelCount % 3 == 0) {
                stack.add(Pair(x + 5, y))
                stack.add(Pair(x - 5, y))
                stack.add(Pair(x, y + 5))
                stack.add(Pair(x, y - 5))
            }
        }
        
        return if (pixelCount > 100) {
            Rect(minX, minY, maxX, maxY)
        } else {
            null
        }
    }
    
    private fun isWhitePixel(pixel: Int): Boolean {
        val red = (pixel shr 16) and 0xFF
        val green = (pixel shr 8) and 0xFF
        val blue = pixel and 0xFF
        val average = (red + green + blue) / 3
        return average > 200
    }
    
    private fun isValidRegionSize(rect: Rect, imageWidth: Int, imageHeight: Int): Boolean {
        val width = rect.width()
        val height = rect.height()
        val minSize = min(imageWidth, imageHeight) * 0.05
        val maxSize = max(imageWidth, imageHeight) * 0.8
        
        return width > minSize && height > minSize &&
               width < maxSize && height < maxSize &&
               width.toFloat() / height < 3.0f &&
               height.toFloat() / width < 3.0f
    }
    
    private fun isLikelyBalloon(rect: Rect, bitmap: Bitmap): Boolean {
        val width = rect.width()
        val height = rect.height()
        
        if (width < 50 || height < 30) return false
        if (width > bitmap.width * 0.9 || height > bitmap.height * 0.9) return false
        
        val aspectRatio = width.toFloat() / height
        if (aspectRatio > 5.0f || aspectRatio < 0.2f) return false
        
        return true
    }
}

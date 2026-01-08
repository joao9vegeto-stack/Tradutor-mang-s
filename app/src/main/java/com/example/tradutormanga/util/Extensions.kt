package com.example.tradutormanga.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.widget.Toast
import androidx.annotation.ColorInt
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

fun Bitmap.scaleBitmap(maxDimension: Int): Bitmap {
    val ratio = maxDimension.toFloat() / maxOf(width, height)
    return if (ratio < 1.0f) {
        val newWidth = (width * ratio).toInt()
        val newHeight = (height * ratio).toInt()
        Bitmap.createScaledBitmap(this, newWidth, newHeight, true)
    } else {
        this
    }
}

fun Bitmap.saveToDisk(context: Context, filename: String): String? {
    return try {
        val file = File(context.cacheDir, filename)
        FileOutputStream(file).use { out ->
            compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        file.absolutePath
    } catch (e: IOException) {
        e.printStackTrace()
        null
    }
}

fun Bitmap.drawTextOnBitmap(
    text: String,
    rect: Rect,
    @ColorInt textColor: Int,
    @ColorInt backgroundColor: Int,
    fontSize: Float,
    backgroundOpacity: Float
): Bitmap {
    val mutableBitmap = copy(Bitmap.Config.ARGB_8888, true)
    val canvas = Canvas(mutableBitmap)
    
    val bgPaint = Paint().apply {
        color = backgroundColor
        alpha = (backgroundOpacity * 255).toInt()
        style = Paint.Style.FILL
    }
    canvas.drawRect(rect, bgPaint)
    
    val textPaint = Paint().apply {
        color = textColor
        textSize = fontSize
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
    }
    
    val lines = wrapText(text, rect.width().toFloat() - 20, textPaint)
    val lineHeight = textPaint.fontSpacing
    val totalHeight = lines.size * lineHeight
    val startY = rect.centerY() - (totalHeight / 2) + lineHeight / 2
    
    lines.forEachIndexed { index, line ->
        val y = startY + (index * lineHeight)
        canvas.drawText(line, rect.centerX().toFloat(), y, textPaint)
    }
    
    return mutableBitmap
}

private fun wrapText(text: String, maxWidth: Float, paint: Paint): List<String> {
    val words = text.split(" ")
    val lines = mutableListOf<String>()
    var currentLine = ""
    
    for (word in words) {
        val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
        val width = paint.measureText(testLine)
        
        if (width > maxWidth && currentLine.isNotEmpty()) {
            lines.add(currentLine)
            currentLine = word
        } else {
            currentLine = testLine
        }
    }
    
    if (currentLine.isNotEmpty()) {
        lines.add(currentLine)
    }
    
    return lines
}

fun String.isValidUrl(): Boolean {
    return try {
        val urlPattern = Regex("^https?://.*")
        matches(urlPattern)
    } catch (e: Exception) {
        false
    }
}

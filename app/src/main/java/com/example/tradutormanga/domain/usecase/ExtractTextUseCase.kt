package com.example.tradutormanga.domain.usecase

import android.graphics.Bitmap
import com.example.tradutormanga.data.models.BalloonData
import com.example.tradutormanga.ml.TextRecognizer
import com.example.tradutormanga.util.ImageProcessor
import javax.inject.Inject

class ExtractTextUseCase @Inject constructor(
    private val textRecognizer: TextRecognizer,
    private val imageProcessor: ImageProcessor
) {
    suspend operator fun invoke(bitmap: Bitmap, balloon: BalloonData): Result<Pair<String, String>> {
        val croppedBitmap = imageProcessor.cropBitmap(
            bitmap,
            balloon.boundingBox.left,
            balloon.boundingBox.top,
            balloon.boundingBox.width(),
            balloon.boundingBox.height()
        ) ?: return Result.failure(Exception("Failed to crop balloon region"))
        
        val textResult = textRecognizer.recognizeText(croppedBitmap)
        
        return textResult.fold(
            onSuccess = { text ->
                textRecognizer.detectLanguage(text).fold(
                    onSuccess = { language ->
                        Result.success(Pair(text, language))
                    },
                    onFailure = {
                        Result.success(Pair(text, "en"))
                    }
                )
            },
            onFailure = { error ->
                Result.failure(error)
            }
        )
    }
}

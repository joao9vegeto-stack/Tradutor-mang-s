package com.example.tradutormanga.domain.usecase

import android.graphics.Bitmap
import com.example.tradutormanga.data.models.BalloonData
import com.example.tradutormanga.ml.BalloonDetector
import javax.inject.Inject

class DetectBalloonsUseCase @Inject constructor(
    private val balloonDetector: BalloonDetector
) {
    suspend operator fun invoke(bitmap: Bitmap): Result<List<BalloonData>> {
        return balloonDetector.detectBalloons(bitmap)
    }
}

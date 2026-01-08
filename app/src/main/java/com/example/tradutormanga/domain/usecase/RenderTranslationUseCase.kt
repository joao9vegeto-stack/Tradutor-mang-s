package com.example.tradutormanga.domain.usecase

import android.graphics.Bitmap
import android.graphics.Color
import com.example.tradutormanga.data.models.BalloonData
import com.example.tradutormanga.util.Constants
import com.example.tradutormanga.util.drawTextOnBitmap
import javax.inject.Inject

class RenderTranslationUseCase @Inject constructor() {
    
    operator fun invoke(
        bitmap: Bitmap,
        balloons: List<BalloonData>,
        fontSize: Float = Constants.DEFAULT_FONT_SIZE,
        textColor: Int = Color.BLACK,
        backgroundColor: Int = Color.WHITE,
        backgroundOpacity: Float = Constants.DEFAULT_BACKGROUND_OPACITY
    ): Bitmap {
        var resultBitmap = bitmap
        
        for (balloon in balloons) {
            val text = balloon.translatedText ?: continue
            
            resultBitmap = resultBitmap.drawTextOnBitmap(
                text = text,
                rect = balloon.boundingBox,
                textColor = textColor,
                backgroundColor = backgroundColor,
                fontSize = fontSize,
                backgroundOpacity = backgroundOpacity
            )
        }
        
        return resultBitmap
    }
}

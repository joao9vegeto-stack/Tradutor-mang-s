package com.example.tradutormanga.presentation

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.tradutormanga.databinding.ActivitySettingsBinding
import com.example.tradutormanga.util.Constants
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySettingsBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
    }
    
    private fun setupUI() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        binding.fontSizeSlider.value = Constants.DEFAULT_FONT_SIZE
        binding.fontSizeSlider.valueFrom = Constants.MIN_FONT_SIZE
        binding.fontSizeSlider.valueTo = Constants.MAX_FONT_SIZE
        
        binding.fontSizeSlider.addOnChangeListener { _, value, _ ->
            binding.fontSizeValue.text = value.toInt().toString()
        }
        
        binding.opacitySlider.value = Constants.DEFAULT_BACKGROUND_OPACITY
        binding.opacitySlider.valueFrom = 0f
        binding.opacitySlider.valueTo = 1f
        
        binding.opacitySlider.addOnChangeListener { _, value, _ ->
            binding.opacityValue.text = String.format("%.2f", value)
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

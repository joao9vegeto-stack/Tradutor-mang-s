package com.example.tradutormanga.presentation

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tradutormanga.R
import com.example.tradutormanga.databinding.ActivityTranslationViewBinding
import com.example.tradutormanga.presentation.adapter.TranslationAdapter
import com.example.tradutormanga.presentation.viewmodel.TranslationViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TranslationViewActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityTranslationViewBinding
    private val viewModel: TranslationViewModel by viewModels()
    private lateinit var adapter: TranslationAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTranslationViewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        setupObservers()
    }
    
    private fun setupUI() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        adapter = TranslationAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }
    
    private fun setupObservers() {
        viewModel.translationResults.observe(this) { results ->
            adapter.submitList(results)
            binding.progressBar.visibility = android.view.View.GONE
        }
        
        viewModel.progress.observe(this) { progress ->
            binding.progressBar.visibility = android.view.View.VISIBLE
            binding.progressText.text = progress.message
            binding.progressBar.progress = 
                (progress.currentPage.toFloat() / progress.totalPages * 100).toInt()
        }
        
        viewModel.showTranslation.observe(this) { show ->
            adapter.setShowTranslation(show)
        }
    }
    
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_translation, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.action_toggle_translation -> {
                viewModel.toggleTranslation()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}

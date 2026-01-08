package com.example.tradutormanga.presentation

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.tradutormanga.R
import com.example.tradutormanga.databinding.ActivityMainBinding
import com.example.tradutormanga.presentation.viewmodel.LoadingState
import com.example.tradutormanga.presentation.viewmodel.MainViewModel
import com.example.tradutormanga.util.Constants
import com.example.tradutormanga.util.isValidUrl
import com.example.tradutormanga.util.showToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    
    private val pdfPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.loadFromPdf(it) }
    }
    
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openPdfPicker()
        } else {
            showToast("Permission required to access files")
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        setupObservers()
    }
    
    private fun setupUI() {
        setSupportActionBar(binding.toolbar)
        
        val languages = Constants.SUPPORTED_LANGUAGES
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            languages.map { it.name }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.languageSpinner.adapter = adapter
        
        val defaultIndex = languages.indexOfFirst { it.code == Constants.DEFAULT_TARGET_LANGUAGE }
        if (defaultIndex >= 0) {
            binding.languageSpinner.setSelection(defaultIndex)
        }
        
        binding.btnTranslateUrl.setOnClickListener {
            showUrlInputDialog()
        }
        
        binding.btnTranslatePdf.setOnClickListener {
            checkPermissionAndOpenPdfPicker()
        }
        
        binding.languageSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val language = languages[position]
                viewModel.setTargetLanguage(language.code)
            }
            
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }
    
    private fun setupObservers() {
        viewModel.loadingState.observe(this) { state ->
            when (state) {
                is LoadingState.Loading -> {
                    binding.progressBar.visibility = android.view.View.VISIBLE
                    binding.statusText.text = state.message
                }
                is LoadingState.Success -> {
                    binding.progressBar.visibility = android.view.View.GONE
                    binding.statusText.text = state.message
                }
                is LoadingState.Error -> {
                    binding.progressBar.visibility = android.view.View.GONE
                    binding.statusText.text = state.message
                    showToast(state.message, android.widget.Toast.LENGTH_LONG)
                }
            }
        }
        
        viewModel.imageDataList.observe(this) { imageDataList ->
            if (imageDataList.isNotEmpty()) {
                val intent = Intent(this, TranslationViewActivity::class.java)
                intent.putExtra("targetLanguage", viewModel.targetLanguage.value)
                startActivity(intent)
            }
        }
    }
    
    private fun showUrlInputDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_url_input, null)
        val editText = dialogView.findViewById<EditText>(R.id.urlEditText)
        
        AlertDialog.Builder(this)
            .setTitle("Enter URL")
            .setView(dialogView)
            .setPositiveButton("Load") { _, _ ->
                val url = editText.text.toString()
                if (url.isValidUrl()) {
                    viewModel.loadFromUrl(url)
                } else {
                    showToast("Please enter a valid URL")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun checkPermissionAndOpenPdfPicker() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        
        when {
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED -> {
                openPdfPicker()
            }
            else -> {
                permissionLauncher.launch(permission)
            }
        }
    }
    
    private fun openPdfPicker() {
        pdfPickerLauncher.launch("application/pdf")
    }
    
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}

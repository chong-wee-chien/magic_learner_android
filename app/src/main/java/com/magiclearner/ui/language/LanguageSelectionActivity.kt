package com.magiclearner.ui.language

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.magiclearner.R
import com.magiclearner.databinding.ActivityLanguageSelectionBinding
import com.magiclearner.viewmodel.LanguageViewModel

class LanguageSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLanguageSelectionBinding
    private val viewModel: LanguageViewModel by viewModels()
    
    private var selectedLanguage: String = "en"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLanguageSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeViewModel()
        
        // Load current language
        viewModel.loadCurrentLanguage()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.cardEnglish.setOnClickListener {
            selectLanguage("en", binding.cardEnglish, binding.checkEnglish)
        }

        binding.cardChineseCN.setOnClickListener {
            selectLanguage("zh-cn", binding.cardChineseCN, binding.checkChineseCN)
        }

        binding.cardChineseHK.setOnClickListener {
            selectLanguage("zh-hk", binding.cardChineseHK, binding.checkChineseHK)
        }

        binding.cardMalay.setOnClickListener {
            selectLanguage("ms", binding.cardMalay, binding.checkMalay)
        }

        binding.cardThai.setOnClickListener {
            selectLanguage("th", binding.cardThai, binding.checkThai)
        }

        binding.btnContinue.setOnClickListener {
            viewModel.saveLanguageSelection(selectedLanguage)
            finish()
        }
    }

    private fun observeViewModel() {
        viewModel.currentLanguage.observe(this) { language ->
            selectedLanguage = language
            updateLanguageSelection(language)
        }
    }

    private fun selectLanguage(languageCode: String, card: MaterialCardView, checkMark: View) {
        // Deselect all
        clearAllSelections()
        
        // Select this one
        selectedLanguage = languageCode
        card.strokeColor = getColor(R.color.primary)
        card.strokeWidth = 4
        checkMark.visibility = View.VISIBLE
    }

    private fun clearAllSelections() {
        val cards = listOf(
            binding.cardEnglish,
            binding.cardChineseCN,
            binding.cardChineseHK,
            binding.cardMalay,
            binding.cardThai
        )
        
        val checks = listOf(
            binding.checkEnglish,
            binding.checkChineseCN,
            binding.checkChineseHK,
            binding.checkMalay,
            binding.checkThai
        )

        cards.forEach {
            it.strokeColor = getColor(R.color.gray_100)
            it.strokeWidth = 2
        }

        checks.forEach {
            it.visibility = View.GONE
        }
    }

    private fun updateLanguageSelection(languageCode: String) {
        when (languageCode) {
            "en" -> selectLanguage("en", binding.cardEnglish, binding.checkEnglish)
            "zh-cn" -> selectLanguage("zh-cn", binding.cardChineseCN, binding.checkChineseCN)
            "zh-hk" -> selectLanguage("zh-hk", binding.cardChineseHK, binding.checkChineseHK)
            "ms" -> selectLanguage("ms", binding.cardMalay, binding.checkMalay)
            "th" -> selectLanguage("th", binding.cardThai, binding.checkThai)
        }
    }
}

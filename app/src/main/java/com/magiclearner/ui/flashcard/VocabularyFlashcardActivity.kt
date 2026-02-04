package com.magiclearner.ui.flashcard

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.snackbar.Snackbar
import com.magiclearner.databinding.ActivityVocabularyFlashcardBinding
import com.magiclearner.viewmodel.VocabularyViewModel
import java.util.Locale

class VocabularyFlashcardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVocabularyFlashcardBinding
    private val viewModel: VocabularyViewModel by viewModels()
    private lateinit var flashcardAdapter: FlashcardAdapter
    private var textToSpeech: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVocabularyFlashcardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTextToSpeech()
        setupViewPager()
        setupClickListeners()
        observeViewModel()
        
        viewModel.loadWords("Animals") // TODO: Get category from intent
    }

    private fun setupTextToSpeech() {
        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.US
            }
        }
    }

    private fun setupViewPager() {
        flashcardAdapter = FlashcardAdapter()
        
        binding.viewPagerFlashcards.apply {
            adapter = flashcardAdapter
            offscreenPageLimit = 1
            
            // Add page transformer for card animation
            setPageTransformer { page, position ->
                page.apply {
                    val scaleFactor = Math.max(0.85f, 1 - Math.abs(position) * 0.15f)
                    scaleX = scaleFactor
                    scaleY = scaleFactor
                    alpha = 0.5f + (1 - Math.abs(position)) * 0.5f
                }
            }
            
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    viewModel.onPageChanged(position)
                }
            })
        }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnKnowIt.setOnClickListener {
            viewModel.markAsKnown()
            moveToNextWord()
        }

        binding.btnLearning.setOnClickListener {
            viewModel.markAsLearning()
            moveToNextWord()
        }

        binding.btnPlaySound.setOnClickListener {
            val currentWord = viewModel.getCurrentWord()
            currentWord?.let {
                textToSpeech?.speak(it.wordText, TextToSpeech.QUEUE_FLUSH, null, null)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.words.observe(this) { words ->
            flashcardAdapter.submitList(words)
        }

        viewModel.currentPosition.observe(this) { position ->
            binding.tvProgress.text = "${position + 1} / ${flashcardAdapter.itemCount}"
            val progress = ((position + 1) * 100) / flashcardAdapter.itemCount
            binding.progressBar.progress = progress
        }

        viewModel.category.observe(this) { category ->
            binding.tvCategory.text = category
        }

        viewModel.sessionComplete.observe(this) { complete ->
            if (complete) {
                showSessionComplete()
            }
        }
    }

    private fun moveToNextWord() {
        val currentItem = binding.viewPagerFlashcards.currentItem
        if (currentItem < flashcardAdapter.itemCount - 1) {
            binding.viewPagerFlashcards.currentItem = currentItem + 1
        } else {
            viewModel.completeSession()
        }
    }

    private fun showSessionComplete() {
        Snackbar.make(binding.root, "Great job! Session complete!", Snackbar.LENGTH_LONG)
            .setAction("Finish") {
                finish()
            }
            .show()
    }

    override fun onDestroy() {
        textToSpeech?.shutdown()
        super.onDestroy()
    }
}

package com.magiclearner.ui.kids

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.magiclearner.R
import com.magiclearner.databinding.ActivityKidsMainBinding
import com.magiclearner.ui.camera.CameraWordIdentifierActivity
import com.magiclearner.ui.flashcard.VocabularyFlashcardActivity
import com.magiclearner.ui.profile.ParentSettingsActivity
import com.magiclearner.viewmodel.KidsMainViewModel

class KidsMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKidsMainBinding
    private val viewModel: KidsMainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKidsMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeViewModel()
        
        viewModel.loadActiveProfile()
    }

    private fun setupClickListeners() {
        binding.btnSwitchProfile.setOnClickListener {
            // Navigate back to parent settings to switch profile
            val intent = Intent(this, ParentSettingsActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        binding.cardLearnWords.setOnClickListener {
            val intent = Intent(this, VocabularyFlashcardActivity::class.java)
            startActivity(intent)
        }

        binding.cardCameraIdentifier.setOnClickListener {
            val intent = Intent(this, CameraWordIdentifierActivity::class.java)
            startActivity(intent)
        }

        binding.cardMyProgress.setOnClickListener {
            showMessage("My Progress coming soon!")
        }
    }

    private fun observeViewModel() {
        viewModel.activeProfile.observe(this) { profile ->
            profile?.let {
                binding.tvKidName.text = it.name
                
                Glide.with(this)
                    .load(it.profilePhotoUri)
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .circleCrop()
                    .into(binding.ivKidPhoto)
            }
        }

        viewModel.errorMessage.observe(this) { error ->
            error?.let { showMessage(it) }
        }
    }

    private fun showMessage(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }
}

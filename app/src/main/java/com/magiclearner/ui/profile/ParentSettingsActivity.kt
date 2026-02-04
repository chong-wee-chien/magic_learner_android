package com.magiclearner.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.magiclearner.R
import com.magiclearner.databinding.ActivityParentSettingsBinding
import com.magiclearner.ui.kids.KidsMainActivity
import com.magiclearner.ui.language.LanguageSelectionActivity
import com.magiclearner.viewmodel.ParentSettingsViewModel

class ParentSettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityParentSettingsBinding
    private val viewModel: ParentSettingsViewModel by viewModels()
    private lateinit var kidProfileAdapter: KidProfileAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityParentSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
        
        viewModel.loadUserData()
        viewModel.loadKidProfiles()
        viewModel.loadProgressData()
    }

    private fun setupRecyclerView() {
        kidProfileAdapter = KidProfileAdapter(
            onProfileClick = { profile ->
                viewModel.selectProfile(profile.profileId)
                navigateToKidsMain()
            },
            onEditClick = { profile ->
                showEditProfileDialog(profile)
            },
            onAddClick = {
                showCreateProfileDialog()
            }
        )

        binding.rvKidProfiles.apply {
            layoutManager = LinearLayoutManager(
                this@ParentSettingsActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = kidProfileAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnSettings.setOnClickListener {
            showMessage("Settings coming soon!")
        }

        binding.btnEditParent.setOnClickListener {
            showMessage("Edit parent profile coming soon!")
        }

        binding.tvSelectedLanguage.setOnClickListener {
            val intent = Intent(this, LanguageSelectionActivity::class.java)
            startActivity(intent)
        }

        binding.btnViewReport.setOnClickListener {
            showMessage("Detailed report coming soon!")
        }
    }

    private fun observeViewModel() {
        viewModel.currentUser.observe(this) { user ->
            user?.let {
                binding.tvParentName.text = it.name
                binding.tvParentEmail.text = it.email
                binding.tvRoomId.text = "roomID: ${it.roomId}"
                
                Glide.with(this)
                    .load(it.profilePhotoUrl)
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .circleCrop()
                    .into(binding.ivParentPhoto)
            }
        }

        viewModel.kidProfiles.observe(this) { profiles ->
            kidProfileAdapter.submitList(profiles)
        }

        viewModel.progressStats.observe(this) { stats ->
            stats?.let {
                binding.tvWordsCount.text = it.newWordsThisWeek.toString()
                binding.tvWordsGrowth.text = "+${it.growthPercent}%"
                binding.tvProgressMessage.text = it.message
                
                // Update category progress (simplified)
                updateCategoryProgress(it.categoryStats)
            }
        }

        viewModel.selectedLanguage.observe(this) { language ->
            binding.tvSelectedLanguage.text = when(language) {
                "en" -> "English"
                "zh-cn" -> "简体中文"
                "zh-hk" -> "繁體中文"
                "ms" -> "Bahasa Melayu"
                "th" -> "ภาษาไทย"
                else -> "English"
            }
        }

        viewModel.errorMessage.observe(this) { error ->
            error?.let { showMessage(it) }
        }
    }

    private fun updateCategoryProgress(stats: Map<String, Int>) {
        // Update progress bars for each category
        stats.entries.take(3).forEachIndexed { index, entry ->
            when(index) {
                0 -> {
                    binding.progressAnimals.tvCategoryName.text = entry.key
                    binding.progressAnimals.tvCategoryPercent.text = "${entry.value}%"
                    binding.progressAnimals.progressCategory.progress = entry.value
                }
                1 -> {
                    binding.progressColors.tvCategoryName.text = entry.key
                    binding.progressColors.tvCategoryPercent.text = "${entry.value}%"
                    binding.progressColors.progressCategory.progress = entry.value
                }
                2 -> {
                    binding.progressVerbs.tvCategoryName.text = entry.key
                    binding.progressVerbs.tvCategoryPercent.text = "${entry.value}%"
                    binding.progressVerbs.progressCategory.progress = entry.value
                }
            }
        }
    }

    private fun navigateToKidsMain() {
        val intent = Intent(this, KidsMainActivity::class.java)
        startActivity(intent)
    }

    private fun showCreateProfileDialog() {
        viewModel.getProfileCount { count ->
            if (count >= 9) {
                showMessage("Maximum 9 profiles allowed!")
            } else {
                // TODO: Show create profile dialog
                showMessage("Create profile dialog coming soon!")
            }
        }
    }

    private fun showEditProfileDialog(profile: com.magiclearner.data.local.entities.KidProfile) {
        // TODO: Show edit profile dialog
        showMessage("Edit profile for ${profile.name}")
    }

    private fun showMessage(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }
}

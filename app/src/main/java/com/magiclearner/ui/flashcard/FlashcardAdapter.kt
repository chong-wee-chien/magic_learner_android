package com.magiclearner.ui.flashcard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.magiclearner.R
import com.magiclearner.data.local.entities.Word
import com.magiclearner.databinding.ItemFlashcardBinding
import org.json.JSONObject

class FlashcardAdapter : ListAdapter<Word, FlashcardAdapter.FlashcardViewHolder>(WordDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlashcardViewHolder {
        val binding = ItemFlashcardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FlashcardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FlashcardViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class FlashcardViewHolder(
        private val binding: ItemFlashcardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(word: Word) {
            binding.tvWord.text = word.wordText
            binding.tvCategoryBadge.text = word.category

            // Load translation (TODO: Get based on selected language)
            word.translations?.let { translationsJson ->
                try {
                    val translations = JSONObject(translationsJson)
                    val translation = translations.optString("zh-cn", word.wordText)
                    binding.tvTranslation.text = translation
                } catch (e: Exception) {
                    binding.tvTranslation.text = ""
                }
            }

            // Load image
            Glide.with(binding.root.context)
                .load(word.imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .into(binding.ivWordImage)
        }
    }
}

class WordDiffCallback : DiffUtil.ItemCallback<Word>() {
    override fun areItemsTheSame(oldItem: Word, newItem: Word): Boolean {
        return oldItem.wordId == newItem.wordId
    }

    override fun areContentsTheSame(oldItem: Word, newItem: Word): Boolean {
        return oldItem == newItem
    }
}

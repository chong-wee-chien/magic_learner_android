package com.magiclearner.ui.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.magiclearner.R
import com.magiclearner.data.local.entities.KidProfile
import com.magiclearner.databinding.ItemKidProfileBinding

class KidProfileAdapter(
    private val onProfileClick: (KidProfile) -> Unit,
    private val onEditClick: (KidProfile) -> Unit,
    private val onAddClick: () -> Unit
) : ListAdapter<KidProfile, RecyclerView.ViewHolder>(KidProfileDiffCallback()) {

    companion object {
        private const val VIEW_TYPE_PROFILE = 0
        private const val VIEW_TYPE_ADD = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (position < currentList.size) VIEW_TYPE_PROFILE else VIEW_TYPE_ADD
    }

    override fun getItemCount(): Int {
        return currentList.size + 1 // +1 for add button
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_PROFILE -> {
                val binding = ItemKidProfileBinding.inflate(inflater, parent, false)
                ProfileViewHolder(binding)
            }
            else -> {
                val binding = ItemKidProfileBinding.inflate(inflater, parent, false)
                AddProfileViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is ProfileViewHolder -> {
                val profile = getItem(position)
                holder.bind(profile)
            }
            is AddProfileViewHolder -> {
                holder.bind()
            }
        }
    }

    inner class ProfileViewHolder(
        private val binding: ItemKidProfileBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(profile: KidProfile) {
            binding.tvKidNameAge.text = "${profile.name}, ${profile.age}"
            
            // Load profile photo
            Glide.with(binding.root.context)
                .load(profile.profilePhotoUri)
                .placeholder(R.drawable.ic_launcher_foreground)
                .circleCrop()
                .into(binding.ivKidPhoto)

            // Show active ring if this is the active profile
            binding.viewActiveRing.visibility = if (profile.isActive) {
                View.VISIBLE
            } else {
                View.GONE
            }

            // Show edit button
            binding.btnEditProfile.visibility = View.VISIBLE

            binding.root.setOnClickListener {
                onProfileClick(profile)
            }

            binding.btnEditProfile.setOnClickListener {
                onEditClick(profile)
            }
        }
    }

    inner class AddProfileViewHolder(
        private val binding: ItemKidProfileBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind() {
            binding.tvKidNameAge.text = "Add Profile"
            binding.ivKidPhoto.setImageResource(R.drawable.ic_add_circle)
            binding.viewActiveRing.visibility = View.GONE
            binding.btnEditProfile.visibility = View.GONE

            binding.root.setOnClickListener {
                onAddClick()
            }
        }
    }
}

class KidProfileDiffCallback : DiffUtil.ItemCallback<KidProfile>() {
    override fun areItemsTheSame(oldItem: KidProfile, newItem: KidProfile): Boolean {
        return oldItem.profileId == newItem.profileId
    }

    override fun areContentsTheSame(oldItem: KidProfile, newItem: KidProfile): Boolean {
        return oldItem == newItem
    }
}

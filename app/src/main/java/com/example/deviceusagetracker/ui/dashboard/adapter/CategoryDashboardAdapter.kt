package com.example.deviceusagetracker.ui.dashboard.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.deviceusagetracker.data.model.CategoryUsage
import com.example.deviceusagetracker.data.model.LimitStatus
import com.example.deviceusagetracker.databinding.ItemCategoryDashboardBinding
import java.util.Locale

class CategoryDashboardAdapter(
    private val onViewDetailsClick: (CategoryUsage) -> Unit,
    private val onManageLimitsClick: (CategoryUsage) -> Unit
) : ListAdapter<CategoryUsage, CategoryDashboardAdapter.CategoryViewHolder>(CategoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryDashboardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CategoryViewHolder(
        private val binding: ItemCategoryDashboardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(categoryUsage: CategoryUsage) {
            binding.apply {
                // Set category icon and name
                tvCategoryIcon.text = categoryUsage.category.icon
                tvCategoryName.text = categoryUsage.category.displayName

                // Set usage times
                tvUsedTime.text = formatTime(categoryUsage.usedTimeMinutes)
                tvRemainingTime.text = formatTime(categoryUsage.remainingMinutes)

                // Set progress bar
                progressBar.progressMax = 100f
                progressBar.progress = categoryUsage.progressPercentage

                // Set status badge
                setupStatusBadge(categoryUsage.status)

                // Set click listeners
                btnViewDetails.setOnClickListener {
                    onViewDetailsClick(categoryUsage)
                }

                btnManageLimits.setOnClickListener {
                    onManageLimitsClick(categoryUsage)
                }
            }
        }

        private fun setupStatusBadge(status: LimitStatus) {
            binding.apply {
                when (status) {
                    LimitStatus.OK -> {
                        tvStatusBadge.text = "● OK"
                        tvStatusBadge.setTextColor(android.graphics.Color.parseColor("#4CAF50")) // Green
                    }

                    LimitStatus.WARNING -> {
                        tvStatusBadge.text = "⚠ Warning"
                        tvStatusBadge.setTextColor(android.graphics.Color.parseColor("#FF9800")) // Orange
                    }

                    LimitStatus.EXCEEDED -> {
                        tvStatusBadge.text = "● Exceeded"
                        tvStatusBadge.setTextColor(android.graphics.Color.parseColor("#F44336")) // Red
                    }

                    LimitStatus.NO_LIMIT -> {
                        tvStatusBadge.text = "○ No Limit"
                        tvStatusBadge.setTextColor(android.graphics.Color.parseColor("#9E9E9E")) // Gray
                    }
                }
            }
        }

        private fun formatTime(minutes: Int): String {
            val hours = minutes / 60
            val mins = minutes % 60
            return if (hours > 0) {
                String.format(Locale.getDefault(), "%dh %dm", hours, mins)
            } else {
                String.format(Locale.getDefault(), "%dm", mins)
            }
        }
    }

    class CategoryDiffCallback : DiffUtil.ItemCallback<CategoryUsage>() {
        override fun areItemsTheSame(oldItem: CategoryUsage, newItem: CategoryUsage): Boolean {
            return oldItem.category == newItem.category
        }

        override fun areContentsTheSame(oldItem: CategoryUsage, newItem: CategoryUsage): Boolean {
            return oldItem.usedTimeMinutes == newItem.usedTimeMinutes &&
                    oldItem.limitMinutes == newItem.limitMinutes
        }
    }
}
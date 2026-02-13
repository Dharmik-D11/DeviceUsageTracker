package com.example.deviceusagetracker.ui.categorydetail.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.deviceusagetracker.data.model.AppUsage
import com.example.deviceusagetracker.databinding.ItemAppUsageBinding
import java.util.Locale

class AppUsageAdapter : ListAdapter<AppUsage, AppUsageAdapter.AppUsageViewHolder>(AppUsageDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppUsageViewHolder {
        val binding = ItemAppUsageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AppUsageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AppUsageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class AppUsageViewHolder(
        private val binding: ItemAppUsageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(appUsage: AppUsage) {
            binding.apply {
                // App icon (using emoji as placeholder as per PDF)
                tvAppIcon.text = getAppIcon(appUsage.appName)

                // App name
                tvAppName.text = appUsage.appName

                // Package name (secondary info)
                tvPackageName.text = appUsage.packageName

                // Usage time
                tvUsageTime.text = formatTime(appUsage.usageTimeMinutes)

            }
        }

        private fun getAppIcon(appName: String): String {
            return when {
                appName.contains("Instagram", true) -> "📷"
                appName.contains("Facebook", true) -> "👤"
                appName.contains("Snapchat", true) -> "👻"
                appName.contains("YouTube", true) -> "▶️"
                appName.contains("Netflix", true) -> "🎬"
                appName.contains("Hotstar", true) -> "⭐"
                appName.contains("Classroom", true) -> "📚"
                appName.contains("Khan", true) -> "📖"
                else -> "📱"
            }
        }

        private fun formatTime(minutes: Int): String {
            val hours = minutes / 60
            val mins = minutes % 60
            return when {
                hours > 0 -> String.format(Locale.getDefault(), "%dh %dm", hours, mins)
                minutes > 0 -> String.format(Locale.getDefault(), "%dm", mins)
                else -> "0m"
            }
        }

        fun setUsageBarWidth(percentage: Float) {
            binding.viewUsageBar.layoutParams = binding.viewUsageBar.layoutParams.apply {
                width = (binding.root.context.resources.displayMetrics.widthPixels * percentage).toInt()
            }
        }
    }

    class AppUsageDiffCallback : DiffUtil.ItemCallback<AppUsage>() {
        override fun areItemsTheSame(oldItem: AppUsage, newItem: AppUsage): Boolean {
            return oldItem.packageName == newItem.packageName
        }

        override fun areContentsTheSame(oldItem: AppUsage, newItem: AppUsage): Boolean {
            return oldItem.usageTimeMinutes == newItem.usageTimeMinutes
        }
    }
}
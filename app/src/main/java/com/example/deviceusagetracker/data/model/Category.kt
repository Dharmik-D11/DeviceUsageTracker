package com.example.deviceusagetracker.data.model

enum class AppCategory(val displayName: String, val icon: String) {
    SOCIAL_MEDIA("Social Media", "📱"),
    ENTERTAINMENT("Entertainment", "🎬"),
    EDUCATION("Education", "📚")
}

data class CategoryUsage(
    val category: AppCategory,
    val usedTimeMinutes: Int,
    val limitMinutes: Int,
    val remainingMinutes: Int = limitMinutes - usedTimeMinutes,
    val status: LimitStatus = getStatus(usedTimeMinutes, limitMinutes)
) {
    val progressPercentage: Float
        get() = if (limitMinutes > 0) (usedTimeMinutes.toFloat() / limitMinutes) else 0f

    companion object {
        private fun getStatus(used: Int, limit: Int): LimitStatus {
            return when {
                limit == 0 -> LimitStatus.NO_LIMIT
                used >= limit -> LimitStatus.EXCEEDED
                used >= limit * 0.8 -> LimitStatus.WARNING
                else -> LimitStatus.OK
            }
        }
    }
}

enum class LimitStatus {
    OK, WARNING, EXCEEDED, NO_LIMIT
}
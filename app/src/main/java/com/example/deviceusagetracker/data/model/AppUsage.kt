package com.example.deviceusagetracker.data.model

data class AppUsage(
    val packageName: String,
    val appName: String,
    val category: AppCategory,
    val usageTimeMinutes: Int,
    val icon: String? = null // Placeholder for app icon
)

object AppCategories {
    val socialMediaApps = listOf(
        "com.instagram.android" to "Instagram",
        "com.facebook.katana" to "Facebook",
        "com.snapchat.android" to "Snapchat"
    )

    val entertainmentApps = listOf(
        "com.google.android.youtube" to "YouTube",
        "com.netflix.mediaclient" to "Netflix",
        "com.hotstar" to "Hotstar"
    )

    val educationApps = listOf(
        "com.google.android.apps.classroom" to "Google Classroom",
        "org.khanacademy.android" to "Khan Academy"
    )
}
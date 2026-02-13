package com.example.deviceusagetracker.ui.categorydetail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.deviceusagetracker.data.model.AppCategory
import com.example.deviceusagetracker.data.model.AppUsage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CategoryDetailViewModel : ViewModel() {

    private val _appUsages = MutableLiveData<List<AppUsage>>()
    val appUsages: LiveData<List<AppUsage>> = _appUsages

    private val _categoryName = MutableLiveData<String>()
    val categoryName: LiveData<String> = _categoryName

    private val _totalCategoryTime = MutableLiveData<Int>()
    val totalCategoryTime: LiveData<Int> = _totalCategoryTime

    private val _categoryLimit = MutableLiveData<Int>()
    val categoryLimit: LiveData<Int> = _categoryLimit

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadCategoryData(category: AppCategory) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                delay(800) // Simulate loading

                _categoryName.value = category.displayName
                _categoryLimit.value = getDefaultLimit(category)

                // Get apps for this category
                val apps = getAppsForCategory(category)
                _appUsages.value = apps
                _totalCategoryTime.value = apps.sumOf { it.usageTimeMinutes }

                _error.value = null
            } catch (e: Exception) {
                _error.value = "Failed to load app data: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun getDefaultLimit(category: AppCategory): Int {
        return when (category) {
            AppCategory.SOCIAL_MEDIA -> 120 // 2 hours
            AppCategory.ENTERTAINMENT -> 120 // 2 hours
            AppCategory.EDUCATION -> 0 // No limit
        }
    }

    private fun getAppsForCategory(category: AppCategory): List<AppUsage> {
        // TODO: Replace with actual UsageStatsManager data
        // For now, providing sample data as per PDF
        return when (category) {
            AppCategory.SOCIAL_MEDIA -> listOf(
                AppUsage("com.instagram.android", "Instagram", category, 45),
                AppUsage("com.facebook.katana", "Facebook", category, 30),
                AppUsage("com.snapchat.android", "Snapchat", category, 10)
            )
            AppCategory.ENTERTAINMENT -> listOf(
                AppUsage("com.google.android.youtube", "YouTube", category, 60),
                AppUsage("com.netflix.mediaclient", "Netflix", category, 45),
                AppUsage("com.hotstar", "Hotstar", category, 5)
            )
            AppCategory.EDUCATION -> listOf(
                AppUsage("com.google.android.apps.classroom", "Google Classroom", category, 20),
                AppUsage("org.khanacademy.android", "Khan Academy", category, 10)
            )
        }.sortedByDescending { it.usageTimeMinutes }
    }

    fun refreshData(category: AppCategory) {
        loadCategoryData(category)
    }

    fun clearError() {
        _error.value = null
    }
}
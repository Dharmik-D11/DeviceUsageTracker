package com.example.deviceusagetracker.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.deviceusagetracker.data.model.AppCategory
import com.example.deviceusagetracker.data.model.CategoryUsage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {

    private val _categoryUsages = MutableLiveData<List<CategoryUsage>>()
    val categoryUsages: LiveData<List<CategoryUsage>> = _categoryUsages

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {

                delay(1000) // Simulate loading

                val sampleData = listOf(
                    CategoryUsage(
                        category = AppCategory.SOCIAL_MEDIA,
                        usedTimeMinutes = 85,
                        limitMinutes = 120
                    ),
                    CategoryUsage(
                        category = AppCategory.ENTERTAINMENT,
                        usedTimeMinutes = 110,
                        limitMinutes = 120
                    ),
                    CategoryUsage(
                        category = AppCategory.EDUCATION,
                        usedTimeMinutes = 30,
                        limitMinutes = 0 // No limit
                    )
                )

                _categoryUsages.value = sampleData
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Failed to load data: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refreshData() {
        loadDashboardData()
    }

    fun clearError() {
        _error.value = null
    }
}
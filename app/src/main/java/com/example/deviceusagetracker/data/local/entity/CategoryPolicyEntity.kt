package com.example.deviceusagetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "category_policy")
data class CategoryPolicyEntity(
    @PrimaryKey
    val category: String,
    val dailyLimitMinutes: Int = 120 // Default 2 hours
)
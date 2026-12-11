package com.example.smartwristdemo

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 0,
    val age: Int,
    val isMale: Boolean,
    val heightCm: Double,
    val weightKg: Double,
    val familyHistory: Boolean,
    val hadGestationalDiabetes: Boolean,
    val highBloodPressure: Boolean,
    val physicallyActive: Boolean
)

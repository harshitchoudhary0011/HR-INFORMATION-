package com.example.data

import androidx.room.*

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single profile local user
    val name: String,
    val email: String,
    val telegramHandle: String,
    val instagramHandle: String,
    val phone: String
)

@Entity(tableName = "editing_requests")
data class EditingRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int = 1,
    val title: String,
    val description: String,
    val serviceType: String,
    val requirements: String, // Special aspect ratio / deadline / reference link
    val status: String = "Pending", // Pending, Approved, In Progress, Completed
    val timestamp: Long = System.currentTimeMillis()
)

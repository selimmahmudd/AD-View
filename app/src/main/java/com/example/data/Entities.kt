package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ad_configs")
data class AdConfig(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val type: String, // "VIDEO", "BANNER", "INTERACTIVE"
    val durationSeconds: Int,
    val rewardAmount: Double,
    val isActive: Boolean = true,
    val bannerColorHex: String = "#1E2A38" // For clean custom styling
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Long = 1, // Single-user local setup
    val balance: Double = 0.0,
    val totalEarned: Double = 0.0,
    val totalWithdrawn: Double = 0.0,
    val activeSubscriptionName: String = "Free Standard Tier",
    val multiplier: Double = 1.0,
    val registrationTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "subscriptions")
data class SubscriptionPlan(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val cost: Double,
    val multiplier: Double,
    val isPurchased: Boolean = false
)

@Entity(tableName = "transactions")
data class WalletTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val type: String, // "AD_EARNING", "SUBSCRIPTION_PURCHASE", "DEPOSIT", "WITHDRAWAL"
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "COMPLETED" // "PENDING", "COMPLETED", "APPROVED", "REJECTED"
)

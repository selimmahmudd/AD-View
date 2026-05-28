package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class AdEarnRepository(private val db: AppDatabase) {

    // --- Profile Flows & Methods ---
    val userProfile: Flow<UserProfile?> = db.userProfileDao.getUserProfileFlow()

    suspend fun getProfileDirect(): UserProfile? {
        return db.userProfileDao.getUserProfileDirect()
    }

    suspend fun updateProfile(profile: UserProfile) {
        db.userProfileDao.updateProfile(profile)
    }

    // --- Ads Flows & Methods ---
    val activeAds: Flow<List<AdConfig>> = db.adConfigDao.getActiveAds()
    val allAds: Flow<List<AdConfig>> = db.adConfigDao.getAllAds()

    suspend fun insertAd(ad: AdConfig) {
        db.adConfigDao.insertAd(ad)
    }

    suspend fun updateAd(ad: AdConfig) {
        db.adConfigDao.updateAd(ad)
    }

    suspend fun deleteAd(adId: Long) {
        db.adConfigDao.deleteAdById(adId)
    }

    // --- Subscription Flows & Methods ---
    val subscriptionPlans: Flow<List<SubscriptionPlan>> = db.subscriptionDao.getSubscriptionPlansFlow()

    suspend fun purchasePlan(planId: String): Boolean {
        val profile = db.userProfileDao.getUserProfileDirect() ?: return false
        val plan = db.subscriptionDao.getPlanById(planId) ?: return false

        // Check if balance is sufficient to buy plan
        if (profile.balance >= plan.cost) {
            // 1. Deduct money
            val newBalance = profile.balance - plan.cost
            val updatedProfile = profile.copy(
                balance = newBalance,
                activeSubscriptionName = plan.name,
                multiplier = plan.multiplier
            )
            db.userProfileDao.updateProfile(updatedProfile)

            // 2. Mark plan as purchased (rest other plans as false for single booster active mode)
            db.subscriptionDao.resetAllPurchased()
            db.subscriptionDao.updatePlan(plan.copy(isPurchased = true))

            // 3. Insert Wallet transaction
            db.transactionDao.insertTransaction(
                WalletTransaction(
                    amount = -plan.cost,
                    type = "SUBSCRIPTION_PURCHASE",
                    description = "Purchased ${plan.name} Booster"
                )
            )
            return true
        }
        return false
    }

    // --- Wallet Transactions Flows & Methods ---
    val transactions: Flow<List<WalletTransaction>> = db.transactionDao.getAllTransactions()

    suspend fun addMockDeposit(amount: Double): Boolean {
        if (amount <= 0) return false
        val profile = db.userProfileDao.getUserProfileDirect() ?: return false
        val newBalance = profile.balance + amount
        val newTotalEarned = profile.totalEarned + amount

        db.userProfileDao.updateProfile(
            profile.copy(
                balance = newBalance,
                totalEarned = newTotalEarned
            )
        )

        db.transactionDao.insertTransaction(
            WalletTransaction(
                amount = amount,
                type = "DEPOSIT",
                description = "Custom mock payment wallet load"
            )
        )
        return true
    }

    suspend fun requestWithdrawal(amount: Double, details: String): Boolean {
        val profile = db.userProfileDao.getUserProfileDirect() ?: return false
        if (amount <= 0 || profile.balance < amount) return false

        // Charge the balance immediately from user's app-balance
        val newBalance = profile.balance - amount
        val newWithdrawn = profile.totalWithdrawn + amount
        db.userProfileDao.updateProfile(
            profile.copy(
                balance = newBalance,
                totalWithdrawn = newWithdrawn
            )
        )

        // Queue withdrawal transaction as PENDING
        db.transactionDao.insertTransaction(
            WalletTransaction(
                amount = -amount,
                type = "WITHDRAWAL",
                description = "Withdrawal request to: $details",
                status = "PENDING"
            )
        )
        return true
    }

    suspend fun watchAdAndEarn(ad: AdConfig): Double {
        val profile = db.userProfileDao.getUserProfileDirect() ?: return 0.0
        val earnedAmount = ad.rewardAmount * profile.multiplier
        val newBalance = profile.balance + earnedAmount
        val newTotalEarned = profile.totalEarned + earnedAmount

        db.userProfileDao.updateProfile(
            profile.copy(
                balance = newBalance,
                totalEarned = newTotalEarned
            )
        )

        db.transactionDao.insertTransaction(
            WalletTransaction(
                amount = earnedAmount,
                type = "AD_EARNING",
                description = "Earned viewing ad: ${ad.title}"
            )
        )
        return earnedAmount
    }

    suspend fun updateTransactionStatus(transactionId: Long, status: String) {
        db.transactionDao.updateTransactionStatus(transactionId, status)
    }

    suspend fun forceResetAppAccount() {
        val profile = db.userProfileDao.getUserProfileDirect()
        if (profile != null) {
            db.userProfileDao.updateProfile(
                UserProfile(
                    id = 1,
                    balance = 5.00,
                    totalEarned = 5.00,
                    totalWithdrawn = 0.0,
                    activeSubscriptionName = "Free Standard Tier",
                    multiplier = 1.0
                )
            )
            db.subscriptionDao.resetAllPurchased()
            db.transactionDao.clearAllTransactions()
            db.transactionDao.insertTransaction(
                WalletTransaction(
                    amount = 5.00,
                    type = "DEPOSIT",
                    description = "Account balance hard reset bonus"
                )
            )
        }
    }
}

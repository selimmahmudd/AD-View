package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AdConfigDao {
    @Query("SELECT * FROM ad_configs WHERE isActive = 1 ORDER BY id DESC")
    fun getActiveAds(): Flow<List<AdConfig>>

    @Query("SELECT * FROM ad_configs ORDER BY id DESC")
    fun getAllAds(): Flow<List<AdConfig>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAd(ad: AdConfig)

    @Update
    suspend fun updateAd(ad: AdConfig)

    @Delete
    suspend fun deleteAd(ad: AdConfig)

    @Query("DELETE FROM ad_configs WHERE id = :adId")
    suspend fun deleteAdById(adId: Long)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileDirect(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile)

    @Update
    suspend fun updateProfile(profile: UserProfile)
}

@Dao
interface SubscriptionPlanDao {
    @Query("SELECT * FROM subscriptions ORDER BY cost ASC")
    fun getSubscriptionPlansFlow(): Flow<List<SubscriptionPlan>>

    @Query("SELECT * FROM subscriptions WHERE id = :planId LIMIT 1")
    suspend fun getPlanById(planId: String): SubscriptionPlan?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<SubscriptionPlan>)

    @Update
    suspend fun updatePlan(plan: SubscriptionPlan)
    
    @Query("UPDATE subscriptions SET isPurchased = 0")
    suspend fun resetAllPurchased()
}

@Dao
interface WalletTransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<WalletTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: WalletTransaction)

    @Update
    suspend fun updateTransaction(transaction: WalletTransaction)

    @Query("UPDATE transactions SET status = :status WHERE id = :transactionId")
    suspend fun updateTransactionStatus(transactionId: Long, status: String)

    @Query("DELETE FROM transactions")
    suspend fun clearAllTransactions()
}

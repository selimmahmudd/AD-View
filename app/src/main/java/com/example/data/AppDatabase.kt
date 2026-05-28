package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        AdConfig::class,
        UserProfile::class,
        SubscriptionPlan::class,
        WalletTransaction::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val adConfigDao: AdConfigDao
    abstract val userProfileDao: UserProfileDao
    abstract val subscriptionDao: SubscriptionPlanDao
    abstract val transactionDao: WalletTransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "adearn_database"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database)
                }
            }
        }

        private suspend fun populateInitialData(db: AppDatabase) {
            // 1. Initial Profile
            db.userProfileDao.insertProfile(
                UserProfile(
                    id = 1,
                    balance = 5.00, // Starter wallet credit
                    totalEarned = 5.00,
                    totalWithdrawn = 0.0,
                    activeSubscriptionName = "Free Standard Tier",
                    multiplier = 1.0
                )
            )

            // 2. Initial Ad Configs
            val initialAds = listOf(
                AdConfig(
                    title = "TechSphere 2026 Launch Event",
                    description = "Watch the upcoming flagship virtual release trailer for next-gen smartphones and AI chips.",
                    type = "VIDEO",
                    durationSeconds = 5,
                    rewardAmount = 1.50,
                    bannerColorHex = "#2E1065" // Deep Purple
                ),
                AdConfig(
                    title = "NexGen Decentralized Wealth",
                    description = "Discover the ultimate secure, offline-first digital standard asset ecosystem and simple micro-loans.",
                    type = "BANNER",
                    durationSeconds = 0,
                    rewardAmount = 0.60,
                    bannerColorHex = "#064E3B" // Deep Forest Green
                ),
                AdConfig(
                    title = "Apex Gym Pro App Experience",
                    description = "Interact with the core nutrition planner UI component for premium customized health guidance.",
                    type = "INTERACTIVE",
                    durationSeconds = 7,
                    rewardAmount = 2.40,
                    bannerColorHex = "#7C2D12" // Rich Terracotta Orange
                ),
                AdConfig(
                    title = "Oceanic Clean Grid Initiative",
                    description = "Support clean power installations. Take a quick survey and see actual carbon negative statistics.",
                    type = "VIDEO",
                    durationSeconds = 10,
                    rewardAmount = 4.20,
                    bannerColorHex = "#0F172A" // Premium Dark Blue Slate
                )
            )
            for (ad in initialAds) {
                db.adConfigDao.insertAd(ad)
            }

            // 3. Initial Subscriptions
            val initialSubs = listOf(
                SubscriptionPlan(
                    id = "bronze_boost",
                    name = "Bronze Tier Booster",
                    description = "Increases all advertisement rewards by 1.5x. Instantly authorizes basic transactions.",
                    cost = 10.00,
                    multiplier = 1.5
                ),
                SubscriptionPlan(
                    id = "silver_pro",
                    name = "Silver Pro Accelerator",
                    description = "Upgrades your income multiplier to 2.5x. Priority withdraw processing support.",
                    cost = 25.00,
                    multiplier = 2.5
                ),
                SubscriptionPlan(
                    id = "gold_elite",
                    name = "Gold Elite Multiplier",
                    description = "Yields a spectacular 5.0x earnings boost on all ads watched. Zero withdrawal holds & customized assets.",
                    cost = 60.00,
                    multiplier = 5.0
                )
            )
            db.subscriptionDao.insertPlans(initialSubs)

            // 4. Starter transaction
            db.transactionDao.insertTransaction(
                WalletTransaction(
                    amount = 5.00,
                    type = "DEPOSIT",
                    description = "Welcome bonus starter wallet credit",
                    status = "COMPLETED"
                )
            )
        }
    }
}

package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdEarnViewModel(private val repository: AdEarnRepository) : ViewModel() {

    // --- State Flows ---
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val activeAds: StateFlow<List<AdConfig>> = repository.activeAds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allAds: StateFlow<List<AdConfig>> = repository.allAds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val subscriptionPlans: StateFlow<List<SubscriptionPlan>> = repository.subscriptionPlans
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val transactions: StateFlow<List<WalletTransaction>> = repository.transactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Watching Ad HUD/Overlay State ---
    private val _watchingAd = MutableStateFlow<AdConfig?>(null)
    val watchingAd: StateFlow<AdConfig?> = _watchingAd.asStateFlow()

    private val _watchProgress = MutableStateFlow(0f)
    val watchProgress: StateFlow<Float> = _watchProgress.asStateFlow()

    private val _watchSecondsLeft = MutableStateFlow(0)
    val watchSecondsLeft: StateFlow<Int> = _watchSecondsLeft.asStateFlow()

    private val _earnedMessage = MutableStateFlow<String?>(null)
    val earnedMessage: StateFlow<String?> = _earnedMessage.asStateFlow()

    // Interactive quiz state for "INTERACTIVE" ad types
    private val _interactiveOptionSelected = MutableStateFlow<String?>(null)
    val interactiveOptionSelected: StateFlow<String?> = _interactiveOptionSelected.asStateFlow()

    // UI Toast equivalent
    private val _uiNotice = MutableStateFlow<String?>(null)
    val uiNotice: StateFlow<String?> = _uiNotice.asStateFlow()

    fun clearUiNotice() {
        _uiNotice.value = null
    }

    fun clearEarnedMessage() {
        _earnedMessage.value = null
    }

    // --- Operations ---

    // 1. Watching & Crediting Ad
    fun startWatchingAd(ad: AdConfig) {
        _interactiveOptionSelected.value = null
        _watchingAd.value = ad
        _watchProgress.value = 0f
        val seconds = ad.durationSeconds
        _watchSecondsLeft.value = seconds

        if (seconds == 0) {
            // Instant reward for Banner type
            completeAdWatching(ad)
        } else {
            viewModelScope.launch(Dispatchers.Main) {
                val totalTicks = seconds * 10
                for (i in 1..totalTicks) {
                    if (_watchingAd.value?.id != ad.id) break // Stopped/cancelled
                    delay(100)
                    _watchProgress.value = i.toFloat() / totalTicks.toFloat()
                    if (i % 10 == 0) {
                        _watchSecondsLeft.value = seconds - (i / 10)
                    }
                }
                // If it is interactive, wait for user selection before completing.
                // Otherwise complete automatically
                if (ad.type != "INTERACTIVE") {
                    completeAdWatching(ad)
                }
            }
        }
    }

    fun selectInteractiveOption(ad: AdConfig, option: String) {
        _interactiveOptionSelected.value = option
        // Wait minor delay then credit and exit
        viewModelScope.launch {
            delay(1000)
            completeAdWatching(ad)
        }
    }

    private fun completeAdWatching(ad: AdConfig) {
        viewModelScope.launch(Dispatchers.IO) {
            val earned = repository.watchAdAndEarn(ad)
            _watchingAd.value = null
            _watchProgress.value = 0f
            _watchSecondsLeft.value = 0
            _earnedMessage.value = String.format("Credited Successfully! Earned $%,.2f (Multiplier enabled)", earned)
        }
    }

    fun cancelWatching() {
        _watchingAd.value = null
        _watchProgress.value = 0f
        _watchSecondsLeft.value = 0
    }

    // 2. Wallet & Deposit Transactions
    fun depositFunds(amount: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = repository.addMockDeposit(amount)
            if (ok) {
                _uiNotice.value = String.format("Mock payment approved! Wallet loaded with $%,.2f", amount)
            } else {
                _uiNotice.value = "Invalid deposit amount."
            }
        }
    }

    fun requestWithdrawal(amount: Double, methodDetails: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = repository.requestWithdrawal(amount, methodDetails)
            if (ok) {
                _uiNotice.value = String.format("Withdrawal request of $%,.2f successfully queued into moderation", amount)
            } else {
                _uiNotice.value = "Insufficient funds or invalid withdrawal amount requested"
            }
        }
    }

    // 3. Subscription Purchase
    fun purchaseSubscription(plan: SubscriptionPlan) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = repository.purchasePlan(plan.id)
            if (ok) {
                _uiNotice.value = "Congratulations! Active Booster: ${plan.name} has been successfully activated!"
            } else {
                _uiNotice.value = "Insufficient wallet balance. Please execute a Mock Payment top-up first."
            }
        }
    }

    // 4. Admin controls
    fun addNewAd(title: String, description: String, type: String, duration: Int, reward: Double, colorHex: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val ad = AdConfig(
                title = title,
                description = description,
                type = type,
                durationSeconds = duration,
                rewardAmount = reward,
                bannerColorHex = colorHex
            )
            repository.insertAd(ad)
            _uiNotice.value = "Admin notice: Custom campaign '$title' deployed on main display successfully"
        }
    }

    fun deleteAd(adConfig: AdConfig) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteAd(adConfig.id)
            _uiNotice.value = "Admin notice: Ad campaign permanently archived"
        }
    }

    // Approve pending withdrawals
    fun approveTransaction(transaction: WalletTransaction) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTransactionStatus(transaction.id, "APPROVED")
            _uiNotice.value = "Admin notice: Withdrawal of $%,.2f approved successfully".format(-transaction.amount)
        }
    }

    fun resetWholeSystem() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.forceResetAppAccount()
            _uiNotice.value = "Platform database reset. Initial settings replenished successfully!"
        }
    }
}

class AdEarnViewModelFactory(private val repository: AdEarnRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdEarnViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AdEarnViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

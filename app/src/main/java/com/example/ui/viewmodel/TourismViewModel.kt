package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.database.AppDatabase
import com.example.data.database.SavedItem
import com.example.data.database.TripPlan
import com.example.data.database.UserSubscription
import com.example.data.model.Destination
import com.example.data.model.Hotel
import com.example.data.model.Restaurant
import com.example.data.model.SriLankaDatabase
import com.example.data.repository.TourismRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TourismViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = TourismRepository(db)

    // --- Core Database Flows ---
    val subscriptionState: StateFlow<UserSubscription> = repository.subscriptionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSubscription(planName = "Free", isPremium = false, pricePaid = 0.0, activationTime = System.currentTimeMillis(), expiryTime = 0L)
        )

    val savedItemsState: StateFlow<List<SavedItem>> = repository.savedItemsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val tripPlansState: StateFlow<List<TripPlan>> = repository.tripPlansFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Search & Categories States ---
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _filteredDestinations = MutableStateFlow<List<Destination>>(SriLankaDatabase.destinations)
    val filteredDestinations: StateFlow<List<Destination>> = combine(
        _selectedCategory,
        _searchQuery
    ) { category, query ->
        var list = repository.getDestinations(category)
        if (query.isNotBlank()) {
            list = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
            }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SriLankaDatabase.destinations)

    // --- AI Chat States ---
    private val _aiChatHistory = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("assistant", "Ayubowan! 🦁 I am Ayubowan AI, your premium Sri Lankan digital concierge. Ask me anything to plan your perfect tropical escape or budget journey.")
        )
    )
    val aiChatHistory = _aiChatHistory.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading = _isAiLoading.asStateFlow()

    // --- Active Selected Destination ---
    private val _selectedDestination = MutableStateFlow<Destination?>(null)
    val selectedDestination = _selectedDestination.asStateFlow()

    val destinationReviews = _selectedDestination
        .filterNotNull()
        .flatMapLatest { destination ->
            repository.getReviews(destination.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Local Downloads State (for Premium Offline Mode) ---
    private val _downloadedGuides = MutableStateFlow<Set<String>>(emptySet())
    val downloadedGuides = _downloadedGuides.asStateFlow()

    // --- Emergency State ---
    val emergencyContacts = repository.emergencyContacts

    // --- Active Plan Dialog Flow ---
    private val _planDialogText = MutableStateFlow<String?>(null)
    val planDialogText = _planDialogText.asStateFlow()

    // --- Operations ---

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectDestination(destination: Destination?) {
        _selectedDestination.value = destination
    }

    // Wishlist Toggle
    fun toggleSaveDestination(itemId: String, itemType: String) {
        viewModelScope.launch {
            val list = savedItemsState.value
            val isSaved = list.any { it.itemId == itemId }
            repository.toggleSaveItem(itemId, itemType, isSaved)
        }
    }

    // AI Assist Interaction
    fun askAi(prompt: String) {
        if (prompt.isBlank()) return
        
        val userMsg = ChatMessage("user", prompt)
        _aiChatHistory.value = _aiChatHistory.value + userMsg
        _isAiLoading.value = true

        viewModelScope.launch {
            try {
                val reply = GeminiClient.getTravelAdvice(prompt)
                val aiMsg = ChatMessage("assistant", reply)
                _aiChatHistory.value = _aiChatHistory.value + aiMsg
            } catch (e: Exception) {
                _aiChatHistory.value = _aiChatHistory.value + ChatMessage("assistant", "Apologies, I hit a snag: ${e.message}. Please check your connection.")
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    // Custom Reviews Add
    fun addReview(destinationId: String, username: String, rating: Float, comment: String) {
        viewModelScope.launch {
            repository.postReview(destinationId, username, rating, comment)
        }
    }

    // Subscription Billing Purchases simulation
    fun purchaseSubscription(planName: String, price: Double, durationDays: Int) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val expiry = now + (durationDays * 24L * 60L * 60L * 1000L)
            
            val updatedSub = UserSubscription(
                planName = planName,
                isPremium = true,
                pricePaid = price,
                activationTime = now,
                expiryTime = expiry,
                referralsCount = subscriptionState.value.referralsCount,
                autoRenewalEnabled = true
            )
            repository.saveSubscription(updatedSub)
            _planDialogText.value = "Successfully purchased $planName! Welcome to premium Sri Lankan travel experiences."
        }
    }

    fun dismissPurchaseDialog() {
        _planDialogText.value = null
    }

    fun triggerReferralInvite() {
        viewModelScope.launch {
            // Mocking referral invite tracking
            repository.increaseReferrals(subscriptionState.value.referralsCount)
        }
    }

    fun optOutPremium() {
        viewModelScope.launch {
            repository.cancelSubscription()
        }
    }

    // Smart Trip Creating
    fun buildSmartTrip(name: String, durationDays: Int, accommodation: String, priceTier: String) {
        viewModelScope.launch {
            repository.createTripPlan(name, durationDays, accommodation, priceTier)
        }
    }

    fun deleteTrip(planId: Long) {
        viewModelScope.launch {
            repository.deleteTripPlan(planId)
        }
    }

    // Offline Guide Download
    fun toggleDownloadGuide(destinationId: String) {
        val current = _downloadedGuides.value
        if (current.contains(destinationId)) {
            _downloadedGuides.value = current - destinationId
        } else {
            _downloadedGuides.value = current + destinationId
        }
    }
}

data class ChatMessage(
    val sender: String, // "user" or "assistant"
    val text: String
)

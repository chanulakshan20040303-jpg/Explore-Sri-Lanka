package com.example.data.repository

import android.content.Context
import com.example.data.database.*
import com.example.data.model.*
import kotlinx.coroutines.flow.*

class TourismRepository(private val db: AppDatabase) {

    // --- Static Destination Data ---
    fun getDestinations(category: String? = null): List<Destination> {
        return if (category == null || category == "All" || category == "Recommendations") {
            SriLankaDatabase.destinations
        } else {
            SriLankaDatabase.destinations.filter { it.category.equals(category, ignoreCase = true) }
        }
    }

    fun getDestinationById(id: String): Destination? {
        return SriLankaDatabase.destinations.find { it.id == id }
    }

    fun getHotels(category: String? = null): List<Hotel> {
        return if (category == null || category == "All") {
            SriLankaDatabase.hotels
        } else {
            SriLankaDatabase.hotels.filter { it.category.equals(category, ignoreCase = true) }
        }
    }

    fun getHotelById(id: String): Hotel? {
        return SriLankaDatabase.hotels.find { it.id == id }
    }

    fun getRestaurants(category: String? = null): List<Restaurant> {
        return if (category == null || category == "All") {
            SriLankaDatabase.restaurants
        } else {
            SriLankaDatabase.restaurants.filter { it.category.equals(category, ignoreCase = true) }
        }
    }

    fun getRestaurantById(id: String): Restaurant? {
        return SriLankaDatabase.restaurants.find { it.id == id }
    }

    // --- Dynamic Room Database Persistence ---

    // 1. Wishlist / Saved Items
    val savedItemsFlow: Flow<List<SavedItem>> = db.savedItemDao().getAllSavedItems()

    suspend fun toggleSaveItem(itemId: String, itemType: String, isAlreadySaved: Boolean) {
        if (isAlreadySaved) {
            db.savedItemDao().removeSavedItem(itemId)
        } else {
            db.savedItemDao().saveItem(SavedItem(itemId = itemId, itemType = itemType))
        }
    }

    fun isItemSaved(itemId: String): Flow<Boolean> = db.savedItemDao().isItemSaved(itemId)

    // 2. Trip Plans
    val tripPlansFlow: Flow<List<TripPlan>> = db.tripPlanDao().getAllTripPlans()

    suspend fun createTripPlan(
        name: String,
        durationDays: Int,
        accommodation: String,
        priceTier: String // "Budget", "Moderate", "Luxury"
    ) {
        val multiplier = when (priceTier) {
            "Budget" -> 25.0
            "Moderate" -> 80.0
            else -> 250.0
        }
        val estimatedCost = durationDays * multiplier
        val budgetEstimate = "$${estimatedCost.toInt()} USD"

        val routeSummary = when (durationDays) {
            1 -> "One-day explorer: Colombo ➔ Sigiriya Rock Fortress ➔ Local village lunch ➔ Colombo."
            3 -> "Three-day tea country getaway: Colombo ➔ Ella Rock ➔ Little Adam's Peak ➔ Ravana Falls ➔ Wellawaya ➔ Colombo."
            7 -> "Grand 7-Day Sri Lankan Loop: Colombo ➔ Sigiriya Fortress ➔ Pidurangala ➔ Ella ➔ Diyaluma Falls ➔ Yala elephant safari ➔ Mirissa golden beaches ➔ Colombo."
            else -> "Custom optimized itinerary covering your favorite beaches, mountain peaks, and cultural heritage coordinates."
        }

        val expensesJson = """
            [
              {"category": "Transport", "amount": "$${(estimatedCost * 0.25).toInt()}"},
              {"category": "Accommodation", "amount": "$${(estimatedCost * 0.40).toInt()}"},
              {"category": "Attractions", "amount": "$${(estimatedCost * 0.20).toInt()}"},
              {"category": "Dining & Tips", "amount": "$${(estimatedCost * 0.15).toInt()}"}
            ]
        """.trimIndent()

        db.tripPlanDao().saveTripPlan(
            TripPlan(
                name = name,
                durationDays = durationDays,
                budgetEstimate = budgetEstimate,
                routeSummary = routeSummary,
                accommodationPreference = accommodation,
                expensesJson = expensesJson
            )
        )
    }

    suspend fun deleteTripPlan(planId: Long) {
        db.tripPlanDao().deleteTripPlan(planId)
    }

    // 3. User Subscriptions (Default is initialized as Free on first ask if null)
    val subscriptionFlow: Flow<UserSubscription> = db.subscriptionDao().getSubscription()
        .map { existingSub ->
            existingSub ?: UserSubscription(
                planName = "Free",
                isPremium = false,
                pricePaid = 0.0,
                activationTime = System.currentTimeMillis(),
                expiryTime = 0L,
                referralsCount = 0
            )
        }

    suspend fun saveSubscription(sub: UserSubscription) {
        db.subscriptionDao().updateSubscription(sub)
    }

    suspend fun increaseReferrals(currentCount: Int) {
        val newCount = currentCount + 1
        db.subscriptionDao().updateReferrals(newCount)

        // Automatic Reward Milestones check!
        // 5 Friends -> 7 Days Premium
        // 10 Friends -> 1 Month Premium
        // 25 Friends -> 3 Months Premium
        val daysAwarded = when (newCount) {
            5 -> 7
            10 -> 30
            25 -> 90
            else -> 0
        }

        if (daysAwarded > 0) {
            val extensionMs = daysAwarded * 24L * 60L * 60L * 1000L
            val now = System.currentTimeMillis()
            val expiry = now + extensionMs
            db.subscriptionDao().updateSubscription(
                UserSubscription(
                    planName = "Referral Reward ($daysAwarded Days)",
                    isPremium = true,
                    pricePaid = 0.0,
                    activationTime = now,
                    expiryTime = expiry,
                    referralsCount = newCount
                )
            )
        }
    }

    suspend fun cancelSubscription() {
        db.subscriptionDao().updateSubscription(
            UserSubscription(
                planName = "Free",
                isPremium = false,
                pricePaid = 0.0,
                activationTime = System.currentTimeMillis(),
                expiryTime = 0L,
                referralsCount = 0,
                autoRenewalEnabled = false
            )
        )
    }

    // 4. User Reviews
    fun getReviews(destinationId: String): Flow<List<UserReview>> =
        db.userReviewDao().getReviewsForDestination(destinationId)

    suspend fun postReview(destinationId: String, username: String, rating: Float, comment: String) {
        db.userReviewDao().addReview(
            UserReview(
                destinationId = destinationId,
                userName = username,
                rating = rating,
                comment = comment
            )
        )
    }

    // --- Emergency Contact list ---
    val emergencyContacts = listOf(
        EmergencyContact("Tourist Police", "1912", "Sri Lanka Tourist hotlines for safety and directions.", "ic_police"),
        EmergencyContact("Ambulance (Suwa Seriya)", "1990", "Pre-hospital care ambulance services.", "ic_ambulance"),
        EmergencyContact("National Hospital", "0112691111", "National general hospital of Colombo.", "ic_hospital"),
        EmergencyContact("Emergency Central", "119", "General police emergencies & road safety.", "ic_warning")
    )
}

data class EmergencyContact(
    val title: String,
    val phone: String,
    val info: String,
    val iconType: String
)

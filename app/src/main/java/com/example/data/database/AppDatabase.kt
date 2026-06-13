package com.example.data.database

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Room Entities ---

@Entity(tableName = "saved_items")
data class SavedItem(
    @PrimaryKey val itemId: String,
    val itemType: String, // "destination", "hotel", "restaurant"
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "trip_plans")
data class TripPlan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val durationDays: Int, // 1, 3, 7, or custom
    val budgetEstimate: String,
    val routeSummary: String,
    val accommodationPreference: String,
    val expensesJson: String, // Stringified list of expenses
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_subscriptions")
data class UserSubscription(
    @PrimaryKey val id: String = "logged_in_user",
    val planName: String, // "Free", "Daily Explorer Pass", "Monthly Premium Pass", "Yearly VIP Pass"
    val isPremium: Boolean,
    val pricePaid: Double,
    val activationTime: Long,
    val expiryTime: Long,
    val referralsCount: Int = 0,
    val autoRenewalEnabled: Boolean = true
)

@Entity(tableName = "user_reviews")
data class UserReview(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val destinationId: String,
    val userName: String,
    val rating: Float,
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)

// --- Daos ---

@Dao
interface SavedItemDao {
    @Query("SELECT * FROM saved_items")
    fun getAllSavedItems(): Flow<List<SavedItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveItem(item: SavedItem)

    @Query("DELETE FROM saved_items WHERE itemId = :itemId")
    suspend fun removeSavedItem(itemId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM saved_items WHERE itemId = :itemId)")
    fun isItemSaved(itemId: String): Flow<Boolean>
}

@Dao
interface TripPlanDao {
    @Query("SELECT * FROM trip_plans ORDER BY createdAt DESC")
    fun getAllTripPlans(): Flow<List<TripPlan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTripPlan(plan: TripPlan)

    @Query("DELETE FROM trip_plans WHERE id = :id")
    suspend fun deleteTripPlan(id: Long)
}

@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM user_subscriptions WHERE id = :id LIMIT 1")
    fun getSubscription(id: String = "logged_in_user"): Flow<UserSubscription?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateSubscription(sub: UserSubscription)

    @Query("UPDATE user_subscriptions SET referralsCount = :referrals WHERE id = :id")
    suspend fun updateReferrals(referrals: Int, id: String = "logged_in_user")
}

@Dao
interface UserReviewDao {
    @Query("SELECT * FROM user_reviews WHERE destinationId = :destinationId ORDER BY timestamp DESC")
    fun getReviewsForDestination(destinationId: String): Flow<List<UserReview>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addReview(review: UserReview)
}

// --- App Database Assembly ---

@Database(
    entities = [SavedItem::class, TripPlan::class, UserSubscription::class, UserReview::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedItemDao(): SavedItemDao
    abstract fun tripPlanDao(): TripPlanDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun userReviewDao(): UserReviewDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "explore_srilanka_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

package com.example.data.database

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. Database Entities
// ==========================================

@Entity(tableName = "factory_tours")
data class FactoryTourBook(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val tourDate: String,
    val guestCount: Int,
    val tourType: String, // "Factory", "Mission Control", "Launch View"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "career_applications")
data class CareerApplication(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val applicantName: String,
    val email: String,
    val positionTitle: String,
    val coverLetter: String,
    val status: String = "Under Review",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quote_requests")
data class QuoteRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val companyName: String,
    val contactName: String,
    val email: String,
    val serviceType: String, // "Satellite Launch", "Earth Observation", "Mission Consultancy"
    val payloadWeightKg: Int,
    val orbitType: String, // "LEO", "GEO", "MEO", "Lunar"
    val details: String,
    val priceEstimate: String,
    val status: String = "Pending Review",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_spacecraft")
data class FavoriteSpacecraft(
    @PrimaryKey val name: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notification_log")
data class NotificationLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val body: String,
    val category: String, // "LAUNCH", "INVESTOR", "ALERTM"
    val timestamp: Long = System.currentTimeMillis()
)

// ==========================================
// 2. Data Access Object (DAO)
// ==========================================

@Dao
interface AstraDao {
    // Tours
    @Query("SELECT * FROM factory_tours ORDER BY timestamp DESC")
    fun getAllTours(): Flow<List<FactoryTourBook>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTour(tour: FactoryTourBook)

    // Applications
    @Query("SELECT * FROM career_applications ORDER BY timestamp DESC")
    fun getAllApplications(): Flow<List<CareerApplication>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: CareerApplication)

    @Update
    suspend fun updateApplication(application: CareerApplication)

    // Quotes
    @Query("SELECT * FROM quote_requests ORDER BY timestamp DESC")
    fun getAllQuotes(): Flow<List<QuoteRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: QuoteRequest)

    @Update
    suspend fun updateQuote(quote: QuoteRequest)

    // Favorites
    @Query("SELECT * FROM favorite_spacecraft ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<FavoriteSpacecraft>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(fav: FavoriteSpacecraft)

    @Delete
    suspend fun deleteFavorite(fav: FavoriteSpacecraft)

    // Notifications
    @Query("SELECT * FROM notification_log ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notif: NotificationLog)
}

// ==========================================
// 3. Database Singleton Holder
// ==========================================

@Database(
    entities = [
        FactoryTourBook::class,
        CareerApplication::class,
        QuoteRequest::class,
        FavoriteSpacecraft::class,
        NotificationLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun astraDao(): AstraDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "astra_britannia_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// ==========================================
// 4. Repository
// ==========================================

class AstraRepository(private val dao: AstraDao) {
    val tours: Flow<List<FactoryTourBook>> = dao.getAllTours()
    val applications: Flow<List<CareerApplication>> = dao.getAllApplications()
    val quotes: Flow<List<QuoteRequest>> = dao.getAllQuotes()
    val favorites: Flow<List<FavoriteSpacecraft>> = dao.getAllFavorites()
    val notifications: Flow<List<NotificationLog>> = dao.getAllNotifications()

    suspend fun bookTour(tour: FactoryTourBook) = dao.insertTour(tour)
    suspend fun submitApplication(app: CareerApplication) = dao.insertApplication(app)
    suspend fun updateApplication(app: CareerApplication) = dao.updateApplication(app)
    suspend fun submitQuote(quote: QuoteRequest) = dao.insertQuote(quote)
    suspend fun updateQuote(quote: QuoteRequest) = dao.updateQuote(quote)
    suspend fun addFavorite(fav: FavoriteSpacecraft) = dao.insertFavorite(fav)
    suspend fun removeFavorite(fav: FavoriteSpacecraft) = dao.deleteFavorite(fav)
    suspend fun logNotification(notif: NotificationLog) = dao.insertNotification(notif)
}

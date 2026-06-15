package com.skincare.tracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

@Database(
    entities = [Product::class, DailyLog::class, RoutineCompletion::class, ProgressPhoto::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun dailyLogDao(): DailyLogDao
    abstract fun routineCompletionDao(): RoutineCompletionDao
    abstract fun progressPhotoDao(): ProgressPhotoDao

    companion object {
        private const val DATABASE_NAME = "skincare_tracker.db"

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also { instance = it }
            }

        private fun build(context: Context): AppDatabase {
            lateinit var database: AppDatabase
            database = Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
                .fallbackToDestructiveMigration()
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch { seedDatabase(database) }
                    }
                })
                .build()
            return database
        }
    }
}

/** Populates a freshly-created database with starter products, today's log, and progress photos. */
private suspend fun seedDatabase(database: AppDatabase) {
    seedProducts(database)
    seedDailyLog(database)
    seedProgressPhotos(database)
}

private suspend fun seedProducts(database: AppDatabase) {
    val products = listOf(
        Product(name = "Hydrating Cleanser", brand = "CeraVe", type = ProductType.CLEANSER, timeOfDay = TimeOfDay.BOTH, sortOrder = 0),
        Product(name = "Niacinamide 10% + Zinc 1%", brand = "The Ordinary", type = ProductType.SERUM, timeOfDay = TimeOfDay.MORNING, sortOrder = 1),
        Product(name = "The True Cream Aqua Bomb", brand = "Belif", type = ProductType.MOISTURIZER, timeOfDay = TimeOfDay.BOTH, sortOrder = 2),
        Product(name = "Relief Sun SPF 50+ PA++++", brand = "Beauty of Joseon", type = ProductType.SPF, timeOfDay = TimeOfDay.MORNING, sortOrder = 3),
        Product(name = "1% Retinol Treatment", brand = "Paula's Choice", type = ProductType.TREATMENT, timeOfDay = TimeOfDay.EVENING, sortOrder = 4)
    )
    products.forEach { database.productDao().insert(it) }
}

private suspend fun seedDailyLog(database: AppDatabase) {
    database.dailyLogDao().upsert(
        DailyLog(
            date = LocalDate.now(),
            irritation = 2,
            breakout = 2,
            notes = "Slight redness around nose. New product seems okay so far.",
            activeIngredients = listOf("Niacinamide", "Hyaluronic Acid", "Retinol", "Ceramides")
        )
    )
}

private suspend fun seedProgressPhotos(database: AppDatabase) {
    val today = LocalDate.now()
    val seedDates = listOf(
        today, today.minusDays(7), today.minusDays(14),
        today.minusMonths(1), today.minusMonths(1).minusDays(7), today.minusMonths(1).minusDays(14),
        today.minusMonths(2), today.minusMonths(2).minusDays(7), today.minusMonths(2).minusDays(14)
    )
    seedDates.forEach { date ->
        database.progressPhotoDao().insert(ProgressPhoto(date = date, path = null))
    }
}

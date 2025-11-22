package com.example.nursedoctorconnect.data.database

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.nursedoctorconnect.data.database.dao.*
import com.example.nursedoctorconnect.data.database.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Database(
    entities = [User::class, Doctor::class, Message::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun doctorDao(): DoctorDao
    abstract fun messageDao(): MessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nurse_doctor_connect_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(private val scope: CoroutineScope) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch {
                    populateDatabase(database)
                }
            }
        }

        suspend fun populateDatabase(database: AppDatabase) {
            val doctorDao = database.doctorDao()

            //  dummy doctors
            val doctors:List<Doctor> = listOf(
                Doctor(
                    name = "Dr. Alice Johnson",
                    specialization = "Pediatrics",
                    hospital = "City General Hospital",
                    phoneNumber = "123-456-7890",
                    email = "alice.j@citygeneral.com",
                    rating = 4.8f,
                    isOnline = true
                ),
                Doctor(
                    name = "Dr. Bob Williams",
                    specialization = "General Practice",
                    hospital = "St. Mary's Clinic",
                    phoneNumber = "098-765-4321",
                    email = "bob.w@stmarys.com",
                    rating = 4.5f,
                    isOnline = false
                ),
                Doctor(
                    name = "Dr. Clara Davis",
                    specialization = "Emergency Medicine",
                    hospital = "Metro Regional Hospital",
                    phoneNumber = "555-123-4567",
                    email = "clara.d@metroregional.com",
                    rating = 4.9f,
                    isOnline = true
                ),
                Doctor(
                    name = "Dr. David Miller",
                    specialization = "Orthopedics",
                    hospital = "City General Hospital",
                    phoneNumber = "444-555-6666",
                    email = "david.m@citygeneral.com",
                    rating = 4.6f,
                    isOnline = false
                )
            )
            doctorDao.insertDoctors(doctors)
        }
    }
}

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): java.util.Date? {
        return value?.let { java.util.Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: java.util.Date?): Long? {
        return date?.time
    }
}
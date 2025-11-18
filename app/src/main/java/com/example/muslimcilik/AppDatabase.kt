package com.example.muslimcilik

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

// --- 1. Entity ---
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val password: String
)

// --- 2. DAO (Akses Data) ---
@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    // --- TAMBAHAN BARU UNTUK UPDATE ---
    @Query("UPDATE users SET username = :newName WHERE id = :id")
    suspend fun updateUsername(id: Int, newName: String)

    @Query("UPDATE users SET password = :newPass WHERE id = :id")
    suspend fun updatePassword(id: Int, newPass: String)
}

// --- 3. Database Class ---
@Database(entities = [User::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "muslim_cilik_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
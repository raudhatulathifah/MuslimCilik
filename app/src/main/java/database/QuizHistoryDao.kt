package com.example.muslimcilik.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface QuizHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: QuizHistory)

    @Query("SELECT * FROM quiz_history WHERE userId = :userId ORDER BY id DESC")
    suspend fun getHistoryByUser(userId: Int): List<QuizHistory>

    @Query("DELETE FROM quiz_history WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: Int)
}

package com.example.muslimcilik.database

import androidx.room.*

import com.example.muslimcilik.data.User

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM user WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    // --- Update seluruh user (lebih aman) ---
    @Update
    suspend fun updateUser(user: User)

    // --- Alternatif jika hanya update field tertentu ---
    @Query("UPDATE user SET username = :newName WHERE id = :userId")
    suspend fun updateUsername(userId: Int, newName: String)

    @Query("UPDATE user SET password = :newPass WHERE id = :userId")
    suspend fun updatePassword(userId: Int, newPass: String)

    @Query("UPDATE user SET photoUri = :photoUri WHERE id = :id")
    suspend fun updatePhoto(id: Int, photoUri: String)

}

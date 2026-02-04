package com.magiclearner.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.magiclearner.data.local.entities.User

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE userId = :userId")
    suspend fun getUser(userId: String): User?

    @Query("SELECT * FROM users WHERE userId = :userId")
    fun getUserLiveData(userId: String): LiveData<User?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getCurrentUser(): User?

    @Query("SELECT * FROM users LIMIT 1")
    fun getCurrentUserLiveData(): LiveData<User?>
}

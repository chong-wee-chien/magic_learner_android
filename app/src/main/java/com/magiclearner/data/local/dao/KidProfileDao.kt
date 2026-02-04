package com.magiclearner.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.magiclearner.data.local.entities.KidProfile

@Dao
interface KidProfileDao {
    @Query("SELECT * FROM kid_profiles WHERE parentUserId = :parentUserId ORDER BY createdAt DESC")
    fun getProfilesByParent(parentUserId: String): LiveData<List<KidProfile>>

    @Query("SELECT * FROM kid_profiles WHERE parentUserId = :parentUserId ORDER BY createdAt DESC")
    suspend fun getProfilesByParentSync(parentUserId: String): List<KidProfile>

    @Query("SELECT * FROM kid_profiles WHERE profileId = :profileId")
    suspend fun getProfile(profileId: Long): KidProfile?

    @Query("SELECT * FROM kid_profiles WHERE profileId = :profileId")
    fun getProfileLiveData(profileId: Long): LiveData<KidProfile?>

    @Query("SELECT * FROM kid_profiles WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveProfile(): KidProfile?

    @Query("SELECT * FROM kid_profiles WHERE isActive = 1 LIMIT 1")
    fun getActiveProfileLiveData(): LiveData<KidProfile?>

    @Query("UPDATE kid_profiles SET isActive = 0")
    suspend fun deactivateAllProfiles()

    @Query("SELECT COUNT(*) FROM kid_profiles WHERE parentUserId = :parentUserId")
    suspend fun getProfileCount(parentUserId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: KidProfile): Long

    @Update
    suspend fun updateProfile(profile: KidProfile)

    @Delete
    suspend fun deleteProfile(profile: KidProfile)

    @Transaction
    suspend fun setActiveProfile(profileId: Long) {
        deactivateAllProfiles()
        val profile = getProfile(profileId)
        profile?.let {
            updateProfile(it.copy(isActive = true))
        }
    }
}

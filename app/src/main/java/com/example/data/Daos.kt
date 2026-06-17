package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    suspend fun getUserProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfile)
}

@Dao
interface RequestDao {
    @Query("SELECT * FROM editing_requests ORDER BY timestamp DESC")
    fun getAllRequestsFlow(): Flow<List<EditingRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: EditingRequest)

    @Update
    suspend fun updateRequest(request: EditingRequest)

    @Delete
    suspend fun deleteRequest(request: EditingRequest)

    @Query("DELETE FROM editing_requests")
    suspend fun deleteAllRequests()
}

package com.opensociety.sparrow.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProfileDao {
//    @Insert(onConflict = OnConflictStrategy.REPLACE)
//    suspend fun insertProfile(profile: ProfileEntity)

//    @Query("SELECT * FROM profile WHERE id = :id")
//    suspend fun getProfileById(id: String): ProfileEntity?

}
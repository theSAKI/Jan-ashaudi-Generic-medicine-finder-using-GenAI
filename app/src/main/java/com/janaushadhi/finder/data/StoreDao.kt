package com.janaushadhi.finder.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface StoreDao {
    @Query("SELECT * FROM stores")
    suspend fun getAll(): List<Store>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(stores: List<Store>)

    @Query("DELETE FROM stores")
    suspend fun deleteAll()
}

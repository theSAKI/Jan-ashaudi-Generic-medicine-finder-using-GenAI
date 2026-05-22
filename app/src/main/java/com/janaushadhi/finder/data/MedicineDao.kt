package com.janaushadhi.finder.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines ORDER BY brandedName ASC")
    suspend fun getAll(): List<Medicine>

    @Query("SELECT * FROM medicines WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): Medicine?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(medicines: List<Medicine>)

    @Query("DELETE FROM medicines")
    suspend fun deleteAll()
}

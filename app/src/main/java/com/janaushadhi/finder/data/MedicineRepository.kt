package com.janaushadhi.finder.data

import android.content.Context
import com.janaushadhi.finder.R
import com.janaushadhi.finder.util.FuzzySearch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Manages medicine data using Room as the source of truth.
 * Handles initial seeding from bundled JSON.
 */
class MedicineRepository private constructor(private val context: Context) {

    private val dao = AppDatabase.get(context).medicineDao()

    suspend fun all(): List<Medicine> {
        seedIfNeeded()
        return dao.getAll()
    }

    private suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        val existing = dao.getAll()
        if (existing.isEmpty()) {
            val json = context.resources.openRawResource(R.raw.medicines)
                .bufferedReader().use { it.readText() }
            val list = Medicine.fromJsonArray(json)
            dao.upsertAll(list)
        }
    }

    suspend fun search(query: String, limit: Int = 50): List<Medicine> {
        val all = all()
        if (query.isBlank()) return all.take(limit)
        return withContext(Dispatchers.Default) {
            all.asSequence()
                .map { med ->
                    val s = FuzzySearch.bestScore(
                        query,
                        med.brandedName,
                        med.genericName,
                        med.salt,
                        med.category
                    )
                    med to s
                }
                .filter { it.second > 0 }
                .sortedByDescending { it.second }
                .take(limit)
                .map { it.first }
                .toList()
        }
    }

    suspend fun byId(id: String): Medicine? = dao.getById(id) ?: all().firstOrNull { it.id == id }

    suspend fun updateFromRemote(medicines: List<Medicine>) {
        dao.upsertAll(medicines)
    }

    companion object {
        @Volatile private var instance: MedicineRepository? = null
        fun get(context: Context): MedicineRepository =
            instance ?: synchronized(this) {
                instance ?: MedicineRepository(context.applicationContext).also { instance = it }
            }
    }
}

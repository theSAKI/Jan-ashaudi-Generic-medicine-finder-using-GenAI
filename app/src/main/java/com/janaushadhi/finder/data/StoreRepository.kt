package com.janaushadhi.finder.data

import android.content.Context
import com.janaushadhi.finder.R
import com.janaushadhi.finder.util.Distance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StoreRepository private constructor(private val context: Context) {

    private val dao = AppDatabase.get(context).storeDao()

    suspend fun all(): List<Store> {
        seedIfNeeded()
        return dao.getAll()
    }

    private suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        val existing = dao.getAll()
        if (existing.isEmpty()) {
            val json = context.resources.openRawResource(R.raw.stores)
                .bufferedReader().use { it.readText() }
            val list = Store.fromJsonArray(json)
            dao.upsertAll(list)
        }
    }

    /**
     * Stores annotated with computed distance. If user location is null, falls back
     * to the bundled `distanceKmHint` so the list still has a sensible order.
     */
    suspend fun nearby(userLat: Double?, userLng: Double?, maxKm: Double = 10_000.0): List<StoreWithDistance> {
        val stores = all()
        return withContext(Dispatchers.Default) {
            stores
                .map { s ->
                    val km = if (userLat != null && userLng != null) {
                        Distance.haversineKm(userLat, userLng, s.lat, s.lng)
                    } else {
                        s.distanceKmHint
                    }
                    StoreWithDistance(s, km)
                }
                .filter { it.km <= maxKm }
                .sortedBy { it.km }
        }
    }

    suspend fun updateFromRemote(stores: List<Store>) {
        dao.upsertAll(stores)
    }

    companion object {
        @Volatile private var instance: StoreRepository? = null
        fun get(context: Context): StoreRepository =
            instance ?: synchronized(this) {
                instance ?: StoreRepository(context.applicationContext).also { instance = it }
            }
    }
}

data class StoreWithDistance(val store: Store, val km: Double)

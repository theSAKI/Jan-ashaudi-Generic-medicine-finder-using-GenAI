package com.janaushadhi.finder.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import java.util.Calendar

@Entity(tableName = "stores")
data class Store(
    @PrimaryKey
    val id: String,
    val name: String,
    val address: String,
    val city: String,
    val pincode: String,
    val lat: Double,
    val lng: Double,
    val phone: String,
    val openHour: Int,
    val closeHour: Int,
    val distanceKmHint: Double
) {
    fun isOpenNow(now: Calendar = Calendar.getInstance()): Boolean {
        val hour = now.get(Calendar.HOUR_OF_DAY)
        return hour in openHour until closeHour
    }

    fun closingTimeFormatted(): String {
        val hour12 = when {
            closeHour == 0 -> 12
            closeHour > 12 -> closeHour - 12
            else -> closeHour
        }
        val ampm = if (closeHour >= 12) "PM" else "AM"
        return "$hour12:00 $ampm"
    }

    companion object {
        fun fromJsonArray(json: String): List<Store> {
            val arr = JSONArray(json)
            val out = ArrayList<Store>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out += Store(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    address = o.getString("address"),
                    city = o.optString("city", ""),
                    pincode = o.optString("pincode", ""),
                    lat = o.getDouble("lat"),
                    lng = o.getDouble("lng"),
                    phone = o.optString("phone", ""),
                    openHour = o.optInt("openHour", 9),
                    closeHour = o.optInt("closeHour", 21),
                    distanceKmHint = o.optDouble("distanceKmHint", 0.0)
                )
            }
            return out
        }
    }
}

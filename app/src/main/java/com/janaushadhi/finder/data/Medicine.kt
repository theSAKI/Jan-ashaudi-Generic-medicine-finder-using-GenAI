package com.janaushadhi.finder.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey
    val id: String,
    val brandedName: String,
    val genericName: String,
    val salt: String,
    val manufacturer: String,
    val category: String,
    val form: String,
    val packSize: String,
    val brandedPrice: Double,
    val genericPrice: Double,
    val savingsPercent: Int
) {
    val savingsRupees: Double get() = brandedPrice - genericPrice

    companion object {
        fun fromJsonArray(json: String): List<Medicine> {
            val arr = JSONArray(json)
            val out = ArrayList<Medicine>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out += Medicine(
                    id = o.getString("id"),
                    brandedName = o.getString("brandedName"),
                    genericName = o.getString("genericName"),
                    salt = o.getString("salt"),
                    manufacturer = o.optString("manufacturer", ""),
                    category = o.optString("category", ""),
                    form = o.optString("form", ""),
                    packSize = o.optString("packSize", ""),
                    brandedPrice = o.getDouble("brandedPrice"),
                    genericPrice = o.getDouble("genericPrice"),
                    savingsPercent = o.optInt("savingsPercent", 0)
                )
            }
            return out
        }
    }
}

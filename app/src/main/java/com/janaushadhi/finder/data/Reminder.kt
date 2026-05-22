package com.janaushadhi.finder.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineName: String,
    val dose: String,
    val dayOfMonth: Int, // 1..28
    val hour: Int,       // 0..23
    val minute: Int,     // 0..59
    val createdAt: Long = System.currentTimeMillis()
) {
    fun timeFormatted(): String {
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val ampm = if (hour >= 12) "PM" else "AM"
        return "%d:%02d %s".format(h12, minute, ampm)
    }
}

package com.habitsketch.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import java.util.UUID

@Entity(tableName = "medications")
@TypeConverters(Converters::class)
data class Medication(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val name: String,
    val time: String, // В формате "HH:mm"
    val dosage: String,
    val daysOfWeek: List<Int> = listOf(1,2,3,4,5,6,7),
    val isTaken: Boolean = false,
    val takenAt: Long? = null
)
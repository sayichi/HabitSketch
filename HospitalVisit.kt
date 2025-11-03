package com.habitsketch.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "hospital_visits")
data class HospitalVisit(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val doctorName: String,
    val specialization: String,
    val visitDate: Long,
    val address: String,
    val notes: String? = null,
    val isCompleted: Boolean = false,
    val reminderTime: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
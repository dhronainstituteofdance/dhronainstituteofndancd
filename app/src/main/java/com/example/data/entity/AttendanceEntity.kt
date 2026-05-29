package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // String in "YYYY-MM-DD" format
    val studentUid: String,
    val isPresent: Boolean
)

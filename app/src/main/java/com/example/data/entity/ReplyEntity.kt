package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "replies")
data class ReplyEntity(
    @PrimaryKey val replyId: String,
    val notificationId: String,
    val studentUid: String,
    val studentName: String,
    val message: String,
    val timestamp: Long
)

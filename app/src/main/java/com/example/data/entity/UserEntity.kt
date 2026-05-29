package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val name: String,
    val role: String, // "admin" | "student"
    val studentId: String,
    val batch: String, // e.g., "Classical", "Hip-Hop", "Contemporary"
    val phone: String,
    val joiningDate: Long, // timestamp in millis
    val status: String, // "active" | "inactive"
    val emergencyContact: String,
    val bloodGroup: String = "B+", // default
    val feeStatus: String = "Pending", // "Paid" | "Pending"
    val upiId: String = "dhrona.dance@okaxis", // UPI handle configured by admin
    val password: String = "123456",
    val securityQuestion: String = "What is your favorite dance style?",
    val securityAnswer: String = "Kathak"
)

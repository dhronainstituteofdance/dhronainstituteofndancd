package com.example.data.dao

import androidx.room.*
import com.example.data.entity.UserEntity
import com.example.data.entity.AttendanceEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.ReplyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DanceDao {

    // --- Users Table (Profiles & Roles) ---
    @Query("SELECT * FROM users ORDER BY name ASC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = 'student' ORDER BY name ASC")
    fun getAllStudents(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun getUserByUidFlow(uid: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserByUid(uid: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("DELETE FROM users WHERE uid = :uid")
    suspend fun deleteUser(uid: String)

    // --- Attendance Table ---
    @Query("SELECT * FROM attendance WHERE date = :date")
    fun getAttendanceByDate(date: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE studentUid = :studentUid")
    fun getAttendanceForStudent(studentUid: String): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: List<AttendanceEntity>)

    @Query("DELETE FROM attendance WHERE date = :date AND studentUid = :studentUid")
    suspend fun deleteAttendanceRecord(date: String, studentUid: String)

    @Query("DELETE FROM attendance WHERE date = :date")
    suspend fun deleteAttendanceForDate(date: String)

    // --- Notifications Table ---
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("DELETE FROM notifications WHERE notificationId = :id")
    suspend fun deleteNotification(id: String)

    // --- Replies Table ---
    @Query("SELECT * FROM replies ORDER BY timestamp DESC")
    fun getAllReplies(): Flow<List<ReplyEntity>>

    @Query("SELECT * FROM replies WHERE notificationId = :notificationId ORDER BY timestamp DESC")
    fun getRepliesForNotification(notificationId: String): Flow<List<ReplyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReply(reply: ReplyEntity)

    @Query("DELETE FROM replies WHERE replyId = :replyId")
    suspend fun deleteReply(replyId: String)
}

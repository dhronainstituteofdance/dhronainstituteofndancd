package com.example.data.repository

import com.example.data.dao.DanceDao
import com.example.data.entity.UserEntity
import com.example.data.entity.AttendanceEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.ReplyEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class DanceRepository(private val danceDao: DanceDao) {

    val allUsers: Flow<List<UserEntity>> = danceDao.getAllUsers()
    val allStudents: Flow<List<UserEntity>> = danceDao.getAllStudents()
    val allNotifications: Flow<List<NotificationEntity>> = danceDao.getAllNotifications()
    val allReplies: Flow<List<ReplyEntity>> = danceDao.getAllReplies()

    fun getUserByUid(uid: String): Flow<UserEntity?> = danceDao.getUserByUidFlow(uid)

    suspend fun findUserByUid(uid: String): UserEntity? = danceDao.getUserByUid(uid)

    suspend fun insertUser(user: UserEntity) = danceDao.insertUser(user)

    suspend fun updateUser(user: UserEntity) = danceDao.updateUser(user)

    suspend fun deleteUser(uid: String) = danceDao.deleteUser(uid)

    // --- Attendance Tracker ---
    fun getAttendanceByDate(date: String): Flow<List<AttendanceEntity>> = danceDao.getAttendanceByDate(date)

    fun getAttendanceForStudent(studentUid: String): Flow<List<AttendanceEntity>> = danceDao.getAttendanceForStudent(studentUid)

    suspend fun recordAttendanceForDate(date: String, records: List<AttendanceEntity>) {
        danceDao.deleteAttendanceForDate(date)
        danceDao.insertAttendance(records)
    }

    // --- Notification & Broadcast Methods ---
    suspend fun broadcastNotification(title: String, message: String) {
        val entity = NotificationEntity(
            notificationId = UUID.randomUUID().toString(),
            title = title,
            message = message,
            timestamp = System.currentTimeMillis()
        )
        danceDao.insertNotification(entity)
    }

    suspend fun deleteNotification(id: String) {
        danceDao.deleteNotification(id)
    }

    // --- Direct Private Replies ---
    suspend fun submitReply(notificationId: String, studentUid: String, studentName: String, message: String) {
        val entity = ReplyEntity(
            replyId = UUID.randomUUID().toString(),
            notificationId = notificationId,
            studentUid = studentUid,
            studentName = studentName,
            message = message,
            timestamp = System.currentTimeMillis()
        )
        danceDao.insertReply(entity)
    }

    suspend fun deleteReply(replyId: String) {
        danceDao.deleteReply(replyId)
    }

    // --- Automatic Pre-Seeding of the database ---
    suspend fun seedDatabaseIfEmpty() {
        val existingUsers = allUsers.first()
        if (existingUsers.isNotEmpty()) return // Database already loaded

        // Create Admin
        val adminUser = UserEntity(
            uid = "admin_guruji",
            name = "Acharya Dhrona (Admin)",
            role = "admin",
            studentId = "DIR-001",
            batch = "In-charge / Owner",
            phone = "+91 98765 43210",
            joiningDate = System.currentTimeMillis() - 31536000000L, // 1 year ago
            status = "active",
            emergencyContact = "+91 90000 12345",
            bloodGroup = "A+",
            feeStatus = "Paid",
            password = "admin",
            securityQuestion = "What is the name of your institute?",
            securityAnswer = "Dhrona"
        )
        danceDao.insertUser(adminUser)

        // Create Seed Students
        val students = listOf(
            UserEntity(
                uid = "student1",
                name = "Aarav Sharma",
                role = "student",
                studentId = "DID-2026-001",
                batch = "Kathak Classical",
                phone = "+91 99123 45678",
                joiningDate = System.currentTimeMillis() - 15552000000L, // 6 months ago
                status = "active",
                emergencyContact = "+91 98111 22233",
                bloodGroup = "O+",
                feeStatus = "Pending",
                password = "aarav123",
                securityQuestion = "What is your favorite dance style?",
                securityAnswer = "Kathak"
            ),
            UserEntity(
                uid = "student2",
                name = "Ananya Patil",
                role = "student",
                studentId = "DID-2026-002",
                batch = "Contemporary Intermediate",
                phone = "+91 98456 12345",
                joiningDate = System.currentTimeMillis() - 10368000000L, // 4 months ago
                status = "active",
                emergencyContact = "+91 97222 33344",
                bloodGroup = "B+",
                feeStatus = "Paid",
                password = "ananya123",
                securityQuestion = "What is your favorite dance style?",
                securityAnswer = "Kathak"
            ),
            UserEntity(
                uid = "student3",
                name = "Rohan Mehta",
                role = "student",
                studentId = "DID-2026-003",
                batch = "Hip-Hop Elite",
                phone = "+91 77654 32109",
                joiningDate = System.currentTimeMillis() - 2592000000L, // 1 month ago
                status = "active",
                emergencyContact = "+91 77111 22233",
                bloodGroup = "AB-",
                feeStatus = "Pending",
                password = "rohan123",
                securityQuestion = "What is your favorite dance style?",
                securityAnswer = "Kathak"
            )
        )

        for (student in students) {
            danceDao.insertUser(student)
        }

        // Add Starting Seed Notification
        val welcomeId = "welcome_broadcast"
        val welcomeNotice = NotificationEntity(
            notificationId = welcomeId,
            title = "Annual Dance Fest Rehearsals",
            message = "Welcome to Dhrona Institute of Dance! Rehearsals for the upcoming Annual Dance Recital begin this Monday at 5:00 PM. All batches (Kathak, Contemporary, Hip-Hop) are expected to attend strictly on time.",
            timestamp = System.currentTimeMillis() - 86400000L // 1 day ago
        )
        danceDao.insertNotification(welcomeNotice)

        // Seed some Attendance Records for the past 5 days
        val dates = listOf("2026-05-25", "2026-05-26", "2026-05-27", "2026-05-28", "2026-05-29")
        val attendanceSeeds = ArrayList<AttendanceEntity>()
        for (i in dates.indices) {
            val d = dates[i]
            // Aarav Shama: Present, Present, Absent, Present, Present
            attendanceSeeds.add(AttendanceEntity(date = d, studentUid = "student1", isPresent = i != 2))
            // Ananya Patil: Present on all days
            attendanceSeeds.add(AttendanceEntity(date = d, studentUid = "student2", isPresent = true))
            // Rohan Mehta: Present, Absent, Present, Absent, Present
            attendanceSeeds.add(AttendanceEntity(date = d, studentUid = "student3", isPresent = i % 2 == 0))
        }
        danceDao.insertAttendance(attendanceSeeds)

        // Seed some Starting Student Comments
        danceDao.insertReply(
            ReplyEntity(
                replyId = "reply_seed_1",
                notificationId = welcomeId,
                studentUid = "student1",
                studentName = "Aarav Sharma",
                message = "Acharyaji, I have a college exam until 4:30 PM on Monday. May I join the Kathak rehearsal 15 minutes late? I will cover the missed steps.",
                timestamp = System.currentTimeMillis() - 80000000L
            )
        )
        danceDao.insertReply(
            ReplyEntity(
                replyId = "reply_seed_2",
                notificationId = welcomeId,
                studentUid = "student2",
                studentName = "Ananya Patil",
                message = "Super excited! Costume measurements are done, fees are cleared.",
                timestamp = System.currentTimeMillis() - 72000000L
            )
        )
    }
}

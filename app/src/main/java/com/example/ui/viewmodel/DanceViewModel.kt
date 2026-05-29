package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.DanceDatabase
import com.example.data.entity.AttendanceEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.ReplyEntity
import com.example.data.entity.UserEntity
import com.example.data.repository.DanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class DanceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DanceRepository
    
    // --- Observed states ---
    val allUsers: StateFlow<List<UserEntity>>
    val allStudents: StateFlow<List<UserEntity>>
    val allNotifications: StateFlow<List<NotificationEntity>>
    val allReplies: StateFlow<List<ReplyEntity>>

    // --- Active User Sessions (Admin & Simulated Students) ---
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // --- Daily Attendance Tracking ---
    private val _selectedDate = MutableStateFlow("2026-05-29") // default simulation date
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _attendanceRecords = MutableStateFlow<List<AttendanceEntity>>(emptyList())
    val attendanceRecords: StateFlow<List<AttendanceEntity>> = _attendanceRecords.asStateFlow()

    // UI Feedback
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()

    init {
        val database = DanceDatabase.getDatabase(application)
        repository = DanceRepository(database.danceDao())

        allUsers = repository.allUsers.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allStudents = repository.allStudents.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allNotifications = repository.allNotifications.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allReplies = repository.allReplies.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        viewModelScope.launch {
            // Seed database on launch
            repository.seedDatabaseIfEmpty()
            
            // Initial state is unauthenticated (user must log in or register)
            _currentUser.value = null
            _isUserLoggedIn.value = false
            
            // Collect attendance for the active date
            selectedDate.collectLatest { date ->
                repository.getAttendanceByDate(date).collect { records ->
                    _attendanceRecords.value = records
                }
            }
        }
    }

    // --- Authentication Flow State ---
    private val _isUserLoggedIn = MutableStateFlow(false)
    val isUserLoggedIn: StateFlow<Boolean> = _isUserLoggedIn.asStateFlow()

    fun login(idOrPhone: String, passwordEntered: String): Boolean {
        if (idOrPhone.isBlank() || passwordEntered.isBlank()) {
            viewModelScope.launch { _toastMessage.emit("Credentials cannot be blank") }
            return false
        }
        val user = allUsers.value.find { 
            (it.studentId.trim().equals(idOrPhone.trim(), ignoreCase = true) || 
             it.phone.replace(" ", "").contains(idOrPhone.trim()) ||
             it.uid.trim().equals(idOrPhone.trim(), ignoreCase = true)) && 
            it.password == passwordEntered
        }
        if (user != null) {
            _currentUser.value = user
            _isUserLoggedIn.value = true
            viewModelScope.launch {
                _toastMessage.emit("Successfully logged in as ${user.name}!")
            }
            return true
        } else {
            viewModelScope.launch {
                _toastMessage.emit("Invalid ID/Phone or Password")
            }
            return false
        }
    }

    fun register(
        name: String, 
        role: String, 
        batch: String, 
        phone: String, 
        passwordEntered: String, 
        securityQ: String, 
        securityA: String
    ): Boolean {
        if (name.isBlank() || phone.isBlank() || passwordEntered.isBlank() || securityA.isBlank()) {
            viewModelScope.launch { _toastMessage.emit("Please fill in all details") }
            return false
        }
        val phoneCompact = phone.replace(" ", "")
        val exists = allUsers.value.any { it.phone.replace(" ", "") == phoneCompact }
        if (exists) {
            viewModelScope.launch { _toastMessage.emit("A user with this phone number already exists") }
            return false
        }

        viewModelScope.launch {
            val uid = if (role == "admin") "admin_${UUID.randomUUID().toString().take(6)}" else "student_${UUID.randomUUID().toString().take(6)}"
            val studentId = if (role == "admin") "DIR-${(50 + allUsers.value.size)}" else "DID-2026-${(100 + allStudents.value.size + 1)}"
            val newUser = UserEntity(
                uid = uid,
                name = name,
                role = role,
                studentId = studentId,
                batch = batch,
                phone = phone,
                joiningDate = System.currentTimeMillis(),
                status = "active",
                emergencyContact = "+91 99999 88888",
                bloodGroup = "B+",
                feeStatus = if (role == "admin") "Paid" else "Pending",
                password = passwordEntered,
                securityQuestion = securityQ,
                securityAnswer = securityA
            )
            repository.insertUser(newUser)
            _currentUser.value = newUser
            _isUserLoggedIn.value = true
            _toastMessage.emit("Welcome to Dhrona: Registered as ${newUser.name} ($studentId)")
        }
        return true
    }

    fun verifyPasswordReset(idOrPhone: String, securityAnswerEntered: String): UserEntity? {
        if (idOrPhone.isBlank() || securityAnswerEntered.isBlank()) return null
        return allUsers.value.find { 
            (it.studentId.trim().equals(idOrPhone.trim(), ignoreCase = true) || 
             it.phone.replace(" ", "").contains(idOrPhone.trim())) &&
            it.securityAnswer.trim().equals(securityAnswerEntered.trim(), ignoreCase = true)
        }
    }

    fun updatePasswordForUser(uid: String, newPasswordEntered: String) {
        if (newPasswordEntered.isBlank()) return
        viewModelScope.launch {
            val user = repository.findUserByUid(uid)
            if (user != null) {
                val updated = user.copy(password = newPasswordEntered)
                repository.updateUser(updated)
                _toastMessage.emit("Password reset successful. You can log in now!")
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _isUserLoggedIn.value = false
        viewModelScope.launch {
            _toastMessage.emit("Logged out of session")
        }
    }

    // --- Login/Role Switcher Emulator ---
    fun selectActiveUser(uid: String) {
        viewModelScope.launch {
            val user = repository.findUserByUid(uid)
            if (user != null) {
                _currentUser.value = user
                _isUserLoggedIn.value = true
                _toastMessage.emit("Switched profile to: ${user.name} (${user.role.uppercase()})")
            }
        }
    }

    // --- Admin Action: Create New Student Profiles ---
    fun addStudentProfile(
        name: String,
        batch: String,
        phone: String,
        emergencyContact: String,
        bloodGroup: String
    ) {
        if (!isAdmin()) return
        viewModelScope.launch {
            val uid = "student_${UUID.randomUUID().toString().take(6)}"
            val studentId = "DID-2026-${(100 + (allStudents.value.size + 1))}"
            val newStudent = UserEntity(
                uid = uid,
                name = name,
                role = "student",
                studentId = studentId,
                batch = batch,
                phone = phone,
                joiningDate = System.currentTimeMillis(),
                status = "active",
                emergencyContact = emergencyContact,
                bloodGroup = bloodGroup,
                feeStatus = "Pending"
            )
            repository.insertUser(newStudent)
            _toastMessage.emit("Student profile created: $name ($studentId)")
        }
    }

    // --- Admin Action: Delete Student Profile ---
    fun deleteStudentProfile(uid: String) {
        if (!isAdmin()) return
        viewModelScope.launch {
            repository.deleteUser(uid)
            _toastMessage.emit("Student profile deleted successfully!")
        }
    }

    // --- Admin Action: Broadcast Mass Notice ---
    fun broadcastMessage(title: String, message: String) {
        if (!isAdmin()) return
        if (title.isBlank() || message.isBlank()) {
            viewModelScope.launch { _toastMessage.emit("Broadcast fields cannot be blank!") }
            return
        }
        viewModelScope.launch {
            repository.broadcastNotification(title, message)
            _toastMessage.emit("Broadcasted notice: '$title' to all students")
        }
    }

    // --- Admin Action: Delete Broadcast ---
    fun deleteBroadcast(notificationId: String) {
        if (!isAdmin()) return
        viewModelScope.launch {
            repository.deleteNotification(notificationId)
            _toastMessage.emit("Broadcast notice removed!")
        }
    }

    // --- Admin Action: Automated 1st of Month Fee Run (Simulation) ---
    fun runAutomatedFeeNoticeRun() {
        if (!isAdmin()) return
        viewModelScope.launch {
            val activeStudents = allStudents.value.filter { it.status == "active" }
            
            // 1. Mark every active student status to Pending
            for (student in activeStudents) {
                repository.updateUser(student.copy(feeStatus = "Pending"))
            }

            // 2. Broadcast a Monthly automated Fee due notification to all active students
            val calendar = Calendar.getInstance()
            val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.US)
            val monthStr = monthFormat.format(calendar.time)

            repository.broadcastNotification(
                title = "🎁 AUTOMATED INVOICE: Tuition Fee Due ($monthStr)",
                message = "Dhrona Institute of Dance automated billing system alert. Monthly Tuition fees for $monthStr are now generated and due for all active student batches. Please tap 'Pay Fees' tab to pay via any UPI App (GPay, PhonePe, Paytm) by the 5th of this month to avoid suspensions."
            )
            _toastMessage.emit("Triggered 1st of Month Automated Fee Notice Run!")
        }
    }

    // --- Admin Action: Mark Fee Paid/Pending ---
    fun setStudentFeeStatus(uid: String, isPaid: Boolean) {
        if (!isAdmin()) return
        viewModelScope.launch {
            val student = repository.findUserByUid(uid)
            if (student != null) {
                val updated = student.copy(feeStatus = if (isPaid) "Paid" else "Pending")
                repository.updateUser(updated)
                _toastMessage.emit("Marked ${student.name} fees as ${if (isPaid) "PAID" else "PENDING"}")
            }
        }
    }

    // --- Admin Action: Configure UPI QR ---
    fun updateInstituteUpiHandle(adminUid: String, newUpiId: String) {
        if (!isAdmin()) return
        viewModelScope.launch {
            val admin = repository.findUserByUid(adminUid)
            if (admin != null) {
                val updatedAdmin = admin.copy(upiId = newUpiId)
                repository.updateUser(updatedAdmin)
                _toastMessage.emit("Institute UPI modified to: $newUpiId")
            }
        }
    }

    // --- Admin Action: Attendance Roll Call ---
    fun updateSelectedDate(newDate: String) {
        _selectedDate.value = newDate
    }

    fun toggleAttendanceRecord(studentUid: String, isPresent: Boolean) {
        if (!isAdmin()) return
        viewModelScope.launch {
            val date = selectedDate.value
            val currentList = attendanceRecords.value.toMutableList()
            val existing = currentList.find { it.studentUid == studentUid }
            
            if (existing != null) {
                currentList.remove(existing)
            }
            currentList.add(AttendanceEntity(date = date, studentUid = studentUid, isPresent = isPresent))
            repository.recordAttendanceForDate(date, currentList)
        }
    }

    // --- Student Action: Submit Private Reply ---
    fun submitStudentReply(notificationId: String, replyMessage: String) {
        val user = currentUser.value ?: return
        if (replyMessage.isBlank()) return
        viewModelScope.launch {
            repository.submitReply(
                notificationId = notificationId,
                studentUid = user.uid,
                studentName = user.name,
                message = replyMessage
            )
            _toastMessage.emit("Reply submitted privately to Guruji")
        }
    }

    // --- Private Student Reply Deletion (Admin/Student private deletion) ---
    fun deleteStudentReply(replyId: String) {
        viewModelScope.launch {
            repository.deleteReply(replyId)
            _toastMessage.emit("Reply resolved/removed successfully.")
        }
    }

    // --- UPI Intent deep-linking integration ---
    fun triggerUpiPayment(context: Context, payeeUpi: String, payeeName: String, amount: String) {
        // Formulate standard UPI Deep-linking URL:
        // upi://pay?pa=payeeAddress&pn=payeeName&am=amount&cu=INR
        val formattedName = Uri.encode(payeeName)
        val upiUriStr = "upi://pay?pa=$payeeUpi&pn=$formattedName&am=$amount&cu=INR"
        
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(upiUriStr)
            }
            // Check if there is an app that can handle the UPI deep link
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "No UPI App found. Please pay manually or scan the QR Code.", Toast.LENGTH_LONG).show()
        }
    }

    // --- Security / Role Check Helpers ---
    fun isAdmin(): Boolean {
        return currentUser.value?.role == "admin"
    }

    // --- Student Attendance History Helpers ---
    fun getStudentAttendanceHistory(studentUid: String): Flow<List<AttendanceEntity>> {
        return repository.getAttendanceForStudent(studentUid)
    }
}

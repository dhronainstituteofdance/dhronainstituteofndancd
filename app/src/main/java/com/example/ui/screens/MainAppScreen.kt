package com.example.ui.screens

import android.text.format.DateFormat
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entity.AttendanceEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.ReplyEntity
import com.example.data.entity.UserEntity
import com.example.ui.viewmodel.DanceViewModel
import java.text.SimpleDateFormat
import java.util.*

enum class AppTab {
    NOTICES,
    ATTENDANCE,
    FEES,
    PROFILES,
    TERMS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: DanceViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
    val allNotifications by viewModel.allNotifications.collectAsStateWithLifecycle()
    val allReplies by viewModel.allReplies.collectAsStateWithLifecycle()
    val attendanceRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(AppTab.NOTICES) }
    var showUserDropdown by remember { mutableStateOf(false) }

    if (!isUserLoggedIn || currentUser == null) {
        AuthenticationScreen(viewModel = viewModel, allUsers = allUsers)
    } else {
        Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Dhrona Dance",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = "Institute of Dance & Arts",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        )
                    }
                },
                actions = {
                    // Profile/Role Swapper Button
                    Box(modifier = Modifier.padding(end = 8.dp)) {
                        Button(
                            onClick = { showUserDropdown = !showUserDropdown },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentUser?.role == "admin") 
                                    MaterialTheme.colorScheme.primary 
                                else 
                                    MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (currentUser?.role == "admin")
                                    MaterialTheme.colorScheme.onPrimary
                                else
                                    MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Switch Users",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (currentUser?.role == "admin") "Guruji (Admin)" else (currentUser?.name?.split(" ")?.firstOrNull() ?: "Student"),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        
                        DropdownMenu(
                            expanded = showUserDropdown,
                            onDismissRequest = { showUserDropdown = false }
                        ) {
                            Text(
                                text = "Switch Simulation User",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            Divider()
                            
                            // Load admin and student accounts
                            allUsers.forEach { user ->
                                val isSelected = currentUser?.uid == user.uid
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = if (user.role == "admin") "🕉️ ${user.name}" else "🕺 ${user.name}",
                                                fontSize = 14.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                            Text(
                                                text = "${user.role.uppercase()} • ${user.batch}",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    },
                                    onClick = {
                                        viewModel.selectActiveUser(user.uid)
                                        showUserDropdown = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.testTag("app_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = activeTab == AppTab.NOTICES,
                    onClick = { activeTab = AppTab.NOTICES },
                    label = { Text("Notices") },
                    icon = { Icon(Icons.Default.Notifications, "Notices") }
                )
                NavigationBarItem(
                    selected = activeTab == AppTab.ATTENDANCE,
                    onClick = { activeTab = AppTab.ATTENDANCE },
                    label = { Text("Attendance") },
                    icon = { Icon(Icons.Default.DateRange, "Attendance") }
                )
                NavigationBarItem(
                    selected = activeTab == AppTab.FEES,
                    onClick = { activeTab = AppTab.FEES },
                    label = { Text("Fees") },
                    icon = { Icon(Icons.Default.Check, "Fees") }
                )
                NavigationBarItem(
                    selected = activeTab == AppTab.PROFILES,
                    onClick = { activeTab = AppTab.PROFILES },
                    label = { Text("Profiles") },
                    icon = { Icon(Icons.Default.Person, "Profiles") }
                )
                NavigationBarItem(
                    selected = activeTab == AppTab.TERMS,
                    onClick = { activeTab = AppTab.TERMS },
                    label = { Text("Terms") },
                    icon = { Icon(Icons.Default.Info, "Terms") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Notice: Dynamic Bar indicating active student or active Admin permissions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (currentUser?.role == "admin") 
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else 
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                    )
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (currentUser?.role == "admin") Icons.Default.Settings else Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (currentUser?.role == "admin") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (currentUser?.role == "admin") 
                        "ADMIN CONTROLS: Complete R/W Academy Override Active" 
                    else 
                        "STUDENT LOUPE: Locked view for ${currentUser?.name} (${currentUser?.studentId})",
                    fontSize = 11.sp,
                    color = if (currentUser?.role == "admin") 
                        MaterialTheme.colorScheme.onPrimaryContainer 
                    else 
                        MaterialTheme.colorScheme.onTertiaryContainer,
                    fontWeight = FontWeight.Medium
                )
            }

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                modifier = Modifier.weight(1f)
            ) { targetTab ->
                when (targetTab) {
                    AppTab.NOTICES -> NoticesTabScreen(viewModel, currentUser, allNotifications, allReplies)
                    AppTab.ATTENDANCE -> AttendanceTabScreen(viewModel, currentUser, allStudents, attendanceRecords, selectedDate)
                    AppTab.FEES -> FeesTabScreen(viewModel, currentUser, allStudents)
                    AppTab.PROFILES -> ProfilesTabScreen(viewModel, currentUser, allStudents)
                    AppTab.TERMS -> TermsTabScreen()
                }
            }
        }
    }
    }
}

// ==========================================
// 1. NOTICES TAB SCREEN
// ==========================================
@Composable
fun NoticesTabScreen(
    viewModel: DanceViewModel,
    currentUser: UserEntity?,
    notifications: List<NotificationEntity>,
    allReplies: List<ReplyEntity>
) {
    var titleInput by remember { mutableStateOf("") }
    var messageInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Broadcast Form (ADMIN ONLY)
        if (currentUser?.role == "admin") {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Share, 
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Direct Broadcast Notice (One-to-Many)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("Announcement Title") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("broadcast_title_input"),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { messageInput = it },
                            label = { Text("Notice / Message text for Students...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .testTag("broadcast_message_input"),
                            maxLines = 4
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Button(
                            onClick = {
                                viewModel.broadcastMessage(titleInput, messageInput)
                                titleInput = ""
                                messageInput = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("broadcast_post_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Post Announcement", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Inbox - Private replies (ADMIN ONLY)
            item {
                Text(
                    text = "📥 Private Student Reply Inbox (Admin Only)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }
            
            if (allReplies.isEmpty()) {
                item {
                    Text(
                        text = "Your private inbox is empty. Student replies will show up here exclusively.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    )
                }
            } else {
                items(allReplies) { reply ->
                    // Find corresponding notification title if any
                    val matchingNotif = notifications.find { it.notificationId == reply.notificationId }?.title ?: "Past Notice"
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = reply.studentName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "In reply to: $matchingNotif",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Private Reply",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "\"${reply.message}\"",
                                fontSize = 13.sp,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatEpoch(reply.timestamp),
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                                TextButton(
                                    onClick = { viewModel.deleteStudentReply(reply.replyId) },
                                    modifier = Modifier.testTag("delete_reply_button_${reply.replyId}")
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Mark Resolved", fontSize = 12.sp, color = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Broadcaster announcements list (ALL USER ROLES REDEEMABLE)
        item {
            Text(
                text = "📢 Broadcast Announcements Stream",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
        }

        if (notifications.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No notices broadcasted yet. Keep an eye here!",
                            textAlign = TextAlign.Center,
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        } else {
            items(notifications) { notice ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = notice.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = formatEpoch(notice.timestamp),
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                            if (currentUser?.role == "admin") {
                                IconButton(
                                    onClick = { viewModel.deleteBroadcast(notice.notificationId) },
                                    modifier = Modifier.testTag("delete_broadcast_button_${notice.notificationId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove broadcast",
                                        tint = Color.Red.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                        
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        
                        Text(
                            text = notice.message,
                            fontSize = 14.sp,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Student specific private comment submit tool
                        if (currentUser?.role == "student") {
                            Divider(modifier = Modifier.padding(vertical = 12.dp))
                            
                            var replyText by remember { mutableStateOf("") }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = replyText,
                                    onValueChange = { replyText = it },
                                    placeholder = { Text("Reply privately to Admin...") },
                                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reply_input_${notice.notificationId}"),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.background,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = {
                                        if (replyText.isNotBlank()) {
                                            viewModel.submitStudentReply(notice.notificationId, replyText)
                                            replyText = ""
                                        }
                                    },
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                                        .size(40.dp)
                                        .testTag("reply_submit_button_${notice.notificationId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = "Send Reply",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = "🔒 Replies go strictly to administrative dashboards. Other students can't view your queries.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. ATTENDANCE TAB SCREEN
// ==========================================
@Composable
fun AttendanceTabScreen(
    viewModel: DanceViewModel,
    currentUser: UserEntity?,
    students: List<UserEntity>,
    attendanceRecords: List<AttendanceEntity>,
    selectedDate: String
) {
    val context = LocalContext.current

    if (currentUser?.role == "admin") {
        var selectedBatch by remember { mutableStateOf("All Batches") }
        val batches = listOf("All Batches", "Kathak Classical", "Contemporary Intermediate", "Hip-Hop Elite")
        val filteredStudents = if (selectedBatch == "All Batches") students else students.filter { it.batch == selectedBatch }

        // ADMIN ROLL CALL PANEL
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📅 Take Student Roll Call",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Row(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Date: $selectedDate",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Simulation Date Switcher
                        Text(
                            text = "Switch Date (Database Simulator):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val dates = listOf("2026-05-27", "2026-05-28", "2026-05-29")
                            dates.forEach { d ->
                                FilterChip(
                                    selected = d == selectedDate,
                                    onClick = { viewModel.updateSelectedDate(d) },
                                    label = { Text(d) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column {
                    Text(
                        text = "🏷️ Filter Roll Call by Batch:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        batches.forEach { b ->
                            val count = if (b == "All Batches") students.size else students.count { it.batch == b }
                            FilterChip(
                                selected = b == selectedBatch,
                                onClick = { selectedBatch = b },
                                label = { Text("$b ($count)") },
                                modifier = Modifier.testTag("attendance_batch_chip_$b")
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Active Students (${filteredStudents.size} Shown)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            items(filteredStudents) { student ->
                val record = attendanceRecords.find { it.studentUid == student.uid }
                val isPresent = record?.isPresent ?: false
                val isRecorded = record != null

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isRecorded) {
                            if (isPresent) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = student.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${student.studentId} • Batch: ${student.batch}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Present Button
                            Button(
                                onClick = { viewModel.toggleAttendanceRecord(student.uid, true) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isRecorded && isPresent) Color(0xFF2E7D32) else Color.White,
                                    contentColor = if (isRecorded && isPresent) Color.White else Color(0xFF2E7D32)
                                ),
                                border = BorderStroke(1.dp, Color(0xFF2E7D32)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("attendance_present_${student.uid}")
                            ) {
                                Text("Present", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }

                            // Absent Button
                            Button(
                                onClick = { viewModel.toggleAttendanceRecord(student.uid, false) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isRecorded && !isPresent) Color(0xFFC62828) else Color.White,
                                    contentColor = if (isRecorded && !isPresent) Color.White else Color(0xFFC62828)
                                ),
                                border = BorderStroke(1.dp, Color(0xFFC62828)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("attendance_absent_${student.uid}")
                            ) {
                                Text("Absent", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    } else {
        // STUDENT PERSONAL TRANSPARENT RECORD
        val historyFlow = remember(currentUser) { viewModel.getStudentAttendanceHistory(currentUser?.uid ?: "") }
        val personalHistory by historyFlow.collectAsStateWithLifecycle(initialValue = emptyList())
        
        val totalRecordCount = personalHistory.size
        val presentCount = personalHistory.count { it.isPresent }
        val attendancePercent = if (totalRecordCount > 0) {
            (presentCount * 100) / totalRecordCount
        } else {
            100
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "📈 Personal Attendance Dashboard",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        // Beautiful dynamic canvas meter for attendance percentage
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(130.dp)) {
                            Canvas(modifier = Modifier.size(120.dp)) {
                                drawArc(
                                    color = Color(0xFFEEEEEE),
                                    startAngle = -220f,
                                    sweepAngle = 260f,
                                    useCenter = false,
                                    style = Stroke(width = 10.dp.toPx())
                                )
                                drawArc(
                                    color = if (attendancePercent >= 75) Color(0xFF2E7D32) else Color(0xFFE07A2F),
                                    startAngle = -220f,
                                    sweepAngle = (260f * attendancePercent) / 100,
                                    useCenter = false,
                                    style = Stroke(width = 12.dp.toPx())
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$attendancePercent%",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Total Presence",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "$presentCount Days", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF2E7D32))
                                Text(text = "Attended", fontSize = 11.sp, color = Color.Gray)
                            }
                            Divider(modifier = Modifier.height(30.dp).width(1.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "${totalRecordCount - presentCount} Days", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFC62828))
                                Text(text = "Missed", fontSize = 11.sp, color = Color.Gray)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    if (attendancePercent >= 75) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (attendancePercent >= 75) 
                                    "✓ You satisfy the 75% institute threshold requirement." 
                                else 
                                    "⚠ Warning: You are currently below 75% attendance.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (attendancePercent >= 75) Color(0xFF2E7D32) else Color(0xFFE65100)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "🗓️ Personal Attendance History Ledger",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            if (personalHistory.isEmpty()) {
                item {
                    Text(
                        text = "Your digital attendance record is clean. Check in with Admin next session.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else {
                items(personalHistory) { rec ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(14.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (rec.isPresent) Icons.Default.Check else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (rec.isPresent) Color(0xFF388E3C) else Color(0xFFD32F2F)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = rec.date,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (rec.isPresent) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (rec.isPresent) "PRESENT" else "ABSENT",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (rec.isPresent) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. FEES TAB SCREEN
// ==========================================
@Composable
fun FeesTabScreen(
    viewModel: DanceViewModel,
    currentUser: UserEntity?,
    students: List<UserEntity>
) {
    if (currentUser?.role == "admin") {
        var selectedBatch by remember { mutableStateOf("All Batches") }
        val batches = listOf("All Batches", "Kathak Classical", "Contemporary Intermediate", "Hip-Hop Elite")
        val filteredStudents = if (selectedBatch == "All Batches") students else students.filter { it.batch == selectedBatch }

        // ADMIN DIGITAL LEDGER
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "1st of Month Automated billing run",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Simulates the automated monthly scheduler. Click below to instantly set all active student records to 'Pending' invoice and broadcast the official Monthly tuition reminder.",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { viewModel.runAutomatedFeeNoticeRun() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_billing_run_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Process 1st of Month Invoice Run", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Column {
                    Text(
                        text = "🏷️ Filter Fees by Batch:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        batches.forEach { b ->
                            val count = if (b == "All Batches") students.size else students.count { it.batch == b }
                            FilterChip(
                                selected = b == selectedBatch,
                                onClick = { selectedBatch = b },
                                label = { Text("$b ($count)") },
                                modifier = Modifier.testTag("fees_batch_chip_$b")
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "💵 Academy Fee Ledger & Dues (${filteredStudents.size} Shown)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            items(filteredStudents) { student ->
                val isPaid = student.feeStatus == "Paid"
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = student.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "${student.studentId} • ${student.batch}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isPaid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = student.feeStatus.uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (isPaid) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                        }
                        
                        Divider(modifier = Modifier.padding(vertical = 10.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (!isPaid) {
                                Button(
                                    onClick = { viewModel.setStudentFeeStatus(student.uid, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .testTag("admin_set_paid_${student.uid}")
                                ) {
                                    Text("Mark Paid", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.setStudentFeeStatus(student.uid, false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .testTag("admin_set_pending_${student.uid}")
                                ) {
                                    Text("Mark Pending", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // STUDENT PAY FEES SECTION (WITHOUT QR AND UPI DEEP LINKING)
        val context = LocalContext.current
        val isPaid = currentUser?.feeStatus == "Paid"

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "💳 Current Monthly Fee Bill",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isPaid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Monthly Tuition Dues",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Amount: ₹2,500.00",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isPaid) Color(0xFF2E7D32) else Color(0xFFC62828),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (isPaid) "CLEARED" else "PENDING",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                            }
                        }

                        if (!isPaid) {
                            Spacer(modifier = Modifier.height(20.dp))
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Fee Payment Mode Info",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Direct Account & Counter Settlements Only",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Online UPI deep-links and app payments are disabled. Please make your monthly tuition payments of ₹2,500 in cash, check, or direct bank transfer directly to the institute counter, and Guruji will mark it Cleared on your dashboard.",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        } else {
                            // Paid Success message
                            Spacer(modifier = Modifier.height(16.dp))
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Cleared",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(Color(0xFFE8F5E9), CircleShape)
                                    .padding(12.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Fees Cleared for May 2026",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = Color(0xFF2E7D32)
                            )
                            Text(
                                text = "Your digital receipt is reconciled. Auto-notice resets on the 1st of next month.",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. PROFILES TAB SCREEN
// ==========================================
@Composable
fun ProfilesTabScreen(
    viewModel: DanceViewModel,
    currentUser: UserEntity?,
    students: List<UserEntity>
) {
    var sName by remember { mutableStateOf("") }
    var sBatch by remember { mutableStateOf("Kathak Classical") }
    var sPhone by remember { mutableStateOf("") }
    var sEmergency by remember { mutableStateOf("") }
    var sBlood by remember { mutableStateOf("B+") }
    var listSelectedBatch by remember { mutableStateOf("All Batches") }
    val batches = listOf("All Batches", "Kathak Classical", "Contemporary Intermediate", "Hip-Hop Elite")
    val filteredStudents = if (listSelectedBatch == "All Batches") students else students.filter { it.batch == listSelectedBatch }

    if (currentUser?.role == "admin") {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Register Student Profile Form (ADMIN ONLY)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "✍ Register New Student Profile",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        OutlinedTextField(
                            value = sName,
                            onValueChange = { sName = it },
                            label = { Text("Full Name") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_name_input"),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Batch Dropdown Selection simulated
                        Text(text = "Assign Dance style / Batch:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            val batches = listOf("Kathak Classical", "Contemporary Intermediate", "Hip-Hop Elite")
                            batches.forEach { b ->
                                FilterChip(
                                    selected = b == sBatch,
                                    onClick = { sBatch = b },
                                    label = { Text(b, fontSize = 11.sp) }
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = sPhone,
                            onValueChange = { sPhone = it },
                            label = { Text("Phone Number") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_phone_input"),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = sEmergency,
                                onValueChange = { sEmergency = it },
                                label = { Text("Emergency Phone") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("student_emergency_input"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = sBlood,
                                onValueChange = { sBlood = it },
                                label = { Text("Blood Group") },
                                modifier = Modifier
                                    .weight(0.5f)
                                    .testTag("student_blood_input"),
                                singleLine = true
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                if (sName.isNotBlank() && sPhone.isNotBlank()) {
                                    viewModel.addStudentProfile(sName, sBatch, sPhone, sEmergency, sBlood)
                                    sName = ""
                                    sPhone = ""
                                    sEmergency = ""
                                    sBlood = "B+"
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_register_student_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enrol & Create Profile", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Column {
                    Text(
                        text = "👥 Active Academy Logins Listing (${filteredStudents.size} Shown)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = "🏷️ Filter Profiles by Batch:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        batches.forEach { b ->
                            val count = if (b == "All Batches") students.size else students.count { it.batch == b }
                            FilterChip(
                                selected = b == listSelectedBatch,
                                onClick = { listSelectedBatch = b },
                                label = { Text("$b ($count)") },
                                modifier = Modifier.testTag("profiles_batch_chip_$b")
                            )
                        }
                    }
                }
            }

            items(filteredStudents) { student ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = student.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "ID: ${student.studentId} • Status: ${student.status.uppercase()}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                onClick = { viewModel.deleteStudentProfile(student.uid) },
                                modifier = Modifier.testTag("admin_deregister_${student.uid}")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Deregister", tint = Color.Red.copy(alpha = 0.8f))
                            }
                        }
                        Divider(modifier = Modifier.padding(vertical = 10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Batch Style:", fontSize = 10.sp, color = Color.Gray)
                                Text(student.batch, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Joining Date:", fontSize = 10.sp, color = Color.Gray)
                                Text(formatJoinDate(student.joiningDate), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Phone No:", fontSize = 10.sp, color = Color.Gray)
                                Text(student.phone, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Emergency/Blood:", fontSize = 10.sp, color = Color.Gray)
                                Text("${student.emergencyContact} (${student.bloodGroup})", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    } else {
        // STUDENT PERSONAL PROFILE IS READ ONLY / COMPLETELY LOCKED
        val joinLabel = remember(currentUser) { formatJoinDate(currentUser?.joiningDate ?: System.currentTimeMillis()) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            .size(72.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (currentUser?.name?.take(1) ?: "S"),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = (currentUser?.name ?: "Student Name"),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Unique ID: ${currentUser?.studentId}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Batch: ${currentUser?.batch}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    
                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileLockedFieldRow("Joining Date", joinLabel)
                        ProfileLockedFieldRow("Registered Phone", (currentUser?.phone ?: ""))
                        ProfileLockedFieldRow("Emergency Contact", (currentUser?.emergencyContact ?: ""))
                        ProfileLockedFieldRow("Verified Blood Group", (currentUser?.bloodGroup ?: ""))
                        ProfileLockedFieldRow("Admission Status", (currentUser?.status?.uppercase() ?: ""))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFF3E0), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFE65100), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LOCKED PROFILE POLICY: The data provided on this app (attendance, profiles, fee logs) is controlled solely by the management. Students are prohibited from attempting to alter or forge any digital records on this platform.",
                                fontSize = 10.sp,
                                color = Color(0xFFE65100),
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileLockedFieldRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

// ==========================================
// 5. TERMS TAB SCREEN
// ==========================================
@Composable
fun TermsTabScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // visual centerpiece header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(90.dp)) {
                        val stroke = 2.dp.toPx()
                        drawCircle(color = Color(0xFF6750A4), radius = size.minDimension / 2, style = Stroke(width = stroke))
                        drawCircle(color = Color(0xFF6750A4).copy(alpha = 0.1f), radius = size.minDimension / 2 - 10f)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ॐ", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                        Text("DHRONA", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                }

                Text(
                    text = "DHRONA INSTITUTE OF DANCE - TERMS AND CONDITIONS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )

                // The specified contract text loaded verbatim
                val termsText = """
1. Admission & Fee Policy: Fees must be paid in full by the 5th of every calendar month. Failure to clear dues may result in a suspension of classes. Fees once paid are strictly non-refundable and non-transferable.

2. Attendance & Punctuality: Students are expected to maintain at least 75% attendance. Please notify the institute in advance via the app if you will be absent.

3. Code of Conduct: Students must maintain discipline, respect instructors, and take care of institute property. Regular uniform or designated dance attire must be worn during sessions.

4. App Usage: The data provided on this app (attendance, profiles, fee logs) is controlled solely by the management. Students are prohibited from attempting to alter or forge any digital records on this platform.

5. Liability: Dhrona Institute of Dance is not liable for any physical injuries sustained during practice sessions or events.
                """.trimIndent()

                Text(
                    text = termsText,
                    fontSize = 12.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Justify
                )
                
                Divider(modifier = Modifier.padding(vertical = 16.dp))
                
                Text(
                    text = "Administrative Office • Acharya Dhrona Block • Bengaluru, India\nVerified App Version 1.0.0 (SHA-🔒 Verified Ledger)",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// Helper formatting functions
fun formatEpoch(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
    return formatter.format(Date(millis))
}

fun formatJoinDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.US)
    return formatter.format(Date(millis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthenticationScreen(viewModel: DanceViewModel, allUsers: List<UserEntity>) {
    var mode by remember { mutableStateOf("login") } // "login", "register", "forgot"
    
    // Login States
    var loginId by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    
    // Register States
    var regName by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regRole by remember { mutableStateOf("student") } // "admin", "student"
    var regBatch by remember { mutableStateOf("Kathak Classical") } // For student registration
    var regSecurityQuestion by remember { mutableStateOf("What is your favorite dance style?") }
    var regSecurityAnswer by remember { mutableStateOf("") }
    
    // Forgot Password States
    var forgotId by remember { mutableStateOf("") }
    var forgotAnswer by remember { mutableStateOf("") }
    var verifiedUserForReset by remember { mutableStateOf<UserEntity?>(null) }
    var newPassword by remember { mutableStateOf("") }

    val batchList = listOf("Kathak Classical", "Contemporary Intermediate", "Hip-Hop Elite")
    val securityQuestions = listOf(
        "What is your favorite dance style?",
        "What is the first name of your dance guru?",
        "In which city did you start learning dance?",
        "What is your childhood nickname?"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Academy Logo Graphic representation
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(90.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Face, // Visual representation representing expressiveness/dance
                    contentDescription = "Dhrona Dance",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Dhrona Institute of Dance",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Where expression meets precision",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    when (mode) {
                        "login" -> {
                            Text(
                                text = "🔑 Login to Portal",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            
                            OutlinedTextField(
                                value = loginId,
                                onValueChange = { loginId = it },
                                label = { Text("ID, Name, or Phone Number") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_id_field"),
                                singleLine = true
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            OutlinedTextField(
                                value = loginPassword,
                                onValueChange = { loginPassword = it },
                                label = { Text("Password") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_password_field"),
                                singleLine = true
                            )
                            
                            Spacer(modifier = Modifier.height(20.dp))
                            
                            Button(
                                onClick = { viewModel.login(loginId, loginPassword) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("login_submit_button")
                            ) {
                                Text("Log In Now", fontWeight = FontWeight.Bold)
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { mode = "forgot" },
                                    modifier = Modifier.testTag("forgot_password_link")
                                ) {
                                    Text("Forgot Password?", fontSize = 12.sp)
                                }
                                
                                TextButton(
                                    onClick = { mode = "register" },
                                    modifier = Modifier.testTag("go_to_register_link")
                                ) {
                                    Text("Register Student", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        
                        "register" -> {
                            Text(
                                text = "📝 Register New Account",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            
                            OutlinedTextField(
                                value = regName,
                                onValueChange = { regName = it },
                                label = { Text("Full Name") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_name_field"),
                                singleLine = true
                            )
                            
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            OutlinedTextField(
                                value = regPhone,
                                onValueChange = { regPhone = it },
                                label = { Text("Phone Number") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_phone_field"),
                                singleLine = true
                            )
                            
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            OutlinedTextField(
                                value = regPassword,
                                onValueChange = { regPassword = it },
                                label = { Text("Choose Password") },
                                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_password_field"),
                                singleLine = true
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Role Type Dropdown Simulation
                            Text(
                                text = "Select Portal Privilege Level:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FilterChip(
                                    selected = regRole == "student",
                                    onClick = { regRole = "student" },
                                    label = { Text("STUDENT ACCESS") },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = regRole == "admin",
                                    onClick = { regRole = "admin" },
                                    label = { Text("ADMIN OWNER") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            
                            if (regRole == "student") {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Assign Dance style / Batch:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    batchList.forEach { b ->
                                        FilterChip(
                                            selected = b == regBatch,
                                            onClick = { regBatch = b },
                                            label = { Text(b, fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Text(
                                text = "Configure Password Reset Guard:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            // Simple horizontal security question selection
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                securityQuestions.forEach { q ->
                                    FilterChip(
                                        selected = q == regSecurityQuestion,
                                        onClick = { regSecurityQuestion = q },
                                        label = { Text(q, fontSize = 10.sp) }
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = regSecurityAnswer,
                                onValueChange = { regSecurityAnswer = it },
                                label = { Text("Security Question Answer") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_security_answer_field"),
                                singleLine = true
                            )
                            
                            Spacer(modifier = Modifier.height(20.dp))
                            
                            Button(
                                onClick = {
                                    val finalBatch = if (regRole == "admin") "In-charge / Owner" else regBatch
                                    val success = viewModel.register(
                                        name = regName,
                                        role = regRole,
                                        batch = finalBatch,
                                        phone = regPhone,
                                        passwordEntered = regPassword,
                                        securityQ = regSecurityQuestion,
                                        securityA = regSecurityAnswer
                                    )
                                    if (success) {
                                        mode = "login"
                                        regName = ""
                                        regPhone = ""
                                        regPassword = ""
                                        regSecurityAnswer = ""
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("register_submit_button")
                            ) {
                                Text("Register & Log In", fontWeight = FontWeight.Bold)
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            TextButton(
                                onClick = { mode = "login" },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("back_to_login_link")
                            ) {
                                Text("Already have an account? Log In", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        
                        "forgot" -> {
                            Text(
                                text = "🛡️ Password Security Guard",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            
                            if (verifiedUserForReset == null) {
                                Text(
                                    text = "Enter your ID/Phone to view your security challenge:",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                
                                OutlinedTextField(
                                    value = forgotId,
                                    onValueChange = { forgotId = it },
                                    label = { Text("Student ID or Phone") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("forgot_id_field"),
                                    singleLine = true
                                )
                                
                                val matchingUser = allUsers.find { 
                                    it.studentId.trim().equals(forgotId.trim(), ignoreCase = true) || 
                                    it.phone.replace(" ", "").contains(forgotId.trim())
                                }
                                
                                if (matchingUser != null) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Challenge Question:",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = matchingUser.securityQuestion,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                    
                                    OutlinedTextField(
                                        value = forgotAnswer,
                                        onValueChange = { forgotAnswer = it },
                                        label = { Text("Your Answer") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("forgot_answer_field"),
                                        singleLine = true
                                    )
                                    
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    Button(
                                        onClick = {
                                            val verified = viewModel.verifyPasswordReset(forgotId, forgotAnswer)
                                            if (verified != null) {
                                                verifiedUserForReset = verified
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("verify_challenge_button")
                                    ) {
                                        Text("Verify Challenge", fontWeight = FontWeight.Bold)
                                    }
                                } else if (forgotId.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Searching for account...",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                            } else {
                                // Challenge verified! Now lets allow changing password
                                Text(
                                    text = "Successfully Verified challenge for ${verifiedUserForReset!!.name}. Please choose your new password:",
                                    fontSize = 13.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                                
                                OutlinedTextField(
                                    value = newPassword,
                                    onValueChange = { newPassword = it },
                                    label = { Text("New Security Password") },
                                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("forgot_new_password_field"),
                                    singleLine = true
                                )
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Button(
                                    onClick = {
                                        viewModel.updatePasswordForUser(verifiedUserForReset!!.uid, newPassword)
                                        mode = "login"
                                        verifiedUserForReset = null
                                        forgotId = ""
                                        forgotAnswer = ""
                                        newPassword = ""
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("submit_new_password_button")
                                ) {
                                    Text("Reset & Save Password", fontWeight = FontWeight.Bold)
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            TextButton(
                                onClick = {
                                    mode = "login"
                                    verifiedUserForReset = null
                                    forgotId = ""
                                    forgotAnswer = ""
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cancel_forgot_link")
                            ) {
                                Text("Cancel & Return to Login", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

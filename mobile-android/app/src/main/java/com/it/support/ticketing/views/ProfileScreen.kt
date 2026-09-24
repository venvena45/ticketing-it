package com.it.support.ticketing.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.it.support.ticketing.components.*
import com.it.support.ticketing.theme.*
import com.it.support.ticketing.viewmodels.TicketViewModel
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    viewModel: TicketViewModel,
    onNavigateToDashboard: () -> Unit,
    onNavigateToCreate: () -> Unit,
    onNavigateToTickets: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onLogout: () -> Unit,
    onEmergencyCall: () -> Unit = {}
) {
    val user by viewModel.currentUser.collectAsState()
    val tickets by viewModel.tickets.collectAsState()
    var showLogoutModal by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            viewModel.loadUserProfile()
            viewModel.loadTickets()
        }
    }

    val initials = remember(user.name) {
        val parts = user.name.trim().split(" ").filter { it.isNotEmpty() }
        if (parts.size >= 2) {
            "${parts[0].first()}${parts[1].first()}".uppercase()
        } else if (parts.size == 1) {
            parts[0].take(2).uppercase()
        } else {
            "U"
        }
    }

    Scaffold(
        topBar = {
            MedITTopBar(
                title = "Profil Pengguna",
                onNotificationClick = onNavigateToNotifications
            )
        },
        bottomBar = {
            MedITBottomNavigation(
                currentRoute = "profile",
                onNavigate = { route ->
                    when (route) {
                        "dashboard" -> onNavigateToDashboard()
                        "create" -> onNavigateToCreate()
                        "tickets" -> onNavigateToTickets()
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Surface)
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 32.dp)
        ) {
            // 1. Profil Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Avatar with online status
                            Box(modifier = Modifier.size(68.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(SecondaryFixed),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        color = OnSecondaryFixed,
                                        style = Typography.headlineMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Active green badge
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(PriorityLow)
                                        .border(2.dp, SurfaceContainerLowest, CircleShape)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Verified, contentDescription = "Verified", tint = PriorityLow, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "Akun Aktif Database",
                                        style = Typography.labelSmall,
                                        color = PriorityLow,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                                Text(
                                    text = user.name.ifEmpty { "Pengguna" },
                                    style = Typography.titleLarge,
                                    color = OnSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = user.role,
                                    style = Typography.bodySmall,
                                    color = SecondaryBlue,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Workplace & Contacts Detail Box
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceContainerLow)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Apartment, contentDescription = "Hospital", tint = SecondaryBlue, modifier = Modifier.size(16.dp))
                                Text(text = user.division ?: "Instalasi Rumah Sakit", style = Typography.bodySmall, color = OnSurface)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Mail, contentDescription = "Email", tint = SecondaryBlue, modifier = Modifier.size(16.dp))
                                Text(text = user.email.ifEmpty { "email@ticketing.com" }, style = Typography.bodySmall, color = OnSurface)
                            }
                        }
                    }
                }
            }

            // 2. Metric Statistics Grid (3 items)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricStatCard(
                        value = "${tickets.size}",
                        label = "Total Laporan",
                        icon = Icons.Default.ReceiptLong,
                        iconBg = SurfaceContainerHigh,
                        iconColor = SecondaryBlue,
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        value = "${tickets.count { it.status == "RESOLVED" || it.status == "CLOSED" }}",
                        label = "Tiket Selesai",
                        icon = Icons.Default.TaskAlt,
                        iconBg = PriorityLowContainer,
                        iconColor = PriorityLow,
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        value = "100%",
                        label = "Kepatuhan SLA",
                        icon = Icons.Default.Star,
                        iconBg = PriorityHighContainer,
                        iconColor = PriorityHigh,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Account Settings Menu Group
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PENGATURAN AKUN & AKSES",
                        style = Typography.labelSmall,
                        color = OnSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column {
                            MenuItemRow(
                                icon = Icons.Default.Badge,
                                title = "Informasi Biodata",
                                subtitle = "${user.name} (${user.role})",
                                onClick = { }
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = SurfaceContainerLow)
                            MenuItemRow(
                                icon = Icons.Default.HistoryToggleOff,
                                title = "Riwayat Tiket Saya",
                                subtitle = "Daftar ${tickets.size} tiket terlapor",
                                onClick = onNavigateToTickets
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = SurfaceContainerLow)
                            MenuItemRow(
                                icon = Icons.Default.SupportAgent,
                                title = "Helpdesk IT / Hotline 24 Jam",
                                subtitle = "Ext. 104 / WhatsApp IT Jaga",
                                isEmergency = true,
                                onClick = onEmergencyCall
                            )
                        }
                    }
                }
            }

            // 4. Logout Action & Version Info
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = { showLogoutModal = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = "Logout", tint = OnError, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Keluar dari Akun (Logout)",
                                style = Typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnError
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = "Version", tint = SecondaryBlue, modifier = Modifier.size(14.dp))
                            Text(
                                text = "MedIT Mobile v1.0 (Real Database)",
                                style = Typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = OnSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Logout Confirmation Dialog
    if (showLogoutModal) {
        AlertDialog(
            onDismissRequest = { showLogoutModal = false },
            title = {
                Text(
                    text = "Konfirmasi Keluar Akun?",
                    style = Typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Sesi akun Anda akan diakhiri. Anda perlu login kembali menggunakan kredensial terdaftar.",
                    style = Typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutModal = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Ya, Keluar Akun", color = OnError)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLogoutModal = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun MetricStatCard(
    value: String,
    label: String,
    icon: ImageVector,
    iconBg: Color,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = iconColor, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = Typography.headlineSmall, color = OnSurface, fontWeight = FontWeight.Bold)
            Text(text = label, style = Typography.labelSmall, color = OnSurfaceVariant, fontSize = 9.sp)
        }
    }
}

@Composable
private fun MenuItemRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingBadge: String = "",
    isEmergency: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isEmergency) ErrorContainer else SurfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = title,
                    tint = if (isEmergency) ErrorRed else SecondaryBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = Typography.labelLarge,
                    color = if (isEmergency) ErrorRed else OnSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = Typography.bodySmall,
                    color = if (isEmergency) ErrorRed else OnSurfaceVariant,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (trailingBadge.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9999.dp))
                        .background(SurfaceContainerHigh)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(text = trailingBadge, style = Typography.labelSmall, color = SecondaryBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = "Arrow", tint = OnSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

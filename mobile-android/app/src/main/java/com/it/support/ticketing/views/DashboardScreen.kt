package com.it.support.ticketing.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.it.support.ticketing.components.*
import com.it.support.ticketing.models.KPIStat
import com.it.support.ticketing.models.Ticket
import com.it.support.ticketing.theme.*
import com.it.support.ticketing.viewmodels.TicketViewModel
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    viewModel: TicketViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToTickets: () -> Unit,
    onNavigateToDetail: (Ticket) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onEmergencyCall: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.loadTickets()
        viewModel.loadUserProfile()
    }

    val user by viewModel.currentUser.collectAsState()
    val tickets by viewModel.tickets.collectAsState()
    val kpis by viewModel.kpis.collectAsState()

    val activeTickets = tickets.filter { it.status == "IN_PROGRESS" || it.status == "WAITING_USER" || it.status == "OPEN" || it.status == "ASSIGNED" }
    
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
                title = "Dashboard MedIT",
                onNotificationClick = onNavigateToNotifications,
                onProfileClick = onNavigateToProfile,
                onSearchClick = onNavigateToTickets
            )
        },
        bottomBar = {
            MedITBottomNavigation(
                currentRoute = "dashboard",
                onNavigate = { route ->
                    when (route) {
                        "create" -> onNavigateToCreate()
                        "tickets" -> onNavigateToTickets()
                        "profile" -> onNavigateToProfile()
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
            contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)
        ) {
            // 1. Greeting & Clinical Unit Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                // User avatar with online dot
                                Box(modifier = Modifier.size(46.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(SecondaryFixed),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = initials,
                                            color = OnSecondaryFixed,
                                            style = Typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(SecondaryBlue)
                                            .border(2.dp, SurfaceContainerLowest, CircleShape)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.VerifiedUser,
                                            contentDescription = "Verified",
                                            tint = SecondaryBlue,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "AKUN ${user.role.uppercase()} AKTIF",
                                            style = Typography.labelSmall,
                                            fontSize = 9.sp,
                                            color = SecondaryBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "Selamat Datang, ${user.name.ifEmpty { "Pengguna" }}",
                                        style = Typography.headlineSmall,
                                        color = OnSurface,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${user.division ?: "Instalasi Rumah Sakit"} • RS Condong Catur",
                                        style = Typography.bodySmall,
                                        color = OnSurfaceVariant,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                            }

                            // Sync button
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainer)
                                    .clickable {
                                        scope.launch {
                                            viewModel.loadTickets()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Sync,
                                    contentDescription = "Sync",
                                    tint = OnSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Emergency Hotline Banner inside card
                        EmergencyHotlineBanner(onCallClick = onEmergencyCall)
                    }
                }
            }

            // 2. Dynamic KPI Metric Summary Cards from Database
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (kpis.size >= 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KpiCard(
                                title = kpis[0].title,
                                value = kpis[0].value,
                                subtitle = kpis[0].subtitle,
                                icon = Icons.Default.PendingActions,
                                valueColor = SecondaryBlue,
                                iconBg = SecondaryFixed,
                                iconColor = OnSecondaryFixed,
                                modifier = Modifier.weight(1f)
                            )
                            KpiCard(
                                title = kpis[1].title,
                                value = kpis[1].value,
                                subtitle = kpis[1].subtitle,
                                icon = Icons.Default.Engineering,
                                valueColor = PrimaryNavy,
                                iconBg = PrimaryFixed,
                                iconColor = OnPrimaryFixed,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KpiCard(
                                title = kpis[2].title,
                                value = kpis[2].value,
                                subtitle = kpis[2].subtitle,
                                icon = Icons.Default.TaskAlt,
                                valueColor = TertiaryContainer,
                                iconBg = TertiaryFixed,
                                iconColor = OnTertiaryFixed,
                                modifier = Modifier.weight(1f)
                            )
                            KpiCard(
                                title = kpis[3].title,
                                value = kpis[3].value,
                                subtitle = kpis[3].subtitle,
                                icon = Icons.Default.ReceiptLong,
                                valueColor = OnSurface,
                                iconBg = SurfaceContainerHighest,
                                iconColor = OnSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Primary Quick Action Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(PrimaryContainer)
                        .shadow(4.dp, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.SupportAgent, contentDescription = "Support", tint = OnPrimary, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "IT Helpdesk Standby 24/7",
                                    style = Typography.labelSmall,
                                    color = OnPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Text(
                            text = "Ada Kendala Teknis atau Perangkat?",
                            style = Typography.headlineSmall,
                            color = OnPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Laporkan gangguan SIMRS, Printer, Jaringan, atau Hardware langsung ke tim IT RS Condong Catur.",
                            style = Typography.bodySmall,
                            color = SurfaceContainerHighest,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = onNavigateToCreate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.AddCircle, contentDescription = "Create", modifier = Modifier.size(20.dp))
                                Text(
                                    text = "+ Buat Laporan Tiket Baru",
                                    style = Typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 4. Quick Category Shortcut Bubbles
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kategori Gangguan Cepat",
                            style = Typography.titleMedium,
                            color = OnSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Semua Layanan",
                            style = Typography.labelSmall,
                            color = SecondaryBlue,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { onNavigateToCreate() }
                        )
                    }

                    val categories = listOf(
                        Triple("SIMRS & Bridging", Icons.Default.MedicalServices, SecondaryBlue),
                        Triple("Jaringan / WiFi", Icons.Default.Wifi, PrimaryNavy),
                        Triple("Printer Farmasi", Icons.Default.Print, TertiaryContainer),
                        Triple("PC & Hardware", Icons.Default.DesktopWindows, SecondaryBlue),
                        Triple("CCTV Bangsal", Icons.Default.Videocam, OnSurfaceVariant),
                        Triple("Email Dinas", Icons.Default.Mail, OnSurfaceVariant)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        categories.forEach { (name, icon, color) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(72.dp)
                                    .clickable { onNavigateToCreate() }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceContainerLow),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = name, tint = color, modifier = Modifier.size(24.dp))
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = name,
                                    style = Typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = OnSurface,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    maxLines = 2,
                                    lineHeight = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // 5. Ongoing Active Tickets Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Tiket Berjalan Terkini",
                            style = Typography.titleMedium,
                            color = OnSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(SecondaryFixed),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${activeTickets.size}",
                                color = OnSecondaryFixed,
                                style = Typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "Lihat Semua",
                        style = Typography.labelSmall,
                        color = SecondaryBlue,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onNavigateToTickets() }
                    )
                }
            }

            if (activeTickets.isEmpty()) {
                item {
                    Text(
                        text = "Tidak ada tiket aktif yang perlu penanganan saat ini.",
                        style = Typography.bodySmall,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(activeTickets) { ticket ->
                    TicketDashboardCard(
                        ticket = ticket,
                        onClick = { onNavigateToDetail(ticket) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    valueColor: Color,
    iconBg: Color,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = Typography.labelMedium,
                    color = OnSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                )
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(15.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = value,
                    style = Typography.headlineLarge,
                    color = valueColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = Typography.labelSmall,
                    color = OnSurfaceVariant,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun TicketDashboardCard(
    ticket: Ticket,
    onClick: () -> Unit
) {
    val railColor = when (ticket.priority) {
        "CRITICAL" -> PriorityCritical
        "HIGH" -> SecondaryContainer
        "MEDIUM" -> SurfaceTint
        else -> OutlineVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(railColor)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = ticket.code,
                            style = Typography.labelSmall,
                            color = OnSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "•",
                            style = Typography.labelSmall,
                            color = Outline
                        )
                        Text(
                            text = ticket.reporterTime,
                            style = Typography.bodySmall,
                            color = OnSurfaceVariant,
                            fontSize = 10.sp
                        )
                    }

                    PriorityBadge(priority = ticket.priority)
                }

                Text(
                    text = ticket.title,
                    style = Typography.titleMedium,
                    color = OnSurface,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 18.sp
                )

                if (ticket.slaDue.isNotEmpty()) {
                    SlaCountdownBox(
                        remainingTime = ticket.slaDue,
                        deadlineTime = ticket.slaDeadline,
                        slaType = ticket.slaHours,
                        isCritical = ticket.priority == "CRITICAL"
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (ticket.technicianName.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(SecondaryFixed),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ticket.technicianAvatar.ifEmpty { "IT" },
                                    color = OnSecondaryFixed,
                                    style = Typography.labelSmall,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(
                                    text = ticket.technicianName,
                                    style = Typography.labelSmall,
                                    color = OnSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = ticket.technicianRole,
                                    style = Typography.bodySmall,
                                    color = OnSurfaceVariant,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Menunggu Disposisi",
                            style = Typography.bodySmall,
                            color = OnSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }

                    StatusBadge(status = ticket.status)
                }
            }
        }
    }
}

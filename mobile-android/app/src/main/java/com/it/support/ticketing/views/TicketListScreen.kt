package com.it.support.ticketing.views

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.it.support.ticketing.components.*
import com.it.support.ticketing.models.Ticket
import com.it.support.ticketing.theme.*
import com.it.support.ticketing.viewmodels.TicketViewModel

@Composable
fun TicketListScreen(
    viewModel: TicketViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToDetail: (Ticket) -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit
) {
    LaunchedEffect(Unit) {
        viewModel.loadTickets()
    }

    val tickets by viewModel.tickets.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    var searchInput by remember { mutableStateOf("") }

    val filterOptions = listOf(
        "SEMUA" to "Semua (${tickets.size})",
        "OPEN" to "Open",
        "IN_PROGRESS" to "In Progress",
        "WAITING_USER" to "Waiting",
        "RESOLVED" to "Resolved",
        "CLOSED" to "Closed"
    )

    val filteredTickets = tickets.filter { ticket ->
        val matchesFilter = when (selectedFilter) {
            "SEMUA" -> true
            else -> ticket.status.equals(selectedFilter, ignoreCase = true)
        }
        val matchesSearch = searchInput.isEmpty() ||
                ticket.title.contains(searchInput, ignoreCase = true) ||
                ticket.code.contains(searchInput, ignoreCase = true) ||
                ticket.department.contains(searchInput, ignoreCase = true) ||
                ticket.technicianName.contains(searchInput, ignoreCase = true)
        matchesFilter && matchesSearch
    }

    Scaffold(
        topBar = {
            MedITTopBar(
                title = "Daftar Tiket",
                onNotificationClick = onNavigateToNotifications,
                onProfileClick = onNavigateToProfile
            )
        },
        bottomBar = {
            MedITBottomNavigation(
                currentRoute = "tickets",
                onNavigate = { route ->
                    when (route) {
                        "dashboard" -> onNavigateToDashboard()
                        "create" -> onNavigateToCreate()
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)
        ) {
            // 1. Search & Filter Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchInput,
                        onValueChange = { searchInput = it },
                        placeholder = { Text("Cari tiket, keluhan, teknisi...", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Cari", tint = Outline, modifier = Modifier.size(20.dp))
                        },
                        trailingIcon = {
                            if (searchInput.isNotEmpty()) {
                                IconButton(onClick = { searchInput = "" }) {
                                    Icon(Icons.Default.Cancel, contentDescription = "Hapus", tint = Outline, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = SurfaceContainerLowest,
                            focusedContainerColor = SurfaceContainerLowest,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = SecondaryBlue
                        ),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    // Filter Action Trigger
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceContainerLowest)
                            .clickable { }
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Tune,
                            contentDescription = "Filter",
                            tint = SecondaryBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 2.dp, y = (-2).dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(SecondaryBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "2",
                                color = OnSecondary,
                                style = Typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 2. Horizontal Scrollable Status Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filterOptions.forEach { (key, label) ->
                        val isSelected = selectedFilter == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(if (isSelected) PrimaryNavy else SurfaceContainerLow)
                                .clickable { viewModel.setFilter(key) }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isSelected && key == "IN_PROGRESS") {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(TertiaryFixed)
                                    )
                                }
                                Text(
                                    text = label,
                                    style = Typography.labelSmall,
                                    color = if (isSelected) OnPrimary else OnSurfaceVariant,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // 3. SLA Pulse / Overview Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PrimaryContainer)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.PriorityHigh,
                                contentDescription = "Alert",
                                tint = TertiaryFixed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "TANGGAP DARURAT IT",
                                style = Typography.labelSmall,
                                color = SurfaceContainerHighest,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "1 Tiket Kritis Membutuhkan Penanganan Segera",
                                style = Typography.titleMedium,
                                color = OnPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 4. Ticket List Items
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (tickets.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Inbox, contentDescription = "No tickets", tint = Outline, modifier = Modifier.size(48.dp))
                        Text("Tidak ada tiket", style = Typography.bodyLarge, color = Outline)
                    }
                }
            } else {
                items(filteredTickets) { ticket ->
                    TicketFeedCard(
                        ticket = ticket,
                        onClick = { onNavigateToDetail(ticket) }
                    )
                }
            }

            // 5. End of list state
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.DoneAll,
                        contentDescription = "Done",
                        tint = Outline,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Menampilkan ${filteredTickets.size} dari ${tickets.size} tiket terlapor",
                        style = Typography.bodySmall,
                        color = Outline,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Muat Lebih Banyak",
                        style = Typography.labelSmall,
                        color = SecondaryBlue,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clickable { }
                    )
                }
            }
        }
    }
}

@Composable
private fun TicketFeedCard(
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
            // Left color rail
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
                // Header Row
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
                            color = Outline,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = "•", color = Outline)
                        PriorityBadge(priority = ticket.priority)
                    }

                    StatusBadge(status = ticket.status)
                }

                // Title
                Text(
                    text = ticket.title,
                    style = Typography.titleMedium,
                    color = OnSurface,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 18.sp
                )

                // Category & Location Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SurfaceContainerLow)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Dataset, contentDescription = "Category", tint = SecondaryBlue, modifier = Modifier.size(12.dp))
                            Text(text = ticket.category, style = Typography.bodySmall, fontSize = 10.sp, color = OnSurfaceVariant)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SurfaceContainerLow)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.MeetingRoom, contentDescription = "Location", tint = Outline, modifier = Modifier.size(12.dp))
                            Text(text = ticket.department, style = Typography.bodySmall, fontSize = 10.sp, color = OnSurfaceVariant, maxLines = 1)
                        }
                    }
                }

                // SLA countdown strip if Critical/Active
                if (ticket.priority == "CRITICAL" && ticket.slaDue.isNotEmpty()) {
                    SlaCountdownBox(
                        remainingTime = ticket.slaDue,
                        deadlineTime = ticket.slaDeadline,
                        slaType = ticket.slaHours,
                        isCritical = true
                    )
                }

                // Technician prompt note if Waiting User
                if (ticket.technicianNote.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceContainerLow)
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Quickreply, contentDescription = "Note", tint = SecondaryBlue, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Catatan Teknisi: \"${ticket.technicianNote}\"",
                                style = Typography.bodySmall,
                                fontSize = 11.sp,
                                color = OnSurfaceVariant,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }

                // Footer Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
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
                                    fontWeight = FontWeight.Bold,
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

                    if (ticket.unreadComments > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.ChatBubble, contentDescription = "Chat", tint = SecondaryBlue, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${ticket.unreadComments} Baru",
                                color = SecondaryBlue,
                                style = Typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    } else if (ticket.rating > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            repeat(ticket.rating) {
                                Icon(Icons.Default.Star, contentDescription = "Star", tint = PriorityHigh, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

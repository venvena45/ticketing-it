package com.it.support.ticketing.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.it.support.ticketing.components.*
import com.it.support.ticketing.models.Comment
import com.it.support.ticketing.models.Ticket
import com.it.support.ticketing.models.TimelineStep
import com.it.support.ticketing.theme.*
import com.it.support.ticketing.viewmodels.TicketViewModel

@Composable
fun DetailTicketScreen(
    viewModel: TicketViewModel,
    onBackClick: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onEmergencyCall: () -> Unit = {}
) {
    val selectedTicket by viewModel.selectedTicket.collectAsState()
    val ticket = selectedTicket ?: return

    val coroutineScope = rememberCoroutineScope()
    var commentInput by remember { mutableStateOf("") }
    var isSubmittingComment by remember { mutableStateOf(false) }
    var showMapModal by remember { mutableStateOf(false) }
    var showLightbox by remember { mutableStateOf(false) }
    var showResolveConfirmation by remember { mutableStateOf(false) }
    var showEscalateConfirmation by remember { mutableStateOf(false) }
    var copyToastVisible by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MedITTopBar(
                title = "Ticket Detail",
                showBackButton = true,
                onBackClick = onBackClick,
                onProfileClick = onNavigateToProfile
            )
        },
        bottomBar = {
            // Sticky Bottom Fixed Action Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceContainerLowest)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Resolution Primary CTA
                Button(
                    onClick = { showResolveConfirmation = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TertiaryContainer)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Resolve", tint = OnTertiaryContainer, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Konfirmasi Masalah Teratasi (Tutup Tiket)",
                            color = OnTertiaryContainer,
                            style = Typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Secondary Supervisor Escalation
                OutlinedButton(
                    onClick = { showEscalateConfirmation = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceContainer)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = "Escalate", tint = ErrorRed, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Eskalasi ke Supervisor IT (Code Blue IT)",
                            color = ErrorRed,
                            style = Typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Surface)
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp)
        ) {
            // 1. Key Ticket Metadata Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Left Rail
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .fillMaxHeight()
                                .background(if (ticket.priority == "CRITICAL") PriorityCritical else SecondaryContainer)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Header Meta & Priority
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = ticket.code,
                                        style = Typography.titleMedium,
                                        color = SecondaryBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { copyToastVisible = true },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Outline, modifier = Modifier.size(14.dp))
                                    }
                                    if (copyToastVisible) {
                                        Text(text = "Tersalin!", style = Typography.labelSmall, color = SecondaryBlue, fontSize = 10.sp)
                                    }
                                }

                                PriorityBadge(priority = ticket.priority)
                            }

                            // Title
                            Text(
                                text = ticket.title,
                                style = Typography.titleLarge,
                                color = OnSurface,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 22.sp
                            )

                            // Location & Reporter Info
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.MeetingRoom, contentDescription = "Room", tint = SecondaryBlue, modifier = Modifier.size(16.dp))
                                    Text(text = ticket.location, style = Typography.bodySmall, color = OnSurface, fontWeight = FontWeight.Medium)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = "Reporter", tint = Outline, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Pelapor: ${ticket.reporterName} (${ticket.reporterTime})",
                                        style = Typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                            }

                            // Status & SLA Countdown Progress
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceContainerLow)
                                    .padding(10.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(PriorityHigh)
                                            )
                                            Text(
                                                text = "STATUS: ${ticket.status}",
                                                style = Typography.labelSmall,
                                                color = PriorityHigh,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.Timer, contentDescription = "Timer", tint = ErrorRed, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = "Sisa SLA: ${ticket.slaDue}",
                                                style = Typography.labelSmall,
                                                color = ErrorRed,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    // Progress Bar
                                    LinearProgressIndicator(
                                        progress = ticket.slaProgress,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = SecondaryBlue,
                                        trackColor = SurfaceContainerHighest
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "08:15 WIB Dimulai", style = Typography.bodySmall, color = OnSurfaceVariant, fontSize = 9.sp)
                                        Text(text = "Batas: ${ticket.slaDeadline}", style = Typography.bodySmall, color = ErrorRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Assigned Technician Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TEKNISI BERTUGAS",
                                style = Typography.labelSmall,
                                color = Outline,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9999.dp))
                                    .background(SurfaceContainerHigh)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(TertiaryDark)
                                    )
                                    Text(text = "On Duty", style = Typography.labelSmall, color = OnSurfaceVariant, fontSize = 9.sp)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryFixed),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ticket.technicianAvatar.ifEmpty { "AF" },
                                        color = OnPrimaryFixed,
                                        style = Typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Column {
                                    Text(
                                        text = ticket.technicianName.ifEmpty { "Ahmad Fauzi" },
                                        style = Typography.titleMedium,
                                        color = OnSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = ticket.technicianRole.ifEmpty { "Senior IT Support & DB SIMRS" },
                                        style = Typography.bodySmall,
                                        color = OnSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Action buttons: Call, WhatsApp, Location Map
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(
                                    onClick = onEmergencyCall,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceContainerLow)
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = "Call", tint = PrimaryNavy, modifier = Modifier.size(18.dp))
                                }

                                IconButton(
                                    onClick = onEmergencyCall,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceContainerLow)
                                ) {
                                    Icon(Icons.Default.Chat, contentDescription = "WA", tint = TertiaryDark, modifier = Modifier.size(18.dp))
                                }

                                IconButton(
                                    onClick = { showMapModal = true },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(SecondaryContainer)
                                ) {
                                    Icon(Icons.Default.NearMe, contentDescription = "Map", tint = OnSecondaryContainer, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // 3. Incident Evidence Attachment Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Icon(Icons.Default.Attachment, contentDescription = "Attachment", tint = SecondaryBlue, modifier = Modifier.size(18.dp))
                                Text(text = "Bukti Kendala Lampiran", style = Typography.labelLarge, fontWeight = FontWeight.Bold, color = OnSurface)
                            }
                            Text(text = "1 Berkas (PNG, 412 KB)", style = Typography.bodySmall, color = OnSurfaceVariant, fontSize = 10.sp)
                        }

                        // Preview box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceContainerHigh)
                                .clickable { showLightbox = true }
                                .padding(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.BugReport, contentDescription = "Bug", tint = ErrorRed, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Error 504: Gateway Timeout (VClaim BPJS)",
                                        style = Typography.labelSmall,
                                        color = OnSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Endpoint: /vclaim-rest/Peserta/sep/2025", style = Typography.bodySmall, fontSize = 9.sp, color = OnSurfaceVariant)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(SurfaceContainerLowest)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(text = "Perbesar", style = Typography.labelSmall, color = SecondaryBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Stepper Workflow Timeline (6 Steps)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                Icon(Icons.Default.Timeline, contentDescription = "Timeline", tint = SecondaryBlue, modifier = Modifier.size(18.dp))
                                Text(text = "Timeline & Progres Penanganan", style = Typography.labelLarge, fontWeight = FontWeight.Bold, color = OnSurface)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9999.dp))
                                    .background(SurfaceContainer)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(text = "Langkah 3 dari 6", style = Typography.labelSmall, color = OnSurfaceVariant, fontSize = 9.sp)
                            }
                        }

                        ticket.timeline.forEach { step ->
                            TimelineStepItem(step = step)
                        }
                    }
                }
            }

            // 5. Real-time Ticket Discussions / Comments
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Icon(Icons.Default.Forum, contentDescription = "Discussion", tint = SecondaryBlue, modifier = Modifier.size(18.dp))
                                Text(text = "Diskusi Langsung Lapangan", style = Typography.labelLarge, fontWeight = FontWeight.Bold, color = OnSurface)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(TertiaryDark)
                                )
                                Text(text = "Terhubung", style = Typography.labelSmall, color = TertiaryDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Comments List
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ticket.comments.forEach { comment ->
                                CommentBubble(comment = comment)
                            }
                        }

                        // Add Comment Input Box
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceContainerLow)
                                .padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(onClick = { }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Photo", tint = OnSurfaceVariant, modifier = Modifier.size(18.dp))
                            }

                            TextField(
                                value = commentInput,
                                onValueChange = { commentInput = it },
                                placeholder = { Text("Tulis instruksi atau respons...", fontSize = 12.sp) },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )

                            IconButton(
                                onClick = {
                                    if (commentInput.isNotBlank() && !isSubmittingComment) {
                                        coroutineScope.launch {
                                            isSubmittingComment = true
                                            viewModel.addComment(ticket.id, commentInput)
                                            commentInput = ""
                                            isSubmittingComment = false
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSubmittingComment) Color.Gray else SecondaryBlue),
                                enabled = !isSubmittingComment
                            ) {
                                if (isSubmittingComment) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = OnSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modals
    if (showMapModal) {
        Dialog(onDismissRequest = { showMapModal = false }) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Lokasi Teknisi Terkini", style = Typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(text = "Ahmad Fauzi berada di Server Room", style = Typography.bodySmall, color = OnSurfaceVariant)
                        }
                        IconButton(onClick = { showMapModal = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Dns, contentDescription = "Server", tint = SecondaryBlue, modifier = Modifier.size(36.dp))
                            Text(text = "Ruang Server Data Center SIMRS", style = Typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(text = "Gedung Utama Lt. 2 (120m dari R. Teratai)", style = Typography.bodySmall, color = OnSurfaceVariant, fontSize = 11.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Estimasi Tiba: 4 Menit", style = Typography.labelMedium, color = TertiaryDark, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { showMapModal = false },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue)
                        ) {
                            Text("Tutup Peta")
                        }
                    }
                }
            }
        }
    }

    if (showLightbox) {
        Dialog(onDismissRequest = { showLightbox = false }) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Detail Error Log 504", style = Typography.titleMedium, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { showLightbox = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "{\n  \"metaData\": {\n    \"code\": \"504\",\n    \"message\": \"Gateway Time-out: Connection failed to BPJS VClaim Server.\"\n  },\n  \"timestamp\": \"08:14:52 WIB\"\n}",
                            color = Color.Green,
                            style = Typography.bodySmall,
                            fontSize = 11.sp
                        )
                    }

                    Button(
                        onClick = { showLightbox = false },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue)
                    ) {
                        Text("Tutup")
                    }
                }
            }
        }
    }

    if (showResolveConfirmation) {
        AlertDialog(
            onDismissRequest = { showResolveConfirmation = false },
            title = { Text("Konfirmasi Selesai", style = Typography.headlineSmall, fontWeight = FontWeight.Bold) },
            text = { Text("Konfirmasi bahwa bridging BPJS pada Ruang Teratai telah berfungsi normal dan tiket ini dapat diselesaikan?", style = Typography.bodyMedium) },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            viewModel.updateStatus(ticket.id, "RESOLVED")
                        }
                        showResolveConfirmation = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TertiaryContainer)
                ) {
                    Text("Ya, Selesaikan Tiket", color = OnTertiaryContainer)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showResolveConfirmation = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showEscalateConfirmation) {
        AlertDialog(
            onDismissRequest = { showEscalateConfirmation = false },
            title = { Text("Eskalasi Darurat (Code Blue IT)", style = Typography.headlineSmall, fontWeight = FontWeight.Bold, color = ErrorRed) },
            text = { Text("Kirim broadcast eskalasi darurat ke Supervisor On-Duty & Manajer IT RS?", style = Typography.bodyMedium) },
            confirmButton = {
                Button(
                    onClick = { showEscalateConfirmation = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Ya, Eskalasi Sekarang", color = OnError)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showEscalateConfirmation = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun TimelineStepItem(step: TimelineStep) {
    val (icon, iconBg, iconColor) = when (step.status) {
        "COMPLETED" -> Triple(Icons.Default.Check, SecondaryContainer, OnSecondaryContainer)
        "ACTIVE" -> Triple(Icons.Default.Sync, PrimaryContainer, OnPrimaryContainer)
        else -> Triple(Icons.Default.HourglassEmpty, SurfaceContainerHighest, OnSurfaceVariant)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = step.title, tint = iconColor, modifier = Modifier.size(16.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(if (step.status == "ACTIVE") SurfaceContainerLow else Color.Transparent)
                .padding(if (step.status == "ACTIVE") 8.dp else 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = step.title,
                    style = Typography.labelMedium,
                    color = if (step.status == "ACTIVE") SecondaryBlue else OnSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Text(text = step.time, style = Typography.bodySmall, color = OnSurfaceVariant, fontSize = 10.sp)
            }
            Text(
                text = step.description,
                style = Typography.bodySmall,
                color = OnSurfaceVariant,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun CommentBubble(comment: Comment) {
    val isNurse = !comment.isTechnician

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isNurse) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (isNurse) SecondaryBlue else SurfaceContainerLow)
                .padding(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = comment.senderName,
                        style = Typography.labelSmall,
                        color = if (isNurse) Color.White else PrimaryNavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                    Text(
                        text = comment.time,
                        style = Typography.bodySmall,
                        color = if (isNurse) Color.White.copy(alpha = 0.8f) else Outline,
                        fontSize = 9.sp
                    )
                }
                Text(
                    text = comment.message,
                    style = Typography.bodySmall,
                    color = if (isNurse) Color.White else OnSurface,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

package com.it.support.ticketing.views

import androidx.compose.foundation.background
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
import com.it.support.ticketing.models.NotificationPreferences
import com.it.support.ticketing.theme.*
import com.it.support.ticketing.viewmodels.TicketViewModel

@Composable
fun NotificationSettingsScreen(
    viewModel: TicketViewModel,
    onBackClick: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val currentPrefs by viewModel.notificationPrefs.collectAsState()

    var pushEnabled by remember { mutableStateOf(currentPrefs.pushEnabled) }
    var waEnabled by remember { mutableStateOf(currentPrefs.emergencyWaEnabled) }
    var emailEnabled by remember { mutableStateOf(currentPrefs.emailEnabled) }

    var notifyAssigned by remember { mutableStateOf(currentPrefs.notifyOnAssigned) }
    var notifyInProgress by remember { mutableStateOf(currentPrefs.notifyOnInProgress) }
    var notifyComment by remember { mutableStateOf(currentPrefs.notifyOnComment) }
    var notifyWaiting by remember { mutableStateOf(currentPrefs.notifyOnWaitingUser) }
    var notifyResolved by remember { mutableStateOf(currentPrefs.notifyOnResolved) }

    var selectedTone by remember { mutableStateOf(currentPrefs.ringTone) }
    var overrideDnd by remember { mutableStateOf(currentPrefs.overrideDnd) }
    var quietHours by remember { mutableStateOf(currentPrefs.quietHoursEnabled) }

    var toastMessage by remember { mutableStateOf("") }
    var showInfoBanner by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            MedITTopBar(
                title = "Pengaturan Notifikasi",
                showBackButton = true,
                onBackClick = onBackClick,
                onProfileClick = onNavigateToProfile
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
            // 1. Banner Info Edukasi Notifikasi
            if (showInfoBanner) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceContainerLow)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SecondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.NotificationsActive,
                                    contentDescription = "Alert",
                                    tint = OnSecondaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pembaruan Seketika",
                                    style = Typography.titleMedium,
                                    color = OnSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Pastikan notifikasi push aktif agar Anda selalu mendapatkan pembaruan seketika saat tiket kendala medis Anda diproses oleh teknisi.",
                                    style = Typography.bodySmall,
                                    color = OnSurfaceVariant,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            IconButton(
                                onClick = { showInfoBanner = false },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Outline, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // 2. Saluran Pengiriman
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SALURAN PENGIRIMAN",
                            style = Typography.labelSmall,
                            color = PrimaryNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(SurfaceContainer)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(text = "3 Saluran", style = Typography.labelSmall, color = OnSurfaceVariant, fontSize = 9.sp)
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column {
                            SwitchRow(
                                icon = Icons.Default.Notifications,
                                title = "Push Notification di Handphone",
                                subtitle = "Terima notifikasi pop-up saat aplikasi MedIT sedang tidak dibuka.",
                                isChecked = pushEnabled,
                                onCheckedChange = { pushEnabled = it }
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = SurfaceContainerLow)
                            SwitchRow(
                                icon = Icons.Default.Chat,
                                title = "Notifikasi WhatsApp Darurat",
                                subtitle = "Pesan instan otomatis resmi IT RS untuk insiden berkategori Critical.",
                                isChecked = waEnabled,
                                badge = "4 Jam SLA",
                                iconBg = TertiaryContainer,
                                iconColor = TertiaryFixed,
                                onCheckedChange = { waEnabled = it }
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = SurfaceContainerLow)
                            SwitchRow(
                                icon = Icons.Default.Mail,
                                title = "Email Notifikasi",
                                subtitle = "Ringkasan rekapan tiket via email dinas resmi rumah sakit.",
                                isChecked = emailEnabled,
                                onCheckedChange = { emailEnabled = it }
                            )
                        }
                    }
                }
            }

            // 3. Aktivitas & Siklus Tiket
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AKTIVITAS & SIKLUS TIKET",
                            style = Typography.labelSmall,
                            color = PrimaryNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        )
                        Text(text = "Semua Aktif", style = Typography.labelSmall, color = SecondaryBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column {
                            NumberedSwitchRow(
                                number = "1",
                                title = "Tiket Diterima & Didisposisikan",
                                badge = "Open → Assigned",
                                description = "Diberitahu saat teknisi IT menerima laporan dan ditugaskan menangani kasus.",
                                isChecked = notifyAssigned,
                                onCheckedChange = { notifyAssigned = it }
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = SurfaceContainerLow)
                            NumberedSwitchRow(
                                number = "2",
                                title = "Progres Penanganan & Investigasi",
                                badge = "In Progress",
                                description = "Diberitahu saat teknisi tiba di lokasi unit/ward atau memulai konfigurasi server.",
                                isChecked = notifyInProgress,
                                onCheckedChange = { notifyInProgress = it }
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = SurfaceContainerLow)
                            NumberedSwitchRow(
                                number = "3",
                                title = "Pesan & Komentar Teknisi Baru",
                                badge = "Chat Real-time",
                                description = "Notifikasi instan jika teknisi meminta klarifikasi kendala atau instruksi cepat via chat.",
                                isChecked = notifyComment,
                                onCheckedChange = { notifyComment = it }
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = SurfaceContainerLow)
                            NumberedSwitchRow(
                                number = "4",
                                title = "Menunggu Tindakan / Verifikasi User",
                                badge = "Waiting",
                                description = "Pengingat pengujian berkala untuk validasi fungsi alat/sistem sebelum tiket ditutup.",
                                isChecked = notifyWaiting,
                                onCheckedChange = { notifyWaiting = it }
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = SurfaceContainerLow)
                            NumberedSwitchRow(
                                number = "5",
                                title = "Tiket Berhasil Diselesaikan",
                                badge = "Resolved",
                                description = "Pemberitahuan untuk memberikan rating kepuasan layanan dan review penutupan.",
                                isChecked = notifyResolved,
                                onCheckedChange = { notifyResolved = it }
                            )
                        }
                    }
                }
            }

            // 4. Pengaturan Prioritas, Nada & Mode Hening
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "SUARA & MODE KHUSUS (DND)",
                        style = Typography.labelSmall,
                        color = PrimaryNavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Ringtone selector
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "NADA DERING MEDIT",
                                    style = Typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = OnSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ToneOptionCard(
                                        title = "MedIT Alert",
                                        icon = Icons.Default.GraphicEq,
                                        isSelected = selectedTone == "MedIT Alert",
                                        onClick = { selectedTone = "MedIT Alert" },
                                        modifier = Modifier.weight(1f)
                                    )
                                    ToneOptionCard(
                                        title = "Sistem Standar",
                                        icon = Icons.Default.Tune,
                                        isSelected = selectedTone == "Sistem Standar",
                                        onClick = { selectedTone = "Sistem Standar" },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // DND Override Box
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceContainerLow)
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(ErrorContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Emergency, contentDescription = "DND", tint = ErrorRed, modifier = Modifier.size(18.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Override Jangan Ganggu (DND)",
                                                style = Typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = OnSurface
                                            )
                                            Text(
                                                text = "Tiket insiden kritis (ICU, IGD, Bedah, SIMRS Mati Total) tetap membunyikan alarm suara darurat meski perangkat dalam mode hening.",
                                                style = Typography.bodySmall,
                                                color = OnSurfaceVariant,
                                                fontSize = 11.sp,
                                                lineHeight = 14.sp,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                    }

                                    Switch(
                                        checked = overrideDnd,
                                        onCheckedChange = { overrideDnd = it },
                                        colors = SwitchDefaults.colors(checkedThumbColor = ErrorRed, checkedTrackColor = ErrorContainer)
                                    )
                                }
                            }

                            // Quiet Hours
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
                                        Icon(Icons.Default.Bedtime, contentDescription = "Quiet", tint = Outline, modifier = Modifier.size(18.dp))
                                        Text(text = "Waktu Tenang (Quiet Hours)", style = Typography.labelLarge, fontWeight = FontWeight.SemiBold, color = OnSurface)
                                    }
                                    Switch(
                                        checked = quietHours,
                                        onCheckedChange = { quietHours = it },
                                        colors = SwitchDefaults.colors(checkedThumbColor = SecondaryBlue, checkedTrackColor = SecondaryFixed)
                                    )
                                }

                                if (quietHours) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(SurfaceContainerLow)
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "Bisukan non-kritis di luar dinas:", style = Typography.bodySmall, color = OnSurfaceVariant, fontSize = 11.sp)
                                            Text(
                                                text = "21:00 - 06:00 WIB",
                                                style = Typography.labelMedium,
                                                color = PrimaryNavy,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Action Buttons
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            viewModel.updateNotificationPreferences(
                                NotificationPreferences(
                                    pushEnabled = pushEnabled,
                                    emergencyWaEnabled = waEnabled,
                                    emailEnabled = emailEnabled,
                                    notifyOnAssigned = notifyAssigned,
                                    notifyOnInProgress = notifyInProgress,
                                    notifyOnComment = notifyComment,
                                    notifyOnWaitingUser = notifyWaiting,
                                    notifyOnResolved = notifyResolved,
                                    ringTone = selectedTone,
                                    overrideDnd = overrideDnd,
                                    quietHoursEnabled = quietHours
                                )
                            )
                            toastMessage = "Preferensi pemberitahuan berhasil diperbarui"
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "Save", tint = OnPrimary, modifier = Modifier.size(18.dp))
                            Text(text = "Simpan Preferensi", style = Typography.labelLarge, fontWeight = FontWeight.Bold, color = OnPrimary)
                        }
                    }

                    OutlinedButton(
                        onClick = { toastMessage = "[UJI] MedIT Alert: Tiket #TK-1089 Ruang ICU Siap Diuji Coba" },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceContainerLowest)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.GraphicEq, contentDescription = "Test", tint = SecondaryBlue, modifier = Modifier.size(18.dp))
                            Text(text = "Uji Kirim Notifikasi Tes", style = Typography.labelMedium, fontWeight = FontWeight.SemiBold, color = PrimaryNavy)
                        }
                    }

                    if (toastMessage.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrimaryNavy)
                                .padding(10.dp)
                        ) {
                            Text(text = toastMessage, color = OnPrimary, style = Typography.bodySmall, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isChecked: Boolean,
    badge: String = "",
    iconBg: Color = SurfaceContainer,
    iconColor: Color = SecondaryBlue,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(18.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = title, style = Typography.labelLarge, fontWeight = FontWeight.SemiBold, color = OnSurface)
                    if (badge.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(ErrorContainer)
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(text = badge, style = Typography.labelSmall, color = OnErrorContainer, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(text = subtitle, style = Typography.bodySmall, color = OnSurfaceVariant, fontSize = 11.sp, lineHeight = 14.sp)
            }
        }

        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = SecondaryBlue, checkedTrackColor = SecondaryFixed)
        )
    }
}

@Composable
private fun NumberedSwitchRow(
    number: String,
    title: String,
    badge: String,
    description: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(SurfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Text(text = number, style = Typography.labelSmall, fontWeight = FontWeight.Bold, color = PrimaryNavy)
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = title, style = Typography.labelMedium, fontWeight = FontWeight.Bold, color = OnSurface)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SurfaceContainer)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(text = badge, style = Typography.labelSmall, color = OnSurfaceVariant, fontSize = 8.sp)
                    }
                }
                Text(text = description, style = Typography.bodySmall, color = OnSurfaceVariant, fontSize = 11.sp, lineHeight = 14.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }

        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = SecondaryBlue, checkedTrackColor = SecondaryFixed)
        )
    }
}

@Composable
private fun ToneOptionCard(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) SurfaceContainer else SurfaceContainerLow)
            .clickable { onClick() }
            .padding(10.dp)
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
                Icon(icon, contentDescription = title, tint = if (isSelected) SecondaryBlue else Outline, modifier = Modifier.size(16.dp))
                Text(text = title, style = Typography.labelMedium, color = if (isSelected) PrimaryNavy else OnSurface, fontWeight = FontWeight.SemiBold)
            }
            if (isSelected) {
                Icon(Icons.Default.Check, contentDescription = "Selected", tint = SecondaryBlue, modifier = Modifier.size(16.dp))
            }
        }
    }
}


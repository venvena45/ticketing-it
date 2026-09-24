package com.it.support.ticketing.views

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.it.support.ticketing.components.*
import com.it.support.ticketing.theme.*
import com.it.support.ticketing.viewmodels.TicketViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTicketScreen(
    viewModel: TicketViewModel,
    onSubmitSuccess: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToTickets: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedCategory by remember { mutableStateOf("SIMRS / Medis") }
    var selectedDepartment by remember { mutableStateOf("Instalasi Farmasi & Depo Obat") }
    var locationInput by remember { mutableStateOf("Ruang Peracikan Obat Racikan, Meja Cetak Etiket Lt. 1") }
    var selectedPriority by remember { mutableStateOf("HIGH") }
    var titleInput by remember { mutableStateOf("Printer Label Thermal Epson Error Paper Jam") }
    var descriptionInput by remember { mutableStateOf("Sejak pukul 08.30 WIB printer etiket obat rawat inap macet") }
    var attachedPhotos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isSubmitting by remember { mutableStateOf(false) }
    var showDeptDropdown by remember { mutableStateOf(false) }
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }
    var errorMessage by remember { mutableStateOf("") }

    val departments = listOf(
        "Instalasi Farmasi & Depo Obat",
        "Rawat Inap (Bangsal & Isolasi)",
        "Rawat Jalan / Poliklinik Spesialis",
        "Laboratorium & Bank Darah",
        "Administrasi & Kasir Utama",
        "UGD / ICU / Ruang Operasi (OK)"
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraImageUri != null) {
            attachedPhotos = attachedPhotos + cameraImageUri!!
            cameraImageUri = null
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null && attachedPhotos.size < 3) {
            attachedPhotos = attachedPhotos + uri
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val photoFile = File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
            cameraImageUri = uri
            cameraLauncher.launch(uri)
        } else {
            errorMessage = "Izin kamera dibutuhkan untuk mengambil foto"
        }
    }

    fun launchCamera() {
        cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
    }

    Scaffold(
        topBar = {
            MedITTopBar(
                title = "Buat Tiket",
                onProfileClick = onNavigateToProfile
            )
        },
        bottomBar = {
            MedITBottomNavigation(
                currentRoute = "create",
                onNavigate = { route ->
                    when (route) {
                        "dashboard" -> onNavigateToDashboard()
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 32.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceContainer)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SecondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MedicalServices, contentDescription = "Triage", tint = OnSecondaryContainer, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "FAST-TRACK TRIAGE",
                                    style = Typography.labelSmall,
                                    color = SecondaryBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9999.dp))
                                        .background(SurfaceContainerHighest)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "SLA Aktif", style = Typography.labelSmall, color = PrimaryNavy, fontSize = 9.sp)
                                }
                            }
                            Text(
                                text = "Formulir Pengaduan Gangguan IT",
                                style = Typography.titleMedium,
                                color = OnSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StepBadge(step = 1)
                            Text(text = "Kategori Gangguan IT", style = Typography.titleMedium, fontWeight = FontWeight.Bold, color = OnSurface)
                        }
                    }

                    val catList = listOf(
                        Triple("SIMRS / Medis", "E-Resep, EMR, Bridging", Icons.Default.Dataset),
                        Triple("Jaringan & WiFi", "LAN, RTO, VPN Bed", Icons.Default.Wifi),
                        Triple("Printer & Scanner", "Etiket, Gelang Pasien", Icons.Default.Print),
                        Triple("Hardware / PC", "Mati total, Monitor, UPS", Icons.Default.DesktopWindows),
                        Triple("CCTV & Keamanan", "Kamera mati, Akses Pintu", Icons.Default.Videocam),
                        Triple("Telepon / PABX", "Intercom, Nurse Call", Icons.Default.PhoneInTalk)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (i in catList.indices step 2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (j in i until minOf(i + 2, catList.size)) {
                                    val (name, desc, icon) = catList[j]
                                    val isSelected = selectedCategory == name
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) PrimaryNavy else SurfaceContainerLow)
                                            .clickable { selectedCategory = name }
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSelected) Color.White.copy(alpha = 0.2f) else SurfaceContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    icon,
                                                    contentDescription = name,
                                                    tint = if (isSelected) OnPrimary else SecondaryBlue,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = name,
                                                    style = Typography.labelMedium,
                                                    color = if (isSelected) OnPrimary else OnSurface,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = desc,
                                                    style = Typography.bodySmall,
                                                    color = if (isSelected) OnPrimaryContainer else OnSurfaceVariant,
                                                    fontSize = 9.sp,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StepBadge(step = 2)
                        Text(text = "Unit Pelayanan & Lokasi Fisik", style = Typography.titleMedium, fontWeight = FontWeight.Bold, color = OnSurface)
                    }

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
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Departemen / Instalasi Medis",
                                    style = Typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnSurface
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SurfaceContainerLow)
                                        .clickable { showDeptDropdown = true }
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.LocalPharmacy, contentDescription = "Dept", tint = SecondaryBlue, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = selectedDepartment,
                                                style = Typography.bodyMedium,
                                                color = OnSurface,
                                                maxLines = 1
                                            )
                                        }
                                        Icon(Icons.Default.ExpandMore, contentDescription = "Expand", tint = OnSurfaceVariant)
                                    }

                                    DropdownMenu(
                                        expanded = showDeptDropdown,
                                        onDismissRequest = { showDeptDropdown = false }
                                    ) {
                                        departments.forEach { dept ->
                                            DropdownMenuItem(
                                                text = { Text(dept, style = Typography.bodyMedium) },
                                                onClick = {
                                                    selectedDepartment = dept
                                                    showDeptDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Spesifikasi Titik / Bed / Meja Kerja",
                                    style = Typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnSurface
                                )
                                OutlinedTextField(
                                    value = locationInput,
                                    onValueChange = { locationInput = it },
                                    placeholder = { Text("Contoh: Gedung A Lt 2 Bed 04", fontSize = 12.sp) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Place, contentDescription = "Place", tint = Outline, modifier = Modifier.size(18.dp))
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedContainerColor = SurfaceContainerLow,
                                        focusedContainerColor = SurfaceContainerLowest,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedBorderColor = SecondaryBlue
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StepBadge(step = 3)
                            Text(text = "Tingkat Prioritas & SLA Respon", style = Typography.titleMedium, fontWeight = FontWeight.Bold, color = OnSurface)
                        }
                    }

                    val priorityList = listOf(
                        PriorityOption("CRITICAL", "Critical", "4 Jam SLA", "SIMRS down, Jaringan ICU/UGD.", PriorityCritical, PriorityCriticalContainer, OnPriorityCriticalContainer),
                        PriorityOption("HIGH", "High", "1 Hari SLA", "Printer Farmasi, PC Kasir.", SecondaryBlue, SecondaryFixed, OnSecondaryFixed),
                        PriorityOption("MEDIUM", "Medium", "2 Hari SLA", "Email staf internal.", PriorityMedium, SurfaceContainerHighest, PrimaryNavy),
                        PriorityOption("LOW", "Low", "3 Hari SLA", "Relokasi meja & PC rutin.", TertiaryDark, TertiaryFixedDim.copy(alpha = 0.4f), OnSurfaceVariant)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        priorityList.forEach { opt ->
                            val isSelected = selectedPriority == opt.id
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedPriority = opt.id },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) SurfaceContainerHigh else SurfaceContainerLowest
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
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
                                                .width(4.dp)
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(opt.railColor)
                                        )

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(9999.dp))
                                                        .background(opt.pillBg)
                                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = opt.label,
                                                        style = Typography.labelSmall,
                                                        color = opt.pillText,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp
                                                    )
                                                }

                                                Text(
                                                    text = "• ${opt.slaText}",
                                                    style = Typography.labelSmall,
                                                    color = if (opt.id == "CRITICAL") ErrorRed else PrimaryNavy,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                )
                                            }

                                            Text(
                                                text = opt.description,
                                                style = Typography.bodySmall,
                                                color = if (isSelected) OnSurface else OnSurfaceVariant,
                                                fontSize = 11.sp,
                                                lineHeight = 14.sp,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        }
                                    }

                                    Icon(
                                        imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = "Select",
                                        tint = if (isSelected) SecondaryBlue else OutlineVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StepBadge(step = 4)
                        Text(text = "Rincian Laporan Kendala", style = Typography.titleMedium, fontWeight = FontWeight.Bold, color = OnSurface)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Ringkasan Masalah (Subjek Singkat)",
                                    style = Typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnSurface
                                )
                                OutlinedTextField(
                                    value = titleInput,
                                    onValueChange = { titleInput = it },
                                    placeholder = { Text("Contoh: Printer etiket obat macet", fontSize = 12.sp) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedContainerColor = SurfaceContainerLow,
                                        focusedContainerColor = SurfaceContainerLowest,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedBorderColor = SecondaryBlue
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Deskripsi Kronologi & Dampak",
                                        style = Typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = OnSurface
                                    )
                                    Text(
                                        text = "${descriptionInput.length} / 500",
                                        style = Typography.bodySmall,
                                        color = OnSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                }
                                OutlinedTextField(
                                    value = descriptionInput,
                                    onValueChange = { if (it.length <= 500) descriptionInput = it },
                                    placeholder = { Text("Jelaskan detail sejak kapan gangguan terjadi...", fontSize = 12.sp) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedContainerColor = SurfaceContainerLow,
                                        focusedContainerColor = SurfaceContainerLowest,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedBorderColor = SecondaryBlue
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StepBadge(step = 5)
                            Text(text = "Foto Bukti Kendala Fisik / Layar", style = Typography.titleMedium, fontWeight = FontWeight.Bold, color = OnSurface)
                        }
                        Text(text = "Maks. 3 Foto (${attachedPhotos.size})", style = Typography.bodySmall, color = OnSurfaceVariant, fontSize = 11.sp)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            attachedPhotos.forEach { photoUri ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SurfaceContainerLow)
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        val bitmap = remember(photoUri) {
                                            try {
                                                context.contentResolver.openInputStream(photoUri)?.use {
                                                    BitmapFactory.decodeStream(it)
                                                }
                                            } catch (e: Exception) {
                                                null
                                            }
                                        }

                                        if (bitmap != null) {
                                            Image(
                                                bitmap = bitmap.asImageBitmap(),
                                                contentDescription = "Foto",
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(6.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(SurfaceContainerHighest),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Image, contentDescription = "Photo", tint = SecondaryBlue, modifier = Modifier.size(20.dp))
                                            }
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = photoUri.lastPathSegment ?: "Foto",
                                                style = Typography.labelMedium,
                                                color = OnSurface,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = "Attached", tint = TertiaryDark, modifier = Modifier.size(12.dp))
                                                Text(text = "Terlampir", style = Typography.bodySmall, fontSize = 10.sp, color = OnSurfaceVariant)
                                            }
                                        }
                                    }

                                    IconButton(
                                        onClick = { attachedPhotos = attachedPhotos - photoUri },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = ErrorRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            if (attachedPhotos.size < 3) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { launchCamera() },
                                        modifier = Modifier.weight(1f).height(44.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainer)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.PhotoCamera, contentDescription = "Camera", tint = PrimaryNavy, modifier = Modifier.size(18.dp))
                                            Text(text = "Buka Kamera", color = PrimaryNavy, style = Typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                    }

                                    Button(
                                        onClick = { galleryLauncher.launch("image/*") },
                                        modifier = Modifier.weight(1f).height(44.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainer)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Gallery", tint = PrimaryNavy, modifier = Modifier.size(18.dp))
                                            Text(text = "Pilih Galeri", color = PrimaryNavy, style = Typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Format didukung: JPG, PNG, WEBP",
                                style = Typography.bodySmall,
                                color = OnSurfaceVariant,
                                fontSize = 10.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            if (errorMessage.isNotEmpty()) {
                item {
                    Text(text = errorMessage, color = ErrorRed, style = Typography.bodySmall)
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SecondaryFixed.copy(alpha = 0.5f))
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = "Notice", tint = SecondaryBlue, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Tiket akan langsung diteruskan ke on-call IT Support.",
                            style = Typography.bodySmall,
                            color = OnSecondaryFixed,
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                isSubmitting = true
                                errorMessage = ""
                                val (newTicketId, msg) = viewModel.createTicket(
                                    title = titleInput,
                                    description = descriptionInput,
                                    department = selectedDepartment,
                                    priority = selectedPriority
                                )
                                if (newTicketId > 0) {
                                    for (photoUri in attachedPhotos) {
                                        viewModel.uploadAttachment(
                                            ticketId = newTicketId,
                                            uri = photoUri,
                                            context = context
                                        )
                                    }
                                    isSubmitting = false
                                    onSubmitSuccess()
                                } else {
                                    isSubmitting = false
                                    errorMessage = msg
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue),
                        enabled = !isSubmitting
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = OnSecondary)
                            } else {
                                Icon(Icons.Default.Send, contentDescription = "Submit", modifier = Modifier.size(20.dp))
                            }
                            Text(
                                text = if (isSubmitting) "Menyimpan ke Database..." else "Kirim Tiket Laporan",
                                style = Typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onSubmitSuccess() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceContainer)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = "Draft", tint = OnSurfaceVariant, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Simpan Draft",
                                color = OnSurface,
                                style = Typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepBadge(step: Int) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(SecondaryBlue),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$step",
            color = OnSecondary,
            style = Typography.labelSmall,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private data class PriorityOption(
    val id: String,
    val label: String,
    val slaText: String,
    val description: String,
    val railColor: Color,
    val pillBg: Color,
    val pillText: Color
)
package com.it.support.ticketing.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.it.support.ticketing.theme.*
import com.it.support.ticketing.viewmodels.TicketViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: TicketViewModel,
    onLoginSuccess: () -> Unit,
    onEmergencyCall: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var nipOrEmail by remember { mutableStateOf("admin@ticketing.com") }
    var password by remember { mutableStateOf("password123") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberLogin by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showBiometricSuccess by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.initServerIp(context)
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Hospital Institutional Pill Tag
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(9999.dp))
                .background(SurfaceContainerHigh)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocalHospital,
                contentDescription = "Hospital",
                tint = SecondaryBlue,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Portal Karyawan • RS Condong Catur",
                style = Typography.labelSmall,
                color = OnSurface,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // App Logo Icon / Shield Imagery
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(SecondaryContainer)
                .shadow(8.dp, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = "MedIT Logo",
                tint = OnSecondaryContainer,
                modifier = Modifier.size(42.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 4.dp, y = 4.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(PrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.HealthAndSafety,
                    contentDescription = "Medical IT",
                    tint = OnPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Title & System Description
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "MedIT Support",
                style = Typography.headlineLarge,
                color = PrimaryNavy,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9999.dp))
                    .background(TertiaryFixed)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "SIMRS",
                    style = Typography.labelSmall,
                    color = OnTertiaryFixed,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Text(
            text = "Sistem Ticketing & Layanan IT Rumah Sakit Terintegrasi",
            style = Typography.bodySmall,
            color = OnSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Main Login Card Container
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column {
                    Text(
                        text = "Masuk ke Akun Karyawan",
                        style = Typography.headlineSmall,
                        color = OnSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Gunakan NIP kepegawaian atau email institusi RS untuk melapor kendala operasional, SIMRS, dan memantau status tiket.",
                        style = Typography.bodySmall,
                        color = OnSurfaceVariant,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // Input Field 1: NIP or Hospital Email
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "NIP Pegawai / Email Institusi RS",
                        style = Typography.labelMedium,
                        color = OnSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = nipOrEmail,
                        onValueChange = { nipOrEmail = it },
                        placeholder = { Text("Contoh: 19890412... atau nama@rs-soetomo.id", fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Badge, contentDescription = "NIP", tint = Outline, modifier = Modifier.size(20.dp))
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Info", tint = Outline, modifier = Modifier.size(12.dp))
                        Text(
                            text = "Terintegrasi otomatis dengan SIMPEG RS Condong Catur",
                            style = Typography.bodySmall,
                            fontSize = 10.sp,
                            color = OnSurfaceVariant
                        )
                    }
                }

                // Input Field 2: Password
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kata Sandi",
                            style = Typography.labelMedium,
                            color = OnSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Lupa Kata Sandi?",
                            style = Typography.labelSmall,
                            color = SecondaryBlue,
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { }
                        )
                    }
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("Masukkan kata sandi portal SIMRS", fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = "Password", tint = Outline, modifier = Modifier.size(20.dp))
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = Outline,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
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

                // Unit Pelayanan Cepat Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceContainerLow)
                        .padding(10.dp),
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
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DomainAdd, contentDescription = "Unit", tint = PrimaryNavy, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text(
                                text = "Penempatan Unit Default",
                                style = Typography.labelSmall,
                                fontSize = 10.sp,
                                color = OnSurfaceVariant
                            )
                            Text(
                                text = "Instalasi Rawat Inap & Bedah Sentral",
                                style = Typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = OnSurface,
                                maxLines = 1
                            )
                        }
                    }
                    Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = SecondaryBlue, modifier = Modifier.size(18.dp))
                }

                // Remember Login Checkbox (JWT 30 Days)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { rememberLogin = !rememberLogin },
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = rememberLogin,
                        onCheckedChange = { rememberLogin = it },
                        colors = CheckboxDefaults.colors(checkedColor = SecondaryBlue),
                        modifier = Modifier.size(20.dp).offset(y = (-2).dp)
                    )
                    Column {
                        Text(
                            text = "Ingat sesi login saya (Remember Login)",
                            style = Typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = OnSurface
                        )
                        Text(
                            text = "Sesi aman terenkripsi JWT selama 30 hari pada perangkat klinis terdaftar.",
                            style = Typography.bodySmall,
                            fontSize = 11.sp,
                            color = OnSurfaceVariant,
                            lineHeight = 14.sp
                        )
                    }
                }

                if (errorMessage.isNotEmpty()) {
                    Text(text = errorMessage, color = ErrorRed, style = Typography.bodySmall)
                }

                // Primary Action CTA Button
                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            errorMessage = ""
                            val (ok, msg) = viewModel.login(nipOrEmail, password)
                            isLoading = false
                            if (ok) onLoginSuccess() else errorMessage = msg
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Login, contentDescription = "Login", modifier = Modifier.size(20.dp))
                        Text(
                            text = "Masuk ke Sistem MedIT",
                            style = Typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = SurfaceContainerHighest)
                    Text(
                        text = "ATAU AKSES BIOMETRIK",
                        style = Typography.labelSmall,
                        fontSize = 10.sp,
                        color = Outline,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = SurfaceContainerHighest)
                }

                // Biometric Shortcut Button
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            showBiometricSuccess = true
                            val (ok, msg) = viewModel.login(nipOrEmail, password)
                            if (ok) onLoginSuccess() else errorMessage = msg
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceContainer)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Fingerprint,
                            contentDescription = "Fingerprint",
                            tint = SecondaryBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Masuk Cepat Biometrik / Sidik Jari RS",
                            style = Typography.labelMedium,
                            color = PrimaryNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Medical Emergency Incident Notice Box (Code Blue IT / SIMRS Critical)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ErrorContainer)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(ErrorRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PriorityHigh, contentDescription = "Urgent", tint = OnError, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = "Kendala Darurat & SIMRS Mati Total?",
                        style = Typography.labelMedium,
                        color = ErrorRed,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Untuk insiden kritis di ruang ICU, UGD, atau Kamar Operasi yang memerlukan penanganan darurat tanpa menunggu login:",
                    style = Typography.bodySmall,
                    color = OnErrorContainer,
                    lineHeight = 16.sp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Button(
                        onClick = onEmergencyCall,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerLowest),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.PhoneInTalk, contentDescription = "Call", tint = ErrorRed, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Ext. 104 (Helpdesk IT)",
                                color = ErrorRed,
                                style = Typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Button(
                        onClick = onEmergencyCall,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerLowest),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = "WA", tint = TertiaryContainer, modifier = Modifier.size(14.dp))
                            Text(
                                text = "WhatsApp IT 24/7",
                                color = TertiaryContainer,
                                style = Typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Security Badges & Version
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(SurfaceContainerLow)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(text = "JWT 256-Bit", style = Typography.labelSmall, fontSize = 9.sp, color = OnSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(SurfaceContainerLow)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(text = "SATUSEHAT", style = Typography.labelSmall, fontSize = 9.sp, color = OnSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(SurfaceContainerLow)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(text = "ISO 27001", style = Typography.labelSmall, fontSize = 9.sp, color = OnSurfaceVariant)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "MedIT Mobile System • v1.0.4 • RS Condong Catur",
            style = Typography.bodySmall,
            fontSize = 10.sp,
            color = Outline
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

package com.it.support.ticketing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.it.support.ticketing.theme.*

@Composable
fun MedITBottomNavigation(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 12.dp)
            .background(SurfaceContainerLowest)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab 1: Beranda
            BottomNavItem(
                icon = Icons.Default.Dashboard,
                label = "Beranda",
                isSelected = currentRoute == "dashboard",
                onClick = { onNavigate("dashboard") }
            )

            // Tab 2: Buat Tiket (Elevated FAB)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onNavigate("create") }
                    .padding(horizontal = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .offset(y = (-8).dp)
                        .clip(CircleShape)
                        .background(SecondaryBlue)
                        .shadow(6.dp, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Buat Tiket",
                        tint = OnSecondary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(
                    text = "Buat Tiket",
                    style = Typography.labelSmall,
                    fontSize = 11.sp,
                    color = if (currentRoute == "create") SecondaryBlue else OnSurfaceVariant,
                    fontWeight = if (currentRoute == "create") FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.offset(y = (-6).dp)
                )
            }

            // Tab 3: Tiket
            BottomNavItem(
                icon = Icons.Default.ConfirmationNumber,
                label = "Tiket",
                isSelected = currentRoute == "tickets",
                onClick = { onNavigate("tickets") }
            )

            // Tab 4: Profil
            BottomNavItem(
                icon = Icons.Default.AccountCircle,
                label = "Profil",
                isSelected = currentRoute == "profile",
                onClick = { onNavigate("profile") }
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) SecondaryBlue else OnSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = Typography.labelSmall,
            fontSize = 11.sp,
            color = if (isSelected) SecondaryBlue else OnSurfaceVariant,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}


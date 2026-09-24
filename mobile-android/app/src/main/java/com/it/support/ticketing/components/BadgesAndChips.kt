package com.it.support.ticketing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.it.support.ticketing.theme.*

@Composable
fun PriorityBadge(
    priority: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, dotColor, label) = when (priority.uppercase()) {
        "CRITICAL" -> Quad(PriorityCriticalContainer, OnPriorityCriticalContainer, PriorityCritical, "CRITICAL • SLA 4 Jam")
        "HIGH" -> Quad(PriorityHighContainer, OnPriorityHighContainer, PriorityHigh, "HIGH • SLA 1 Hari")
        "MEDIUM" -> Quad(PriorityMediumContainer, OnPriorityMediumContainer, PriorityMedium, "MEDIUM • SLA 2 Hari")
        else -> Quad(PriorityLowContainer, OnPriorityLowContainer, PriorityLow, "LOW • SLA 3 Hari")
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            color = textColor,
            style = Typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, iconVector, label) = when (status.uppercase()) {
        "OPEN" -> Quad(StatusOpenBg, StatusOpenText, Icons.Default.Pending, "OPEN")
        "ASSIGNED" -> Quad(StatusAssignedBg, StatusAssignedText, Icons.Default.Pending, "ASSIGNED")
        "IN_PROGRESS" -> Quad(StatusInProgressBg, StatusInProgressText, Icons.Default.Autorenew, "IN PROGRESS")
        "WAITING_USER" -> Quad(StatusWaitingBg, StatusWaitingText, Icons.Default.HourglassTop, "WAITING USER")
        "RESOLVED" -> Quad(StatusResolvedBg, StatusResolvedText, Icons.Default.CheckCircle, "RESOLVED")
        "CLOSED" -> Quad(StatusClosedBg, StatusClosedText, Icons.Default.Lock, "CLOSED")
        else -> Quad(SurfaceContainerHigh, OnSurfaceVariant, Icons.Default.Pending, status)
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = iconVector,
            contentDescription = label,
            tint = textColor,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = label,
            color = textColor,
            style = Typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SlaCountdownBox(
    remainingTime: String,
    deadlineTime: String,
    slaType: String = "SLA 4 Jam",
    isCritical: Boolean = true,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isCritical) PriorityCriticalContainer.copy(alpha = 0.6f) else SurfaceContainerLow
    val textColor = if (isCritical) PriorityCritical else PrimaryNavy

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Alarm,
                contentDescription = "SLA",
                tint = textColor,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = "Sisa SLA: $remainingTime",
                    style = Typography.labelSmall,
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )
                if (deadlineTime.isNotEmpty()) {
                    Text(
                        text = "Batas: $deadlineTime",
                        style = Typography.bodySmall,
                        color = OnSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(SurfaceContainerLowest)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = slaType,
                style = Typography.labelSmall,
                color = textColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)


package com.it.support.ticketing.models

data class Ticket(
    val id: Int = 0,
    val code: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "SIMRS & Software",
    val department: String = "",
    val location: String = "",
    val priority: String = "MEDIUM", // CRITICAL, HIGH, MEDIUM, LOW
    val status: String = "OPEN", // OPEN, ASSIGNED, IN_PROGRESS, WAITING_USER, RESOLVED, CLOSED
    val reporterName: String = "Ns. Siti Rahayu, S.Kep.",
    val reporterRole: String = "Perawat PJ Shift - R. Inap Teratai Lt. 3",
    val reporterTime: String = "Baru saja",
    val technicianName: String = "",
    val technicianRole: String = "",
    val technicianAvatar: String = "",
    val slaDue: String = "",
    val slaDeadline: String = "",
    val slaHours: String = "",
    val slaProgress: Float = 0.0f,
    val unreadComments: Int = 0,
    val technicianNote: String = "",
    val rating: Int = 0,
    val closedDate: String = "",
    val attachments: List<Attachment> = emptyList(),
    val comments: List<Comment> = emptyList(),
    val timeline: List<TimelineStep> = emptyList()
)

data class Attachment(
    val id: Int = 0,
    val name: String = "",
    val size: String = "",
    val url: String = "",
    val isImage: Boolean = true
)

data class Comment(
    val id: Int = 0,
    val senderName: String = "",
    val senderRole: String = "",
    val message: String = "",
    val time: String = "",
    val isTechnician: Boolean = false,
    val avatarInitials: String = ""
)

data class TimelineStep(
    val stepNumber: Int = 1,
    val title: String = "",
    val description: String = "",
    val time: String = "",
    val status: String = "COMPLETED" // COMPLETED, ACTIVE, PENDING
)

data class KPIStat(
    val title: String = "",
    val value: String = "0",
    val subtitle: String = "",
    val iconName: String = ""
)

data class CategoryItem(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val iconName: String = ""
)

data class NotificationPreferences(
    val pushEnabled: Boolean = true,
    val emergencyWaEnabled: Boolean = true,
    val emailEnabled: Boolean = false,
    val notifyOnAssigned: Boolean = true,
    val notifyOnInProgress: Boolean = true,
    val notifyOnComment: Boolean = true,
    val notifyOnWaitingUser: Boolean = true,
    val notifyOnResolved: Boolean = true,
    val ringTone: String = "MedIT Alert",
    val overrideDnd: Boolean = true,
    val quietHoursEnabled: Boolean = true,
    val quietHoursRange: String = "21:00 - 06:00 WIB"
)

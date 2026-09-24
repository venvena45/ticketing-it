package com.it.support.ticketing.viewmodels

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.it.support.ticketing.models.*
import com.it.support.ticketing.services.RetrofitClient
import com.it.support.ticketing.services.TicketCreateRequest
import com.it.support.ticketing.services.CommentRequest
import com.it.support.ticketing.services.StatusUpdate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import java.io.FileOutputStream

class TicketViewModel : ViewModel() {

    private val _serverIp = MutableStateFlow("http://10.0.2.2:3000/api/")
    val serverIp: StateFlow<String> = _serverIp

    private val _currentUser = MutableStateFlow(User())
    val currentUser: StateFlow<User> = _currentUser

    private var authToken: String = ""

    private val _tickets = MutableStateFlow<List<Ticket>>(emptyList())
    val tickets: StateFlow<List<Ticket>> = _tickets

    private val _selectedTicket = MutableStateFlow<Ticket?>(null)
    val selectedTicket: StateFlow<Ticket?> = _selectedTicket

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _selectedFilter = MutableStateFlow("SEMUA")
    val selectedFilter: StateFlow<String> = _selectedFilter

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _notificationPrefs = MutableStateFlow(NotificationPreferences())
    val notificationPrefs: StateFlow<NotificationPreferences> = _notificationPrefs

    private val _kpis = MutableStateFlow(emptyList<KPIStat>())
    val kpis: StateFlow<List<KPIStat>> = _kpis

    fun initServerIp(context: Context) {
        val prefs = context.getSharedPreferences("medit_prefs", Context.MODE_PRIVATE)
        val savedIp = prefs.getString("server_ip", "") ?: ""
        if (savedIp.isNotEmpty()) {
            _serverIp.value = savedIp
            RetrofitClient.updateBaseUrl(savedIp)
        } else {
            val defaultUrl = "http://10.0.2.2:3000/api/"
            _serverIp.value = defaultUrl
            RetrofitClient.updateBaseUrl(defaultUrl)
        }
    }

    fun updateServerIp(context: Context, newIp: String) {
        val formatted = if (newIp.startsWith("http")) newIp else "http://$newIp"
        val finalUrl = if (formatted.endsWith("/api/")) formatted else if (formatted.endsWith("/")) "${formatted}api/" else "$formatted/api/"
        val prefs = context.getSharedPreferences("medit_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("server_ip", finalUrl).apply()
        _serverIp.value = finalUrl
        RetrofitClient.updateBaseUrl(finalUrl)
    }

    suspend fun login(email: String, password: String): Pair<Boolean, String> {
        return try {
            val response = RetrofitClient.api.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                val loginData = body.data
                if (loginData != null) {
                    _currentUser.value = loginData.user
                    authToken = "Bearer ${loginData.token}"
                    loadTickets()
                    Pair(true, body.message.ifEmpty { "Login berhasil" })
                } else {
                    Pair(false, "Format data login tidak sesuai")
                }
            } else {
                Pair(false, response.message().ifEmpty { "Email atau password salah" })
            }
        } catch (e: Exception) {
            Pair(false, e.message ?: "Gagal terhubung ke server database")
        }
    }

    suspend fun loadUserProfile(): Pair<Boolean, String> {
        return try {
            if (authToken.isEmpty()) return Pair(false, "User belum login")
            val response = RetrofitClient.api.getMe(authToken)
            if (response.isSuccessful && response.body() != null) {
                val profile = response.body()!!.data
                if (profile != null) {
                    _currentUser.value = _currentUser.value.copy(
                        id = profile.id,
                        name = profile.name,
                        email = profile.email,
                        role = profile.role,
                        division = profile.division
                    )
                    Pair(true, "Profil berhasil disinkronisasi")
                } else {
                    Pair(false, "Data profil kosong")
                }
            } else {
                Pair(false, response.message())
            }
        } catch (e: Exception) {
            Pair(false, e.message ?: "Gagal sync profil")
        }
    }

    suspend fun loadTickets(): Pair<Boolean, String> {
        return try {
            if (authToken.isEmpty()) return Pair(false, "User belum login")
            _isLoading.value = true
            val response = RetrofitClient.api.getTickets(authToken)
            if (response.isSuccessful && response.body() != null) {
                val rawList = response.body()!!.data ?: emptyList()
                val tickets = rawList.map { mapToDomain(it) }
                _tickets.value = tickets
                updateKPIs(tickets)
                _isLoading.value = false
                Pair(true, "Tiket berhasil dimuat")
            } else {
                _isLoading.value = false
                Pair(false, response.message())
            }
        } catch (e: Exception) {
            _isLoading.value = false
            Pair(false, e.message ?: "Gagal memuat tiket dari database")
        }
    }

    private fun updateKPIs(tickets: List<Ticket>) {
        val activeCount = tickets.count { it.status == "OPEN" || it.status == "IN_PROGRESS" || it.status == "WAITING_USER" || it.status == "ASSIGNED" }
        val processingCount = tickets.count { it.status == "IN_PROGRESS" || it.status == "ASSIGNED" }
        val resolvedCount = tickets.count { it.status == "RESOLVED" || it.status == "CLOSED" }

        _kpis.value = listOf(
            KPIStat("Tiket Aktif", activeCount.toString(), "Perlu penanganan", "pending_actions"),
            KPIStat("Diproses", processingCount.toString(), "Oleh teknisi", "engineering"),
            KPIStat("Selesai", resolvedCount.toString(), "Teratasi", "task_alt"),
            KPIStat("Total Laporan", tickets.size.toString(), _currentUser.value.division ?: "SIMRS", "receipt_long")
        )
    }

    suspend fun loadTicketDetail(ticketId: Int): Pair<Boolean, String> {
        return try {
            if (authToken.isEmpty()) return Pair(false, "User belum login")
            val response = RetrofitClient.api.getTicket(authToken, ticketId)
            if (response.isSuccessful && response.body() != null) {
                val raw = response.body()!!.data
                if (raw != null) {
                    val ticket = mapToDomain(raw)
                    _selectedTicket.value = ticket
                    Pair(true, "Detail tiket dimuat")
                } else {
                    Pair(false, "Data tiket kosong")
                }
            } else {
                Pair(false, response.message())
            }
        } catch (e: Exception) {
            Pair(false, e.message ?: "Gagal memuat detail tiket")
        }
    }

    suspend fun createTicket(
        title: String,
        description: String,
        department: String,
        priority: String
    ): Pair<Int, String> {
        return try {
            if (authToken.isEmpty()) return Pair(-1, "User belum login")
            val response = RetrofitClient.api.createTicket(
                authToken,
                TicketCreateRequest(title.trim(), description.trim(), department.trim(), priority)
            )
            if (response.isSuccessful && response.body() != null) {
                val newTicket = response.body()!!.data
                loadTickets()
                Pair(newTicket?.id ?: 1, "Tiket berhasil diterbitkan ke database")
            } else {
                Pair(-1, response.message())
            }
        } catch (e: Exception) {
            Pair(-1, e.message ?: "Gagal membuat tiket")
        }
    }

    suspend fun updateStatus(ticketId: Int, status: String): Pair<Boolean, String> {
        return try {
            if (authToken.isEmpty()) return Pair(false, "User belum login")
            val response = RetrofitClient.api.updateStatus(authToken, ticketId, StatusUpdate(status))
            if (response.isSuccessful) {
                loadTicketDetail(ticketId)
                loadTickets()
                Pair(true, "Status berhasil diperbarui")
            } else {
                Pair(false, response.message())
            }
        } catch (e: Exception) {
            Pair(false, e.message ?: "Gagal update status")
        }
    }

    suspend fun addComment(ticketId: Int, message: String): Pair<Boolean, String> {
        return try {
            if (authToken.isEmpty()) return Pair(false, "User belum login")
            if (message.isBlank()) return Pair(false, "Pesan komentar tidak boleh kosong")
            val response = RetrofitClient.api.addComment(authToken, ticketId, CommentRequest(message.trim()))
            if (response.isSuccessful) {
                loadTicketDetail(ticketId)
                Pair(true, "Komentar berhasil dikirim ke database")
            } else {
                Pair(false, response.message())
            }
        } catch (e: Exception) {
            Pair(false, e.message ?: "Gagal mengirim komentar")
        }
    }

    suspend fun uploadAttachment(ticketId: Int, uri: Uri, context: Context): Pair<Boolean, String> {
        return try {
            if (authToken.isEmpty()) return Pair(false, "User belum login")
            val file = uriToFile(uri, context)
            val requestBody = RequestBody.create("image/*".toMediaType(), file)
            val multipartBody = MultipartBody.Part.createFormData("file", file.name, requestBody)

            val response = RetrofitClient.api.uploadAttachment(authToken, ticketId, multipartBody)
            if (response.isSuccessful) {
                loadTicketDetail(ticketId)
                Pair(true, "File berhasil diunggah ke database")
            } else {
                Pair(false, response.message())
            }
        } catch (e: Exception) {
            Pair(false, e.message ?: "Gagal upload file")
        }
    }

    private fun mapToDomain(response: TicketResponse): Ticket {
        val reporterName = response.reporter?.name ?: "Pengguna"
        val reporterRole = response.reporter?.division ?: response.reporter?.role ?: "Staf Rumah Sakit"
        val technicianName = response.assignee?.name ?: ""
        val technicianRole = response.assignee?.division ?: response.assignee?.role ?: ""
        val technicianAvatar = if (technicianName.isNotEmpty()) technicianName.take(2).uppercase() else ""

        val baseUrlWithoutApi = RetrofitClient.BASE_URL.removeSuffix("api/").removeSuffix("api")
        val attachments = response.attachments.map {
            val fileUrl = "${baseUrlWithoutApi}${it.path.removePrefix("/")}"
            Attachment(
                id = it.id,
                name = it.filename,
                size = "",
                url = fileUrl,
                isImage = it.mimeType?.startsWith("image/") ?: true
            )
        }

        val comments = response.comments.map {
            val isTech = it.author?.role == "TECHNICIAN" || it.author?.role == "ADMIN"
            Comment(
                id = it.id,
                senderName = it.author?.name ?: "Pengguna",
                senderRole = it.author?.role ?: "USER",
                message = it.body,
                time = it.createdAt ?: "",
                isTechnician = isTech,
                avatarInitials = (it.author?.name ?: "U").take(2).uppercase()
            )
        }

        val timeline = when (response.status) {
            "OPEN" -> listOf(
                TimelineStep(1, "Tiket Terdaftar (OPEN)", "Tiket diterbitkan pelapor.", response.createdAt ?: "", "ACTIVE")
            )
            "ASSIGNED" -> listOf(
                TimelineStep(1, "Tiket Terdaftar", "Diterbitkan pelapor.", response.createdAt ?: "", "COMPLETED"),
                TimelineStep(2, "Ditugaskan ke Teknisi", "Teknisi: $technicianName", "", "ACTIVE")
            )
            "IN_PROGRESS" -> listOf(
                TimelineStep(1, "Tiket Terdaftar", "Diterbitkan pelapor.", response.createdAt ?: "", "COMPLETED"),
                TimelineStep(2, "Dalam Penanganan", "Teknisi sedang melakukan perbaikan.", "", "ACTIVE")
            )
            "RESOLVED", "CLOSED" -> listOf(
                TimelineStep(1, "Tiket Terdaftar", "Diterbitkan pelapor.", response.createdAt ?: "", "COMPLETED"),
                TimelineStep(2, "Selesai (RESOLVED)", "Kendala telah ditangani.", response.updatedAt ?: "", "COMPLETED")
            )
            else -> listOf(
                TimelineStep(1, "Status: ${response.status}", "Diperbarui.", response.updatedAt ?: "", "ACTIVE")
            )
        }

        return Ticket(
            id = response.id,
            code = response.code,
            title = response.title,
            description = response.description,
            category = response.department,
            department = response.department,
            location = response.department,
            priority = response.priority,
            status = response.status,
            reporterName = reporterName,
            reporterRole = reporterRole,
            reporterTime = response.createdAt ?: "",
            technicianName = technicianName,
            technicianRole = technicianRole,
            technicianAvatar = technicianAvatar,
            slaDue = response.slaDue ?: "",
            slaHours = when (response.priority) {
                "CRITICAL" -> "4 Jam"
                "HIGH" -> "24 Jam"
                "MEDIUM" -> "48 Jam"
                else -> "72 Jam"
            },
            slaProgress = when (response.status) {
                "OPEN" -> 0.2f
                "ASSIGNED" -> 0.4f
                "IN_PROGRESS" -> 0.7f
                else -> 1.0f
            },
            unreadComments = comments.size,
            attachments = attachments,
            comments = comments,
            timeline = timeline
        )
    }

    private fun uriToFile(uri: Uri, context: Context): File {
        val fileName = "upload_${System.currentTimeMillis()}.jpg"
        val file = File(context.cacheDir, fileName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }
        return file
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectTicket(ticket: Ticket) {
        _selectedTicket.value = ticket
    }

    fun updateNotificationPreferences(prefs: NotificationPreferences) {
        _notificationPrefs.value = prefs
    }
}
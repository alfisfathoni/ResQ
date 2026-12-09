package com.example.resq.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.resq.data.CitizenReport
import com.example.resq.data.ReportCategoryMapper
import com.example.resq.data.UserSessionManager
import com.example.resq.data.remote.ApiClient
import com.example.resq.data.remote.CreateGuideRequest
import com.example.resq.data.remote.LogoutRequest
import com.example.resq.ui.navigation.NavigationHost
import com.example.resq.ui.screen.admin.AdminScreen
import com.example.resq.ui.screen.admin.AdminUserRow
import com.example.resq.ui.theme.ResQTheme
import kotlinx.coroutines.launch

/**
 * Fragment hosting the Admin Dashboard & management tabs.
 */
class AdminFragment : Fragment() {

    private lateinit var sessionManager: UserSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = UserSessionManager(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val navHost = activity as? NavigationHost
        val api = ApiClient.getService(requireContext())

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                ResQTheme {
                    var totalUsersLabel   by remember { mutableStateOf("114k") }
                    var totalReportsLabel by remember { mutableStateOf("225k") }
                    var totalSosLabel     by remember { mutableStateOf("419k") }
                    var remoteGuides      by remember { mutableStateOf<List<Pair<String, String>>?>(null) }
                    var remoteUsers       by remember { mutableStateOf<List<AdminUserRow>?>(null) }
                    var remoteReports     by remember { mutableStateOf<List<CitizenReport>?>(null) }

                    LaunchedEffect(Unit) {
                        if (sessionManager.accessToken != null) {
                            try {
                                val statsRes = api.getAdminStats()
                                statsRes.body()?.data?.let { s ->
                                    totalUsersLabel   = s.users.total.toString()
                                    totalReportsLabel = s.reports.total.toString()
                                    totalSosLabel     = s.sos.total.toString()
                                }
                            } catch (_: Exception) {}

                            try {
                                val guidesRes = api.getGuides(limit = 50)
                                val gList = guidesRes.body()?.data
                                if (guidesRes.isSuccessful && gList != null) {
                                    remoteGuides = gList.map { it.title to it.content }
                                }
                            } catch (_: Exception) {}

                            try {
                                val usersRes = api.getAdminUsers(limit = 50)
                                val uList = usersRes.body()?.data
                                if (usersRes.isSuccessful && uList != null) {
                                    remoteUsers = uList.map { u ->
                                        AdminUserRow(
                                            name     = u.fullName,
                                            username = u.username,
                                            email    = u.email,
                                            phone    = u.phoneNumber ?: "-",
                                            contacts = 0,
                                        )
                                    }
                                }
                            } catch (_: Exception) {}

                            try {
                                val reportsRes = api.getAdminReports(limit = 50)
                                val rList = reportsRes.body()?.data
                                if (reportsRes.isSuccessful && rList != null) {
                                    remoteReports = rList.mapIndexed { idx, r ->
                                        val cat = ReportCategoryMapper.fromBackendCategory(r.category)
                                        val authorName = r.author?.fullName?.ifBlank { r.author.username } ?: "Anonim"
                                        CitizenReport(
                                            id                  = 5000 + idx,
                                            authorName          = authorName,
                                            authorInitial       = authorName.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                                            authorColor         = cat.color,
                                            timeAgo             = r.createdAt.take(10),
                                            distanceAway        = r.status,
                                            category            = cat,
                                            description         = r.description ?: r.title,
                                            placeholderGradient = Pair(0xFF1A1A2E, 0xFF16213E),
                                            backendId           = r.id,
                                        )
                                    }
                                }
                            } catch (_: Exception) {}
                        }
                    }

                    AdminScreen(
                        adminName         = sessionManager.userName ?: "Admin ResQ",
                        adminEmail        = sessionManager.userEmail ?: "admin@resq.id",
                        totalUsersLabel   = totalUsersLabel,
                        totalReportsLabel = totalReportsLabel,
                        totalSosLabel     = totalSosLabel,
                        remoteGuides      = remoteGuides,
                        remoteUsers       = remoteUsers,
                        remoteReports     = remoteReports,
                        onAddGuideApi     = { title, content ->
                            lifecycleScope.launch {
                                try {
                                    val res = api.createGuide(CreateGuideRequest(title = title, content = content))
                                    if (res.isSuccessful) {
                                        remoteGuides = (remoteGuides ?: emptyList()) + (title to content)
                                        Toast.makeText(requireContext(), "Guide ditambahkan", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (_: Exception) {}
                            }
                        },
                        onDeleteReportApi = { backendId ->
                            lifecycleScope.launch {
                                try {
                                    val res = api.deleteAdminReport(backendId)
                                    if (res.isSuccessful) {
                                        remoteReports = remoteReports?.filterNot { it.backendId == backendId }
                                        Toast.makeText(requireContext(), "Laporan dihapus", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (_: Exception) {}
                            }
                        },
                        onLogout          = {
                            lifecycleScope.launch {
                                val refresh = sessionManager.refreshToken
                                if (!refresh.isNullOrBlank()) {
                                    try {
                                        api.logout(LogoutRequest(refresh))
                                    } catch (_: Exception) {}
                                }
                                sessionManager.clearSession()
                                Toast.makeText(requireContext(), "Admin logout", Toast.LENGTH_SHORT).show()
                                navHost?.navigateToAuth()
                            }
                        },
                    )
                }
            }
        }
    }
}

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
import com.example.resq.data.UserSessionManager
import com.example.resq.data.remote.ApiClient
import com.example.resq.data.remote.LogoutRequest
import com.example.resq.data.remote.UpdateProfileRequest
import com.example.resq.ui.model.EmergencyContact
import com.example.resq.ui.navigation.NavigationHost
import com.example.resq.ui.screen.ProfileScreen
import com.example.resq.ui.theme.ResQTheme
import kotlinx.coroutines.launch

/**
 * Fragment hosting the User Profile Screen with dynamic Emergency Contacts list
 * and full bottom navbar routing (active on "profile").
 */
class ProfileFragment : Fragment() {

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
                    var userName by remember {
                        mutableStateOf(sessionManager.userName ?: "ForestGump")
                    }
                    var userEmail by remember {
                        mutableStateOf(sessionManager.userEmail ?: "gumpfor@gmail.com")
                    }
                    var userPhone by remember {
                        mutableStateOf(sessionManager.userPhone ?: "+62 89507274535")
                    }
                    var contacts by remember {
                        mutableStateOf(sessionManager.getEmergencyContacts())
                    }

                    // Sync profile & emergency contacts from backend when logged in
                    LaunchedEffect(Unit) {
                        if (sessionManager.accessToken != null) {
                            try {
                                val profileRes = api.getProfile()
                                profileRes.body()?.data?.let { u ->
                                    userName = u.fullName
                                    userEmail = u.email
                                    userPhone = u.phoneNumber ?: "-"
                                    sessionManager.userName = u.fullName
                                    sessionManager.userEmail = u.email
                                    sessionManager.userPhone = u.phoneNumber
                                }
                            } catch (_: Exception) {}

                            try {
                                val contactsRes = api.getEmergencyContacts()
                                val remoteContacts = contactsRes.body()?.data
                                if (contactsRes.isSuccessful && remoteContacts != null) {
                                    val mapped = remoteContacts.mapIndexed { idx, c ->
                                        EmergencyContact(
                                            id           = idx + 1,
                                            name         = c.contactName,
                                            relationship = c.relationship ?: "Family",
                                            phone        = c.phoneNumber,
                                        )
                                    }
                                    contacts = mapped
                                    sessionManager.saveEmergencyContacts(mapped)
                                }
                            } catch (_: Exception) {}
                        }
                    }

                    ProfileScreen(
                        userName          = userName,
                        userEmail         = userEmail,
                        userPhone         = userPhone,
                        emergencyContacts = contacts,
                        onAddContactClick = {
                            val nextStep = (contacts.size + 1).coerceAtMost(3)
                            navHost?.navigateToEmergencyContact(nextStep)
                        },
                        onSaveProfile     = { newName, _, newPhone ->
                            lifecycleScope.launch {
                                if (sessionManager.accessToken != null) {
                                    try {
                                        val res = api.updateProfile(
                                            UpdateProfileRequest(
                                                fullName    = newName,
                                                phoneNumber = newPhone.ifBlank { null },
                                            )
                                        )
                                        if (!res.isSuccessful) {
                                            Toast.makeText(
                                                requireContext(),
                                                ApiClient.parseErrorMessage(res, "Gagal memperbarui profil"),
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                            return@launch
                                        }
                                    } catch (_: Exception) {}
                                }
                                sessionManager.userName = newName
                                sessionManager.userPhone = newPhone.ifBlank { null }
                                userName = newName
                                userPhone = newPhone.ifBlank { "-" }
                                Toast.makeText(
                                    requireContext(),
                                    "Profil berhasil diperbarui",
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        },
                        onNavItemSelected = { route ->
                            when (route) {
                                "home"    -> navHost?.navigateToHome()
                                "map"     -> navHost?.navigateToMap()
                                "report"  -> navHost?.navigateToReport()
                                "profile" -> { /* already on profile */ }
                            }
                        },
                        onCommunityFabClick = { navHost?.navigateToCompanion() },
                        onLogout          = {
                            lifecycleScope.launch {
                                val refresh = sessionManager.refreshToken
                                if (!refresh.isNullOrBlank()) {
                                    try {
                                        api.logout(LogoutRequest(refresh))
                                    } catch (_: Exception) {}
                                }
                                sessionManager.clearSession()
                                Toast.makeText(requireContext(), "Berhasil logout", Toast.LENGTH_SHORT).show()
                                navHost?.navigateToAuth()
                            }
                        },
                    )
                }
            }
        }
    }
}

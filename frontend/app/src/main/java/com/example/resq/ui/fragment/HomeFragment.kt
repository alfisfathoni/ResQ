package com.example.resq.ui.fragment

import android.content.Intent
import android.net.Uri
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
import com.example.resq.data.remote.ResolveSosRequest
import com.example.resq.data.remote.TriggerSosRequest
import com.example.resq.ui.navigation.NavigationHost
import com.example.resq.ui.screen.HomeScreen
import com.example.resq.ui.theme.ResQTheme
import kotlinx.coroutines.launch

/**
 * Fragment hosting the full interactive Home & SOS Screen.
 */
class HomeFragment : Fragment() {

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
                    var activeSosId by remember { mutableStateOf<String?>(null) }
                    var contactNames by remember {
                        mutableStateOf(sessionManager.getEmergencyContacts().map { it.name })
                    }

                    LaunchedEffect(Unit) {
                        if (sessionManager.accessToken != null) {
                            try {
                                val sosRes = api.getActiveSos()
                                activeSosId = sosRes.body()?.data?.id
                            } catch (_: Exception) {}

                            try {
                                val contactsRes = api.getEmergencyContacts()
                                val remoteContacts = contactsRes.body()?.data
                                if (contactsRes.isSuccessful && remoteContacts != null) {
                                    contactNames = remoteContacts.map { it.contactName }
                                }
                            } catch (_: Exception) {}
                        }
                    }

                    HomeScreen(
                        emergencyContactNames = contactNames,
                        onSosActivated = {
                            if (sessionManager.accessToken != null) {
                                lifecycleScope.launch {
                                    try {
                                        val res = api.triggerSos(
                                            TriggerSosRequest(
                                                category  = "MEDICAL",
                                                latitude  = -6.2088,
                                                longitude = 106.8456,
                                            )
                                        )
                                        res.body()?.data?.alert?.id?.let { activeSosId = it }
                                    } catch (_: Exception) {}
                                }
                            }
                            dialEmergencyNumber("112", "Layanan Darurat Terpadu (112)")
                        },
                        onSosCancelled = {
                            val sosId = activeSosId
                            if (sosId != null && sessionManager.accessToken != null) {
                                lifecycleScope.launch {
                                    try {
                                        api.resolveSos(sosId, ResolveSosRequest("CANCELLED"))
                                        activeSosId = null
                                    } catch (_: Exception) {}
                                }
                            }
                        },
                        onResponderClick = { responder ->
                            when (responder.label) {
                                "Firefighter" -> dialEmergencyNumber("113", "Pemadam Kebakaran (113)")
                                "Ambulance"   -> dialEmergencyNumber("119", "Ambulans / Darurat Medis (119)")
                                "Police"      -> dialEmergencyNumber("110", "Polisi (110)")
                                "Family"      -> {
                                    val contacts = sessionManager.getEmergencyContacts()
                                    val familyContact = contacts.firstOrNull {
                                        it.relationship.contains("family", ignoreCase = true) ||
                                            it.relationship.contains("keluarga", ignoreCase = true)
                                    } ?: contacts.firstOrNull()

                                    if (familyContact != null && familyContact.phone.isNotBlank()) {
                                        dialEmergencyNumber(
                                            phone = familyContact.phone,
                                            label = "${familyContact.name} (${familyContact.phone})",
                                        )
                                    } else {
                                        Toast.makeText(
                                            requireContext(),
                                            "Belum ada kontak darurat tersimpan. Silakan tambahkan kontak terlebih dahulu.",
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                        navHost?.navigateToEmergencyContact(1)
                                    }
                                }
                                else -> dialEmergencyNumber("112", "Layanan Darurat Terpadu (112)")
                            }
                        },
                        onNavItemSelected = { route ->
                            when (route) {
                                "home"    -> { /* already on home */ }
                                "map"     -> navHost?.navigateToMap()
                                "report"  -> navHost?.navigateToReport()
                                "profile" -> navHost?.navigateToProfile()
                            }
                        },
                        onCommunityFabClick = {
                            navHost?.navigateToCompanion()
                        },
                    )
                }
            }
        }
    }

    private fun dialEmergencyNumber(phone: String, label: String) {
        Toast.makeText(
            requireContext(),
            "🚨 Menghubungi $label...",
            Toast.LENGTH_SHORT,
        ).show()
        try {
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${phone.trim()}")
            }
            startActivity(dialIntent)
        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "Tidak dapat membuka dialer: ${e.message}",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }
}

package com.example.resq.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.example.resq.data.UserSessionManager
import com.example.resq.ui.navigation.NavigationHost
import com.example.resq.ui.screen.admin.AdminScreen
import com.example.resq.ui.theme.ResQTheme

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

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                ResQTheme {
                    AdminScreen(
                        adminName  = sessionManager.userName ?: "Admin ResQ",
                        adminEmail = sessionManager.userEmail ?: "admin@resq.id",
                        onLogout   = {
                            sessionManager.clearSession()
                            Toast.makeText(requireContext(), "Admin logout", Toast.LENGTH_SHORT).show()
                            navHost?.navigateToAuth()
                        },
                    )
                }
            }
        }
    }
}

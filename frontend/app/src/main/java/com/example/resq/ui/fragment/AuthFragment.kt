package com.example.resq.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.example.resq.BuildConfig
import com.example.resq.data.UserSessionManager
import com.example.resq.data.remote.ApiClient
import com.example.resq.data.remote.CreateEmergencyContactRequest
import com.example.resq.data.remote.ForgotPasswordRequest
import com.example.resq.data.remote.LoginRequest
import com.example.resq.data.remote.RegisterRequest
import com.example.resq.data.remote.ResendVerificationRequest
import com.example.resq.data.remote.SocialLoginRequest
import com.example.resq.ui.model.EmergencyContact
import com.example.resq.ui.navigation.NavigationHost
import com.example.resq.ui.screen.EmergencyContactScreen
import com.example.resq.ui.screen.ForgotPasswordScreen
import com.example.resq.ui.screen.LoginScreen
import com.example.resq.ui.screen.RegisterScreen
import com.example.resq.ui.screen.VerificationScreen
import com.example.resq.ui.theme.ResQTheme
import kotlinx.coroutines.launch

private enum class AuthSubScreen {
    LOGIN,
    REGISTER,
    FORGOT_PASSWORD,
    VERIFICATION,
    EMERGENCY_CONTACT,
}

/**
 * Fragment responsible for the entire Authentication & Onboarding flow:
 * Login <-> Register -> Verification -> Emergency Contacts (1/3 -> 2/3 -> 3/3).
 */
class AuthFragment : Fragment() {

    private lateinit var sessionManager: UserSessionManager
    private var socialLoginInProgress = false

    companion object {
        private const val ARG_START_STEP = "arg_start_step"

        fun newInstance(emergencyContactStep: Int = 0): AuthFragment {
            return AuthFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_START_STEP, emergencyContactStep)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = UserSessionManager(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val initialStep = arguments?.getInt(ARG_START_STEP, 0) ?: 0
        val api = ApiClient.getService(requireContext())

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                ResQTheme {
                    val initialScreen = if (initialStep > 0) {
                        AuthSubScreen.EMERGENCY_CONTACT
                    } else {
                        AuthSubScreen.LOGIN
                    }

                    var currentSubScreen by remember { mutableStateOf(initialScreen) }
                    var loginError by remember { mutableStateOf<String?>(null) }
                    var socialLoadingProvider by remember { mutableStateOf<String?>(null) }
                    var pendingEmail by remember { mutableStateOf("") }
                    var pendingName by remember { mutableStateOf("") }
                    var pendingPassword by remember { mutableStateOf("") }
                    var emergencyContactStep by remember {
                        mutableIntStateOf(if (initialStep > 0) initialStep else 1)
                    }

                    val navHost = activity as? NavigationHost

                    when (currentSubScreen) {
                        // ── 1. LOGIN ───────────────────────────────────────────
                        AuthSubScreen.LOGIN -> LoginScreen(
                            socialLoadingProvider = socialLoadingProvider,
                            externalError = loginError,
                            onClearExternalError = { loginError = null },
                            onLoginClick = { email, password ->
                                val trimmedEmail = email.trim()
                                lifecycleScope.launch {
                                    try {
                                        val res = api.login(LoginRequest(identifier = trimmedEmail, password = password))
                                        val body = res.body()
                                        if (res.isSuccessful && body?.data != null) {
                                            val data = body.data
                                            val isAdmin = data.user.role.equals("ADMIN", ignoreCase = true)
                                            sessionManager.saveAuthTokens(data.accessToken, data.refreshToken)
                                            sessionManager.userId = data.user.id
                                            sessionManager.username = data.user.username
                                            sessionManager.saveUserSession(
                                                email   = data.user.email,
                                                name    = data.user.fullName,
                                                phone   = data.user.phoneNumber,
                                                isAdmin = isAdmin,
                                            )

                                            // Sync emergency contacts into local session for Home/Profile
                                            try {
                                                val contactsRes = api.getEmergencyContacts()
                                                val remoteContacts = contactsRes.body()?.data.orEmpty()
                                                sessionManager.saveEmergencyContacts(
                                                    remoteContacts.mapIndexed { idx, c ->
                                                        EmergencyContact(
                                                            id           = idx + 1,
                                                            name         = c.contactName,
                                                            relationship = c.relationship ?: "Family",
                                                            phone        = c.phoneNumber,
                                                        )
                                                    }
                                                )
                                            } catch (_: Exception) {}

                                            loginError = null
                                            Toast.makeText(
                                                requireContext(),
                                                if (isAdmin) "Login Admin berhasil!" else "Login berhasil!",
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                            if (isAdmin) navHost?.navigateToAdmin() else navHost?.navigateToHome()
                                        } else {
                                            loginError = ApiClient.parseErrorMessage(res, "Email atau password salah.")
                                        }
                                    } catch (e: Exception) {
                                        loginError = "${e.javaClass.simpleName}: ${e.message}"
                                    }
                                }
                            },
                            onNavigateToRegister = {
                                currentSubScreen = AuthSubScreen.REGISTER
                            },
                            onForgotPasswordClick = {
                                currentSubScreen = AuthSubScreen.FORGOT_PASSWORD
                            },
                            onSocialLoginClick = { provider ->
                                startSocialLogin(provider, api, navHost,
                                    setLoading = { socialLoadingProvider = it },
                                    onFailure = { loginError = it },
                                )
                            },
                        )

                        // ── 2. REGISTER ────────────────────────────────────────
                        AuthSubScreen.REGISTER -> RegisterScreen(
                            socialLoadingProvider = socialLoadingProvider,
                            onRegisterClick = { name, email, password, username, phone ->
                                lifecycleScope.launch {
                                    try {
                                        val res = api.register(
                                            RegisterRequest(
                                                fullName    = name,
                                                username    = username,
                                                email       = email,
                                                phoneNumber = phone,
                                                password    = password,
                                            )
                                        )
                                        if (res.isSuccessful) {
                                            pendingEmail = email
                                            pendingName = name
                                            pendingPassword = password
                                            sessionManager.userPhone = phone.ifBlank { null }
                                            sessionManager.username = username
                                            currentSubScreen = AuthSubScreen.VERIFICATION
                                        } else {
                                            Toast.makeText(
                                                requireContext(),
                                                ApiClient.parseErrorMessage(res, "Registrasi gagal"),
                                                Toast.LENGTH_LONG,
                                            ).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            requireContext(),
                                            "Tidak dapat terhubung ke server.",
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                    }
                                }
                            },
                            onNavigateToLogin = {
                                currentSubScreen = AuthSubScreen.LOGIN
                            },
                            onSocialRegisterClick = { provider ->
                                startSocialLogin(provider, api, navHost,
                                    setLoading = { socialLoadingProvider = it },
                                    onFailure = { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() },
                                )
                            },
                        )

                        // ── 2b. FORGOT PASSWORD ────────────────────────────────
                        AuthSubScreen.FORGOT_PASSWORD -> ForgotPasswordScreen(
                            onBackToLogin = {
                                currentSubScreen = AuthSubScreen.LOGIN
                            },
                            onResetSent = { email ->
                                lifecycleScope.launch {
                                    try {
                                        api.forgotPassword(ForgotPasswordRequest(email.trim()))
                                    } catch (_: Exception) {}
                                    Toast.makeText(
                                        requireContext(),
                                        "Jika email terdaftar, link reset password telah dikirim ke $email",
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            },
                        )

                        // ── 3. VERIFICATION ────────────────────────────────────
                        AuthSubScreen.VERIFICATION -> VerificationScreen(
                            onDismiss = {
                                currentSubScreen = AuthSubScreen.LOGIN
                            },
                            onResendEmail = {
                                lifecycleScope.launch {
                                    try {
                                        // Attempt login first (succeeds immediately if AUTO_VERIFY_EMAIL=true or user already clicked email link)
                                        val loginRes = api.login(LoginRequest(identifier = pendingEmail, password = pendingPassword))
                                        val loginData = loginRes.body()?.data
                                        if (loginRes.isSuccessful && loginData != null) {
                                            sessionManager.saveAuthTokens(loginData.accessToken, loginData.refreshToken)
                                            sessionManager.userId = loginData.user.id
                                            sessionManager.username = loginData.user.username
                                            sessionManager.saveUserSession(
                                                email = loginData.user.email,
                                                name  = loginData.user.fullName,
                                                phone = loginData.user.phoneNumber,
                                            )
                                            Toast.makeText(
                                                requireContext(),
                                                "Email terverifikasi! Lanjut ke pengaturan kontak darurat.",
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                            emergencyContactStep = 1
                                            currentSubScreen = AuthSubScreen.EMERGENCY_CONTACT
                                        } else if (loginRes.code() == 403) {
                                            api.resendVerification(ResendVerificationRequest(pendingEmail))
                                            Toast.makeText(
                                                requireContext(),
                                                "Email belum diverifikasi. Link verifikasi telah dikirim ulang ke $pendingEmail.",
                                                Toast.LENGTH_LONG,
                                            ).show()
                                        } else {
                                            Toast.makeText(
                                                requireContext(),
                                                ApiClient.parseErrorMessage(loginRes),
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                        }
                                    } catch (_: Exception) {
                                        Toast.makeText(
                                            requireContext(),
                                            "Gagal menghubungi server.",
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                    }
                                }
                            },
                        )

                        // ── 4. EMERGENCY CONTACT (1 -> 2 -> 3) ─────────────────
                        AuthSubScreen.EMERGENCY_CONTACT -> EmergencyContactScreen(
                            contactStep = emergencyContactStep,
                            onSaveAndContinue = { name, relationship, phone ->
                                lifecycleScope.launch {
                                    if (sessionManager.accessToken != null) {
                                        try {
                                            api.createEmergencyContact(
                                                CreateEmergencyContactRequest(
                                                    contactName  = name,
                                                    phoneNumber  = phone,
                                                    relationship = relationship,
                                                    priority     = emergencyContactStep,
                                                )
                                            )
                                        } catch (_: Exception) {}
                                    }
                                    sessionManager.addEmergencyContact(
                                        EmergencyContact(
                                            id           = emergencyContactStep,
                                            name         = name,
                                            relationship = relationship,
                                            phone        = phone,
                                        )
                                    )
                                    Toast.makeText(
                                        requireContext(),
                                        "Kontak $name ($relationship) disimpan",
                                        Toast.LENGTH_SHORT,
                                    ).show()

                                    if (emergencyContactStep < 3) {
                                        emergencyContactStep++
                                    } else {
                                        if (!sessionManager.isLoggedIn && pendingEmail.isNotBlank()) {
                                            sessionManager.saveUserSession(email = pendingEmail, name = pendingName)
                                        }
                                        navHost?.navigateToHome()
                                    }
                                }
                            },
                            onSkip = {
                                if (emergencyContactStep < 3) {
                                    emergencyContactStep++
                                } else {
                                    if (!sessionManager.isLoggedIn && pendingEmail.isNotBlank()) {
                                        sessionManager.saveUserSession(email = pendingEmail, name = pendingName)
                                    }
                                    navHost?.navigateToHome()
                                }
                            },
                            onDismiss = {
                                if (!sessionManager.isLoggedIn && pendingEmail.isNotBlank()) {
                                    sessionManager.saveUserSession(email = pendingEmail, name = pendingName)
                                }
                                navHost?.navigateToHome()
                            },
                        )
                    }
                }
            }
        }
    }

    private fun startSocialLogin(
        provider: String,
        api: com.example.resq.data.remote.ResQApiService,
        navHost: NavigationHost?,
        setLoading: (String?) -> Unit,
        onFailure: (String) -> Unit,
    ) {
        val normalizedProvider = provider.lowercase()
        if (socialLoginInProgress) return
        socialLoginInProgress = true
        setLoading(normalizedProvider)
        lifecycleScope.launch {
            try {
                val identity = when (normalizedProvider) {
                    "google" -> if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()) {
                        requestGoogleIdentity(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                    } else "google.user@resq.id" to "ResQ Google User"
                    "apple" -> "apple.user@resq.id" to "ResQ Apple User"
                    else -> error("Provider tidak didukung.")
                }
                val response = api.socialLogin(SocialLoginRequest(normalizedProvider, identity.first, identity.second))
                val result = response.body()?.data
                if (response.isSuccessful && result != null) {
                    val user = result.user
                    val isAdmin = user.role.equals("ADMIN", ignoreCase = true)
                    sessionManager.saveAuthTokens(result.accessToken, result.refreshToken)
                    sessionManager.userId = user.id
                    sessionManager.username = user.username
                    sessionManager.saveUserSession(user.email, user.fullName, user.phoneNumber, isAdmin)
                    if (isAdmin) navHost?.navigateToAdmin() else navHost?.navigateToHome()
                } else {
                    onFailure(ApiClient.parseErrorMessage(response))
                }
            } catch (e: Exception) {
                onFailure("${e.javaClass.simpleName}: ${e.message}")
            } finally {
                socialLoginInProgress = false
                setLoading(null)
            }
        }
    }

    private suspend fun requestGoogleIdentity(serverClientId: String): Pair<String, String> {
        val option = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(serverClientId)
            .setAutoSelectEnabled(false)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()
        val result = CredentialManager.create(requireContext())
            .getCredential(requireActivity(), request)
        val credential = result.credential
        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) error("Kredensial Google tidak valid.")
        val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
        return googleCredential.id to
            (googleCredential.displayName ?: googleCredential.givenName ?: "Google User")
    }
}

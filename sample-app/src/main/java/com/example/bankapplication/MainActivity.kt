package com.example.bankapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bankapplication.sdk.account.AccountSdk
import com.example.bankapplication.sdk.account.ui.AccountScreen
import com.example.bankapplication.sdk.account.ui.AccountViewModel
import com.example.bankapplication.sdk.account.ui.AccountViewModelFactory
import com.example.bankapplication.sdk.auth.AuthSdk
import com.example.bankapplication.sdk.auth.ui.LoginScreen
import com.example.bankapplication.sdk.auth.ui.LoginViewModel
import com.example.bankapplication.sdk.auth.ui.LoginViewModelFactory
import com.example.bankapplication.sdk.core.CoreSdk
import com.example.bankapplication.sdk.core.session.SessionManager
import com.example.bankapplication.ui.theme.BankApplicationTheme

class MainActivity : ComponentActivity() {

    private val coreSdk: CoreSdk = CoreSdk()
    private val authSdk: AuthSdk = AuthSdk(coreSdk)
    private val accountSdk: AccountSdk = AccountSdk(coreSdk)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BankApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BankAppMainNavigation(
                        authSdk = authSdk,
                        accountSdk = accountSdk,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
public fun BankAppMainNavigation(
    authSdk: AuthSdk,
    accountSdk: AccountSdk,
    modifier: Modifier = Modifier
) {
    val sessionManager = SessionManager.getInstance()
    val activeSession by sessionManager.currentSession.collectAsState()
    val currentSession = activeSession

    val loginViewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(authSdk.authService)
    )

    if (currentSession == null) {
        LaunchedEffect(Unit) {
            if (loginViewModel.uiState.value.session != null) {
                loginViewModel.logout()
            }
        }
        LoginScreen(
            viewModel = loginViewModel,
            onLoginSuccess = {
                // Active session StateFlow will automatically trigger navigation to AccountScreen
            },
            modifier = modifier
        )
    } else {
        val accountViewModel: AccountViewModel = viewModel(
            factory = AccountViewModelFactory(accountSdk.accountService)
        )
        AccountScreen(
            viewModel = accountViewModel,
            onLogoutRequested = {
                loginViewModel.logout()
            },
            modifier = modifier
        )
    }
}

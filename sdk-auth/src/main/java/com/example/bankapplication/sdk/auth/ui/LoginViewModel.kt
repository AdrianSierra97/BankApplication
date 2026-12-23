package com.example.bankapplication.sdk.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bankapplication.sdk.auth.lockout.LockoutManager
import com.example.bankapplication.sdk.auth.service.AuthService
import com.example.bankapplication.sdk.auth.service.AuthServiceImpl
import com.example.bankapplication.sdk.core.model.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

public class LoginViewModel(
    private val authService: AuthService = AuthServiceImpl(),
    private val lockoutManager: LockoutManager = (authService as? AuthServiceImpl)?.getLockoutManager() ?: LockoutManager()
) : ViewModel() {

    private val _uiState: MutableStateFlow<LoginUiState> = MutableStateFlow(LoginUiState())
    public val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    public fun onUsernameChanged(username: String) {
        val trimmed = username.trim()
        val isLocked = if (trimmed.isNotBlank()) lockoutManager.isLocked(trimmed) else false
        val remaining = if (trimmed.isNotBlank()) lockoutManager.getRemainingAttempts(trimmed) else 5
        _uiState.update { current ->
            current.copy(
                usernameInput = username,
                errorMessage = null,
                isLockedOut = isLocked,
                remainingAttempts = remaining
            )
        }
    }

    public fun onPasswordChanged(password: String) {
        _uiState.update { current ->
            current.copy(
                passwordInput = password,
                errorMessage = null
            )
        }
    }

    public fun login() {
        val currentState = _uiState.value
        val username = currentState.usernameInput.trim()
        val password = currentState.passwordInput

        if (username.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Ingrese usuario y contraseña") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            when (val result = authService.authenticate(username, password)) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            passwordInput = "",
                            errorMessage = null,
                            isLockedOut = false,
                            session = result.session
                        )
                    }
                }
                is AuthResult.AccountLocked -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            passwordInput = "",
                            isLockedOut = true,
                            remainingAttempts = 0,
                            errorMessage = "Cuenta bloqueada por múltiples intentos fallidos (máximo 5)."
                        )
                    }
                }
                is AuthResult.InvalidCredentials -> {
                    val remaining = lockoutManager.getRemainingAttempts(username)
                    val isLocked = remaining == 0
                    val msg = if (isLocked) {
                        "Cuenta bloqueada por múltiples intentos fallidos (máximo 5)."
                    } else {
                        "Credenciales incorrectas. Intentos restantes: $remaining"
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            passwordInput = "",
                            isLockedOut = isLocked,
                            remainingAttempts = remaining,
                            errorMessage = msg
                        )
                    }
                }
                is AuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message ?: "Error inesperado de autenticación"
                        )
                    }
                }
            }
        }
    }

    public fun logout() {
        authService.logout()
        _uiState.update {
            LoginUiState()
        }
    }
}

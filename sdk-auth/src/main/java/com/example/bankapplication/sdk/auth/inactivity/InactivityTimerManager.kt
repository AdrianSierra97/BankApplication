package com.example.bankapplication.sdk.auth.inactivity

import com.example.bankapplication.sdk.core.session.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

public class InactivityTimerManager(
    public val timeoutMs: Long = DEFAULT_TIMEOUT_MS,
    private val sessionManager: SessionManager = SessionManager.getInstance(),
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
) {
    private var timerJob: Job? = null

    private val _isExpired: MutableStateFlow<Boolean> = MutableStateFlow(false)
    public val isExpired: StateFlow<Boolean> = _isExpired.asStateFlow()

    private val _expirationEvents: MutableSharedFlow<Unit> = MutableSharedFlow(replay = 0)
    public val expirationEvents: SharedFlow<Unit> = _expirationEvents.asSharedFlow()

    public var onExpirationListener: (() -> Unit)? = null

    public fun start() {
        stop()
        _isExpired.value = false
        timerJob = coroutineScope.launch {
            delay(timeoutMs)
            handleExpiration()
        }
    }

    public fun onUserInteraction() {
        if (_isExpired.value) return
        start()
    }

    public fun stop() {
        timerJob?.cancel()
        timerJob = null
    }

    public fun reset() {
        stop()
        _isExpired.value = false
    }

    private suspend fun handleExpiration() {
        _isExpired.value = true
        sessionManager.clearSession()
        _expirationEvents.emit(Unit)
        onExpirationListener?.invoke()
    }

    public companion object {
        public const val DEFAULT_TIMEOUT_MS: Long = 300_000L
    }
}

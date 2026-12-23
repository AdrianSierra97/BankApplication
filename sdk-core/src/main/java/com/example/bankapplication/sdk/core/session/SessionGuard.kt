package com.example.bankapplication.sdk.core.session

import com.example.bankapplication.sdk.core.model.UserSession

public object SessionGuard {

    public fun isSessionValid(expected: UserSession?, current: UserSession?): Boolean {
        if (expected == null || current == null) return false
        return expected.userId == current.userId && expected.sessionId == current.sessionId
    }

    public fun <T> filterCrossSessionResponse(
        requestSession: UserSession?,
        currentSession: UserSession?,
        responsePayload: T
    ): T? {
        if (!isSessionValid(requestSession, currentSession)) {
            return null
        }
        return responsePayload
    }
}

package com.example.localcast.pairing

import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap

enum class SessionScope {
    READ_MEDIA,
    STREAM_MEDIA,
    DOWNLOAD_MEDIA,
    ADMIN
}

data class SessionToken(
    val token: String,
    val clientId: String,
    val clientName: String,
    val clientIp: String,
    val issuedAtMs: Long = System.currentTimeMillis(),
    val expiresAtMs: Long = System.currentTimeMillis() + SecureSessionTokenProvider.DEFAULT_DURATION_MS,
    val scopes: Set<SessionScope> = setOf(SessionScope.READ_MEDIA, SessionScope.STREAM_MEDIA)
) {
    val isExpired: Boolean
        get() = System.currentTimeMillis() > expiresAtMs
}

sealed class TokenValidationResult {
    data class Valid(val session: SessionToken) : TokenValidationResult()
    object Expired : TokenValidationResult()
    object Revoked : TokenValidationResult()
    object NotFound : TokenValidationResult()
    object InvalidFormat : TokenValidationResult()

    val isValid: Boolean
        get() = this is Valid
}

/**
 * Provider interface for issuing, validating, refreshing, and revoking secure session tokens.
 */
interface SecureSessionTokenProvider {

    fun issueToken(
        clientName: String,
        clientIp: String,
        scopes: Set<SessionScope> = setOf(SessionScope.READ_MEDIA, SessionScope.STREAM_MEDIA),
        validityDurationMs: Long = DEFAULT_DURATION_MS
    ): SessionToken

    fun validateToken(token: String?): TokenValidationResult
    fun verifySessionToken(token: String?): Boolean
    fun getSession(token: String?): SessionToken?
    fun refreshToken(token: String, extensionMs: Long = DEFAULT_DURATION_MS): Result<SessionToken>
    fun revokeToken(token: String): Boolean
    fun revokeAllTokens()
    fun cleanExpiredSessions()
    fun getActiveSessions(): List<SessionToken>

    companion object {
        const val DEFAULT_DURATION_MS: Long = 24 * 60 * 60 * 1000L // 24 hours
        const val TOKEN_BYTE_LENGTH: Int = 32 // 256 bits of entropy
    }
}

/**
 * Default in-memory thread-safe implementation using SecureRandom.
 */
class DefaultSecureSessionTokenProvider(
    private val random: SecureRandom = SecureRandom()
) : SecureSessionTokenProvider {

    private val sessions = ConcurrentHashMap<String, SessionToken>()

    override fun issueToken(
        clientName: String,
        clientIp: String,
        scopes: Set<SessionScope>,
        validityDurationMs: Long
    ): SessionToken {
        cleanExpiredSessions()

        val tokenBytes = ByteArray(SecureSessionTokenProvider.TOKEN_BYTE_LENGTH)
        random.nextBytes(tokenBytes)
        val tokenString = tokenBytes.joinToString("") { "%02x".format(it) }

        val clientId = tokenString.take(8)
        val now = System.currentTimeMillis()
        val session = SessionToken(
            token = tokenString,
            clientId = clientId,
            clientName = clientName,
            clientIp = clientIp,
            issuedAtMs = now,
            expiresAtMs = now + validityDurationMs,
            scopes = scopes
        )

        sessions[tokenString] = session
        return session
    }

    override fun validateToken(token: String?): TokenValidationResult {
        if (token.isNullOrBlank()) return TokenValidationResult.InvalidFormat
        val session = sessions[token] ?: return TokenValidationResult.NotFound
        if (session.isExpired) {
            sessions.remove(token)
            return TokenValidationResult.Expired
        }
        return TokenValidationResult.Valid(session)
    }

    override fun verifySessionToken(token: String?): Boolean {
        return validateToken(token).isValid
    }

    override fun getSession(token: String?): SessionToken? {
        val result = validateToken(token)
        return (result as? TokenValidationResult.Valid)?.session
    }

    override fun refreshToken(token: String, extensionMs: Long): Result<SessionToken> {
        val session = sessions[token] ?: return Result.failure(Exception("Session token not found"))
        if (session.isExpired) {
            sessions.remove(token)
            return Result.failure(Exception("Session token has already expired"))
        }

        val updated = session.copy(
            expiresAtMs = maxOf(session.expiresAtMs, System.currentTimeMillis()) + extensionMs
        )
        sessions[token] = updated
        return Result.success(updated)
    }

    override fun revokeToken(token: String): Boolean {
        return sessions.remove(token) != null
    }

    override fun revokeAllTokens() {
        sessions.clear()
    }

    override fun cleanExpiredSessions() {
        val now = System.currentTimeMillis()
        val iterator = sessions.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (now > entry.value.expiresAtMs) {
                iterator.remove()
            }
        }
    }

    override fun getActiveSessions(): List<SessionToken> {
        cleanExpiredSessions()
        return sessions.values.toList()
    }
}

package com.playerbox.core.data

enum class AuthError {
    INVALID_EMAIL,
    WRONG_CREDENTIALS,
    EMAIL_IN_USE,
    WEAK_PASSWORD,
    NO_NETWORK,
    TOO_MANY_ATTEMPTS,
    UNKNOWN,
}

class AuthException(val error: AuthError, cause: Throwable? = null) : Exception(cause)

/** Contas de usuário. As operações falham com [AuthException]. */
interface AuthRepository {
    /** E-mail da conta conectada, ou null se ninguém entrou. */
    fun currentEmail(): String?

    suspend fun signIn(email: String, password: String)

    suspend fun signUp(email: String, password: String)

    suspend fun sendPasswordReset(email: String)

    fun signOut()
}

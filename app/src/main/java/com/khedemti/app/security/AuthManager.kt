package com.khedemti.app.security

import android.content.Context

data class AuthConfig(
    val enabled: Boolean = false,
    val username: String = "",
    val securityQuestion1Index: Int = 0,
    val securityQuestion2Index: Int = 1,
    val hasRecoveryKey: Boolean = false,
    val failedAttempts: Int = 0,
    val lockoutUntilMillis: Long = 0L
)

sealed class LoginResult {
    data object Success : LoginResult()
    data class InvalidCredentials(val remainingAttempts: Int) : LoginResult()
    data class LockedOut(val remainingSeconds: Long) : LoginResult()
}

object AuthManager {

    private const val PREFS_NAME = "khedemti_auth_prefs"
    private const val KEY_ENABLED = "auth_enabled"
    private const val KEY_USERNAME = "auth_username"
    private const val KEY_PASS_HASH = "auth_pass_hash"
    private const val KEY_Q1_INDEX = "auth_q1_idx"
    private const val KEY_A1_HASH = "auth_a1_hash"
    private const val KEY_Q2_INDEX = "auth_q2_idx"
    private const val KEY_A2_HASH = "auth_a2_hash"
    private const val KEY_RECOVERY_HASH = "auth_recovery_hash"
    private const val KEY_FAILED_ATTEMPTS = "auth_failed_attempts"
    private const val KEY_LOCKOUT_UNTIL = "auth_lockout_until"

    private const val MAX_ATTEMPTS = 5
    private const val LOCKOUT_DURATION_MS = 60_000L

    fun loadConfig(context: Context): AuthConfig {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AuthConfig(
            enabled = p.getBoolean(KEY_ENABLED, false),
            username = p.getString(KEY_USERNAME, "") ?: "",
            securityQuestion1Index = p.getInt(KEY_Q1_INDEX, 0),
            securityQuestion2Index = p.getInt(KEY_Q2_INDEX, 1),
            hasRecoveryKey = !p.getString(KEY_RECOVERY_HASH, "").isNullOrBlank(),
            failedAttempts = p.getInt(KEY_FAILED_ATTEMPTS, 0),
            lockoutUntilMillis = p.getLong(KEY_LOCKOUT_UNTIL, 0L)
        )
    }

    fun enableLogin(
        context: Context,
        username: String,
        password: String,
        question1Index: Int,
        answer1: String,
        question2Index: Int,
        answer2: String
    ): String {
        val recoveryKey = PasswordHasher.generateRecoveryKey()
        val passHash = PasswordHasher.hashSecret(password, normalizeCase = false)
        val a1Hash = PasswordHasher.hashSecret(answer1, normalizeCase = true)
        val a2Hash = PasswordHasher.hashSecret(answer2, normalizeCase = true)
        val recoveryHash = PasswordHasher.hashSecret(recoveryKey.replace("-", ""), normalizeCase = true)

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, true)
            .putString(KEY_USERNAME, username.trim())
            .putString(KEY_PASS_HASH, passHash)
            .putInt(KEY_Q1_INDEX, question1Index)
            .putString(KEY_A1_HASH, a1Hash)
            .putInt(KEY_Q2_INDEX, question2Index)
            .putString(KEY_A2_HASH, a2Hash)
            .putString(KEY_RECOVERY_HASH, recoveryHash)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()

        return recoveryKey
    }

    fun verifyLogin(context: Context, usernameInput: String, passwordInput: String): LoginResult {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val lockoutUntil = p.getLong(KEY_LOCKOUT_UNTIL, 0L)
        if (lockoutUntil > now) {
            return LoginResult.LockedOut(((lockoutUntil - now) / 1000L).coerceAtLeast(1L))
        }

        val storedUser = (p.getString(KEY_USERNAME, "") ?: "").trim()
        val storedHash = p.getString(KEY_PASS_HASH, "") ?: ""
        val userMatches = storedUser.isBlank() || storedUser.equals(usernameInput.trim(), ignoreCase = true)
        val passMatches = PasswordHasher.verifySecret(passwordInput, storedHash, normalizeCase = false)

        return if (userMatches && passMatches) {
            p.edit()
                .putInt(KEY_FAILED_ATTEMPTS, 0)
                .putLong(KEY_LOCKOUT_UNTIL, 0L)
                .apply()
            LoginResult.Success
        } else {
            val fails = p.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
            if (fails >= MAX_ATTEMPTS) {
                p.edit()
                    .putInt(KEY_FAILED_ATTEMPTS, 0)
                    .putLong(KEY_LOCKOUT_UNTIL, now + LOCKOUT_DURATION_MS)
                    .apply()
                LoginResult.LockedOut(LOCKOUT_DURATION_MS / 1000L)
            } else {
                p.edit().putInt(KEY_FAILED_ATTEMPTS, fails).apply()
                LoginResult.InvalidCredentials(MAX_ATTEMPTS - fails)
            }
        }
    }

    fun verifySecurityQuestions(context: Context, answer1: String, answer2: String): Boolean {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val h1 = p.getString(KEY_A1_HASH, "") ?: ""
        val h2 = p.getString(KEY_A2_HASH, "") ?: ""
        return PasswordHasher.verifySecret(answer1, h1, normalizeCase = true) &&
            PasswordHasher.verifySecret(answer2, h2, normalizeCase = true)
    }

    fun verifyRecoveryKey(context: Context, recoveryKeyInput: String): Boolean {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedHash = p.getString(KEY_RECOVERY_HASH, "") ?: ""
        val normalized = recoveryKeyInput.trim().replace("-", "").replace(" ", "")
        return PasswordHasher.verifySecret(normalized, storedHash, normalizeCase = true)
    }

    fun resetPasswordAfterRecovery(context: Context, newPassword: String) {
        val passHash = PasswordHasher.hashSecret(newPassword, normalizeCase = false)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PASS_HASH, passHash)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()
    }

    fun changePassword(context: Context, currentPassword: String, newPassword: String): Boolean {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedHash = p.getString(KEY_PASS_HASH, "") ?: ""
        if (!PasswordHasher.verifySecret(currentPassword, storedHash, normalizeCase = false)) {
            return false
        }
        val newHash = PasswordHasher.hashSecret(newPassword, normalizeCase = false)
        p.edit().putString(KEY_PASS_HASH, newHash).apply()
        return true
    }

    fun regenerateRecoveryKey(context: Context, currentPassword: String): String? {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedHash = p.getString(KEY_PASS_HASH, "") ?: ""
        if (!PasswordHasher.verifySecret(currentPassword, storedHash, normalizeCase = false)) {
            return null
        }
        val newKey = PasswordHasher.generateRecoveryKey()
        val keyHash = PasswordHasher.hashSecret(newKey.replace("-", ""), normalizeCase = true)
        p.edit().putString(KEY_RECOVERY_HASH, keyHash).apply()
        return newKey
    }

    fun disableLogin(context: Context, currentPassword: String): Boolean {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedHash = p.getString(KEY_PASS_HASH, "") ?: ""
        if (!PasswordHasher.verifySecret(currentPassword, storedHash, normalizeCase = false)) {
            return false
        }
        p.edit()
            .putBoolean(KEY_ENABLED, false)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()
        return true
    }
}

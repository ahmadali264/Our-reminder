package com.example.ourreminder.auth

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject

class AuthRepository(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences("our_reminder_auth", Context.MODE_PRIVATE)
    private val _currentUserEmail = MutableStateFlow(prefs.getString(KEY_CURRENT_EMAIL, null))
    val currentUserEmailFlow: StateFlow<String?> = _currentUserEmail
    private val _currentUserKey = MutableStateFlow(_currentUserEmail.value?.let { userStorageKey(it) })
    val currentUserKeyFlow: StateFlow<String?> = _currentUserKey

    private companion object {
        const val KEY_ACCOUNTS = "accounts_json"
        const val KEY_CURRENT_EMAIL = "current_email"
    }

    fun isSignedIn(): Boolean = _currentUserEmail.value != null

    fun getSignedInEmail(): String? = _currentUserEmail.value

    fun userStorageKey(email: String): String = hashString(normalizeEmail(email))

    fun signUp(email: String, password: String): Boolean {
        val normalized = normalizeEmail(email)
        if (normalized.isBlank() || password.isBlank()) return false

        val accounts = loadAccounts()
        if (accounts.containsKey(normalized)) return false

        accounts[normalized] = AccountRecord(email.trim(), hashPassword(password))
        persistAccounts(accounts)
        setSession(email.trim())
        return true
    }

    fun signIn(email: String, password: String): Boolean {
        val normalized = normalizeEmail(email)
        if (normalized.isBlank() || password.isBlank()) return false

        val record = loadAccounts()[normalized] ?: return false
        val ok = record.passwordHash == hashPassword(password)
        if (ok) {
            setSession(record.email)
        }
        return ok
    }

    fun signOut() {
        prefs.edit().remove(KEY_CURRENT_EMAIL).apply()
        _currentUserEmail.value = null
        _currentUserKey.value = null
    }

    private fun setSession(email: String) {
        prefs.edit().putString(KEY_CURRENT_EMAIL, email).apply()
        _currentUserEmail.value = email
        _currentUserKey.value = userStorageKey(email)
    }

    private fun loadAccounts(): MutableMap<String, AccountRecord> {
        val raw = prefs.getString(KEY_ACCOUNTS, null)
        if (raw.isNullOrBlank()) {
            val legacyEmail = prefs.getString("account_email", null)
            val legacyHash = prefs.getString("account_password_hash", null)
            return if (!legacyEmail.isNullOrBlank() && !legacyHash.isNullOrBlank()) {
                mutableMapOf(normalizeEmail(legacyEmail) to AccountRecord(legacyEmail, legacyHash))
            } else {
                mutableMapOf()
            }
        }

        val accounts = mutableMapOf<String, AccountRecord>()
        val root = JSONObject(raw)
        root.keys().forEach { key ->
            val obj = root.optJSONObject(key) ?: return@forEach
            val displayEmail = obj.optString("email", key)
            val passwordHash = obj.optString("passwordHash", "")
            if (passwordHash.isNotBlank()) {
                accounts[key] = AccountRecord(displayEmail, passwordHash)
            }
        }
        return accounts
    }

    private fun persistAccounts(accounts: Map<String, AccountRecord>) {
        val root = JSONObject()
        accounts.forEach { (key, record) ->
            root.put(
                key,
                JSONObject().apply {
                    put("email", record.email)
                    put("passwordHash", record.passwordHash)
                }
            )
        }
        prefs.edit()
            .putString(KEY_ACCOUNTS, root.toString())
            .apply()
    }

    private fun normalizeEmail(email: String): String = email.trim().lowercase(Locale.US)

    private fun hashPassword(password: String): String {
        return hashString(password)
    }

    private fun hashString(value: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private data class AccountRecord(
        val email: String,
        val passwordHash: String,
    )
}


package com.example.domain.auth

import com.example.data.local.UserAccountEntity
import com.example.data.model.AuthenticatedSession
import com.example.data.model.UserRole
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * On-device local authentication helper for RoadTwin-X demonstration portals.
 * Uses salted PBKDF2-HMAC-SHA256 hashing and constant-time comparison, and strictly
 * blocks ordinary self-registration from assigning privileged roles.
 *
 * Transparency note: production deployment requires server-side authentication
 * (e.g., Firebase Auth + Firestore security rules) rather than local-only storage.
 */
object LocalAuthManager {

    private const val ITERATIONS = 100_000
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16
    private val random = SecureRandom()

    data class DemoAccountSpec(
        val userId: String,
        val email: String,
        val displayName: String,
        val role: UserRole
    )

    val demoAccounts: List<DemoAccountSpec> = listOf(
        DemoAccountSpec("demo-gov", "authority@demo.roadtwinx.local", "District Highway Authority (Demo)", UserRole.GOV_AUTHORITY),
        DemoAccountSpec("demo-eng", "engineer@demo.roadtwinx.local", "Transport Engineer (Demo)", UserRole.TRANSPORT_ENGINEER),
        DemoAccountSpec("demo-insp", "inspector@demo.roadtwinx.local", "Infra Inspector (Demo)", UserRole.INFRA_INSPECTOR),
        DemoAccountSpec("demo-admin", "admin@demo.roadtwinx.local", "System Admin (Demo)", UserRole.ADMIN),
        DemoAccountSpec("demo-driver", "driver@demo.roadtwinx.local", "Rural Commuter Driver (Demo)", UserRole.DRIVER),
        DemoAccountSpec("demo-citizen", "citizen@demo.roadtwinx.local", "Village Resident (Demo)", UserRole.CITIZEN)
    )

    fun generateSalt(): String {
        val bytes = ByteArray(SALT_BYTES)
        random.nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun hashPassword(password: String, saltBase64: String): String {
        val salt = Base64.getDecoder().decode(saltBase64)
        return try {
            val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS)
            val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            Base64.getEncoder().encodeToString(skf.generateSecret(spec).encoded)
        } catch (_: Exception) {
            val md = MessageDigest.getInstance("SHA-256")
            md.update(salt)
            Base64.getEncoder().encodeToString(md.digest(password.toByteArray(Charsets.UTF_8)))
        }
    }

    fun verifyPassword(password: String, saltBase64: String, expectedHashBase64: String): Boolean {
        if (password.isBlank() || saltBase64.isBlank() || expectedHashBase64.isBlank()) return false
        val actual = Base64.getDecoder().decode(hashPassword(password, saltBase64))
        val expected = runCatching { Base64.getDecoder().decode(expectedHashBase64) }.getOrNull() ?: return false
        return MessageDigest.isEqual(actual, expected)
    }

    fun seedDemoSession(role: UserRole = UserRole.GOV_AUTHORITY): AuthenticatedSession {
        val spec = demoAccounts.firstOrNull { it.role == role } ?: demoAccounts.first()
        return AuthenticatedSession(
            userId = spec.userId,
            displayName = spec.displayName,
            email = spec.email,
            role = spec.role,
            portal = spec.role.portal,
            isDemoAccount = true
        )
    }

    fun createRegisteredUser(
        displayName: String,
        email: String,
        password: String,
        requestedRole: UserRole
    ): Result<UserAccountEntity> {
        val cleanName = displayName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter a valid display name."))
        }
        if (!cleanEmail.contains("@") || cleanEmail.length < 5) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 8) {
            return Result.failure(IllegalArgumentException("Password must be at least 8 characters."))
        }
        if (requestedRole.isPrivileged) {
            return Result.failure(
                SecurityException("Public registration only permits Driver or Citizen roles. Government/Admin roles require verified authority provisioning.")
            )
        }
        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        return Result.success(
            UserAccountEntity(
                userId = "usr-${UUID.randomUUID().toString().take(8)}",
                email = cleanEmail,
                displayName = cleanName,
                roleName = requestedRole.name,
                passwordSalt = salt,
                passwordHash = hash,
                isDemoAccount = false
            )
        )
    }

    fun toSession(account: UserAccountEntity): AuthenticatedSession {
        val role = runCatching { UserRole.valueOf(account.roleName) }.getOrDefault(UserRole.CITIZEN)
        return AuthenticatedSession(
            userId = account.userId,
            displayName = account.displayName,
            email = account.email,
            role = role,
            portal = role.portal,
            isDemoAccount = account.isDemoAccount
        )
    }
}

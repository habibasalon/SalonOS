package com.habiba.salonos.staff.domain.session

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class HashedPin(
    val hash: String,
    val salt: String,
    val algorithm: String = StaffPinHasher.ALGORITHM
)

class StaffPinHasher(
    private val iterations: Int = DEFAULT_ITERATIONS,
    private val keyLengthBits: Int = DEFAULT_KEY_LENGTH_BITS,
    private val secureRandom: SecureRandom = SecureRandom()
) {
    fun hash(pin: CharArray): HashedPin {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        return HashedPin(
            hash = encode(derive(pin, salt)),
            salt = encode(salt)
        )
    }

    fun verify(pin: CharArray, expectedHash: String, salt: String): Boolean {
        val actual = derive(pin, decode(salt))
        return MessageDigest.isEqual(actual, decode(expectedHash))
    }

    private fun derive(pin: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin, salt, iterations, keyLengthBits)
        return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
    }

    private fun encode(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)
    private fun decode(value: String): ByteArray = Base64.getDecoder().decode(value)

    companion object {
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
        const val DEFAULT_ITERATIONS = 120_000
        const val DEFAULT_KEY_LENGTH_BITS = 256
        private const val SALT_BYTES = 16
    }
}

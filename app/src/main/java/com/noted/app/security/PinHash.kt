package com.noted.app.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * The PIN is never stored as text and never leaves the device: only a random
 * salt and a PBKDF2-HMAC-SHA256 hash of the four digits are written to disk.
 *
 * PBKDF2 is built by hand on top of `javax.crypto.Mac` because the platform's
 * `PBKDF2WithHmacSHA256` factory only exists from Android 8.0 and the app
 * supports Android 7.0. Only one 32-byte output block is needed, so the loop
 * stays short enough to check by eye, and it is pinned to published test
 * vectors in `PinHashTest`.
 */
object PinHash {
    /** Fixed length keeps the lock screen one tap away from unlocking. */
    const val LENGTH = 4

    /** Deliberately slow: guessing 10,000 PINs should cost hours, not seconds. */
    const val ITERATIONS = 120_000

    private const val HASH_BYTES = 32
    private const val SALT_BYTES = 16
    private val random = SecureRandom()

    fun newSalt(): String {
        val bytes = ByteArray(SALT_BYTES)
        random.nextBytes(bytes)
        return bytes.toHex()
    }

    fun hash(pin: String, salt: String, iterations: Int = ITERATIONS): String =
        pbkdf2(pin.toByteArray(Charsets.UTF_8), salt.hexToBytes(), iterations).toHex()

    /** Compares in constant time, and treats a damaged stored value as a miss. */
    fun verify(pin: String, salt: String, expected: String, iterations: Int = ITERATIONS): Boolean =
        runCatching {
            MessageDigest.isEqual(hash(pin, salt, iterations).hexToBytes(), expected.hexToBytes())
        }.getOrDefault(false)

    fun isWellFormed(pin: String): Boolean = pin.length == LENGTH && pin.all { it in '0'..'9' }

    private fun pbkdf2(password: ByteArray, salt: ByteArray, iterations: Int): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(password, "HmacSHA256"))
        mac.update(salt)
        mac.update(byteArrayOf(0, 0, 0, 1)) // block index 1, big-endian, per RFC 8018
        var block = mac.doFinal()
        val out = block.copyOf(HASH_BYTES)
        var round = 1
        while (round < iterations) {
            block = mac.doFinal(block)
            for (i in 0 until HASH_BYTES) out[i] = (out[i].toInt() xor block[i].toInt()).toByte()
            round++
        }
        return out
    }
}

private const val HEX_DIGITS = "0123456789abcdef"

internal fun ByteArray.toHex(): String {
    val out = StringBuilder(size * 2)
    for (byte in this) {
        val value = byte.toInt() and 0xFF
        out.append(HEX_DIGITS[value ushr 4]).append(HEX_DIGITS[value and 0x0F])
    }
    return out.toString()
}

internal fun String.hexToBytes(): ByteArray {
    require(length % 2 == 0) { "Odd number of hex digits" }
    val out = ByteArray(length / 2)
    for (i in out.indices) {
        val high = Character.digit(this[i * 2], 16)
        val low = Character.digit(this[i * 2 + 1], 16)
        require(high >= 0 && low >= 0) { "Not a hex string" }
        out[i] = ((high shl 4) or low).toByte()
    }
    return out
}

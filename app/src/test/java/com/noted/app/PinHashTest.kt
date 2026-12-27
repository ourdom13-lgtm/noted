package com.noted.app

import com.noted.app.security.PinHash
import com.noted.app.security.hexToBytes
import com.noted.app.security.toHex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The hashing has to be right, not just "works on my phone": these are the
 * published PBKDF2-HMAC-SHA256 vectors, so a mistake in the hand-rolled loop
 * would show up here instead of silently weakening every stored PIN.
 */
class PinHashTest {

    @Test
    fun matchesPublishedVectors() {
        assertEquals(
            "120fb6cffcf8b32c43e7225256c4f837a86548c92ccc35480805987cb70be17b",
            PinHash.hash("password", "73616c74", iterations = 1)
        )
        assertEquals(
            "c5e478d59288c841aa530db6845c4c8d962893a001ce4e11a4963873aa98134a",
            PinHash.hash("password", "73616c74", iterations = 4096)
        )
    }

    @Test
    fun samePinAndSaltGiveTheSameHash() {
        val salt = PinHash.newSalt()
        assertEquals(PinHash.hash("1234", salt), PinHash.hash("1234", salt))
    }

    @Test
    fun differentSaltsGiveDifferentHashes() {
        assertNotEquals(PinHash.hash("1234", PinHash.newSalt()), PinHash.hash("1234", PinHash.newSalt()))
    }

    @Test
    fun verifyAcceptsTheRightPinAndRejectsEverythingElse() {
        val salt = PinHash.newSalt()
        val stored = PinHash.hash("4821", salt)
        assertTrue(PinHash.verify("4821", salt, stored))
        assertFalse(PinHash.verify("4822", salt, stored))
        assertFalse(PinHash.verify("", salt, stored))
        assertFalse(PinHash.verify("4821", salt, PinHash.hash("4821", PinHash.newSalt())))
    }

    @Test
    fun aDamagedStoredValueIsAMissAndNotACrash() {
        val salt = PinHash.newSalt()
        assertFalse(PinHash.verify("1234", salt, "not-hex"))
        assertFalse(PinHash.verify("1234", salt, "abc"))
        assertFalse(PinHash.verify("1234", "oops", PinHash.hash("1234", salt)))
    }

    @Test
    fun saltsAreUniqueAndFullLength() {
        val salts = (1..50).map { PinHash.newSalt() }
        assertEquals(50, salts.toSet().size)
        assertTrue(salts.all { it.length == 32 })
    }

    @Test
    fun onlyFourDigitsCount() {
        assertTrue(PinHash.isWellFormed("0000"))
        assertTrue(PinHash.isWellFormed("9021"))
        assertFalse(PinHash.isWellFormed("123"))
        assertFalse(PinHash.isWellFormed("12345"))
        assertFalse(PinHash.isWellFormed("12a4"))
        assertFalse(PinHash.isWellFormed(""))
    }

    @Test
    fun hexRoundTrips() {
        val bytes = byteArrayOf(0, 1, 15, 16, 127, -128, -1)
        assertEquals("00010f107f80ff", bytes.toHex())
        assertTrue(bytes.contentEquals("00010f107f80ff".hexToBytes()))
    }
}

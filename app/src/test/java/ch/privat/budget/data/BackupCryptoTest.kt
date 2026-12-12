package ch.privat.budget.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// Robolectric, weil org.json auf der JVM nur als leere Hülle vorhanden ist
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BackupCryptoTest {
    private val plain = """{"app":"SpendSense","format":1,"bookings":[]}"""

    @Test fun roundTrip() {
        val salt = BackupCrypto.newSalt()
        val key = BackupCrypto.deriveKey("geheim123", salt, 1000)
        val enc = BackupCrypto.encrypt(plain, key, salt, 1000)
        assertTrue(BackupCrypto.isEncrypted(enc))
        assertFalse(enc.contains("bookings"))
        assertEquals(plain, BackupCrypto.decrypt(enc, "geheim123"))
    }

    @Test(expected = BackupCrypto.WrongPassword::class)
    fun wrongPassword() {
        val salt = BackupCrypto.newSalt()
        val enc = BackupCrypto.encrypt(plain, BackupCrypto.deriveKey("richtig", salt, 1000), salt, 1000)
        BackupCrypto.decrypt(enc, "falsch")
    }

    @Test fun plainIsNotEncrypted() {
        assertFalse(BackupCrypto.isEncrypted(plain))
        assertFalse(BackupCrypto.isEncrypted("kein json"))
    }
}

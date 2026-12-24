package ch.privat.budget.data

import ch.privat.budget.util.tr
import org.json.JSONObject
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Sicherung mit Passwort (B23). Die normale JSON-Sicherung wird mit AES-256-GCM verschlüsselt.
 * Der Schlüssel entsteht aus dem Passwort (PBKDF2, viele Durchläufe), das Passwort selbst wird nie gespeichert.
 * Die Datei bleibt eine kleine JSON-Hülle, damit die App sie erkennt:
 * {"app":"SpendSense","encrypted":1,"kdf":"PBKDF2WithHmacSHA256","iterations":…,"salt":…,"iv":…,"data":…}
 */
object BackupCrypto {
    const val ITERATIONS = 150_000
    private const val KDF = "PBKDF2WithHmacSHA256"
    private val b64 = Base64.getEncoder()
    private val unb64 = Base64.getDecoder()

    class WrongPassword : Exception(tr("Das Passwort stimmt nicht."))

    fun newSalt(): ByteArray = ByteArray(16).also { SecureRandom().nextBytes(it) }

    /** Schlüssel (32 Byte) aus Passwort und Salz. Dauert auf dem Handy einen Moment, darum nicht auf dem Hauptthread. */
    fun deriveKey(password: String, salt: ByteArray, iterations: Int = ITERATIONS): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, 256)
        try {
            return SecretKeyFactory.getInstance(KDF).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun isEncrypted(text: String): Boolean =
        runCatching { JSONObject(text).let { it.optString("app") == "SpendSense" && it.optInt("encrypted", 0) == 1 } }.getOrDefault(false)

    fun encrypt(plain: String, key: ByteArray, salt: ByteArray, iterations: Int = ITERATIONS): String {
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
        val data = c.doFinal(plain.toByteArray(Charsets.UTF_8))
        return JSONObject()
            .put("app", "SpendSense")
            .put("encrypted", 1)
            .put("kdf", KDF)
            .put("iterations", iterations)
            .put("salt", b64.encodeToString(salt))
            .put("iv", b64.encodeToString(iv))
            .put("data", b64.encodeToString(data))
            .toString()
    }

    /** Entschlüsselt eine Sicherung mit Passwort. Falsches Passwort -> [WrongPassword]. */
    fun decrypt(text: String, password: String): String {
        val o = JSONObject(text)
        val salt = unb64.decode(o.getString("salt"))
        val key = deriveKey(password, salt, o.optInt("iterations", ITERATIONS))
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, unb64.decode(o.getString("iv"))))
        try {
            return String(c.doFinal(unb64.decode(o.getString("data"))), Charsets.UTF_8)
        } catch (e: AEADBadTagException) {
            throw WrongPassword()
        }
    }
}

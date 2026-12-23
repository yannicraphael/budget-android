package ch.privat.budget.data

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Bewahrt den aus dem Sicherungs-Passwort abgeleiteten Schlüssel auf, damit die automatische Sicherung
 * verschlüsseln kann, ohne jedes Mal nach dem Passwort zu fragen. Der Schlüssel wird mit einem Schlüssel
 * aus dem Android-Schlüsselspeicher eingepackt, der das Handy nie verlässt. Das Passwort selbst wird nie gespeichert.
 */
object BackupKeyStore {
    private const val ALIAS = "spendsense_backup"
    /** Eigener Schlüssel für den Bitpanda-Zugang, getrennt von der Sicherung */
    const val BITPANDA = "spendsense_bitpanda"

    private fun masterKey(alias: String): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(alias, null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return gen.generateKey()
    }

    /** Gibt (iv, eingepackter Schlüssel) als Base64 zurück. */
    fun wrap(key: ByteArray, alias: String = ALIAS): Pair<String, String> {
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, masterKey(alias))
        val enc = Base64.getEncoder()
        return enc.encodeToString(c.iv) to enc.encodeToString(c.doFinal(key))
    }

    /** null, wenn der Schlüssel nicht mehr lesbar ist (z. B. nach Zurücksetzen der Displaysperre). */
    fun unwrap(iv: String, data: String, alias: String = ALIAS): ByteArray? = runCatching {
        val dec = Base64.getDecoder()
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE, masterKey(alias), GCMParameterSpec(128, dec.decode(iv)))
        c.doFinal(dec.decode(data))
    }.getOrNull()
}

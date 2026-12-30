package ch.privat.budget.ui

import ch.privat.budget.util.tr
import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.compositionLocalOf
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import ch.privat.budget.util.Money

/** true = Beträge werden als "••••" angezeigt (Knopf mit dem Auge auf der Übersicht). */
val LocalHideAmounts = compositionLocalOf { false }

/** Betrag anzeigen oder verbergen, je nach Einstellung. */
fun amountText(hide: Boolean, rappen: Long, withCurrency: Boolean = true): String =
    if (hide) (if (withCurrency) "CHF ••••" else "••••") else Money.format(rappen, withCurrency)

/** Betrag für die Anzeige, verborgen wenn "Beträge verbergen" eingeschaltet ist. */
@androidx.compose.runtime.Composable
@androidx.compose.runtime.ReadOnlyComposable
fun money(rappen: Long, withCurrency: Boolean = true): String = amountText(LocalHideAmounts.current, rappen, withCurrency)

/** Wie [money], aber auf ganze Franken gerundet: für Schätzungen, Pläne und Projektion (Audit 4). */
@androidx.compose.runtime.Composable
@androidx.compose.runtime.ReadOnlyComposable
fun moneyWhole(rappen: Long, withCurrency: Boolean = true): String =
    if (LocalHideAmounts.current) (if (withCurrency) "CHF ••••" else "••••") else Money.formatWhole(rappen, withCurrency)

/**
 * Nach dem Wechsel der Sprache alles neu aufbauen: das ViewModel hält fertige Texte (z. B. «Fällig»), darum beginnt auch es neu.
 * Die Seite, auf der man war, bleibt offen.
 */
internal fun applyLanguage(context: Context) {
    var c: Context? = context
    while (c is android.content.ContextWrapper && c !is androidx.activity.ComponentActivity) c = c.baseContext
    val activity = c as? androidx.activity.ComponentActivity ?: return
    activity.viewModelStore.clear()
    activity.recreate()
}

/**
 * App-Sperre mit Fingerabdruck/Gesicht oder der normalen Displaysperre (PIN, Muster, Passwort).
 * Es wird nichts gespeichert ausser "Sperre an/aus"; die Prüfung macht Android selbst.
 */
object AppLock {
    private const val AUTH = BIOMETRIC_WEAK or DEVICE_CREDENTIAL
    /** Nach so langer Zeit im Hintergrund wird wieder gesperrt. */
    const val GRACE_MS = 2 * 60_000L

    /** Kennung dieses Starts: Baut Android die App nach dem Beenden im Hintergrund wieder auf, ist es eine andere */
    internal var process: String = java.util.UUID.randomUUID().toString()
    /** Seit wann die App im Hintergrund ist; hier und nicht auf der Seite, damit eine Drehung oder ein Neuaufbau es nicht vergisst */
    private var stoppedAt: Long? = null

    fun stopped() { stoppedAt = android.os.SystemClock.elapsedRealtime() }
    /** Länger als [GRACE_MS] im Hintergrund gewesen */
    fun expired(): Boolean = stoppedAt?.let { android.os.SystemClock.elapsedRealtime() - it > GRACE_MS } == true
    fun unlocked() { stoppedAt = null }

    /**
     * Merkt sich über einen Neuaufbau hinweg, ob entsperrt war. Das gilt nur im selben Lauf der App und nur innerhalb der Frist
     * (FM-27Q1-001): sonst käme man nach dem Beenden im Hintergrund ohne Fingerabdruck hinein.
     */
    fun saver(c: Context) = androidx.compose.runtime.saveable.Saver<androidx.compose.runtime.MutableState<Boolean>, String>(
        save = { if (it.value) "" else process },
        restore = { androidx.compose.runtime.mutableStateOf(isEnabled(c) && (it != process || expired())) },
    )

    private fun prefs(c: Context) = c.getSharedPreferences("security", Context.MODE_PRIVATE)
    fun isEnabled(c: Context) = prefs(c).getBoolean("lock", false)
    fun setEnabled(c: Context, on: Boolean) = prefs(c).edit().putBoolean("lock", on).apply()

    /**
     * Mit App-Sperre: Inhalt im App-Wechsler verbergen (zeigt eine leere Fläche) und Bildschirmfotos verhindern.
     * Ohne App-Sperre bleibt alles wie bisher.
     */
    fun applySecureWindow(activity: android.app.Activity) {
        val flag = android.view.WindowManager.LayoutParams.FLAG_SECURE
        if (isEnabled(activity)) activity.window.addFlags(flag) else activity.window.clearFlags(flag)
    }

    /** Ist auf dem Handy eine Displaysperre oder ein Fingerabdruck eingerichtet? */
    fun available(c: Context): Boolean =
        BiometricManager.from(c).canAuthenticate(AUTH) == BiometricManager.BIOMETRIC_SUCCESS

    fun authenticate(activity: FragmentActivity, title: String, onSuccess: () -> Unit, onFail: (String) -> Unit = {}) {
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onSuccess()
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) = onFail(errString.toString())
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(tr("Mit Fingerabdruck oder Displaysperre"))
            .setAllowedAuthenticators(AUTH)
            .build()
        prompt.authenticate(info)
    }
}

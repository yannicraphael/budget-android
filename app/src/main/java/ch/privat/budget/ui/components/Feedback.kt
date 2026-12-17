package ch.privat.budget.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Kurze Vibration als Rückmeldung (Audit 3, B1). Ein Ort für alle Arten, damit sie einheitlich bleiben.
 * Die Handy-Einstellung «Vibration bei Berührung» gilt automatisch.
 */
class Feedback(private val haptic: HapticFeedback) {
    /** Gespeichert, gebucht, rückgängig gemacht */
    fun confirm() = haptic.performHapticFeedback(HapticFeedbackType.Confirm)
    /** Eingabe fehlt oder ist ungültig */
    fun reject() = haptic.performHapticFeedback(HapticFeedbackType.Reject)
    /** Lange Drücken (Favorit) */
    fun longPress() = haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    /** Auswahl gewechselt (Ausgabe/Einnahme, Monat) */
    fun tick() = haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
    /** Schalter */
    fun toggle(on: Boolean) = haptic.performHapticFeedback(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
}

@Composable
fun rememberFeedback(): Feedback {
    val haptic = LocalHapticFeedback.current
    return remember(haptic) { Feedback(haptic) }
}

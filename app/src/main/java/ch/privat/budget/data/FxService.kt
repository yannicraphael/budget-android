package ch.privat.budget.data

import android.content.Context
import ch.privat.budget.util.Fx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Referenzkurse der Europäischen Zentralbank (letzte 90 Tage, jeden Werktag gegen 16 Uhr neu). Geladen wird nur die Kursliste,
 * nie im Hintergrund und nur, wenn eine Fremdwährung gebraucht wird. Beträge verlassen das Handy nicht.
 */
class FxService(context: Context) {
    private val prefs = context.getSharedPreferences("fx", Context.MODE_PRIVATE)

    fun cached(): List<Fx.Day> = Fx.decode(prefs.getString("days", null))

    /** Neue Kurse oder null, wenn die letzten noch frisch sind oder die Verbindung fehlt */
    /** Die letzten Kurse sind noch frisch genug, ein neuer Abruf ist nicht nötig */
    fun fresh(): Boolean = System.currentTimeMillis() - prefs.getLong("at", 0) in 0 until MAX_AGE_MS

    suspend fun refresh(): List<Fx.Day>? = withContext(Dispatchers.IO) {
        if (PriceService.offline || fresh()) return@withContext null
        val days = runCatching { Fx.parse(load()) }.getOrNull()?.takeIf { it.isNotEmpty() } ?: return@withContext null
        prefs.edit().putString("days", Fx.encode(days)).putLong("at", System.currentTimeMillis()).apply()
        days
    }

    private fun load(): String {
        val c = URL("https://www.ecb.europa.eu/stats/eurofxref/eurofxref-hist-90d.xml").openConnection() as HttpURLConnection
        c.connectTimeout = 8000
        c.readTimeout = 8000
        c.setRequestProperty("User-Agent", "SpendSense")
        return try {
            check(c.responseCode in 200..299)
            c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }

    private companion object { const val MAX_AGE_MS = 6 * 60 * 60_000L }
}

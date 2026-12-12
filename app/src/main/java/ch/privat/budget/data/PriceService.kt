package ch.privat.budget.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ch.privat.budget.util.PriceCheck
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToLong

/**
 * Holt den Bitcoin-Kurs in CHF. Es werden keinerlei persönliche Daten gesendet,
 * nur eine anonyme Kursabfrage. Läuft nie im Hintergrund, nur auf Anfrage der App.
 */
class PriceService(context: Context) {
    private val prefs = context.getSharedPreferences("btc_price", Context.MODE_PRIVATE)

    companion object {
        /** Nur für die automatischen Abläufe-Tests: kein Internet, der Kurs bleibt leer. */
        @Volatile var offline = false
    }

    data class Price(val rappenPerBtc: Long, val fetchedAt: Long, val source: String = "")

    fun cached(): Price? {
        val p = prefs.getLong("rappen", 0)
        return if (p > 0) Price(p, prefs.getLong("at", 0), prefs.getString("source", "") ?: "") else null
    }

    /** Liefert den neuen Kurs oder null, wenn keine Verbindung möglich war. */
    suspend fun fetch(): Price? = withContext(Dispatchers.IO) {
        if (offline) return@withContext null
        // Reihenfolge: Bitpanda (Yannics Wunsch), sonst CoinGecko, sonst Kraken.
        // Weitere Quellen werden nur gefragt, wenn die erste fehlt oder unplausibel ist (F17).
        val sources = sequenceOf<Pair<String, () -> Double?>>(
            "Bitpanda" to ::fromBitpanda, "CoinGecko" to ::fromCoinGecko, "Kraken" to ::fromKraken,
        ).map { (name, f) -> f()?.let { PriceCheck.Quote(name, (it * 100).roundToLong()) } }
        val chosen = PriceCheck.choose(cached()?.rappenPerBtc, sources) ?: return@withContext null
        val source = chosen.source
        val price = Price(chosen.rappen, System.currentTimeMillis(), source)
        prefs.edit().putLong("rappen", price.rappenPerBtc).putLong("at", price.fetchedAt).putString("source", source).apply()
        price
    }

    /** Öffentlicher Kurs-Ticker von Bitpanda, liefert u. a. {"BTC":{"CHF":"…"}}. */
    private fun fromBitpanda(): Double? = runCatching {
        JSONObject(get("https://api.bitpanda.com/v1/ticker")).getJSONObject("BTC").getString("CHF").toDouble()
    }.getOrNull()?.takeIf { it > 0 }

    private fun fromCoinGecko(): Double? = runCatching {
        JSONObject(get("https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=chf"))
            .getJSONObject("bitcoin").getDouble("chf")
    }.getOrNull()?.takeIf { it > 0 }

    private fun fromKraken(): Double? = runCatching {
        val result = JSONObject(get("https://api.kraken.com/0/public/Ticker?pair=XBTCHF")).getJSONObject("result")
        result.getJSONObject(result.keys().next()).getJSONArray("c").getString(0).toDouble()
    }.getOrNull()?.takeIf { it > 0 }

    private fun get(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 8000
        c.readTimeout = 8000
        c.setRequestProperty("Accept", "application/json")
        c.setRequestProperty("User-Agent", "SpendSense")
        return try {
            if (c.responseCode !in 200..299) error("HTTP ${c.responseCode}")
            c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }
}

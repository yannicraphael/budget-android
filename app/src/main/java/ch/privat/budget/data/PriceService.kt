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

    /** usdCents = Kurs in US-Dollar-Cents (Yannic ist sich den USD-Kurs gewohnt), null wenn die Quelle keinen liefert */
    data class Price(val rappenPerBtc: Long, val fetchedAt: Long, val source: String = "", val usdCents: Long? = null)

    fun cached(): Price? {
        val p = prefs.getLong("rappen", 0)
        return if (p > 0) Price(p, prefs.getLong("at", 0), prefs.getString("source", "") ?: "", prefs.getLong("usd", 0).takeIf { it > 0 }) else null
    }

    /** Liefert den neuen Kurs oder null, wenn keine Verbindung möglich war. */
    suspend fun fetch(): Price? = withContext(Dispatchers.IO) {
        if (offline) return@withContext null
        // Reihenfolge: Bitpanda (Yannics Wunsch), sonst CoinGecko, sonst Kraken.
        // Weitere Quellen werden nur gefragt, wenn die erste fehlt oder unplausibel ist (F17).
        val usd = HashMap<String, Long>()
        val sources = sequenceOf<Pair<String, () -> Pair<Double, Double?>?>>(
            "Bitpanda" to ::fromBitpanda, "CoinGecko" to ::fromCoinGecko, "Kraken" to ::fromKraken,
        ).map { (name, f) ->
            f()?.let { (chf, u) ->
                if (u != null && u > 0) usd[name] = (u * 100).roundToLong()
                PriceCheck.Quote(name, (chf * 100).roundToLong())
            }
        }
        val chosen = PriceCheck.choose(cached()?.rappenPerBtc, sources) ?: return@withContext null
        val source = chosen.source
        val price = Price(chosen.rappen, System.currentTimeMillis(), source, usd[source])
        prefs.edit().putLong("rappen", price.rappenPerBtc).putLong("at", price.fetchedAt).putString("source", source)
            .putLong("usd", price.usdCents ?: 0).apply()
        price
    }

    /** Öffentlicher Kurs-Ticker von Bitpanda, liefert u. a. {"BTC":{"CHF":"…","USD":"…"}}. Ergebnis: (CHF, USD) */
    private fun fromBitpanda(): Pair<Double, Double?>? = runCatching {
        val btc = JSONObject(get("https://api.bitpanda.com/v1/ticker")).getJSONObject("BTC")
        btc.getString("CHF").toDouble() to btc.optString("USD").toDoubleOrNull()
    }.getOrNull()?.takeIf { it.first > 0 }

    private fun fromCoinGecko(): Pair<Double, Double?>? = runCatching {
        val b = JSONObject(get("https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=chf,usd")).getJSONObject("bitcoin")
        b.getDouble("chf") to b.optDouble("usd").takeIf { !it.isNaN() }
    }.getOrNull()?.takeIf { it.first > 0 }

    private fun fromKraken(): Pair<Double, Double?>? = runCatching {
        val result = JSONObject(get("https://api.kraken.com/0/public/Ticker?pair=XBTCHF")).getJSONObject("result")
        result.getJSONObject(result.keys().next()).getJSONArray("c").getString(0).toDouble() to null
    }.getOrNull()?.takeIf { it.first > 0 }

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

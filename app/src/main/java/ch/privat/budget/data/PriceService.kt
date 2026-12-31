package ch.privat.budget.data

import ch.privat.budget.util.tr
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import ch.privat.budget.util.PriceCheck
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import kotlin.math.roundToLong

/**
 * Holt den Bitcoin-Kurs in CHF. Es werden keine Buchungen oder Beträge gesendet, nur eine Kursabfrage.
 * Mit eingetragenem Bitpanda-Schlüssel geht dieser an Bitpanda (und nur dorthin). Läuft nie im Hintergrund.
 */
class PriceService(
    context: Context,
    /** Abruf einer Adresse, mit Bitpanda-Schlüssel oder ohne (in Tests ersetzt) */
    private val get: (url: String, key: String?) -> String = ::httpGet,
) {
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
    /** Letzter Abruf: eine Quelle antwortete, ihr Kurs war aber ein unbestätigter grosser Sprung */
    @Volatile var unconfirmed = false
        private set

    suspend fun fetch(): Price? = withContext(Dispatchers.IO) {
        if (offline) return@withContext null
        // Reihenfolge: Bitpanda (Yannics Wunsch), sonst CoinGecko, sonst Kraken.
        // Weitere Quellen werden nur gefragt, wenn die erste fehlt oder unplausibel ist (F17).
        val usd = HashMap<String, Long>()
        var reached = false
        val sources = sequenceOf<Pair<String, () -> Pair<Double, Double?>?>>(
            // Mit und ohne Schlüssel ist es derselbe Kurs, darum nur eine Quelle für die Plausibilitätsprüfung
            "Bitpanda" to { fromPortfolio() ?: fromBitpanda() ?: fromBitpandaKey() }, "CoinGecko" to ::fromCoinGecko, "Kraken" to ::fromKraken,
        ).map { (name, f) ->
            f()?.let { (chf, u) ->
                reached = true
                if (u != null && u > 0) usd[name] = (u * 100).roundToLong()
                PriceCheck.Quote(name, (chf * 100).roundToLong())
            }
        }
        unconfirmed = false
        val chosen = PriceCheck.choose(cached()?.rappenPerBtc, sources)
        // Erreichbar, aber ein grosser Sprung ohne Bestätigung: das ist kein fehlendes Netz (FM-27Q1-091)
        if (chosen == null) { unconfirmed = reached; return@withContext null }
        val source = chosen.source
        val price = Price(chosen.rappen, System.currentTimeMillis(), source, usd[source])
        prefs.edit().putLong("rappen", price.rappenPerBtc).putLong("at", price.fetchedAt).putString("source", source)
            .putLong("usd", price.usdCents ?: 0).apply()
        price
    }

    /** Öffentlicher Kurs-Ticker von Bitpanda, liefert u. a. {"BTC":{"CHF":"…","USD":"…"}}. Ergebnis: (CHF, USD) */
    private fun fromBitpanda(): Pair<Double, Double?>? = runCatching {
        val btc = JSONObject(get("https://api.bitpanda.com/v1/ticker", null)).getJSONObject("BTC")
        btc.getString("CHF").toDouble() to btc.optString("USD").toDoubleOrNull()
    }.getOrNull()?.takeIf { it.first > 0 }

    private val bitpanda = BitpandaApi { url, key -> get(url, key) }

    /** Stand des Bitpanda-Schlüssels für Einstellungen und Hinweise; der Schlüssel selbst verlässt diese Klasse nie */
    data class KeyStatus(val set: Boolean = false, val expires: LocalDate? = null, val rejected: Boolean = false) {
        fun hint(today: LocalDate = LocalDate.now()): String? = BitpandaApi.hint(set, rejected, expires, today)
    }

    fun keyStatus() = KeyStatus(
        set = prefs.contains("bpKey"),
        expires = prefs.getLong("bpExpires", 0).takeIf { it > 0 }?.let { LocalDate.ofEpochDay(it) },
        rejected = prefs.getBoolean("bpRejected", false),
    )

    fun removeKey() {
        prefs.edit().remove("bpKey").remove("bpIv").remove("bpExpires").remove("bpRejected").remove("bpAsset").remove("bpBalance").apply()
    }

    sealed class KeyCheck {
        /** Geprüft und gespeichert; [rappen] = Kurs mit dem Schlüssel, [old] = Kurs der bisherigen Schnittstelle zum Vergleich; [via] = womit in CHF umgerechnet wurde (FM-27Q1-200) */
        data class Ok(val rappen: Long, val old: Long?, val via: String) : KeyCheck()
        data class Failed(val message: String) : KeyCheck()
    }

    /** Schlüssel bei Bitpanda prüfen und nur speichern, wenn er nur lesen darf, was die App braucht */
    suspend fun checkKey(input: String): KeyCheck = withContext(Dispatchers.IO) {
        val key = input.trim()
        if (key.isEmpty() || key.any { it <= ' ' || it > '~' }) return@withContext KeyCheck.Failed(tr("Ungültiger Schlüssel"))
        try {
            val info = bitpanda.keyInfo(key)
            if (info.tooMuch.isNotEmpty()) return@withContext KeyCheck.Failed(tr("Der Schlüssel darf zu viel. Erstelle einen nur mit «trading» und «balance»."))
            if (!info.canReadPrices) return@withContext KeyCheck.Failed(tr("Dem Schlüssel fehlt die Berechtigung «trading»."))
            val asset = bitpanda.bitcoinId(key)
            val direct = if (info.canReadBalance) bitpanda.portfolioRate(key, asset)?.first else null
            val eur = if (direct == null) chfPerEur() else null
            val chf = direct ?: BitpandaApi.toChf(bitpanda.quote(key, asset), eur?.rate)
                ?: return@withContext KeyCheck.Failed(tr("Der Euro-Kurs ist gerade nicht erreichbar. Versuche es später nochmals."))
            val old = fromBitpanda()?.let { (it.first * 100).roundToLong() }
            // Inzwischen abgebrochen: nichts speichern (FM-27Q1-090)
            ensureActive()
            val (iv, data) = BackupKeyStore.wrap(key.toByteArray(), BackupKeyStore.BITPANDA)
            prefs.edit().putString("bpIv", iv).putString("bpKey", data).putString("bpAsset", asset)
                .putLong("bpExpires", info.expires?.toEpochDay() ?: 0).putBoolean("bpRejected", false)
                .putBoolean("bpBalance", info.canReadBalance).apply()
            KeyCheck.Ok((chf * 100).roundToLong(), old, if (direct != null) "Bitpanda" else eur!!.source)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: BitpandaApi.HttpError) {
            KeyCheck.Failed(if (e.code == 401 || e.code == 403) tr("Bitpanda lehnt den Schlüssel ab") else tr("Bitpanda antwortet gerade nicht richtig. Versuche es später nochmals."))
        } catch (e: java.io.IOException) {
            KeyCheck.Failed(tr("Keine Verbindung zu Bitpanda"))
        } catch (e: Exception) {
            KeyCheck.Failed(tr("Unerwartete Antwort von Bitpanda"))
        }
    }

    /** Ganz über Bitpanda: Wert des eigenen Bestands in CHF und USD (Schlüssel mit «balance») */
    private fun fromPortfolio(): Pair<Double, Double?>? =
        if (!prefs.getBoolean("bpBalance", false)) null else withKey { key, asset -> bitpanda.portfolioRate(key, asset) }

    /** Reine Kursabfrage in EUR, selbst umgerechnet: ohne «balance» oder ohne Bitcoin bei Bitpanda */
    private fun fromBitpandaKey(): Pair<Double, Double?>? = withKey { key, asset ->
        BitpandaApi.toChf(bitpanda.quote(key, asset), chfPerEur()?.rate)?.let { chf ->
            chf to prefs.getFloat("usdPerChf", 0f).toDouble().takeIf { it > 0 }?.let { chf * it }
        }
    }

    private fun withKey(ask: (key: String, asset: String) -> Pair<Double, Double?>?): Pair<Double, Double?>? {
        val data = prefs.getString("bpKey", null) ?: return null
        val key = BackupKeyStore.unwrap(prefs.getString("bpIv", "") ?: "", data, BackupKeyStore.BITPANDA)?.toString(Charsets.UTF_8)
        if (key == null) { prefs.edit().putBoolean("bpRejected", true).apply(); return null }
        return try {
            val r = ask(key, prefs.getString("bpAsset", null) ?: bitpanda.bitcoinId(key))
            prefs.edit().putBoolean("bpRejected", false).apply()
            r
        } catch (e: BitpandaApi.HttpError) {
            if (e.code == 401 || e.code == 403) prefs.edit().putBoolean("bpRejected", true).apply()
            null
        } catch (e: Exception) { null }
    }

    /**
     * Franken pro Euro aus dem Verhältnis zweier Bitcoin-Kurse derselben Quelle (CoinGecko, sonst Kraken).
     * Ohne Verbindung dorthin gilt der letzte Wert, höchstens 7 Tage alt.
     */
    /** Euro-Kurs in CHF und woher er kommt: CoinGecko, Kraken oder der zuletzt gespeicherte (höchstens 7 Tage alt) */
    private class EurRate(val rate: Double, val source: String)

    private fun chfPerEur(): EurRate? {
        var source = "CoinGecko"
        val fresh = runCatching {
            val b = JSONObject(get("https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=chf,eur,usd", null)).getJSONObject("bitcoin")
            val usd = b.optDouble("usd")
            if (usd > 0) prefs.edit().putFloat("usdPerChf", (usd / b.getDouble("chf")).toFloat()).apply()
            b.getDouble("chf") / b.getDouble("eur")
        }.recoverCatching { source = "Kraken"; krakenLast("XBTCHF") / krakenLast("XBTEUR") }.getOrNull()?.takeIf { it in 0.5..1.5 }
        if (fresh != null) {
            prefs.edit().putFloat("chfPerEur", fresh.toFloat()).putLong("chfPerEurAt", System.currentTimeMillis()).apply()
            return EurRate(fresh, source)
        }
        val at = prefs.getLong("chfPerEurAt", 0)
        val recent = System.currentTimeMillis() - at < 7 * 24 * 60 * 60_000L
        val day = java.time.Instant.ofEpochMilli(at).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        return prefs.getFloat("chfPerEur", 0f).toDouble().takeIf { recent && it > 0 }?.let { EurRate(it, tr("Kurs vom {0}", ch.privat.budget.util.Dates.dayMonth(day))) }
    }

    private fun fromCoinGecko(): Pair<Double, Double?>? = runCatching {
        val b = JSONObject(get("https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=chf,usd", null)).getJSONObject("bitcoin")
        b.getDouble("chf") to b.optDouble("usd").takeIf { !it.isNaN() }
    }.getOrNull()?.takeIf { it.first > 0 }

    private fun fromKraken(): Pair<Double, Double?>? = runCatching { krakenLast("XBTCHF") to null }.getOrNull()?.takeIf { it.first > 0 }

    private fun krakenLast(pair: String): Double {
        val result = JSONObject(get("https://api.kraken.com/0/public/Ticker?pair=$pair", null)).getJSONObject("result")
        return result.getJSONObject(result.keys().next()).getJSONArray("c").getString(0).toDouble()
    }
}

/** [key] geht nur an die Bitpanda-Schnittstelle, ohne Weiterleitungen */
private fun httpGet(url: String, key: String?): String {
    val c = URL(url).openConnection() as HttpURLConnection
    if (key != null) {
        require(c.url.protocol == "https" && c.url.host == BitpandaApi.HOST)
        c.instanceFollowRedirects = false
        c.setRequestProperty("x-api-key", key)
    }
    c.connectTimeout = 8000
    c.readTimeout = 8000
    c.setRequestProperty("Accept", "application/json")
    c.setRequestProperty("User-Agent", "SpendSense")
    return try {
        if (c.responseCode !in 200..299) throw BitpandaApi.HttpError(c.responseCode)
        c.inputStream.bufferedReader().use { it.readText() }
    } finally {
        c.disconnect()
    }
}

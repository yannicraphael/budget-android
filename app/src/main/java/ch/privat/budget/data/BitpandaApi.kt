package ch.privat.budget.data

import ch.privat.budget.util.tr
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Bitcoin-Kurs über die neue Bitpanda-Schnittstelle (Yannic 23.12.2026). Die alte ohne Schlüssel endet am 31.1.2027.
 * Der persönliche Schlüssel darf nur lesen: Marktdaten («trading») und Guthaben («balance»), mehr Rechte lehnt die App ab.
 * Mit «balance» kommt der Kurs aus dem Wert des eigenen Bestands, den Bitpanda selbst in CHF und USD umrechnet
 * (Yannic: der Wert soll zu Bitpanda passen). Die reine Kursabfrage gibt es nur in EUR.
 * [get] ruft eine Adresse mit dem Schlüssel ab und wirft [HttpError], wenn der Server ablehnt.
 */
class BitpandaApi(private val get: (url: String, key: String) -> String) {
    class HttpError(val code: Int) : Exception("HTTP $code")

    data class KeyInfo(val scopes: List<String>, val expires: LocalDate?) {
        val canReadPrices: Boolean get() = "trading" in scopes
        val canReadBalance: Boolean get() = "balance" in scopes
        /** Rechte, die der Schlüssel nicht braucht: handeln, Umsätze, Karten, Earn */
        val tooMuch: List<String> get() = scopes.filter { s -> s.endsWith("write") || FORBIDDEN.any { s.startsWith(it) } }
    }

    /** Kurs in der Währung, die Bitpanda liefert (laut Beschreibung EUR) */
    data class Quote(val price: Double, val currency: String)

    fun keyInfo(key: String): KeyInfo {
        val d = JSONObject(get("$BASE/api-keys/current", key)).getJSONObject("data")
        val scopes = d.getJSONArray("scopes").let { a -> (0 until a.length()).map { a.getString(it).lowercase().replace('_', '-') } }
        val expires = if (d.isNull("expires_at")) null
        else runCatching { Instant.parse(d.getString("expires_at")).atZone(ZoneId.systemDefault()).toLocalDate() }.getOrNull()
        return KeyInfo(scopes, expires)
    }

    /** Nur der Coin: unter demselben Kürzel kann es auch einen börsengehandelten Fonds geben */
    fun bitcoinId(key: String): String {
        val a = JSONObject(get("$BASE/assets?symbol=BTC&type=cryptocoin", key)).getJSONArray("data")
        return (0 until a.length()).map { a.getJSONObject(it) }
            .first { it.optString("symbol") == "BTC" && it.optString("type") == "cryptocoin" }.getString("id")
    }

    /**
     * Bitcoin-Kurs in CHF und USD aus dem Wert des eigenen Bestands (Wert geteilt durch Menge), umgerechnet von Bitpanda.
     * null, wenn (fast) keine Bitcoin bei Bitpanda liegen oder CHF fehlt. Der Bestand wird nicht gespeichert.
     */
    fun portfolioRate(key: String, assetId: String): Pair<Double, Double?>? {
        val list = JSONObject(get("$BASE/currencies", key)).getJSONArray("data")
        val ids = (0 until list.length()).map { list.getJSONObject(it) }.associate { it.getString("symbol") to it.getString("id") }
        val chf = ids["CHF"]?.let { rateIn(key, assetId, it) } ?: return null
        return chf to runCatching { ids["USD"]?.let { rateIn(key, assetId, it) } }.getOrNull()
    }

    private fun rateIn(key: String, assetId: String, currencyId: String): Double? {
        val a = JSONObject(get("$BASE/portfolio?asset_id=$assetId&equivalent_currency_id=$currencyId", key)).getJSONArray("data")
        val own = (0 until a.length()).map { a.getJSONObject(it) }.filter { it.optString("asset_id") == assetId }
        // Nur rechnen, wenn Bitpanda wirklich in der verlangten Währung antwortet
        if (own.isEmpty() || own.any { it.getJSONObject("currency_balance").getString("currency_id") != currencyId }) return null
        val value = own.sumOf { it.getJSONObject("currency_balance").getString("value").toDouble() }
        val amount = own.sumOf { it.getJSONObject("balance").getString("value").toDouble() }
        return if (value >= MIN_VALUE && amount > 0) value / amount else null
    }

    fun quote(key: String, assetId: String): Quote {
        val d = JSONObject(get("$BASE/tickers/$assetId", key)).getJSONObject("data")
        val currencyId = d.getString("currency_id")
        val list = JSONObject(get("$BASE/currencies?id=$currencyId", key)).getJSONArray("data")
        val currency = (0 until list.length()).map { list.getJSONObject(it) }.first { it.getString("id") == currencyId }.getString("symbol")
        val price = d.getString("price").toDouble()
        require(price > 0)
        return Quote(price, currency)
    }

    companion object {
        const val HOST = "api.public.bitpanda.com"
        private const val BASE = "https://$HOST/v1"
        private val FORBIDDEN = listOf("transaction", "earn", "card")
        /** Darunter wäre der Kurs wegen der gerundeten Rappen zu ungenau */
        private const val MIN_VALUE = 10.0

        /** Kurs in Franken; [chfPerEur] = Euro-Kurs, null wenn er fehlt */
        fun toChf(q: Quote, chfPerEur: Double?): Double? = when (q.currency) {
            "CHF" -> q.price
            "EUR" -> chfPerEur?.let { q.price * it }
            else -> null
        }

        /** Hinweis vor und nach dem Ablauf (Schlüssel gelten höchstens ein Jahr), null = alles gut */
        fun hint(hasKey: Boolean, rejected: Boolean, expires: LocalDate?, today: LocalDate): String? = when {
            !hasKey -> null
            rejected || (expires != null && expires < today) -> tr("Bitpanda-Schlüssel ungültig oder abgelaufen")
            expires != null && expires <= today.plusDays(14) -> tr("Bitpanda-Schlüssel läuft bald ab")
            else -> null
        }
    }
}

package ch.privat.budget.data

import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Bitcoin-Kurs über die neue Bitpanda-Schnittstelle (Yannic 23.12.2026). Die alte ohne Schlüssel endet am 31.1.2027.
 * Der persönliche Schlüssel darf nur Marktdaten lesen (Berechtigung «trading»), Schlüssel mit mehr Rechten lehnt die App ab.
 * [get] ruft eine Adresse mit dem Schlüssel ab und wirft [HttpError], wenn der Server ablehnt.
 */
class BitpandaApi(private val get: (url: String, key: String) -> String) {
    class HttpError(val code: Int) : Exception("HTTP $code")

    data class KeyInfo(val scopes: List<String>, val expires: LocalDate?) {
        val canReadPrices: Boolean get() = "trading" in scopes
        /** Rechte, die der Schlüssel nicht braucht: handeln, Guthaben, Umsätze, Karten, Earn */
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
        private val FORBIDDEN = listOf("balance", "transaction", "earn", "card")

        /** Kurs in Franken; [chfPerEur] = Euro-Kurs, null wenn er fehlt */
        fun toChf(q: Quote, chfPerEur: Double?): Double? = when (q.currency) {
            "CHF" -> q.price
            "EUR" -> chfPerEur?.let { q.price * it }
            else -> null
        }

        /** Hinweis vor und nach dem Ablauf (Schlüssel gelten höchstens ein Jahr), null = alles gut */
        fun hint(hasKey: Boolean, rejected: Boolean, expires: LocalDate?, today: LocalDate): String? = when {
            !hasKey -> null
            rejected || (expires != null && expires < today) -> "Bitpanda-Schlüssel ungültig oder abgelaufen"
            expires != null && expires <= today.plusDays(14) -> "Bitpanda-Schlüssel läuft bald ab"
            else -> null
        }
    }
}

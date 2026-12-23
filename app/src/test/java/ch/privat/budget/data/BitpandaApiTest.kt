package ch.privat.budget.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** Neue Bitpanda-Schnittstelle mit Schlüssel (23.12.2026), Antworten nach der Beschreibung nachgebaut */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = android.app.Application::class)
class BitpandaApiTest {
    private fun api(vararg answers: Pair<String, String>) = BitpandaApi { url, key ->
        assertEquals("k", key)
        answers.first { url.startsWith("https://api.public.bitpanda.com/v1/" + it.first) }.second
    }

    @Test fun kursInEuroWirdUmgerechnet() {
        val a = api(
            "assets" to """{"data":[{"id":"etf","symbol":"BTC","type":"equity_security"},{"id":"coin","symbol":"BTC","type":"cryptocoin"}]}""",
            "tickers/coin" to """{"data":{"asset_id":"coin","price":"80000.50","currency_id":"e"}}""",
            "currencies" to """{"data":[{"id":"e","symbol":"EUR","name":"Euro"}]}""",
        )
        assertEquals("coin", a.bitcoinId("k"))
        val q = a.quote("k", "coin")
        assertEquals(BitpandaApi.Quote(80000.5, "EUR"), q)
        assertEquals(76000.475, BitpandaApi.toChf(q, 0.95)!!, 0.001)
        assertNull(BitpandaApi.toChf(q, null))
        assertEquals(80000.5, BitpandaApi.toChf(q.copy(currency = "CHF"), null)!!, 0.0)
        assertNull(BitpandaApi.toChf(q.copy(currency = "USD"), 0.95))
    }

    private fun portfolio(amount: String, chf: String, currency: String = "c") = api(
        "currencies" to """{"data":[{"id":"e","symbol":"EUR"},{"id":"c","symbol":"CHF"},{"id":"u","symbol":"USD"}]}""",
        "portfolio?asset_id=coin&equivalent_currency_id=c" to
            """{"data":[{"asset_id":"x","balance":{"value":"1"},"currency_balance":{"value":"5","currency_id":"c"}},
                {"asset_id":"coin","balance":{"value":"$amount"},"currency_balance":{"value":"$chf","currency_id":"$currency"}}]}""",
        "portfolio?asset_id=coin&equivalent_currency_id=u" to
            """{"data":[{"asset_id":"coin","balance":{"value":"$amount"},"currency_balance":{"value":"200.00","currency_id":"u"}}]}""",
    ).portfolioRate("k", "coin")

    @Test fun kursAusDemEigenenBestand() {
        val r = portfolio("0.002", "160.00")!!
        assertEquals(80_000.0, r.first, 0.001)
        assertEquals(100_000.0, r.second!!, 0.001)
        // Nichts bei Bitpanda, zu wenig für einen genauen Kurs oder falsche Währung: Ersatzweg
        assertNull(portfolio("0", "0.00"))
        assertNull(portfolio("0.00001", "0.80"))
        assertNull(portfolio("0.002", "160.00", currency = "e"))
    }

    @Test fun nurLesendeSchluessel() {
        fun info(scopes: String) = api("api-keys/current" to """{"data":{"scopes":[$scopes],"expires_at":"2027-12-01T12:00:00Z"}}""").keyInfo("k")
        val good = info("\"trading\"")
        assertTrue(good.canReadPrices && good.tooMuch.isEmpty())
        assertEquals(LocalDate.of(2027, 12, 1), good.expires)
        assertEquals(listOf("trading-write"), info("\"trading\",\"trading-write\"").tooMuch)
        val both = info("\"trading\",\"balance\"")
        assertTrue(both.canReadPrices && both.canReadBalance && both.tooMuch.isEmpty())
        assertEquals(listOf("transaction"), info("\"trading\",\"transaction\"").tooMuch)
        assertFalse(info("\"earn\"").canReadPrices)
    }

    @Test fun hinweisVorDemAblauf() {
        val t = LocalDate.of(2027, 11, 20)
        assertNull(BitpandaApi.hint(false, true, null, t))
        assertNull(BitpandaApi.hint(true, false, t.plusDays(15), t))
        assertEquals("Bitpanda-Schlüssel läuft bald ab", BitpandaApi.hint(true, false, t.plusDays(14), t))
        assertEquals("Bitpanda-Schlüssel ungültig oder abgelaufen", BitpandaApi.hint(true, false, t.minusDays(1), t))
        assertEquals("Bitpanda-Schlüssel ungültig oder abgelaufen", BitpandaApi.hint(true, true, null, t))
    }
}

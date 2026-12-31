package ch.privat.budget.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Reihenfolge der Kursquellen ohne Internet: Bitpanda, CoinGecko, Kraken, sonst bleibt der letzte Kurs */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = android.app.Application::class)
class PriceServiceTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val asked = mutableListOf<String>()
    private var before = false

    @Before fun online() { before = PriceService.offline; PriceService.offline = false }
    @After fun back() { PriceService.offline = before }

    private fun service(vararg answers: Pair<String, String>) = PriceService(context) { url, key ->
        assertNull("ohne Schlüssel darf keiner mitgehen", key)
        val host = url.substringAfter("https://").substringBefore("/")
        asked += host
        answers.firstOrNull { it.first == host }?.second ?: throw java.io.IOException("nicht erreichbar")
    }

    private val bitpanda = "api.bitpanda.com" to """{"BTC":{"CHF":"80000.50","USD":"100000"}}"""
    private val gecko = "api.coingecko.com" to """{"bitcoin":{"chf":81000,"usd":101000}}"""
    private val kraken = "api.kraken.com" to """{"result":{"XBTCHF":{"c":["82000.0","1"]}}}"""

    @Test fun `Bitpanda zuerst, andere werden nicht gefragt`() = runBlocking {
        val p = service(bitpanda, gecko, kraken).fetch()!!
        assertEquals("Bitpanda", p.source)
        assertEquals(8_000_050L, p.rappenPerBtc)
        assertEquals(10_000_000L, p.usdCents)
        assertEquals(listOf("api.bitpanda.com"), asked)
    }

    @Test fun `fällt Bitpanda aus, kommt CoinGecko, dann Kraken`() = runBlocking {
        assertEquals("CoinGecko", service(gecko, kraken).fetch()!!.source)
        val p = service(kraken).fetch()!!
        assertEquals("Kraken", p.source)
        assertEquals(8_200_000L, p.rappenPerBtc)
        assertNull(p.usdCents)
    }

    @Test fun `ohne Verbindung bleibt der letzte Kurs`() = runBlocking {
        service(bitpanda).fetch()
        val off = service()
        assertNull(off.fetch())
        assertEquals(8_000_050L, off.cached()!!.rappenPerBtc)
    }

    @Test fun `Ausreisser braucht eine zweite Quelle`() = runBlocking {
        service(bitpanda).fetch()
        val wrong = "api.bitpanda.com" to """{"BTC":{"CHF":"800","USD":"1000"}}"""
        assertEquals("CoinGecko", service(wrong, gecko, kraken).fetch()!!.source)
    }

    @Test fun `unbestätigter Sprung ist nicht offline`() = runBlocking {
        service(bitpanda).fetch()
        val wrong = "api.bitpanda.com" to """{"BTC":{"CHF":"800","USD":"1000"}}"""
        val s = service(wrong)
        assertNull(s.fetch())
        assertEquals(true, s.unconfirmed)
        val off = service()
        assertNull(off.fetch())
        assertEquals(false, off.unconfirmed)
    }
}

package ch.privat.budget.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

/** Fremdwährungen (Yannic 24.12.2026), Aufbau der Datei wie bei der EZB */
class FxTest {
    private val xml = """<?xml version="1.0" encoding="UTF-8"?><gesmes:Envelope><Cube>
        <Cube time="2026-12-22"><Cube currency="USD" rate="1.0690"/><Cube currency="CHF" rate="0.9247"/><Cube currency="MXN" rate="21.4137"/><Cube currency="JPY" rate="160"/></Cube>
        <Cube time='2026-12-18'><Cube currency='USD' rate='1.10'/><Cube currency='CHF' rate='0.93'/><Cube currency='MXN' rate='21'/></Cube></Cube></gesmes:Envelope>"""
    private val days = Fx.parse(xml)

    @Test fun readsDaysAndOnlyKnownCurrencies() {
        assertEquals(listOf(LocalDate.of(2026, 12, 22), LocalDate.of(2026, 12, 18)), days.map { it.date })
        assertEquals(setOf("USD", "CHF", "MXN"), days[0].perEur.keys)
        assertEquals(days, Fx.decode(Fx.encode(days)))
    }

    @Test fun convertsPesosEurosAndDollars() {
        val d = LocalDate.of(2026, 12, 24)
        assertEquals(1511L, Fx.toChf(35_000, Fx.rate(days, "MXN", d)!!.chf))
        assertEquals(9247L, Fx.toChf(10_000, Fx.rate(days, "EUR", d)!!.chf))
        assertEquals(8650L, Fx.toChf(10_000, Fx.rate(days, "USD", d)!!.chf))
    }

    @Test fun usesTheRateOfTheBookingDay() {
        // Sonntag: der Kurs vom Freitag davor
        assertEquals(LocalDate.of(2026, 12, 18), Fx.rate(days, "MXN", LocalDate.of(2026, 12, 20))!!.date)
        // Älter als alles Bekannte: der älteste Kurs
        assertEquals(LocalDate.of(2026, 12, 18), Fx.rate(days, "MXN", LocalDate.of(2026, 1, 1))!!.date)
        assertNull(Fx.rate(emptyList(), "MXN", LocalDate.of(2026, 12, 20)))
    }

    /** Der von Hand eingetragene CHF-Betrag kommt beim erneuten Öffnen genau gleich heraus */
    @Test fun ownAmountSurvivesAsRate() {
        for (typed in listOf(1L, 999L, 35_000L, 1_234_567L)) for (chf in listOf(1L, 77L, 1_590L, 98_765L)) assertEquals(chf, Fx.toChf(typed, chf.toDouble() / typed))
    }
}

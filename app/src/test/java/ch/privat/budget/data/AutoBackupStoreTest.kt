package ch.privat.budget.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Automatische Sicherung (Nr. 4): die neue Datei steht, bevor eine alte verschwindet */
class AutoBackupStoreTest {
    private class Memory(vararg names: String) : AutoBackupStore {
        val files = names.associateWith { "alt" }.toMutableMap()
        var full = false
        override fun list() = files.keys.map { it to it }
        override fun write(name: String, json: String) {
            check(!full) { "kein Platz" }
            check(name !in files) { "gibt es schon" }
            files[name] = json
        }
        override fun delete(id: String) { files.remove(id) }
    }

    private fun name(day: String) = "SpendSense-Auto-$day.json"

    @Test fun `gleicher Tag wird ersetzt`() {
        val m = Memory(name("2026-12-24"), name("2026-12-25"))
        m.save("2026-12-25", "neu")
        assertEquals(2, m.files.size)
        assertEquals("neu", m.files.entries.single { "2026-12-25" in it.key }.value)
        m.save("2026-12-25", "neuer")
        assertEquals("neuer", m.files.entries.single { "2026-12-25" in it.key }.value)
        assertEquals("alt", m.files[name("2026-12-24")])
    }

    @Test fun `schlägt das Schreiben fehl, bleibt die bisherige Sicherung`() {
        val m = Memory(name("2026-12-24"), name("2026-12-25")).apply { full = true }
        assertTrue(runCatching { m.save("2026-12-25", "neu") }.isFailure)
        assertEquals(setOf(name("2026-12-24"), name("2026-12-25")), m.files.keys)
    }

    @Test fun `die neuesten acht bleiben`() {
        val m = Memory(*(1..9).map { name("2026-11-0$it") }.toTypedArray())
        m.save("2026-12-25", "neu")
        assertEquals((3..9).map { name("2026-11-0$it") }.toSet() + name("2026-12-25"), m.files.keys)
    }
}

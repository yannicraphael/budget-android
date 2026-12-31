package ch.privat.budget.ui.components

import ch.privat.budget.util.Lang
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Anteil: leer, unlesbar oder zu gross haben je einen eigenen Text (FM-27Q1-207, 208) */
class ShareErrorTest {
    @Before fun deutsch() { Lang.set(Lang.DE) }

    @Test fun gruende() {
        assertEquals("Anteil fehlt", shareError("", chf = true, tooBig = "zu gross"))
        assertEquals("Ungültiger Betrag", shareError("12..5", chf = true, tooBig = "zu gross"))
        assertEquals("Ungültiger Betrag", shareError("abc", chf = false, tooBig = "zu gross"))
        assertEquals("zu gross", shareError("150", chf = false, tooBig = "zu gross"))
        assertEquals("zu gross", shareError("90.00", chf = true, tooBig = "zu gross"))
    }
}

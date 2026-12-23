package ch.privat.budget.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import ch.privat.budget.ui.Entry
import ch.privat.budget.ui.EntryType
import ch.privat.budget.ui.theme.BudgetTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Wischen trifft immer genau die gewischte Buchung (Fehler, von Yannic gefunden 23.12.2026). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w384dp-h832dp-xxhdpi")
class SwipeBookingRowTest {
    @get:Rule
    val rule = createComposeRule()

    private fun entry(id: Long, day: Long, note: String) = Entry(id, EntryType.EXPENSE, 1_000 * id, day, "Diverses", note)
    private val a = entry(1, 20_002, "Anna")
    private val b = entry(2, 20_002, "Berta")
    private val c = entry(3, 20_002, "Carla")
    private val d = entry(4, 20_001, "Dora")
    private val list = mutableStateListOf(a, b, c, d)
    private val deleted = mutableListOf<Long>()
    private val copied = mutableListOf<Long>()

    /** Aufgebaut wie die Buchungsliste: ein Listenelement pro Tag mit mehreren Zeilen */
    private fun show() = rule.setContent {
        BudgetTheme {
            LazyColumn(Modifier.fillMaxSize()) {
                list.sortedWith(compareByDescending<Entry> { it.date }.thenBy { it.id }).groupBy { it.date }.forEach { (day, l) ->
                    item(key = "l$day") {
                        Column {
                            l.forEach { e ->
                                SwipeBookingRow(e, emptyList(), onDelete = { x -> deleted += x.id; list.removeAll { it.id == x.id } }, onDuplicate = { copied += it.id }) {}
                            }
                        }
                    }
                }
            }
        }
    }

    private fun assertInPlace(note: String) {
        rule.onNodeWithText(note).assertIsDisplayed()
        val left = rule.onNodeWithText(note).getUnclippedBoundsInRoot().left
        assertTrue("$note liegt bei $left", left in 0.dp..120.dp)
    }

    @Test
    fun loeschenTrifftNurDieGewischteZeile() {
        show()
        rule.onNodeWithText("Berta").performTouchInput { swipeLeft() }
        rule.waitForIdle()
        assertEquals(listOf(2L), deleted)
        listOf("Anna", "Carla", "Dora").forEach { assertInPlace(it) }
        // Gleich die nächste Zeile an derselben Stelle
        rule.onNodeWithText("Carla").performTouchInput { swipeLeft() }
        rule.waitForIdle()
        assertEquals(listOf(2L, 3L), deleted)
        listOf("Anna", "Dora").forEach { assertInPlace(it) }
    }

    @Test
    fun rueckgaengigLoeschtNichtNochmals() {
        show()
        // Einzige Buchung des Tages: das ganze Listenelement verschwindet und kommt zurück
        rule.onNodeWithText("Dora").performTouchInput { swipeLeft() }
        rule.waitForIdle()
        assertEquals(listOf(4L), deleted)
        rule.runOnIdle { list += d }
        rule.waitForIdle()
        assertInPlace("Dora")
        assertEquals(listOf(4L), deleted)
        rule.onNodeWithText("Berta").performTouchInput { swipeLeft() }
        rule.waitForIdle()
        rule.runOnIdle { list += b }
        rule.waitForIdle()
        assertInPlace("Berta")
        assertEquals(listOf(4L, 2L), deleted)
    }

    @Test
    fun kopierenGenauEinmal() {
        show()
        rule.onNodeWithText("Anna").performTouchInput { swipeRight() }
        rule.waitForIdle()
        assertEquals(listOf(1L), copied)
        assertTrue(deleted.isEmpty())
        listOf("Anna", "Berta", "Carla", "Dora").forEach { assertInPlace(it) }
    }
}

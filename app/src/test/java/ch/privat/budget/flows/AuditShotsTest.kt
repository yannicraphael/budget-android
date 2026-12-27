package ch.privat.budget.flows

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import ch.privat.budget.BudgetApplication
import ch.privat.budget.MainActivity
import ch.privat.budget.data.BtcMonthPrice
import ch.privat.budget.data.PriceService
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import java.time.YearMonth

/** Nur für das Audit (wird wieder entfernt): Bilder der echten App mit erfundenen Zahlen in den Bau-Log. */
object Shots {
    private val file = java.io.File("build/layout-report.txt")
    fun note(s: String) { file.parentFile?.mkdirs(); file.appendText("\n@@NOTE $s\n") }
    fun save(name: String, view: android.view.View) {
        val w = view.width; val h = view.height
        if (w <= 0 || h <= 0) { note("$name leer $w x $h"); return }
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(b); c.drawColor(android.graphics.Color.WHITE); view.draw(c)
        val s = Bitmap.createScaledBitmap(b, w * 2 / 3, h * 2 / 3, true)
        val out = java.io.ByteArrayOutputStream()
        s.compress(Bitmap.CompressFormat.JPEG, 78, out)
        val t = java.util.Base64.getEncoder().encodeToString(out.toByteArray())
        file.parentFile?.mkdirs()
        file.appendText("\n@@SHOT $name\n" + t.chunked(3000).joinToString("\n") { "@$it" } + "\n@@END\n")
    }
}


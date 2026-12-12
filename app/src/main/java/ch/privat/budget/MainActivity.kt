package ch.privat.budget

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import android.graphics.Color
import ch.privat.budget.ui.BudgetApp
import ch.privat.budget.ui.theme.BudgetTheme

// FragmentActivity, weil die Fingerabdruck-Abfrage (BiometricPrompt) das braucht
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App ist immer hell: dunkle Symbole in den Systemleisten, auch wenn das Handy im dunklen Modus ist
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        ch.privat.budget.ui.AppLock.applySecureWindow(this)
        setContent {
            BudgetTheme {
                BudgetApp()
            }
        }
    }
}

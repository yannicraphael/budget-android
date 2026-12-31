package ch.privat.budget

import android.content.res.Configuration
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import android.graphics.Color
import ch.privat.budget.ui.BudgetApp
import ch.privat.budget.ui.BudgetViewModel
import ch.privat.budget.ui.theme.BudgetTheme

// FragmentActivity, weil die Fingerabdruck-Abfrage (BiometricPrompt) das braucht
class MainActivity : FragmentActivity() {
    /** Ziel aus einer App-Verknüpfung (lange Drücken aufs Symbol): "add", "btc" oder "search" */
    private val shortcutRoute = androidx.compose.runtime.mutableStateOf<String?>(null)

    /** Datumsauswahl und andere Bausteine von Android folgen der Sprache der App, nicht jener des Handys */
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(newBase)
        ch.privat.budget.util.Lang.firstStart(newBase)
        ch.privat.budget.util.Lang.load(newBase)
        applyOverrideConfiguration(Configuration().apply { setLocale(ch.privat.budget.util.Lang.locale) })
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra("route")?.let { shortcutRoute.value = it }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Nach einer Drehung o. ä. nicht nochmals öffnen
        if (savedInstanceState == null) shortcutRoute.value = intent?.getStringExtra("route")
        // Darstellung (Einstellungen → Darstellung): Hell ist die Voreinstellung, auch wenn das Handy im dunklen Modus ist.
        // Hier nur der erste Stand der Systemleisten; BudgetApp passt sie danach laufend an.
        val mode = getSharedPreferences("ui", MODE_PRIVATE).getString("themeMode", "light")
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val startDark = mode == "dark" || (mode == "system" && systemDark)
        val bars = if (startDark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        ch.privat.budget.ui.AppLock.applySecureWindow(this)
        setContent {
            val vm: BudgetViewModel = viewModel()
            val themeMode by vm.themeMode.collectAsStateWithLifecycle()
            val dark = when (themeMode) {
                "dark" -> true
                "system" -> isSystemInDarkTheme()
                else -> false
            }
            ch.privat.budget.ui.theme.ThemeFade(dark) { shown ->
                BudgetTheme(dark = shown) {
                    BudgetApp(shortcutRoute = shortcutRoute.value, onShortcutHandled = { shortcutRoute.value = null })
                }
            }
        }
    }
}

package ch.privat.budget.ui

import ch.privat.budget.util.tr
import ch.privat.budget.util.trKey
import android.app.Activity
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation.navArgument
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.privat.budget.ui.screens.EditBookingScreen
import ch.privat.budget.ui.screens.BookingsScreen
import ch.privat.budget.ui.screens.OverviewScreen
import ch.privat.budget.ui.screens.SavingsScreen
import ch.privat.budget.ui.screens.CategoriesScreen
import ch.privat.budget.ui.screens.SettingsScreen
import ch.privat.budget.ui.screens.ProjectionScreen
import ch.privat.budget.ui.screens.missingDate

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    Overview("overview", trKey("Übersicht"), AppIcons.Overview),
    Bookings("bookings", trKey("Buchungen"), AppIcons.Bookings),
    Month("monat", trKey("Lohnmonat"), AppIcons.MonthTab),
    Wealth("vermoegen", trKey("Vermögen"), AppIcons.Wealth),
}

@Composable
fun BudgetApp(shortcutRoute: String? = null, onShortcutHandled: () -> Unit = {}) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination
    val vm: BudgetViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val lastBackup by vm.lastBackup.collectAsStateWithLifecycle()
    val lastManualBackup by vm.lastManualBackup.collectAsStateWithLifecycle()
    val autoBackup by vm.autoBackup.collectAsStateWithLifecycle()
    val monthPrices by vm.monthPrices.collectAsStateWithLifecycle()
    val plan by vm.plan.collectAsStateWithLifecycle()
    val settings by vm.settingsMap.collectAsStateWithLifecycle()
    val budgetPlan by vm.budgetPlan.collectAsStateWithLifecycle()
    val hideAmounts by vm.hideAmounts.collectAsStateWithLifecycle()
    val due by vm.due.collectAsStateWithLifecycle()
    val setupDone by vm.setupDone.collectAsStateWithLifecycle()
    val settingsMap by vm.settingsMap.collectAsStateWithLifecycle()
    val freeToSpend by vm.freeToSpend.collectAsStateWithLifecycle()
    val review by vm.review.collectAsStateWithLifecycle()
    val yearReview by vm.yearReview.collectAsStateWithLifecycle()
    val goals by vm.goals.collectAsStateWithLifecycle()
    val goalHistory by vm.goalHistory.collectAsStateWithLifecycle()
    val occasions by vm.occasions.collectAsStateWithLifecycle()
    val snack by vm.snack.collectAsStateWithLifecycle()
    val snackHost = androidx.compose.runtime.remember { androidx.compose.material3.SnackbarHostState() }
    val feedback = ch.privat.budget.ui.components.rememberFeedback()
    androidx.compose.runtime.LaunchedEffect(snack) {
        val s = snack ?: return@LaunchedEffect
        snackHost.currentSnackbarData?.dismiss()
        val r = snackHost.showSnackbar(
            message = s.text,
            actionLabel = if (s.undo != null) tr("Rückgängig") else null,
            duration = androidx.compose.material3.SnackbarDuration.Short,
        )
        if (r == androidx.compose.material3.SnackbarResult.ActionPerformed) { feedback.confirm(); vm.undo(s) }
        // Erst danach leeren: sonst bricht der Neustart dieses Effekts die Meldung sofort ab
        vm.snackShown(s)
    }

    // Ersteinrichtung nur bei einer ganz leeren App. Einmal gestartet, bleibt sie offen bis "Fertig".
    val freshApp = state.loaded && state.entries.isEmpty() && (state.account?.openingBalance ?: 0L) == 0L &&
        state.btcOpening == null && settingsMap[ch.privat.budget.data.SettingKeys.SALARY] == null
    var setupActive by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(state.loaded, freshApp, setupDone) {
        if (state.loaded && !setupDone && !setupActive) {
            if (freshApp) setupActive = true else vm.finishSetup() // bestehende Installation: nie zeigen
        }
    }

    // App-Sperre: beim Start und nach mehr als 2 Minuten im Hintergrund
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as androidx.fragment.app.FragmentActivity
    var locked by androidx.compose.runtime.saveable.rememberSaveable(saver = AppLock.saver(context)) { androidx.compose.runtime.mutableStateOf(AppLock.isEnabled(context)) }
    var lockMessage by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    fun unlock() = AppLock.authenticate(activity, tr("SpendSense entsperren"),
        onSuccess = { AppLock.unlocked(); locked = false; lockMessage = null },
        onFail = { lockMessage = it })
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { AppLock.stopped() }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        if (AppLock.isEnabled(context) && AppLock.expired()) locked = true
    }
    // Sanftes Öffnen: Inhalt blendet erst nach dem Entsperren ein (sonst blitzt er kurz vor dem Fingerabdruck auf).
    // Der Startbildschirm (das «S» zeichnet sich) steht zuerst ruhig da, die Abfrage kommt danach.
    val appear = androidx.compose.runtime.remember { androidx.compose.animation.core.MutableTransitionState(false) }
    androidx.compose.runtime.LaunchedEffect(locked) {
        if (locked) {
            // Beim erneuten Sperren bleibt der Inhalt bestehen (der Sperrbildschirm liegt darüber), damit nichts neu lädt
            kotlinx.coroutines.delay(ch.privat.budget.ui.screens.LOCK_PROMPT_DELAY_MS)
            unlock()
        }
    }
    // Inhalt erst zeigen, wenn die Daten geladen sind (sonst blitzt kurz «CHF 0.00» auf)
    androidx.compose.runtime.LaunchedEffect(locked, state.loaded) {
        if (!locked && state.loaded) appear.targetState = true
    }
    // Filter der Buchungen: eine ganze Seite innerhalb des Bereichs, ohne Navigation und «+»
    var filterOpen by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(current?.route) { if (current != null && current?.route != Tab.Bookings.route) filterOpen = false }
    val onMainTab = !filterOpen && Tab.entries.any { tab -> current?.hierarchy?.any { it.route == tab.route } == true }
    // Meldungen gehören zu den Hauptbereichen: Wer gleich die nächste Buchung öffnet, soll den
    // Knopf «Speichern» nicht unter einer Meldung suchen (gefunden durch den Ablauf-Test F21)
    androidx.compose.runtime.LaunchedEffect(onMainTab) {
        if (!onMainTab) snackHost.currentSnackbarData?.dismiss()
    }

    fun openNew(btc: Boolean = false) = navController.navigate(if (btc) "edit?newBtc=true" else "edit")
    fun deleteEntry(e: Entry) = when (e.type) {
        EntryType.BTC -> vm.deleteBtc(e.id)
        EntryType.TRANSFER -> vm.deleteTransfer(e.id)
        else -> vm.deleteBooking(e.id)
    }
    fun duplicateEntry(e: Entry) { if (e.type != EntryType.BTC && e.type != EntryType.TRANSFER) vm.duplicateBooking(e.id) }
    fun openEntry(e: Entry) = navController.navigate(
        when (e.type) {
            EntryType.BTC -> "edit?btc=${e.id}"
            // Übertrag zu einer Zahlung aus einem Sparziel: die Zahlung öffnen, sonst passen die beiden nicht mehr zusammen
            EntryType.TRANSFER -> if (e.forBooking != null) "edit?id=${e.forBooking}" else "edit?transfer=${e.id}"
            else -> "edit?id=${e.id}"
        }
    )

    /** Kategorie-Seite für einen Lohnmonat (null = laufender) */
    fun openCategory(id: Long, month: java.time.YearMonth?) = navController.navigate("category/$id" + (month?.let { "?m=$it" } ?: ""))
    fun openFixed(id: Long) = navController.navigate("fixed/$id")
    /** Buchungen eines Lohnmonats, nur ein Teil davon (BookingsPart) */
    fun openPart(month: java.time.YearMonth, part: String) = navController.navigate("month?m=$month&p=1&t=$part")

    // Gewählter Monat unter Buchungen und Monat (null = laufender). Beim Wechsel des Bereichs beginnt er wieder beim laufenden,
    // nach «Zurück» aus einer Unterseite bleibt er stehen (Yannic 23.12.2026: sonst muss man immer zurück wischen).
    var bookingsMonth by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var savingsMonth by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf<String?>(null) }
    // Zählt hoch, wenn der Monat zurückspringt: dann beginnt die Seite auch wieder oben
    var bookingsVisit by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableIntStateOf(0) }
    // Zählt bei jedem Wechsel zu Buchungen hoch: Suche und Filter sind dann wieder zu (Yannic 28.12.2026)
    var bookingsSearch by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableIntStateOf(0) }
    var savingsVisit by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableIntStateOf(0) }
    // Wechsel in einen anderen Hauptbereich (auch mit der Zurück-Taste): er beginnt wieder oben. Unterseiten zählen nicht.
    var lastTab by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var tabVisits by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(IntArray(Tab.entries.size)) }
    val tabIndex = Tab.entries.indexOfFirst { it.route == current?.route }
    if (tabIndex >= 0 && current?.route != lastTab) {
        if (lastTab != null) tabVisits = tabVisits.copyOf().also { it[tabIndex]++ }
        lastTab = current?.route
    }
    fun goTab(tab: Tab) {
        if (navController.currentDestination?.route != tab.route) {
            if (tab == Tab.Bookings) bookingsSearch++
            if (tab == Tab.Bookings && bookingsMonth != null) { bookingsMonth = null; bookingsVisit++ }
            if (tab == Tab.Month && savingsMonth != null) { savingsMonth = null; savingsVisit++ }
        }
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // App-Verknüpfung (Audit 3, C2): erst nach dem Entsperren und Laden, nie während der Ersteinrichtung
    var searchRequest by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(shortcutRoute, locked, state.loaded, setupActive) {
        val r = shortcutRoute ?: return@LaunchedEffect
        if (locked || !state.loaded) return@LaunchedEffect
        if (!setupActive) when (r) {
            "add" -> openNew()
            "btc" -> openNew(btc = true)
            "search" -> { goTab(Tab.Bookings); searchRequest = true }
        }
        onShortcutHandled()
    }

    // Erfassungsseiten haben unten feste Knöpfe
    val onForm = current?.route?.let { it.startsWith("edit") || it.startsWith("fixedEdit") } == true
    val dark = ch.privat.budget.ui.theme.LocalDarkTheme.current
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val c = WindowCompat.getInsetsController(window, view)
            // Jede Seite hat einen nachtblauen Kopf (Yannic, 24.12.2026): helle Symbole in der Statusleiste
            c.isAppearanceLightStatusBars = false
            c.isAppearanceLightNavigationBars = !dark
        }
    }

    // Bitcoin-Kurs nur holen, wenn die App sichtbar wird (nie im Hintergrund)
    LifecycleEventEffect(Lifecycle.Event.ON_START) { vm.refreshPrice(); vm.refreshToday(); vm.autoBackupIfDue() }

    androidx.compose.runtime.CompositionLocalProvider(LocalHideAmounts provides hideAmounts) {
    // Sanftes Öffnen der App: Inhalt blendet ein und rückt ein kleines Stück nach oben (appear siehe oben)
    androidx.compose.foundation.layout.Box {
    androidx.compose.animation.AnimatedVisibility(
        visibleState = appear,
        enter = fadeIn(tween(450, easing = androidx.compose.animation.core.LinearOutSlowInEasing)) +
            androidx.compose.animation.slideInVertically(tween(500, easing = androidx.compose.animation.core.LinearOutSlowInEasing)) { it / 30 },
    ) {
    // Goldener Knopf verschwindet beim Hinunterscrollen, damit er keine Beträge verdeckt, und kommt beim Hinaufscrollen wieder (Audit 5)
    var fabShown by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
    androidx.compose.runtime.LaunchedEffect(current?.route) { fabShown = true }
    val fabScroll = androidx.compose.runtime.remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPostScroll(
                consumed: androidx.compose.ui.geometry.Offset, available: androidx.compose.ui.geometry.Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource,
            ): androidx.compose.ui.geometry.Offset {
                if (consumed.y < -4f) fabShown = false else if (consumed.y > 4f) fabShown = true
                return androidx.compose.ui.geometry.Offset.Zero
            }
        }
    }
    Scaffold(
        modifier = Modifier.nestedScroll(fabScroll),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.navigationBars,
        // Auf der Erfassen-Seite erscheinen Meldungen über «Speichern» (Audit 2, E2)
        snackbarHost = {
            androidx.compose.material3.SnackbarHost(
                snackHost,
                // Bei offener Tastatur darüber: «Und nächste» setzt den Cursor gleich wieder in den Betrag
                (if (onForm) Modifier.windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.navigationBars)) else Modifier).padding(bottom = if (onForm) 88.dp else 0.dp),
            ) { data -> androidx.compose.material3.Snackbar(data, shape = androidx.compose.foundation.shape.RoundedCornerShape(ch.privat.budget.ui.theme.Radius.field)) }
        },
        floatingActionButton = {
            // Goldener Knopf auf allen Hauptseiten (Yannic, 16.12.2026): Erfassen ist die häufigste Aktion
            // Unter Vermögen erfasst «+» gleich einen Bitcoin-Kauf (Audit 2, Entscheid 1)
            val onWealth = current?.route == Tab.Wealth.route
            if (onMainTab) androidx.compose.animation.AnimatedVisibility(
                visible = fabShown,
                enter = fadeIn(tween(ch.privat.budget.ui.theme.Motion.quick)) + androidx.compose.animation.scaleIn(tween(ch.privat.budget.ui.theme.Motion.quick), initialScale = 0.8f),
                exit = fadeOut(tween(ch.privat.budget.ui.theme.Motion.quick)) + androidx.compose.animation.scaleOut(tween(ch.privat.budget.ui.theme.Motion.quick), targetScale = 0.8f),
            ) { FloatingActionButton(
                onClick = { openNew(btc = onWealth) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                shape = androidx.compose.foundation.shape.CircleShape,
            ) {
                Icon(AppIcons.Add, contentDescription = if (onWealth) tr("Bitcoin-Kauf erfassen") else tr("Buchung erfassen"))
            } }
        },
        bottomBar = {
            if (onMainTab) androidx.compose.foundation.layout.Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                // Bei sehr grosser Handy-Schrift wachsen die Beschriftungen nur bis 115 %, sonst wird «Buchungen» abgeschnitten (Audit 5)
                val navFont = MaterialTheme.typography.labelMedium.fontSize * minOf(1f, 1.15f / androidx.compose.ui.platform.LocalDensity.current.fontScale)
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    Tab.entries.forEach { tab ->
                        val selected = current?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { goTab(tab) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tr(tab.label), fontSize = navFont, maxLines = 1, softWrap = false, fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Medium) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                // Gewählter Bereich nicht nur über die Farbe erkennbar (Audit G6): Pille und halbfette Beschriftung
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        // Sanfte Übergänge: Hauptbereiche blenden über, Unterseiten gleiten leicht von rechts herein.
        // Immer nur EINE Seite blendet, die andere bleibt darunter voll sichtbar: Blenden beide zugleich, scheint in der Mitte
        // der helle Hintergrund durch, und der nachtblaue Kopf leuchtet kurz auf (Yannic 24.12.2026).
        // Vorwärts liegt die neue Seite oben, beim Zurück die alte.
        val tabRoutes = Tab.entries.map { it.route }.toSet()
        fun isTab(r: String?) = r in tabRoutes
        val ease = androidx.compose.animation.core.FastOutSlowInEasing
        val hold = fadeOut(tween(1, delayMillis = 300))
        val still = androidx.compose.animation.EnterTransition.None
        NavHost(
            navController = navController,
            startDestination = Tab.Overview.route,
            modifier = Modifier.padding(padding),
            enterTransition = {
                if (isTab(targetState.destination.route) && isTab(initialState.destination.route)) fadeIn(tween(220, easing = ease))
                else fadeIn(tween(220, easing = ease)) + slideInHorizontally(tween(300, easing = ease)) { it / 10 }
            },
            exitTransition = { hold },
            popEnterTransition = { still },
            popExitTransition = {
                if (isTab(targetState.destination.route) && isTab(initialState.destination.route)) fadeOut(tween(220, easing = ease))
                else fadeOut(tween(220, easing = ease)) + slideOutHorizontally(tween(260, easing = ease)) { it / 10 }
            },
            // Zurück-Wischen (Android-Geste): ohne eigene Angabe verkleinert Navigation die Seite auf 70 % (Zoom).
            // Stattdessen gleitet die Seite ruhig zur Seite des Wischens und blendet aus, darunter liegt schon die vorherige.
            predictivePopEnterTransition = { still },
            predictivePopExitTransition = { edge ->
                if (isTab(targetState.destination.route) && isTab(initialState.destination.route)) fadeOut(tween(220, easing = ease))
                else fadeOut(tween(260, easing = ease)) +
                    slideOutHorizontally(tween(260, easing = ease)) { w -> if (edge == androidx.activity.BackEventCompat.EDGE_RIGHT) -w / 4 else w / 4 }
            },
        ) {
            page(Tab.Overview.route) { androidx.compose.runtime.CompositionLocalProvider(ch.privat.budget.ui.components.LocalTabVisit provides tabVisits[Tab.Overview.ordinal]) {
                OverviewScreen(
                    state = state,
                    onOpen = { openEntry(it) },
                    onAdd = { openNew() },
                    onOpenSavings = { goTab(Tab.Month) },
                    onOpenWealth = { goTab(Tab.Wealth) },
                    onOpenPlan = { navController.navigate("plan") },
                    onRefreshPrice = { vm.refreshPrice(force = true) },
                    onOpenSettings = { part -> navController.navigate("settings" + (part?.let { "?s=$it" } ?: "")) },
                    onToggleHide = { feedback.toggle(!hideAmounts); vm.toggleHideAmounts() },
                    lastBackup = lastBackup,
                    lastManualBackup = lastManualBackup,
                    autoBackupOn = autoBackup.folder != null,
                    autoBackupFailed = autoBackup.error != null,
                    due = due,
                    onBookDue = { feedback.confirm(); vm.handleDue(it, book = true, undoable = true) },
                    onBookAllDue = { feedback.confirm(); vm.bookAllDue(it) },
                    onSkipDue = { vm.handleDue(it, book = false, undoable = true) },
                    onEditDue = { d ->
                        vm.prefill = d
                        if (d.kind == ch.privat.budget.ui.DueKind.BITPANDA) navController.navigate("edit?newTransfer=3") else openNew(btc = d.type == EntryType.BTC)
                    },
                    onShowAll = { goTab(Tab.Bookings) },
                    free = freeToSpend,
                    expectedSaved = androidx.compose.runtime.remember(state, plan) {
                        ch.privat.budget.ui.screens.currentRest(state, plan)?.let { state.thisMonth.saved + it.income - it.fixed - it.variable }
                    },
                    fixedMissing = ch.privat.budget.ui.screens.fixedMissing(plan),
                    onOpenSalary = { navController.navigate("plan?salary=true") },
                    review = review,
                    onDismissReview = vm::dismissReview,
                    yearReview = yearReview,
                    onDismissYearReview = vm::dismissYearReview,
                    onSaveGoalDue = { d, a -> vm.handleDue(d, book = true, amount = a) },
                    fixedWithoutDate = plan.fixedCosts.filter { it.missingDate() }.map { it.id },
                    savingsTarget = plan.savingsTarget,
                    onSetOpeningBalance = vm::setOpeningBalance,
                    onOpenSavingsAccount = { navController.navigate("savings") },
                    onOpenRepayments = { navController.navigate("repayments") },
                    onBookDifference = { vm.bookDifference(it) },
                    onOpenFixed = ::openFixed,
                    onOpenBitcoin = { navController.navigate("bitcoin") },
                    onOpenBitpanda = { navController.navigate("bitpanda") },
                    onOpenCategory = ::openCategory,
                    onOpenYear = { navController.navigate("year?y=$it") },
                    onOpenYearCategory = { y, id -> navController.navigate("month?y=$y&cat=$id") },
                )
            } }
            page(Tab.Bookings.route) { androidx.compose.runtime.CompositionLocalProvider(ch.privat.budget.ui.components.LocalTabVisit provides tabVisits[Tab.Bookings.ordinal]) { BookingsScreen(state, filterOpen = filterOpen, onFilterOpen = { filterOpen = it }, monthText = bookingsMonth, onMonth = { bookingsMonth = it }, visit = bookingsVisit, searchVisit = bookingsSearch, onOpenPart = { m, part -> navController.navigate("month?m=$m&t=$part") },
                onOpenPartFrom = { m, part -> navController.navigate("month?m=$m&t=$part&later=1") },
                onOpenYearMonth = if (plan.ready) ({ m -> navController.navigate("year?m=$m") }) else null, onDelete = ::deleteEntry, onDuplicate = ::duplicateEntry, startSearch = searchRequest, onSearchStarted = { searchRequest = false }) { openEntry(it) } } }
            page(Tab.Month.route) { androidx.compose.runtime.CompositionLocalProvider(ch.privat.budget.ui.components.LocalTabVisit provides tabVisits[Tab.Month.ordinal]) {
                androidx.compose.runtime.key(savingsVisit) { SavingsScreen(
                    ch.privat.budget.ui.screens.SavingsSection.MONTH,
                    state, plan, monthPrices,
                    onOpenProjection = { navController.navigate("projection") },
                    onOpenYear = { navController.navigate("year") },
                    onOpenPlan = { navController.navigate("plan") },
                    onOpenCategory = ::openCategory,
                    onOpenAnalysis = { m -> navController.navigate("analysis?m=$m") },
                    goals = goals,
                    onOpenPart = ::openPart,
                    onAdoptFixedAmount = vm::setFixedAmount,
                    onKeepFixedAmount = { id, amount, m -> feedback.confirm(); vm.keepFixedAmount(id, amount, m) },
                    settings = settings,
                    onOpenFixed = ::openFixed,
                    dueFixed = due.filter { it.kind == ch.privat.budget.ui.DueKind.FIXED },
                    onBookDue = { d -> feedback.confirm(); vm.handleDue(d, book = true, undoable = true) },
                    occasions = occasions,
                    onOpenOccasion = { id -> navController.navigate("occasion/$id") },
                    onSaveOccasion = { o -> feedback.confirm(); vm.saveOccasion(o) },
                    onOpenBitcoin = { navController.navigate("bitcoin") },
                    onOpenAccount = { goTab(Tab.Bookings) },
                    onOpenSavingsAccount = { navController.navigate("savings") },
                    onOpenEntry = { openEntry(it) },
                    budgetPlan = budgetPlan,
                    monthText = savingsMonth,
                    onMonth = { savingsMonth = it },
                ) {
                    navController.navigate("categories")
                } }
            } }
            page(Tab.Wealth.route) { androidx.compose.runtime.CompositionLocalProvider(ch.privat.budget.ui.components.LocalTabVisit provides tabVisits[Tab.Wealth.ordinal]) {
                SavingsScreen(
                    ch.privat.budget.ui.screens.SavingsSection.WEALTH,
                    state, plan, monthPrices,
                    onOpenProjection = { navController.navigate("projection") },
                    onOpenYear = { navController.navigate("year") },
                    onOpenPlan = { navController.navigate("plan") },
                    onOpenCategory = ::openCategory,
                    goals = goals,
                    onSaveGoal = vm::saveGoal,
                    goalHistory = goalHistory,
                    onOpenGoal = { navController.navigate("goal/$it") },
                    onOpenBitcoin = { navController.navigate("bitcoin") },
                    onOpenAccount = { goTab(Tab.Bookings) },
                    onRefreshPrice = { vm.refreshPrice(force = true) },
                    refreshing = state.price.loading,
                    onOpenSavingsAccount = { navController.navigate("savings") },
                    onOpenEntry = { openEntry(it) },
                    onOpenBitpanda = { navController.navigate("bitpanda") },
                    onSetupSavings = { b, move -> feedback.confirm(); vm.setupSavings(b, move) },
                ) {
                    navController.navigate("categories")
                }
            } }
            // Sparkonto (Yannic 19.12.2026): Stand, Überträge, Einzahlen/Abheben
            page("savings") {
                ch.privat.budget.ui.screens.SavingsAccountScreen(
                    state = state,
                    goals = goals,
                    onBack = { navController.popBackStack() },
                    onTransfer = { toSavings -> navController.navigate("edit?newTransfer=" + if (toSavings) 1 else 2) },
                    onOpen = { openEntry(it) },
                    onDelete = ::deleteEntry,
                    onSetBalance = { feedback.confirm(); vm.setSavingsBalance(it) },
                    onBookDifference = { feedback.confirm(); vm.bookDifference(it, savings = true) },
                    onOpenGoal = { navController.navigate("goal/$it") },
                )
            }
            // Bitpanda (Yannic 31.12.2026): Guthaben für Bitcoin mit Ein- und Auszahlungen
            page("bitpanda") {
                ch.privat.budget.ui.screens.BitpandaScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onTransfer = { toBitpanda -> navController.navigate("edit?newTransfer=" + if (toBitpanda) 3 else 4) },
                    onOpen = { openEntry(it) },
                    onDelete = ::deleteEntry,
                    onBookDifference = { feedback.confirm(); vm.bookDifference(it, bitpanda = true) },
                )
            }
            // Bitcoin: Bestand, Kurs, Gewinn und alle Käufe (Yannic 23.12.2026)
            page("bitcoin") {
                ch.privat.budget.ui.screens.BitcoinScreen(
                    state, onAdd = { openNew(btc = true) }, onRefresh = { vm.refreshPrice(force = true) }, onOpen = { openEntry(it) },
                    onSaveOpening = vm::saveBtcOpening, onBack = { navController.popBackStack() }, onOpenBitpanda = { navController.navigate("bitpanda") },
                )
            }
            page("goal/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: -1L
                val open = goals.firstOrNull { it.id == id }
                ch.privat.budget.ui.screens.GoalScreen(
                    goal = open ?: goalHistory.closed.firstOrNull { it.id == id },
                    closed = open == null,
                    paid = goalHistory.spent[id] ?: 0,
                    state = state,
                    onBack = { navController.popBackStack() },
                    onSave = vm::saveGoal,
                    onAdd = vm::addToGoal,
                    onDelete = vm::deleteGoal,
                    onClose = vm::closeGoal,
                    onPay = { vm.prefillGoal = it; openNew() },
                    onOpen = { openEntry(it) },
                    onOpenSavings = { navController.navigate("savings") },
                )
            }
            page("repayments") {
                ch.privat.budget.ui.screens.RepaymentsScreen(state, onReceive = { vm.prefillRefund = it; openNew() }, onOpen = { openEntry(it) }) { navController.popBackStack() }
            }
            page("projection") {
                ProjectionScreen(
                    state = state,
                    plan = plan,
                    onOpenPlan = { navController.navigate("plan") },
                    onBack = { navController.popBackStack() },
                    onSetScenario = vm::setScenario,
                    onResetScenario = vm::resetScenario,
                    onSetGoal = vm::setWealthGoal,
                    onSetOneOff = vm::setOneOff,
                )
            }
            page("plan?salary={salary}", arguments = listOf(navArgument("salary") { type = NavType.BoolType; defaultValue = false })) { entry ->
                ch.privat.budget.ui.screens.PlanScreen(
                    startSalary = entry.arguments?.getBoolean("salary") ?: false,
                    state = state,
                    plan = plan,
                    onSetSalary = vm::setSalary,
                    onSetSalaryAverage = vm::setSalaryAverage,
                    onSetVariable = vm::setVariableOverride,
                    // Neu oder ohne Termin: gleich das Formular, sonst die Seite mit den Zahlungen
                    onOpenFixed = { id, ask -> if (id == null || ask) navController.navigate("fixedEdit/${id ?: -1L}?askDate=$ask") else openFixed(id) },
                    onSetBonus = vm::setBonus,
                    onSetBtcPlan = vm::setBtcPlan,
                    onSetSavingsTarget = vm::setSavingsTarget,
                    onBack = { navController.popBackStack() },
                )
            }
            page("fixed/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: -1L
                ch.privat.budget.ui.screens.FixedDetailScreen(
                    state, plan,
                    cost = plan.fixedCosts.firstOrNull { it.id == id },
                    due = due.firstOrNull { it.kind == ch.privat.budget.ui.DueKind.FIXED && it.fixedCostId == id },
                    onEdit = { ask -> navController.navigate("fixedEdit/$id?askDate=$ask") },
                    onBook = { d -> feedback.confirm(); vm.handleDue(d, book = true, undoable = true) },
                    onOpen = { openEntry(it) },
                    onOpenCategory = { openCategory(it, null) },
                    onBack = { navController.popBackStack() },
                )
            }
            // Formular der Fixkost (Audit 2, E3): id -1 = neu, askDate öffnet gleich den Kalender (F13)
            page(
                "fixedEdit/{id}?askDate={askDate}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType },
                    navArgument("askDate") { type = NavType.BoolType; defaultValue = false },
                ),
            ) { back ->
                val id = back.arguments?.getLong("id") ?: -1L
                val stored = plan.fixedCosts.firstOrNull { it.id == id }
                // Bleibt nach dem Löschen bis zum Schliessen stehen
                val last = androidx.compose.runtime.remember { arrayOfNulls<ch.privat.budget.data.FixedCost>(1) }
                if (stored != null) last[0] = stored
                val current = stored ?: last[0]
                if (id > 0 && current == null) {
                    // Nach einem Neustart ist der Plan noch nicht geladen: ein leeres Formular überschriebe die Fixkost (FM-27Q1-024)
                    // Geladen, aber nicht mehr da: sagen statt leer lassen (UM-27Q1-148)
                    ch.privat.budget.ui.components.SubPage(tr("Fixkost"), { navController.popBackStack() }) {
                        if (plan.ready) androidx.compose.material3.Text(
                            tr("Fixkost gelöscht"), style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                            modifier = androidx.compose.ui.Modifier.padding(24.dp),
                        )
                    }
                    return@page
                }
                // Nach dem Löschen auch die Seite der Fixkost schliessen
                var deleted by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                ch.privat.budget.ui.screens.FixedCostScreen(
                    current = current,
                    categories = state.categories.filter { it.kind == ch.privat.budget.data.BookingKind.EXPENSE },
                    onBack = { if (!deleted || !navController.popBackStack("fixed/{id}", inclusive = true)) navController.popBackStack() },
                    onSave = vm::saveFixedCost,
                    onDelete = { deleted = true; vm.deleteFixedCost(it) },
                    onEnd = vm::endFixedCost,
                    askDate = back.arguments?.getBoolean("askDate") ?: false,
                )
            }
            page(
                "analysis?m={m}",
                arguments = listOf(navArgument("m") { type = NavType.StringType; nullable = true; defaultValue = null }),
            ) { entry ->
                ch.privat.budget.ui.screens.AnalysisScreen(
                    state, plan,
                    startMonth = entry.arguments?.getString("m")?.let { java.time.YearMonth.parse(it) },
                    onOpenCategory = ::openCategory,
                    onOpenPart = ::openPart,
                    onOpenYearCategory = { y, id -> navController.navigate("month?y=$y&" + (id?.let { "cat=$it" } ?: "t=${ch.privat.budget.ui.screens.BookingsPart.NO_CATEGORY}")) },
                    onOpenYearPart = { y, part -> navController.navigate("month?y=$y&t=$part") },
                    onOpenShop = { m, y, shop ->
                        val time = if (m != null) "m=$m&p=1" else "y=$y"
                        navController.navigate("month?$time&" + if (shop.isEmpty()) "t=${ch.privat.budget.ui.screens.BookingsPart.NO_NAME}" else "shop=" + android.net.Uri.encode(shop))
                    },
                ) { navController.popBackStack() }
            }
            page("year?y={y}&m={m}", arguments = listOf(
                navArgument("y") { type = NavType.IntType; defaultValue = 0 },
                navArgument("m") { type = NavType.StringType; nullable = true; defaultValue = null },
            )) { entry ->
                ch.privat.budget.ui.screens.YearScreen(
                    state, plan, goals,
                    onOpenPlan = { navController.navigate("plan") },
                    onOpenCategories = { navController.navigate("categories") },
                    onOpenMonth = { m -> navController.navigate("month?m=$m&p=1") },
                    onOpenPart = ::openPart,
                    onOpenFixed = ::openFixed,
                    onOpenSavings = { navController.navigate("savings") },
                    startYear = entry.arguments?.getInt("y")?.takeIf { it > 0 },
                    startMonth = entry.arguments?.getString("m")?.let { java.time.YearMonth.parse(it) },
                ) { navController.popBackStack() }
            }
            page(
                "month?m={m}&cat={cat}&p={p}&t={t}&later={later}&y={y}&shop={shop}",
                arguments = listOf(
                    navArgument("y") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("shop") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("t") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("later") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("p") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("m") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("cat") { type = NavType.LongType; defaultValue = -1L },
                ),
            ) { entry ->
                ch.privat.budget.ui.screens.FilteredBookingsScreen(
                    state = state,
                    month = entry.arguments?.getString("m")?.let { java.time.YearMonth.parse(it) },
                    categoryId = entry.arguments?.getLong("cat")?.takeIf { it > 0 },
                    onOpen = { openEntry(it) },
                    onBack = { navController.popBackStack() },
                    payPeriod = entry.arguments?.getInt("p") == 1,
                    part = entry.arguments?.getString("t"),
                    andLater = entry.arguments?.getInt("later") == 1,
                    year = entry.arguments?.getInt("y")?.takeIf { it > 0 },
                    shop = entry.arguments?.getString("shop"),
                    onDelete = ::deleteEntry,
                    onDuplicate = ::duplicateEntry,
                )
            }
            page(
                "category/{id}?m={m}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType },
                    navArgument("m") { type = NavType.StringType; nullable = true; defaultValue = null },
                ),
            ) { entry ->
                ch.privat.budget.ui.screens.CategoryScreen(
                    state = state,
                    plan = plan,
                    categoryId = entry.arguments?.getLong("id") ?: -1L,
                    startMonth = entry.arguments?.getString("m")?.let { java.time.YearMonth.parse(it) },
                    onOpen = { openEntry(it) },
                    onBack = { navController.popBackStack() },
                    onDelete = ::deleteEntry,
                    onDuplicate = ::duplicateEntry,
                    onOpenFixed = ::openFixed,
                    editSheet = { c, dismiss -> ch.privat.budget.ui.screens.CategoryEditSheet(vm, budgetPlan, c, c.kind, onDismiss = dismiss) },
                )
            }
            page(
                "occasion/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: -1L
                ch.privat.budget.ui.screens.OccasionScreen(
                    state = state,
                    occasion = occasions.firstOrNull { it.id == id },
                    onOpen = { openEntry(it) },
                    onBack = { navController.popBackStack() },
                    onSave = { o -> feedback.confirm(); vm.saveOccasion(o) },
                    onDelete = { o -> vm.deleteOccasion(o.id) },
                    onDeleteEntry = ::deleteEntry,
                    onDuplicate = ::duplicateEntry,
                )
            }
            page("categories") {
                CategoriesScreen(
                    state, vm, budgetPlan,
                    onOpenFixed = ::openFixed,
                    onOpenPlan = { navController.navigate("plan") },
                ) { navController.popBackStack() }
            }
            page("settings?s={s}", arguments = listOf(navArgument("s") { type = NavType.StringType; nullable = true; defaultValue = null })) { entry -> SettingsScreen(vm, startAt = entry.arguments?.getString("s"), onOpenCategories = { navController.navigate("categories") }, onOpenPlan = { navController.navigate("plan") }) { navController.popBackStack() } }
            page(
                "edit?id={id}&btc={btc}&newBtc={newBtc}&transfer={transfer}&newTransfer={newTransfer}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("btc") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("newBtc") { type = NavType.BoolType; defaultValue = false },
                    // Übertrag Lohnkonto <-> Sparkonto: bestehender (Id) oder neu (1 = aufs Sparkonto, 2 = vom Sparkonto, 3 = an Bitpanda, 4 = von Bitpanda)
                    navArgument("transfer") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("newTransfer") { type = NavType.IntType; defaultValue = 0 },
                ),
            ) { entry ->
                val args = entry.arguments
                EditBookingScreen(
                    bookingId = args?.getLong("id")?.takeIf { it > 0 },
                    btcId = args?.getLong("btc")?.takeIf { it > 0 },
                    startWithBtc = args?.getBoolean("newBtc") ?: false,
                    transferId = args?.getLong("transfer")?.takeIf { it > 0 },
                    newTransfer = args?.getInt("newTransfer") ?: 0,
                    viewedMonth = bookingsMonth?.let { java.time.YearMonth.parse(it) },
                    state = state,
                    vm = vm,
                    onClose = { navController.popBackStack() },
                )
            }
        }
    }
    }
    if (setupActive && !setupDone) ch.privat.budget.ui.screens.SetupScreen(vm) { vm.finishSetup(); setupActive = false }
    // Ergebnis einer Wiederherstellung aus der Ersteinrichtung (in den Einstellungen zeigt der Bildschirm es selbst)
    val backupResult by vm.backupResult.collectAsStateWithLifecycle()
    val br = backupResult
    val inSettings = current?.route?.startsWith("settings") == true
    // Erst eine eingelesene Sicherung beendet die Einrichtung: nach einer falschen Datei oder ohne Passwort geht sie weiter (FM-27Q1-068)
    androidx.compose.runtime.LaunchedEffect(br, setupActive) {
        if (setupActive && br is BudgetViewModel.BackupResult.Imported) { vm.finishSetup(); setupActive = false }
    }
    if (!inSettings && br is BudgetViewModel.BackupResult.NeedsPassword) {
        ch.privat.budget.ui.screens.ImportPasswordDialog(br.wrong, onSubmit = { vm.importWithPassword(br.text, it) }, onCancel = vm::clearBackupResult)
    } else if (!inSettings) backupResult?.let { r ->
        ch.privat.budget.ui.components.AskSheet(
            title = when (r) {
                // Wie in den Einstellungen (FM-27Q1-159)
                is BudgetViewModel.BackupResult.Failed -> tr("Hat nicht geklappt")
                is BudgetViewModel.BackupResult.Exported -> tr("Gesichert")
                else -> tr("Wiederhergestellt")
            },
            onDismiss = vm::clearBackupResult,
            main = tr("Fertig"), onMain = vm::clearBackupResult,
            text = when (r) {
                is BudgetViewModel.BackupResult.Imported -> ch.privat.budget.ui.screens.importedText(r.summary)
                is BudgetViewModel.BackupResult.Failed -> r.message
                is BudgetViewModel.BackupResult.Exported -> null
                is BudgetViewModel.BackupResult.NeedsPassword -> null
            },
        )
    }
    // Beim erneuten Sperren kann ein Eingabefenster offen sein: dann als eigenes Fenster über allem (FM-27Q1-002)
    if (locked) {
        if (appear.targetState) ch.privat.budget.ui.screens.LockWindow(lockMessage) { unlock() }
        else ch.privat.budget.ui.screens.LockScreen(lockMessage) { unlock() }
    }
    }
    }
}

/** Seite mit deckendem Hintergrund: beim Überblenden darf die Seite darunter nicht durchscheinen */
private fun androidx.navigation.NavGraphBuilder.page(
    route: String,
    arguments: List<androidx.navigation.NamedNavArgument> = emptyList(),
    content: @Composable (androidx.navigation.NavBackStackEntry) -> Unit,
) = composable(route, arguments = arguments) { entry ->
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content(entry) }
}

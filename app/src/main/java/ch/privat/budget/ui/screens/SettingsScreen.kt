@file:OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import ch.privat.budget.ui.AppIcons
import ch.privat.budget.ui.components.FormAction
import ch.privat.budget.util.Dates
import ch.privat.budget.util.Lang
import ch.privat.budget.util.tr
import ch.privat.budget.ui.components.SubPage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.privat.budget.BuildConfig
import ch.privat.budget.ui.BudgetViewModel
import ch.privat.budget.ui.BudgetViewModel.BackupResult
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** «23. Dez., 14:05», das Jahr nur, wenn es nicht das laufende ist */
private fun stamp(at: Long): String = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).let { Dates.dayMonth(it.toLocalDate()) + ", " + it.format(Lang.date("HH:mm")) }

/** Abschnitte, zu denen Hinweise auf der Übersicht direkt führen (FM-27Q1-017) */
object SettingsPart {
    const val PRICE = "price"
    const val BACKUP = "backup"
    const val AUTO_BACKUP = "auto"
}

@Composable
fun SettingsScreen(vm: BudgetViewModel, startAt: String? = null, onOpenCategories: () -> Unit = {}, onOpenPlan: () -> Unit = {}, onClose: () -> Unit) {
    val lastManual by vm.lastManualBackup.collectAsStateWithLifecycle()
    val result by vm.backupResult.collectAsStateWithLifecycle()
    val settings by vm.settingsMap.collectAsStateWithLifecycle()
    var confirmImport by remember { mutableStateOf(false) }
    val passwordOn by vm.backupPasswordOn.collectAsStateWithLifecycle()
    var setPassword by remember { mutableStateOf(false) }
    var confirmPasswordOff by remember { mutableStateOf(false) }
    var confirmAutoOff by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as androidx.fragment.app.FragmentActivity
    var lockOn by remember { mutableStateOf(ch.privat.budget.ui.AppLock.isEnabled(context)) }
    var lockInfo by remember { mutableStateOf<String?>(null) }
    val state by vm.state.collectAsStateWithLifecycle()
    var adjustBalance by remember { mutableStateOf(false) }
    var editStart by remember { mutableStateOf(false) }
    var editOpening by remember { mutableStateOf(false) }
    var editBtcOpening by remember { mutableStateOf(false) }
    val bitpandaKey by vm.bitpandaKey.collectAsStateWithLifecycle()
    var editKey by remember { mutableStateOf(false) }
    var pickCurrency by remember { mutableStateOf(false) }
    val startCurrency by vm.startCurrency.collectAsStateWithLifecycle()

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportTo(uri)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importFrom(uri)
    }
    val auto by vm.autoBackup.collectAsStateWithLifecycle()
    val autoRunning by vm.autoBackupRunning.collectAsStateWithLifecycle()
    val folderLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.setAutoFolder(uri)
    }

    val scroll = androidx.compose.foundation.rememberScrollState()
    var startY by remember { mutableStateOf<Int?>(null) }
    var arrived by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(startAt == null) }
    // Nur beim Öffnen: danach bleibt die Stelle, wo man war
    androidx.compose.runtime.LaunchedEffect(startY) { startY?.let { if (!arrived) { scroll.scrollTo(it); arrived = true } } }
    @Composable
    fun Part(key: String, title: String) = SectionLabel(title, Modifier.onGloballyPositioned { if (!arrived && key == startAt) startY = it.positionInParent().y.toInt() })

    SubPage(tr("Einstellungen"), onClose, scroll = scroll) {
        SectionLabel(tr("Sicherheit"))
        AppCard {
            val setLock: (Boolean) -> Unit = { want ->
                if (want && !ch.privat.budget.ui.AppLock.available(context)) {
                    lockInfo = tr("Zuerst in den Handy-Einstellungen eine Displaysperre einrichten.")
                } else {
                    ch.privat.budget.ui.AppLock.authenticate(
                        activity,
                        if (want) tr("App-Sperre einschalten") else tr("App-Sperre ausschalten"),
                        onSuccess = { ch.privat.budget.ui.AppLock.setEnabled(context, want); lockOn = want; ch.privat.budget.ui.AppLock.applySecureWindow(activity) },
                    )
                }
            }
            androidx.compose.foundation.layout.Row(
                Modifier.fillMaxWidth().clickable { setLock(!lockOn) }.padding(16.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 16.dp)) {
                    Text(tr("App-Sperre"), style = MaterialTheme.typography.titleMedium)
                    Text(
                        tr("Beim Öffnen und nach 2 Minuten im Hintergrund. Im App-Wechsler sind die Beträge verborgen, Bildschirmfotos gesperrt."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ch.privat.budget.ui.components.AppSwitch(
                    checked = lockOn,
                    onCheckedChange = setLock,
                )
            }
            lockInfo?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp))
            }
        }

        SectionLabel(tr("Darstellung"))
        AppCard {
            val themeMode by vm.themeMode.collectAsStateWithLifecycle()
            Column(Modifier.padding(16.dp)) {
                Text(tr("Hell oder dunkel"), style = MaterialTheme.typography.titleMedium)
                androidx.compose.foundation.layout.Spacer(Modifier.height(12.dp))
                ch.privat.budget.ui.components.FormSegments(listOf("light" to tr("Hell"), "dark" to tr("Dunkel"), "system" to tr("System")), themeMode) { vm.setThemeMode(it) }
                // Sprache (Yannic 24.12.2026); die Namen stehen in ihrer eigenen Sprache
                val context = androidx.compose.ui.platform.LocalContext.current
                Text(tr("Sprache"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 20.dp, bottom = 12.dp))
                ch.privat.budget.ui.components.FormSegments(Lang.languages, Lang.code) { key ->
                    if (Lang.code != key) {
                        vm.setLanguage(key)
                        ch.privat.budget.ui.applyLanguage(context)
                    }
                }
            }
        }

        // Kategorien auch hier, wo man Einstellungen sucht (Audit 2, D3)
        SectionLabel(tr("Planung"))
        AppCard {
            StartRow(tr("Mein Plan"), tr("Lohn, Fixkosten, Bitcoin-Sparplan, Sparziel"), onOpenPlan)
            RowDivider()
            StartRow(tr("Kategorien und Budgets"), tr("Umbenennen, Symbol, Monats- oder Jahresbudget"), onOpenCategories)
            RowDivider()
            StartRow(tr("Kontostand abgleichen"), tr("An den Stand der Bank angleichen")) { adjustBalance = true }
        }

        SectionLabel(tr("Startwerte"))
        AppCard {
            StartRow(tr("Stand vor SpendSense"), tr("Startsaldo und Bitcoin")) { editStart = true }
            // Fremdwährungen sind die Ausnahme, darum nur eine Zeile (Yannic 24.12.2026)
            RowDivider()
            StartRow(tr("Startwährung beim Erfassen"), startCurrency) { pickCurrency = true }
        }

        Part(SettingsPart.PRICE, tr("Bitcoin-Kurs"))
        AppCard {
            StartRow(
                tr("Bitpanda-Schlüssel"),
                bitpandaKey.hint() ?: when {
                    !bitpandaKey.set -> tr("Nicht eingetragen")
                    bitpandaKey.expires != null -> tr("Gültig bis {0}", Dates.dayMonth(bitpandaKey.expires!!))
                    else -> tr("Eingetragen")
                },
            ) { editKey = true }
        }

        SectionLabel(tr("Erinnerungen"))
        AppCard {
            Column(Modifier.padding(16.dp)) {
                Text(tr("Bitcoin-Kauf"), style = MaterialTheme.typography.titleMedium)
                Text(
                    tr("Am gewählten Tag fragt die App, ob du gekauft hast."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val current = settings[ch.privat.budget.data.SettingKeys.BTC_WEEKDAY]?.toIntOrNull()
                // 7 runde Tage in einer Zeile; nochmals tippen schaltet aus
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                ) {
                    listOf(tr("Mo"), tr("Di"), tr("Mi"), tr("Do"), tr("Fr"), tr("Sa"), tr("So")).forEachIndexed { i, label ->
                        val d = i + 1
                        val on = current == d
                        androidx.compose.foundation.layout.Box(
                            Modifier.size(40.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(if (on) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent)
                                .border(1.dp, if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, androidx.compose.foundation.shape.CircleShape)
                                .clickable { vm.setBtcReminder(if (on) null else d) },
                            contentAlignment = androidx.compose.ui.Alignment.Center,
                        ) {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                Text(
                    if (current == null) tr("Keine Erinnerung")
                    else tr("Jeden {0}", listOf(tr("Montag"), tr("Dienstag"), tr("Mittwoch"), tr("Donnerstag"), tr("Freitag"), tr("Samstag"), tr("Sonntag"))[(current - 1).coerceIn(0, 6)]),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        androidx.compose.foundation.layout.Spacer(Modifier.height(12.dp))
        ReminderCard()

        Part(SettingsPart.BACKUP, tr("Datensicherung"))
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    tr("Alle Daten als eine Datei, zum Wiederherstellen nach einem Handywechsel."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    tr("Letzte Sicherung von Hand: {0}", lastManual?.let { stamp(it) } ?: tr("noch nie")),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(
                    onClick = { exportLauncher.launch("SpendSense-Sicherung-${LocalDate.now()}.json") },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) { Text(tr("Daten sichern")) }
                SecondaryButton(
                    onClick = { confirmImport = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) { Text(tr("Sicherung wiederherstellen")) }
                androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                androidx.compose.foundation.layout.Row(
                    Modifier.fillMaxWidth().clickable { if (passwordOn) confirmPasswordOff = true else setPassword = true },
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Mit Passwort schützen"), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            if (passwordOn) tr("Neue Sicherungen sind verschlüsselt. Ältere bleiben, wie sie sind.")
                            else tr("Ohne Passwort lesbar für alle mit Zugriff auf die Datei."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ch.privat.budget.ui.components.AppSwitch(
                        checked = passwordOn,
                        onCheckedChange = { if (it) setPassword = true else confirmPasswordOff = true },
                    )
                }
                if (passwordOn) SecondaryButton(onClick = { setPassword = true }, modifier = Modifier.fillMaxWidth()) { Text(tr("Passwort ändern")) }
            }
        }

        Part(SettingsPart.AUTO_BACKUP, tr("Automatisch sichern"))
        AppCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (auto.folder == null) {
                    Text(
                        tr("Beim Öffnen in einen Ordner, höchstens einmal pro Woche. Die letzten 8 bleiben."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(onClick = { folderLauncher.launch(null) }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr("Ordner wählen")) }
                } else {
                    Text(tr("Ordner: {0}", auto.folderName ?: tr("gewählt")), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        tr("Letzte automatische Sicherung: {0}", auto.lastAuto?.let { stamp(it) } ?: tr("noch keine")),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    auto.error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
                    Column {
                        FormAction(tr("Jetzt sichern"), AppIcons.Download, enabled = !autoRunning) { vm.autoBackupIfDue(force = true) }
                        FormAction(tr("Anderer Ordner"), AppIcons.Refresh) { folderLauncher.launch(null) }
                        FormAction(tr("Ausschalten"), AppIcons.Close) { confirmAutoOff = true }
                    }
                }
                Text(
                    tr("Ein Ordner auf dem Handy hilft nicht, wenn das Handy verloren geht. Ab und zu zusätzlich von Hand sichern."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        SectionLabel(tr("Über die App"))
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tr("SpendSense, Version {0}", BuildConfig.VERSION_NAME), style = MaterialTheme.typography.titleMedium)
                Text(
                    tr("Alle Daten bleiben auf diesem Handy. Internet nur für den Bitcoin-Kurs (Bitpanda, Ersatz CoinGecko und Kraken) und die Wechselkurse (Europäische Zentralbank). Gesendet wird höchstens dein Bitpanda-Schlüssel, und nur an Bitpanda."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    tr("Schrift: Inter, SIL Open Font License 1.1, © The Inter Project Authors."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (adjustBalance) BalanceAdjustDialog(state.balance, state.account?.openingBalance ?: 0, onDismiss = { adjustBalance = false }, onSaveOpening = vm::setOpeningBalance, onBook = { vm.bookDifference(it) })
    if (editStart) StartValuesSheet(
        state,
        onOpening = { editStart = false; editOpening = true },
        onBtc = { editStart = false; editBtcOpening = true },
    ) { editStart = false }
    if (editOpening) OpeningBalanceDialog(state.account?.openingBalance ?: 0, onDismiss = { editOpening = false }, onSave = vm::setOpeningBalance)
    if (editBtcOpening) BtcOpeningDialog(
        current = state.btcOpening,
        onDismiss = { editBtcOpening = false },
        onSave = vm::saveBtcOpening,
    )
    if (pickCurrency) CurrencySheet(startCurrency, tr("Startwährung beim Erfassen"), onPick = vm::setStartCurrency) { pickCurrency = false }
    if (editKey) BitpandaKeyDialog(bitpandaKey.set, onCheck = vm::checkBitpandaKey, onRemove = vm::removeBitpandaKey, onDismiss = { editKey = false })
    if (confirmImport) ch.privat.budget.ui.components.AskSheet(
        title = tr("Sicherung wiederherstellen?"),
        text = tr("Alle Daten in der App werden durch die Sicherung ersetzt. Das lässt sich nicht rückgängig machen."),
        onDismiss = { confirmImport = false }, other = tr("Abbrechen"),
        main = tr("Datei auswählen"),
        onMain = { confirmImport = false; importLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain", "*/*")) },
    )

    if (setPassword) SetBackupPasswordDialog(change = passwordOn, onSet = { vm.setBackupPassword(it); setPassword = false }, onCancel = { setPassword = false })
    if (confirmPasswordOff) ch.privat.budget.ui.components.AskSheet(
        title = tr("Passwortschutz ausschalten?"),
        text = tr("Neue Sicherungen sind unverschlüsselt. Ältere brauchen weiterhin das alte Passwort."),
        onDismiss = { confirmPasswordOff = false }, other = tr("Abbrechen"),
        main = tr("Ausschalten"), onMain = { vm.setBackupPassword(null); confirmPasswordOff = false },
    )

    if (confirmAutoOff) ch.privat.budget.ui.components.AskSheet(
        title = tr("Automatische Sicherung ausschalten?"),
        text = tr("Die App legt dann keine neuen Sicherungen mehr an. Die vorhandenen Dateien bleiben im Ordner."),
        onDismiss = { confirmAutoOff = false }, other = tr("Abbrechen"),
        main = tr("Ausschalten"), onMain = { vm.setAutoFolder(null); confirmAutoOff = false },
    )

    val r0 = result
    if (r0 is BackupResult.NeedsPassword) {
        ImportPasswordDialog(r0.wrong, onSubmit = { vm.importWithPassword(r0.text, it) }, onCancel = vm::clearBackupResult)
    } else result?.let { r ->
        ch.privat.budget.ui.components.AskSheet(
            title = when (r) {
                is BackupResult.Exported -> tr("Gesichert")
                is BackupResult.Imported -> tr("Wiederhergestellt")
                is BackupResult.Failed -> tr("Hat nicht geklappt")
                is BackupResult.NeedsPassword -> ""
            },
            onDismiss = vm::clearBackupResult, main = tr("Fertig"), onMain = vm::clearBackupResult,
            text = when (r) {
                is BackupResult.Exported -> null
                is BackupResult.Imported -> importedText(r.summary)
                is BackupResult.Failed -> r.message
                is BackupResult.NeedsPassword -> null
            },
        )
    }
}


/** Stand vor der ersten Buchung: wird einmal eingetragen und selten gebraucht, darum beides hinter einer Zeile */
@Composable
internal fun StartValuesSheet(state: ch.privat.budget.ui.UiState, onOpening: () -> Unit, onBtc: () -> Unit, onDismiss: () -> Unit) {
    ch.privat.budget.ui.components.InputSheet(
        onDismissRequest = onDismiss,
        title = { Text(tr("Stand vor SpendSense")) },
        text = {
            Column(Modifier.clip(CardShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                StartRow(tr("Startsaldo Lohnkonto"), ch.privat.budget.ui.money(state.account?.openingBalance ?: 0), onOpening)
                RowDivider()
                StartRow(
                    "Bitcoin",
                    state.btcOpening?.let { if (ch.privat.budget.ui.LocalHideAmounts.current) "•••• BTC" else ch.privat.budget.util.Btc.format(it.sats) } ?: tr("Noch nicht eingetragen"),
                    onBtc,
                )
            }
        },
        confirmButton = { ch.privat.budget.ui.components.FormConfirm(onClick = onDismiss) { Text(tr("Schliessen")) } },
    )
}

@Composable
private fun StartRow(title: String, subtitle: String, onClick: () -> Unit) {
    androidx.compose.foundation.layout.Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        androidx.compose.material3.Icon(
            ch.privat.budget.ui.AppIcons.Chevron, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp),
        )
    }
}


/**
 * Mitteilungen bei geschlossener App (Audit 3, Entscheid 2): Lohntag, Bitcoin-Kauftag, Fixkosten am Zahltag,
 * Monatsrückblick. Ohne Beträge, jede Art einzeln abschaltbar. Gerätebezogen, nicht in der Datensicherung.
 */
@Composable
private fun ReminderCard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val feedback = ch.privat.budget.ui.components.rememberFeedback()
    var prefs by remember { mutableStateOf(ch.privat.budget.notify.ReminderSettings.load(context)) }
    var denied by remember { mutableStateOf(false) }
    fun reload() { prefs = ch.privat.budget.notify.ReminderSettings.load(context) }
    // Eingeschaltet, aber in Android gesperrt: gleicher Hinweis wie nach einer Ablehnung (FM-27Q1-166). Beim Zurückkommen neu prüfen
    var systemOff by remember { mutableStateOf(false) }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
        systemOff = !androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
    val blocked = prefs.enabled && systemOff
    val permission = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { granted ->
        denied = !granted
        ch.privat.budget.notify.ReminderSettings.setEnabled(context, granted)
        reload()
    }
    fun turnOn() {
        val needsAsk = android.os.Build.VERSION.SDK_INT >= 33 &&
            androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        if (needsAsk) permission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        else { ch.privat.budget.notify.ReminderSettings.setEnabled(context, true); reload() }
    }
    AppCard {
        Column(Modifier.padding(vertical = 8.dp)) {
            ReminderSwitch(tr("Mitteilungen"), prefs.enabled, bold = true) { on ->
                feedback.toggle(on)
                if (on) turnOn() else { ch.privat.budget.notify.ReminderSettings.setEnabled(context, false); reload() }
            }
            if ((denied && !prefs.enabled) || blocked) {
                Text(
                    tr("In den Android-Einstellungen erlauben"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                TextButton(
                    onClick = {
                        context.startActivity(
                            android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName),
                        )
                    },
                    modifier = Modifier.padding(horizontal = 4.dp),
                ) { Text(tr("Einstellungen öffnen")) }
            }
            if (prefs.enabled) {
                listOf(
                    ch.privat.budget.notify.ReminderKind.SALARY to tr("Lohn eingegangen?"),
                    ch.privat.budget.notify.ReminderKind.BTC to tr("Bitcoin-Kauftag"),
                    ch.privat.budget.notify.ReminderKind.FIXED to tr("Fixkosten am Zahltag"),
                    ch.privat.budget.notify.ReminderKind.REVIEW to tr("Monatsrückblick"),
                ).forEach { (kind, label) ->
                    ReminderSwitch(label, kind in prefs.kinds) { on ->
                        feedback.toggle(on)
                        ch.privat.budget.notify.ReminderSettings.setKind(context, kind, on)
                        reload()
                    }
                }
                // Uhrzeit: einfache Wahl in Stundenschritten
                var hourMenu by remember { mutableStateOf(false) }
                androidx.compose.foundation.layout.Box {
                    Row(
                        Modifier.fillMaxWidth().clickable { hourMenu = true }.heightIn(min = 48.dp).padding(horizontal = 16.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Text(tr("Uhrzeit"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text("%02d:00".format(prefs.hour), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    androidx.compose.material3.DropdownMenu(expanded = hourMenu, onDismissRequest = { hourMenu = false }) {
                        listOf(7, 8, 12, 17, 18, 19, 20, 21).forEach { h ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text("%02d:00".format(h)) },
                                onClick = { hourMenu = false; ch.privat.budget.notify.ReminderSettings.setHour(context, h); reload() },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderSwitch(label: String, checked: Boolean, bold: Boolean = false, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.heightIn(min = 48.dp).padding(horizontal = 16.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        ch.privat.budget.ui.components.AppSwitch(checked = checked, onCheckedChange = onChange)
    }
}

/** Meldung nach dem Einlesen; Weggelassenes nie verschweigen */
internal fun importedText(s: ch.privat.budget.data.Backup.Summary): String =
    // Jede Art auf einer eigenen Zeile, mit Einzahl (FM-27Q1-146, 211)
    (listOf(if (s.bookings == 1) tr("1 Buchung") else tr("{0} Buchungen", s.bookings)) + listOfNotNull(
        s.btc.takeIf { it > 0 }?.let { if (it == 1) tr("1 Bitcoin-Eintrag") else tr("{0} Bitcoin-Einträge", it) },
        s.fixedCosts.takeIf { it > 0 }?.let { if (it == 1) tr("1 Fixkost") else tr("{0} Fixkosten", it) },
        s.goals.takeIf { it > 0 }?.let { if (it == 1) tr("1 Sparziel") else tr("{0} Sparziele", it) },
        s.transfers.takeIf { it > 0 }?.let { if (it == 1) tr("1 Übertrag") else tr("{0} Überträge", it) },
        s.skipped.takeIf { it > 0 }?.let { tr("Ungültige Einträge weggelassen: {0}", it) },
    )).joinToString("\n")

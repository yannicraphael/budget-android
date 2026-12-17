@file:OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package ch.privat.budget.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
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
import java.time.format.DateTimeFormatter

private val stamp = DateTimeFormatter.ofPattern("d.M.yyyy, HH:mm")

@Composable
fun SettingsScreen(vm: BudgetViewModel, onOpenCategories: () -> Unit = {}, onClose: () -> Unit) {
    val lastManual by vm.lastManualBackup.collectAsStateWithLifecycle()
    val result by vm.backupResult.collectAsStateWithLifecycle()
    val settings by vm.settingsMap.collectAsStateWithLifecycle()
    var confirmImport by remember { mutableStateOf(false) }
    val passwordOn by vm.backupPasswordOn.collectAsStateWithLifecycle()
    var setPassword by remember { mutableStateOf(false) }
    var confirmPasswordOff by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as androidx.fragment.app.FragmentActivity
    var lockOn by remember { mutableStateOf(ch.privat.budget.ui.AppLock.isEnabled(context)) }
    var lockInfo by remember { mutableStateOf<String?>(null) }
    val state by vm.state.collectAsStateWithLifecycle()
    var adjustBalance by remember { mutableStateOf(false) }
    var editOpening by remember { mutableStateOf(false) }
    var editBtcOpening by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportTo(uri)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importFrom(uri)
    }
    val auto by vm.autoBackup.collectAsStateWithLifecycle()
    val folderLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.setAutoFolder(uri)
    }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = { Text("Einstellungen") }, onBack = onClose)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            SectionLabel("Sicherheit")
            AppCard {
                androidx.compose.foundation.layout.Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("App-Sperre", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Beim Öffnen und nach 2 Minuten im Hintergrund mit Fingerabdruck oder Displaysperre entsperren. Im App-Wechsler sind deine Beträge dann verborgen, Bildschirmfotos der App sind nicht möglich.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    androidx.compose.material3.Switch(
                        checked = lockOn,
                        onCheckedChange = { want ->
                            if (want && !ch.privat.budget.ui.AppLock.available(context)) {
                                lockInfo = "Richte zuerst in den Handy-Einstellungen eine Displaysperre (PIN, Muster oder Fingerabdruck) ein."
                            } else {
                                ch.privat.budget.ui.AppLock.authenticate(
                                    activity,
                                    if (want) "App-Sperre einschalten" else "App-Sperre ausschalten",
                                    onSuccess = { ch.privat.budget.ui.AppLock.setEnabled(context, want); lockOn = want; ch.privat.budget.ui.AppLock.applySecureWindow(activity) },
                                )
                            }
                        },
                    )
                }
                lockInfo?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp))
                }
            }

            SectionLabel("Darstellung")
            AppCard {
                val themeMode by vm.themeMode.collectAsStateWithLifecycle()
                Column(Modifier.padding(16.dp)) {
                    Text("Hell oder dunkel", style = MaterialTheme.typography.titleMedium)
                    androidx.compose.foundation.layout.Spacer(Modifier.height(12.dp))
                    androidx.compose.material3.SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        listOf("light" to "Hell", "dark" to "Dunkel", "system" to "System").forEachIndexed { i, (key, label) ->
                            SegmentedButton(
                                selected = themeMode == key,
                                onClick = { vm.setThemeMode(key) },
                                shape = androidx.compose.material3.SegmentedButtonDefaults.itemShape(index = i, count = 3),
                                colors = androidx.compose.material3.SegmentedButtonDefaults.colors(activeContainerColor = MaterialTheme.colorScheme.secondaryContainer),
                            ) { Text(label) }
                        }
                    }
                }
            }

            // Kategorien auch hier, wo man Einstellungen sucht (Audit 2, D3)
            SectionLabel("Kategorien")
            AppCard {
                StartRow("Kategorien und Budgets", "Umbenennen, Symbol, Monats- oder Jahresbudget", onOpenCategories)
            }

            SectionLabel("Startwerte")
            AppCard {
                StartRow("Kontostand abgleichen", "Wenn SpendSense nicht mehr mit deiner Bank übereinstimmt") { adjustBalance = true }
                RowDivider()
                StartRow(
                    "Startsaldo Lohnkonto",
                    "Vor SpendSense: " + ch.privat.budget.util.Money.format(state.account?.openingBalance ?: 0),
                ) { editOpening = true }
                RowDivider()
                StartRow(
                    "Bitcoin von vor SpendSense",
                    state.btcOpening?.let { ch.privat.budget.util.Btc.format(it.sats) } ?: "Noch nicht eingetragen",
                ) { editBtcOpening = true }
            }

            SectionLabel("Erinnerungen")
            AppCard {
                Column(Modifier.padding(16.dp)) {
                    Text("Bitcoin-Kauf", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "An diesem Wochentag fragt die App beim Öffnen, ob du gekauft hast. Lohn und Fixkosten stellst du unter Vermögen → Mein Plan ein.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val current = settings[ch.privat.budget.data.SettingKeys.BTC_WEEKDAY]?.toIntOrNull()
                    // 7 runde Tage in einer Zeile; nochmals tippen schaltet aus
                    androidx.compose.foundation.layout.Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    ) {
                        listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So").forEachIndexed { i, label ->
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
                        if (current == null) "Aus. Tippe auf einen Tag, um die Erinnerung einzuschalten."
                        else "Nochmals auf den Tag tippen schaltet die Erinnerung aus.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            ReminderCard()

            SectionLabel("Datensicherung")
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Speichere alle deine Daten regelmässig als Datei, z. B. in Downloads oder Google Drive. " +
                            "Bei einem Handywechsel oder Problem kannst du sie damit wiederherstellen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "Letzte Sicherung von Hand: " + (lastManual?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).format(stamp) } ?: "noch nie"),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(
                        onClick = { exportLauncher.launch("SpendSense-Sicherung-${LocalDate.now()}.json") },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) { Text("Daten sichern") }
                    OutlinedButton(
                        onClick = { confirmImport = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) { Text("Sicherung wiederherstellen") }
                    androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    androidx.compose.foundation.layout.Row(
                        Modifier.fillMaxWidth().clickable { if (passwordOn) confirmPasswordOff = true else setPassword = true },
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Mit Passwort schützen", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                if (passwordOn) "Alle Sicherungen werden verschlüsselt. Beim Wiederherstellen fragt die App nach dem Passwort."
                                else "Sonst kann jeder mit Zugriff auf die Datei deine Zahlen lesen, z. B. in Google Drive.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        androidx.compose.material3.Switch(
                            checked = passwordOn,
                            onCheckedChange = { if (it) setPassword = true else confirmPasswordOff = true },
                        )
                    }
                    if (passwordOn) TextButton(onClick = { setPassword = true }) { Text("Passwort ändern") }
                }
            }

            SectionLabel("Automatisch sichern")
            AppCard {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (auto.folder == null) {
                        Text(
                            "Wähle einmal einen Ordner. Danach sichert die App beim Öffnen selbst, höchstens einmal pro Woche, " +
                                "und behält die letzten 8 Sicherungen. Es läuft nichts im Hintergrund.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = { folderLauncher.launch(null) }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Ordner wählen") }
                    } else {
                        Text("Ordner: " + (auto.folderName ?: "gewählt"), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Letzte automatische Sicherung: " + (auto.lastAuto?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).format(stamp) } ?: "noch keine"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        auto.error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
                        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { vm.autoBackupIfDue(force = true) }) { Text("Jetzt sichern") }
                            TextButton(onClick = { folderLauncher.launch(null) }) { Text("Anderer Ordner") }
                            TextButton(onClick = { vm.setAutoFolder(null) }) { Text("Ausschalten", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                    }
                    Text(
                        "Tipp: Ein Ordner nur auf dem Handy schützt vor Fehlern in der App, aber nicht vor Verlust des Handys. " +
                            "Sichere darum ab und zu zusätzlich von Hand, z. B. in Google Drive.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Startwerte (Yannics Wunsch): nicht mehr auf der Übersicht, selten gebraucht
            SectionLabel("Über die App")
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("SpendSense, Version ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Alle Daten bleiben nur auf diesem Handy. Die App verbindet sich nur mit dem Internet, um den Bitcoin-Kurs abzufragen (Bitpanda, Ersatz CoinGecko und Kraken), und sendet dabei keine Daten von dir.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "Schrift: Inter, SIL Open Font License 1.1, © The Inter Project Authors.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (adjustBalance) BalanceAdjustDialog(state.balance, state.account?.openingBalance ?: 0, onDismiss = { adjustBalance = false }, onSaveOpening = vm::setOpeningBalance, btcAppRest = state.btcAppRest)
    if (editOpening) OpeningBalanceDialog(state.account?.openingBalance ?: 0, onDismiss = { editOpening = false }, onSave = vm::setOpeningBalance)
    if (editBtcOpening) BtcOpeningDialog(
        current = state.btcOpening,
        priceRappenPerBtc = state.price.price?.rappenPerBtc,
        onDismiss = { editBtcOpening = false },
        onSave = vm::saveBtcOpening,
    )
    if (confirmImport) {
        AlertDialog(
            onDismissRequest = { confirmImport = false },
            title = { Text("Sicherung wiederherstellen?") },
            text = { Text("Alle Daten, die jetzt in der App sind, werden durch den Inhalt der Sicherung ersetzt. Das kann nicht rückgängig gemacht werden. Tipp: Sichere vorher die aktuellen Daten.") },
            confirmButton = {
                TextButton(
                    onClick = { confirmImport = false; importLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain", "*/*")) },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text("Datei auswählen") }
            },
            dismissButton = { TextButton(onClick = { confirmImport = false }) { Text("Abbrechen") } },
        )
    }

    if (setPassword) SetBackupPasswordDialog(onSet = { vm.setBackupPassword(it); setPassword = false }, onCancel = { setPassword = false })
    if (confirmPasswordOff) AlertDialog(
        onDismissRequest = { confirmPasswordOff = false },
        title = { Text("Passwort-Schutz ausschalten?") },
        text = { Text("Neue Sicherungen sind dann wieder ohne Passwort lesbar. Bisherige Sicherungen mit Passwort brauchen beim Wiederherstellen weiterhin das alte Passwort.") },
        confirmButton = { TextButton(onClick = { vm.setBackupPassword(null); confirmPasswordOff = false }) { Text("Ausschalten") } },
        dismissButton = { TextButton(onClick = { confirmPasswordOff = false }) { Text("Abbrechen") } },
    )

    val r0 = result
    if (r0 is BackupResult.NeedsPassword) {
        ImportPasswordDialog(r0.wrong, onSubmit = { vm.importWithPassword(r0.text, it) }, onCancel = vm::clearBackupResult)
    } else result?.let { r ->
        AlertDialog(
            onDismissRequest = vm::clearBackupResult,
            confirmButton = { TextButton(onClick = vm::clearBackupResult) { Text("OK") } },
            title = {
                Text(
                    when (r) {
                        is BackupResult.Exported -> "Gesichert"
                        is BackupResult.Imported -> "Wiederhergestellt"
                        is BackupResult.Failed -> "Hat nicht geklappt"
                        is BackupResult.NeedsPassword -> ""
                    }
                )
            },
            text = {
                Text(
                    when (r) {
                        is BackupResult.Exported -> "Deine Daten wurden als Datei gespeichert."
                        is BackupResult.Imported -> "${r.summary.bookings} Buchungen und ${r.summary.btc} Bitcoin-Einträge wurden eingelesen."
                        is BackupResult.Failed -> r.message
                        is BackupResult.NeedsPassword -> ""
                    }
                )
            },
        )
    }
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
            ReminderSwitch("Mitteilungen", prefs.enabled, bold = true) { on ->
                feedback.toggle(on)
                if (on) turnOn() else { ch.privat.budget.notify.ReminderSettings.setEnabled(context, false); reload() }
            }
            if (denied && !prefs.enabled) {
                Text(
                    "In den Android-Einstellungen erlauben",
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
                ) { Text("Einstellungen öffnen") }
            }
            if (prefs.enabled) {
                listOf(
                    ch.privat.budget.notify.ReminderKind.SALARY to "Lohn eingegangen?",
                    ch.privat.budget.notify.ReminderKind.BTC to "Bitcoin-Kauftag",
                    ch.privat.budget.notify.ReminderKind.FIXED to "Fixkosten am Zahltag",
                    ch.privat.budget.notify.ReminderKind.REVIEW to "Monatsrückblick",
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
                        Text("Uhrzeit", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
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
        androidx.compose.material3.Switch(checked = checked, onCheckedChange = onChange)
    }
}

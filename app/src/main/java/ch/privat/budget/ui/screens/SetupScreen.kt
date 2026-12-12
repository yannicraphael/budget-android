package ch.privat.budget.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.privat.budget.ui.BudgetViewModel
import ch.privat.budget.util.Btc
import ch.privat.budget.util.Money

private const val STEPS = 5

/**
 * Ersteinrichtung beim ersten Start (B5): Sicherung wiederherstellen oder neu beginnen,
 * dann Kontostand, Lohn, Bitcoin und automatische Sicherung. Jeder Schritt lässt sich überspringen.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(vm: BudgetViewModel, onDone: () -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var balance by rememberSaveable { mutableStateOf("") }
    var salary by rememberSaveable { mutableStateOf("") }
    var salaryDay by rememberSaveable { mutableStateOf("") }
    var thirteenth by rememberSaveable { mutableStateOf(false) }
    var btcAmount by rememberSaveable { mutableStateOf("") }
    var btcInvested by rememberSaveable { mutableStateOf("") }
    var btcDay by rememberSaveable { mutableStateOf<Int?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val auto by vm.autoBackup.collectAsStateWithLifecycle()

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) { vm.importFrom(uri); onDone() }
    }
    val folderLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.setAutoFolder(uri)
    }

    fun next() { error = null; if (step < STEPS - 1) step++ else onDone() }

    /** Prüft und speichert den aktuellen Schritt. false = Eingabe ungültig. */
    fun saveStep(): Boolean {
        when (step) {
            1 -> if (balance.isNotBlank()) {
                val v = Money.parse(balance) ?: return false.also { error = "Bitte einen gültigen Betrag eingeben, z. B. 2500.00" }
                vm.setOpeningBalance(v)
            }
            2 -> if (salary.isNotBlank() || salaryDay.isNotBlank()) {
                val v = if (salary.isBlank()) 0L else Money.parse(salary) ?: return false.also { error = "Bitte einen gültigen Betrag eingeben, z. B. 5200.00" }
                val d = salaryDay.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
                if (salaryDay.isNotBlank() && (d == null || d !in 1..31)) return false.also { error = "Bitte einen Tag zwischen 1 und 31 eingeben" }
                vm.setSalary(v, thirteenth, d)
            }
            3 -> {
                if (btcAmount.isNotBlank()) {
                    val sats = Btc.parse(btcAmount) ?: return false.also { error = "Bitte die Menge so eingeben: 0.05" }
                    val chf = if (btcInvested.isBlank()) 0L else Money.parse(btcInvested) ?: return false.also { error = "Bitte einen gültigen Betrag eingeben" }
                    vm.saveBtcOpening(sats, chf)
                }
                btcDay?.let { vm.setBtcReminder(it) }
            }
        }
        return true
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().padding(horizontal = 24.dp),
        ) {
            // Fortschritt als Punkte
            Row(Modifier.padding(top = 24.dp, bottom = 24.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(STEPS) { i ->
                    Box(
                        Modifier.size(if (i == step) 10.dp else 8.dp).background(
                            if (i <= step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            CircleShape,
                        )
                    )
                }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when (step) {
                    0 -> {
                        Box(Modifier.size(64.dp).background(MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.RoundedCornerShape(16.dp))) {
                            BrandMark(Modifier.fillMaxSize())
                        }
                        Title("Willkommen bei SpendSense")
                        Body("In wenigen Schritten richtest du die App ein. Jeden Schritt kannst du überspringen und später ändern. Deine Daten bleiben nur auf diesem Handy.")
                        Body("Hast du SpendSense schon auf einem anderen Handy benutzt? Dann stelle deine Sicherung wieder her.")
                    }
                    1 -> {
                        Title("Dein Lohnkonto")
                        Body("Wie viel ist jetzt auf deinem Lohnkonto? Schau im E-Banking nach.")
                        MoneyField(balance, "Aktueller Kontostand in CHF") { balance = it }
                    }
                    2 -> {
                        Title("Dein Lohn")
                        Body("Für die Sparprojektion. Schwankt dein Lohn, trag den ungefähren Durchschnitt ein.")
                        MoneyField(salary, "Monatslohn netto in CHF") { salary = it }
                        OutlinedTextField(
                            value = salaryDay, onValueChange = { salaryDay = it.filter(Char::isDigit).take(2) },
                            label = { Text("Lohntag im Monat, z. B. 22 (freiwillig)") },
                            supportingText = { Text("An diesem Tag erinnert dich die App. Fällt er aufs Wochenende, am Freitag davor.") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("13. Monatslohn im Dezember", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                            Switch(checked = thirteenth, onCheckedChange = { thirteenth = it })
                        }
                    }
                    3 -> {
                        Title("Bitcoin")
                        Body("Hast du schon Bitcoin? Trag deinen heutigen Bestand ein. Er wird nicht vom Lohnkonto abgezogen. Kein Bitcoin? Einfach überspringen.")
                        OutlinedTextField(
                            value = btcAmount, onValueChange = { btcAmount = it },
                            label = { Text("Bestand in BTC, z. B. 0.05") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                        )
                        MoneyField(btcInvested, "Dafür bezahlt in CHF (freiwillig)") { btcInvested = it }
                        Text("An welchem Tag kaufst du jeweils?", style = MaterialTheme.typography.bodyLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (listOf<Int?>(null) + (1..7)).forEach { d ->
                                FilterChip(
                                    selected = btcDay == d, onClick = { btcDay = d },
                                    label = { Text(if (d == null) "Keine Erinnerung" else listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")[d - 1]) },
                                )
                            }
                        }
                    }
                    else -> {
                        Title("Automatisch sichern")
                        Body("Wähle einen Ordner. Danach sichert die App beim Öffnen selbst, höchstens einmal pro Woche. So geht bei einem Fehler nichts verloren.")
                        if (auto.folder != null) Text("Ordner: " + (auto.folderName ?: "gewählt"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        OutlinedButton(onClick = { folderLauncher.launch(null) }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Text(if (auto.folder == null) "Ordner wählen" else "Anderen Ordner wählen")
                        }
                        Body("Fixkosten wie Miete oder Krankenkasse erfasst du danach unter Sparen → In 5 Jahren.")
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
            // Knöpfe unten
            Column(Modifier.padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (step == 0) {
                    Button(onClick = { next() }, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Neu beginnen") }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain", "*/*")) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) { Text("Sicherung wiederherstellen") }
                } else {
                    Button(onClick = { if (saveStep()) next() }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                        Text(if (step == STEPS - 1) "Fertig" else "Weiter")
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = { error = null; step-- }) { Text("Zurück") }
                        if (step < STEPS - 1) TextButton(onClick = { next() }) { Text("Überspringen", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        else Spacer(Modifier.width(1.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun Title(text: String) = Text(text, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)

@Composable
private fun Body(text: String) = Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun MoneyField(value: String, label: String, onChange: (String) -> Unit) = OutlinedTextField(
    value = value, onValueChange = onChange, label = { Text(label) },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    singleLine = true, modifier = Modifier.fillMaxWidth(),
)

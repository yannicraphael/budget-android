package ch.privat.budget.ui.screens

import ch.privat.budget.util.tr
import ch.privat.budget.ui.theme.SheetTopShape
import ch.privat.budget.ui.theme.Brand
import ch.privat.budget.ui.components.FormField
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.offset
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
        if (uri != null) vm.importFrom(uri)
    }
    val folderLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.setAutoFolder(uri)
    }

    fun next() { error = null; if (step < STEPS - 1) step++ else onDone() }

    /** Prüft und speichert den aktuellen Schritt. false = Eingabe ungültig. */
    fun saveStep(): Boolean {
        when (step) {
            1 -> if (balance.isNotBlank()) {
                val v = Money.parse(balance) ?: return false.also { error = tr("Ungültiger Betrag") }
                vm.initOpeningBalance(v)
            }
            2 -> if (salary.isNotBlank() || salaryDay.isNotBlank()) {
                val v = if (salary.isBlank()) 0L else Money.parse(salary)?.takeIf { it >= 0 } ?: return false.also { error = tr("Ungültiger Betrag") }
                val d = salaryDay.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
                if (salaryDay.isNotBlank() && (d == null || d !in 1..31)) return false.also { error = tr("Tag von 1 bis 31") }
                vm.setSalary(v, thirteenth, d)
            }
            3 -> {
                if (btcAmount.isNotBlank()) {
                    val sats = Btc.parse(btcAmount) ?: return false.also { error = tr("Bitte die Menge so eingeben: 0.05") }
                    val chf = if (btcInvested.isBlank()) 0L else Money.parse(btcInvested)?.takeIf { it >= 0 } ?: return false.also { error = tr("Ungültiger Betrag") }
                    vm.saveBtcOpening(sats, chf)
                }
                btcDay?.let { vm.setBtcReminder(it) }
            }
        }
        return true
    }

    val colors = Brand.colors
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).navigationBarsPadding().imePadding()) {
        // Nachtblauer Kopf mit Fortschritt und Titel wie auf allen Seiten
        Column(Modifier.fillMaxWidth().background(colors.header).statusBarsPadding().padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 24.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(STEPS) { i ->
                    Box(Modifier.size(if (i == step) 10.dp else 8.dp).background(if (i <= step) colors.onHeader else colors.headerLine, CircleShape))
                }
            }
            if (step == 0) BrandMark(Modifier.padding(top = 20.dp).offset(x = (-17).dp).size(64.dp)) // das Symbol hat rundum Luft: bündig mit dem Titel
            Text(
                when (step) {
                    0 -> tr("Willkommen bei SpendSense")
                    1 -> tr("Dein Lohnkonto")
                    2 -> tr("Dein Lohn")
                    3 -> "Bitcoin"
                    else -> tr("Automatisch sichern")
                },
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold, color = colors.onHeader, modifier = Modifier.padding(top = 20.dp),
            )
        }
        Box(Modifier.weight(1f).fillMaxWidth().background(colors.header)) {
            Column(
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background, SheetTopShape).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (step) {
                    0 -> {
                        Body(tr("Ein paar Angaben, alle überspringbar. Die Daten bleiben auf diesem Handy."))
                        Body(tr("Schon eine Sicherung von einem anderen Handy? Hier wiederherstellen."))
                    }
                    1 -> {
                        Body(tr("Stand heute laut E-Banking."))
                        MoneyField(balance, tr("Aktueller Kontostand in CHF"), error) { balance = it; error = null }
                    }
                    2 -> {
                        Body(tr("Netto. Schwankt er, den ungefähren Durchschnitt."))
                        MoneyField(salary, tr("Monatslohn netto in CHF"), error.takeIf { it != tr("Tag von 1 bis 31") }) { salary = it; error = null }
                        FormField(
                            value = salaryDay, onValueChange = { salaryDay = it.filter(Char::isDigit).take(2); error = null },
                            label = { Text(tr("Lohntag im Monat (freiwillig)")) },
                            // Fehler direkt am Feld (UM-27Q1-063); wozu der Tag dient (UM-27Q1-079)
                            isError = error == tr("Tag von 1 bis 31"),
                            supportingText = { Text(error.takeIf { it == tr("Tag von 1 bis 31") } ?: tr("Nötig für «Frei bis zum Lohn». Am Wochenende: Freitag davor.")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                        )
                        ch.privat.budget.ui.components.FormSwitch(tr("13. Monatslohn im Dezember"), thirteenth) { thirteenth = it }
                    }
                    3 -> {
                        Body(tr("Bestand heute. Wird nicht vom Lohnkonto abgezogen."))
                        FormField(
                            value = btcAmount, onValueChange = { btcAmount = it },
                            label = { Text(tr("Bestand in BTC, z. B. 0.05")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                        )
                        MoneyField(btcInvested, tr("Dafür bezahlt in CHF (freiwillig)")) { btcInvested = it }
                        Text(tr("An welchem Tag kaufst du jeweils?"), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (listOf<Int?>(null) + (1..7)).forEach { d ->
                                ch.privat.budget.ui.components.AppChip(selected = btcDay == d, onClick = { btcDay = d }) {
                                    Text(if (d == null) tr("Keine Erinnerung") else listOf(tr("Mo"), tr("Di"), tr("Mi"), tr("Do"), tr("Fr"), tr("Sa"), tr("So"))[d - 1])
                                }
                            }
                        }
                    }
                    else -> {
                        Body(tr("Die App sichert beim Öffnen in diesen Ordner, höchstens einmal pro Woche."))
                        if (auto.folder != null) Text(tr("Ordner: {0}", auto.folderName ?: tr("gewählt")), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                        SecondaryButton(onClick = { folderLauncher.launch(null) }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Text(if (auto.folder == null) tr("Ordner wählen") else tr("Anderen Ordner wählen"))
                        }
                        Body(tr("Fixkosten trägst du später unter Vermögen in Mein Plan ein."))
                    }
                }
                // Ersteinrichtung mit Konto und Lohn zeigt den Fehler am Feld
                if (step == 3) error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        }
        // Knöpfe unten
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (step == 0) {
                Button(onClick = { next() }, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text(tr("Neu beginnen")) }
                SecondaryButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain", "*/*")) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) { Text(tr("Sicherung wiederherstellen")) }
            } else {
                Button(onClick = { if (saveStep()) next() }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text(if (step == STEPS - 1) tr("Fertig") else tr("Weiter"))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { error = null; step-- }) { Text(tr("Zurück")) }
                    if (step < STEPS - 1) TextButton(onClick = { next() }) { Text(tr("Überspringen"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    else Spacer(Modifier.width(1.dp))
                }
            }
        }
    }
}

@Composable
private fun Body(text: String) = Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun MoneyField(value: String, label: String, error: String? = null, onChange: (String) -> Unit) = FormField(
    value = value, onValueChange = onChange, label = { Text(label) },
    isError = error != null, supportingText = error?.let { { Text(it) } },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    singleLine = true, modifier = Modifier.fillMaxWidth(),
)

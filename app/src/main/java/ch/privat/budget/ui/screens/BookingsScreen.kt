package ch.privat.budget.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun BookingsScreen() {
    Column(Modifier.fillMaxSize()) {
        ScreenTitle("Buchungen")
        EmptyState(
            title = "Noch keine Buchungen",
            text = "Hier erscheinen bald deine Einnahmen und Ausgaben.",
        )
    }
}

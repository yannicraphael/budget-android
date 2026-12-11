package ch.privat.budget.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun SavingsScreen() {
    Column(Modifier.fillMaxSize()) {
        ScreenTitle("Sparen")
        EmptyState(
            title = "Dein Spar-Überblick",
            text = "Hier siehst du bald, wie viel du jeden Monat sparst, deine Budgets und Diagramme.",
        )
    }
}

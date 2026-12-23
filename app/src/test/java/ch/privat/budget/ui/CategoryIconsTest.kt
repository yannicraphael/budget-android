package ch.privat.budget.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class CategoryIconsTest {
    @Test fun schluesselSindEindeutigUndAlteBleiben() {
        assertEquals(CategoryIcons.all.size, CategoryIcons.all.map { it.key }.toSet().size)
        // Gespeicherte Schlüssel dürfen nie verschwinden
        listOf(
            "house", "basket", "cutlery", "car", "train", "fuel", "health", "shield", "phone", "wifi", "ticket", "dumbbell",
            "shirt", "suitcase", "gift", "tax", "people", "energy", "wrench", "paw", "book", "coffee", "wine", "donate",
            "percent", "piggy", "wallet", "sparkles", "refund", "coins", "bitcoin", "dots",
        ).forEach { assertNotNull(it, CategoryIcons.of(it)) }
    }

    @Test fun symbolAusDemNamen() {
        mapOf(
            // Standardkategorien wie bisher
            "Wohnen" to "house", "Lebensmittel" to "basket", "Restaurant & Ausgang" to "cutlery", "Verkehr" to "car",
            "Krankenkasse & Gesundheit" to "health", "Versicherungen" to "shield", "Abos & Telefon" to "phone",
            "Freizeit & Hobby" to "ticket", "Kleidung" to "shirt", "Ferien & Reisen" to "suitcase", "Geschenke" to "gift",
            "Steuern" to "tax", "Diverses" to "dots", "Lohn" to "wallet", "Bonus & 13. Monatslohn" to "sparkles",
            "Rückerstattung" to "refund", "Nebeneinkünfte" to "coins",
            // Früher falsch erraten
            "Umzug" to "truck", "Transport" to "truck", "Bargeld" to "banknote", "Barbier" to "scissors",
            // Neu
            "Coiffeur" to "scissors", "Zahnarzt" to "dental", "Kindergarten" to "baby", "Velo" to "bike", "ÖV" to "train",
            "Zug" to "train", "Bar" to "wine", "Ausflüge" to "ticket", "Haushaltskonto" to "people", "Säule 3a" to "umbrella",
        ).forEach { (name, key) -> assertEquals(name, key, CategoryIcons.guess(name).key) }
    }
}

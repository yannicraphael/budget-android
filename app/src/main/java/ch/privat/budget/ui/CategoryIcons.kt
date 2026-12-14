package ch.privat.budget.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/*
 * Kategorie-Symbole (Yannics Wahl, Dez. 2026: Bogen «A · verfeinert»).
 * Grundlage: Lucide (https://lucide.dev, ISC-Lizenz, siehe assets/lucide-license.txt),
 * einzelne Symbole angepasst oder neu gezeichnet (Besteck, Hantel, Koffer, Bitcoin im Kreis).
 * Die Schlüssel werden gespeichert (categories.icon) und dürfen sich nie ändern.
 */
private fun icon(name: String, paths: List<String>, scaled: List<String> = emptyList(), scale: Float = 1f): ImageVector {
    val b = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
    fun add(p: String) = b.addPath(
        pathData = addPathNodes(p), fill = null, stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
    )
    paths.forEach(::add)
    if (scaled.isNotEmpty()) {
        b.addGroup(scaleX = scale, scaleY = scale, pivotX = 12f, pivotY = 12f)
        scaled.forEach(::add)
        b.clearGroup()
    }
    return b.build()
}

object CategoryIcons {
    class Item(val key: String, val label: String, val vector: ImageVector)

    val all: List<Item> = listOf(
        Item("house", "Haus", icon("house", listOf("M15 21 v-8 a1 1 0 0 0 -1 -1 h-4 a1 1 0 0 0 -1 1 v8", "M3 10 a2 2 0 0 1 .709 -1.528 l7 -6 a2 2 0 0 1 2.582 0 l7 6 A2 2 0 0 1 21 10 v9 a2 2 0 0 1 -2 2 H5 a2 2 0 0 1 -2 -2 z"))),
        Item("basket", "Einkaufskorb", icon("basket", listOf("m15 11 -1 9", "m19 11 -4 -7", "M2 11 h20", "m3.5 11 1.6 7.4 a2 2 0 0 0 2 1.6 h9.8 a2 2 0 0 0 2 -1.6 l1.7 -7.4", "M4.5 15.5 h15", "m5 11 4 -7", "m9 11 1 9"))),
        Item("cutlery", "Besteck", icon("cutlery", listOf("M5 3 v3.5 a3.5 3.5 0 0 0 7 0 V3 M7.33 3 v3 M9.67 3 v3 M8.5 10 v3", "M8.5 13 h0 a1.2 1.2 0 0 1 1.2 1.2 v5.6 a1.2 1.2 0 0 1 -1.2 1.2 h-0 a1.2 1.2 0 0 1 -1.2 -1.2 v-5.6 a1.2 1.2 0 0 1 1.2 -1.2 z", "M18 3 c-2 1 -3.3 3.6 -3.3 7.2 V12 H18 z", "M16.8 12.8 h0 a1.2 1.2 0 0 1 1.2 1.2 v5.8 a1.2 1.2 0 0 1 -1.2 1.2 h-0 a1.2 1.2 0 0 1 -1.2 -1.2 v-5.8 a1.2 1.2 0 0 1 1.2 -1.2 z"))),
        Item("car", "Auto", icon("car", listOf("M19 17 h2 c.6 0 1 -.4 1 -1 v-3 c0 -.9 -.7 -1.7 -1.5 -1.9 C18.7 10.6 16 10 16 10 s-1.3 -1.4 -2.2 -2.3 c-.5 -.4 -1.1 -.7 -1.8 -.7 H5 c-.6 0 -1.1 .4 -1.4 .9 l-1.4 2.9 A3.7 3.7 0 0 0 2 12 v4 c0 .6 .4 1 1 1 h2", "M5 17 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z", "M9 17 h6", "M15 17 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z"))),
        Item("train", "Zug", icon("train", listOf("M8 3.1 V7 a4 4 0 0 0 8 0 V3.1", "m9 15 -1 -1", "m15 15 1 -1", "M9 19 c-2.8 0 -5 -2.2 -5 -5 v-4 a8 8 0 0 1 16 0 v4 c0 2.8 -2.2 5 -5 5 Z", "m8 19 -2 3", "m16 19 2 3"))),
        Item("fuel", "Zapfsäule", icon("fuel", listOf("M14 13 h2 a2 2 0 0 1 2 2 v2 a2 2 0 0 0 4 0 v-6.998 a2 2 0 0 0 -.59 -1.42 L18 5", "M14 21 V5 a2 2 0 0 0 -2 -2 H5 a2 2 0 0 0 -2 2 v16", "M2 21 h13", "M3 9 h11"))),
        Item("health", "Herz mit Plus", icon("health", listOf("m14.479 19.374 -.971 .939 a2 2 0 0 1 -3 .019 L5 15 c-1.5 -1.5 -3 -3.2 -3 -5.5 a5.5 5.5 0 0 1 9.591 -3.676 .56 .56 0 0 0 .818 0 A5.49 5.49 0 0 1 22 9.5 a5.2 5.2 0 0 1 -.219 1.49", "M15 15 h6", "M18 12 v6"))),
        Item("shield", "Schild", icon("shield", listOf("M20 13 c0 5 -3.5 7.5 -7.66 8.95 a1 1 0 0 1 -.67 -.01 C7.5 20.5 4 18 4 13 V6 a1 1 0 0 1 1 -1 c2 0 4.5 -1.2 6.24 -2.72 a1.17 1.17 0 0 1 1.52 0 C14.51 3.81 17 5 19 5 a1 1 0 0 1 1 1 z", "m9 12 2 2 4 -4"))),
        Item("phone", "Handy", icon("phone", listOf("M8 2 h8 a2 2 0 0 1 2 2 v16 a2 2 0 0 1 -2 2 h-8 a2 2 0 0 1 -2 -2 v-16 a2 2 0 0 1 2 -2 z", "M12 18 h.01"))),
        Item("wifi", "WLAN", icon("wifi", listOf("M12 20 h.01", "M2 8.82 a15 15 0 0 1 20 0", "M5 12.859 a10 10 0 0 1 14 0", "M8.5 16.429 a5 5 0 0 1 7 0"))),
        Item("ticket", "Ticket", icon("ticket", listOf("M2 9 a3 3 0 0 1 0 6 v2 a2 2 0 0 0 2 2 h16 a2 2 0 0 0 2 -2 v-2 a3 3 0 0 1 0 -6 V7 a2 2 0 0 0 -2 -2 H4 a2 2 0 0 0 -2 2 Z", "M13 5 v2", "M13 17 v2", "M13 11 v2"))),
        Item("dumbbell", "Hantel", icon("dumbbell", listOf("M3.5 9 h0.5 a1 1 0 0 1 1 1 v4 a1 1 0 0 1 -1 1 h-0.5 a1 1 0 0 1 -1 -1 v-4 a1 1 0 0 1 1 -1 z", "M7 6.5 h1 a1 1 0 0 1 1 1 v9 a1 1 0 0 1 -1 1 h-1 a1 1 0 0 1 -1 -1 v-9 a1 1 0 0 1 1 -1 z", "M16 6.5 h1 a1 1 0 0 1 1 1 v9 a1 1 0 0 1 -1 1 h-1 a1 1 0 0 1 -1 -1 v-9 a1 1 0 0 1 1 -1 z", "M20 9 h0.5 a1 1 0 0 1 1 1 v4 a1 1 0 0 1 -1 1 h-0.5 a1 1 0 0 1 -1 -1 v-4 a1 1 0 0 1 1 -1 z", "M9 12 h6"))),
        Item("shirt", "T-Shirt", icon("shirt", listOf("M20.38 3.46 16 2 a4 4 0 0 1 -8 0 L3.62 3.46 a2 2 0 0 0 -1.34 2.23 l.58 3.47 a1 1 0 0 0 .99 .84 H6 v10 c0 1.1 .9 2 2 2 h8 a2 2 0 0 0 2 -2 V10 h2.15 a1 1 0 0 0 .99 -.84 l.58 -3.47 a2 2 0 0 0 -1.34 -2.23"))),
        Item("suitcase", "Koffer", icon("suitcase", listOf("M5.5 7 h13 a2.5 2.5 0 0 1 2.5 2.5 v8 a2.5 2.5 0 0 1 -2.5 2.5 h-13 a2.5 2.5 0 0 1 -2.5 -2.5 v-8 a2.5 2.5 0 0 1 2.5 -2.5 z", "M9 7 V5.5 A1.5 1.5 0 0 1 10.5 4 h3 A1.5 1.5 0 0 1 15 5.5 V7 M8 7 v13 M16 7 v13"))),
        Item("gift", "Geschenk", icon("gift", listOf("M12 7 v14", "M20 11 v8 a2 2 0 0 1 -2 2 H6 a2 2 0 0 1 -2 -2 v-8", "M7.5 7 a1 1 0 0 1 0 -5 A4.8 8 0 0 1 12 7 a4.8 8 0 0 1 4.5 -5 1 1 0 0 1 0 5", "M4 7 h16 a1 1 0 0 1 1 1 v2 a1 1 0 0 1 -1 1 h-16 a1 1 0 0 1 -1 -1 v-2 a1 1 0 0 1 1 -1 z"))),
        Item("tax", "Amtsgebäude", icon("tax", listOf("M10 18 v-7", "M11.119 2.205 a2 2 0 0 1 1.762 0 l7.84 3.846 A.5 .5 0 0 1 20.5 7 h-17 a.5 .5 0 0 1 -.22 -.949 z", "M14 18 v-7", "M18 18 v-7", "M3 22 h18", "M6 18 v-7"))),
        Item("people", "Zwei Personen", icon("people", listOf("M16 21 v-2 a4 4 0 0 0 -4 -4 H6 a4 4 0 0 0 -4 4 v2", "M16 3.128 a4 4 0 0 1 0 7.744", "M22 21 v-2 a4 4 0 0 0 -3 -3.87", "M5 7 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 z"))),
        Item("energy", "Blitz", icon("energy", listOf("M15.914 4 a1.5 1.5 0 0 0 -2.474 -1.561 l-9 9 A1.5 1.5 0 0 0 5.5 14 h4.002 a.5 .5 0 0 1 .471 .666 L8.086 20 a1.5 1.5 0 0 0 2.475 1.56 l9 -9 A1.5 1.5 0 0 0 18.5 10 h-3.997 a.5 .5 0 0 1 -.472 -.667 z"))),
        Item("wrench", "Schlüssel", icon("wrench", listOf("M14.7 6.3 a1 1 0 0 0 0 1.4 l1.6 1.6 a1 1 0 0 0 1.4 0 l3.106 -3.105 c.32 -.322 .863 -.22 .983 .218 a6 6 0 0 1 -8.259 7.057 l-7.91 7.91 a1 1 0 0 1 -2.999 -3 l7.91 -7.91 a6 6 0 0 1 7.057 -8.259 c.438 .12 .54 .662 .219 .984 z"))),
        Item("paw", "Pfote", icon("paw", listOf("M9 4 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z", "M16 8 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z", "M18 16 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z", "M9 10 a5 5 0 0 1 5 5 v3.5 a3.5 3.5 0 0 1 -6.84 1.045 q-.64 -2.065 -2.7 -2.705 A3.5 3.5 0 0 1 5.5 10 Z"))),
        Item("book", "Buch", icon("book", listOf("M12 5 v16", "M20.001 19 A2 2 0 0 0 22 17 V5 a2 2 0 0 0 -1.999 -2 L16 3.002 A5 5 0 0 0 12 5 a5 5 0 0 0 -4 -2 H4 a2 2 0 0 0 -2 2 v12 a2 2 0 0 0 1.999 2 H8 a5 5 0 0 1 4 2 5 5 0 0 1 4 -2 z"))),
        Item("coffee", "Tasse", icon("coffee", listOf("M10 2 v2", "M14 2 v2", "M16 8 a1 1 0 0 1 1 1 v8 a4 4 0 0 1 -4 4 H7 a4 4 0 0 1 -4 -4 V9 a1 1 0 0 1 1 -1 h14 a4 4 0 1 1 0 8 h-1", "M6 2 v2"))),
        Item("wine", "Glas", icon("wine", listOf("M8 22 h8", "M7 10 h10", "M12 15 v7", "M12 15 a5 5 0 0 0 5 -5 c0 -2 -.5 -4 -2 -8 H9 c-1.5 4 -2 6 -2 8 a5 5 0 0 0 5 5"))),
        Item("donate", "Handschlag", icon("donate", listOf("M19.414 14.414 C21 12.828 22 11.5 22 9.5 a5.5 5.5 0 0 0 -9.591 -3.676 .6 .6 0 0 1 -.818 .001 A5.5 5.5 0 0 0 2 9.5 c0 2.3 1.5 4 3 5.5 l5.535 5.362 a2 2 0 0 0 2.879 .052 2.12 2.12 0 0 0 -.004 -3 2.124 2.124 0 1 0 3 -3 2.124 2.124 0 0 0 3.004 0 2 2 0 0 0 0 -2.828 l-1.881 -1.882 a2.41 2.41 0 0 0 -3.409 0 l-1.71 1.71 a2 2 0 0 1 -2.828 0 2 2 0 0 1 0 -2.828 l2.823 -2.762"))),
        Item("percent", "Prozent", icon("percent", listOf("M19 5 L5 19", "M4 6.5 a2.5 2.5 0 1 0 5 0 a2.5 2.5 0 1 0 -5 0 z", "M15 17.5 a2.5 2.5 0 1 0 5 0 a2.5 2.5 0 1 0 -5 0 z"))),
        Item("piggy", "Sparschwein", icon("piggy", listOf("M11 17 h3 v2 a1 1 0 0 0 1 1 h2 a1 1 0 0 0 1 -1 v-3 a3.16 3.16 0 0 0 2 -2 h1 a1 1 0 0 0 1 -1 v-2 a1 1 0 0 0 -1 -1 h-1 a5 5 0 0 0 -2 -4 V3 a4 4 0 0 0 -3.2 1.6 l-.3 .4 H11 a6 6 0 0 0 -6 6 v1 a5 5 0 0 0 2 4 v3 a1 1 0 0 0 1 1 h2 a1 1 0 0 0 1 -1 z", "M16 10 h.01", "M2 8 v1 a2 2 0 0 0 2 2 h1"))),
        Item("wallet", "Portemonnaie", icon("wallet", listOf("M19 7 V4 a1 1 0 0 0 -1 -1 H5 a2 2 0 0 0 0 4 h15 a1 1 0 0 1 1 1 v4 h-3 a2 2 0 0 0 0 4 h3 a1 1 0 0 0 1 -1 v-2 a1 1 0 0 0 -1 -1", "M3 5 v14 a2 2 0 0 0 2 2 h15 a1 1 0 0 0 1 -1 v-4"))),
        Item("sparkles", "Funkeln", icon("sparkles", listOf("M11.017 2.814 a1 1 0 0 1 1.966 0 l1.051 5.558 a2 2 0 0 0 1.594 1.594 l5.558 1.051 a1 1 0 0 1 0 1.966 l-5.558 1.051 a2 2 0 0 0 -1.594 1.594 l-1.051 5.558 a1 1 0 0 1 -1.966 0 l-1.051 -5.558 a2 2 0 0 0 -1.594 -1.594 l-5.558 -1.051 a1 1 0 0 1 0 -1.966 l5.558 -1.051 a2 2 0 0 0 1.594 -1.594 z", "M20 2 v4", "M22 4 h-4", "M2 20 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z"))),
        Item("refund", "Pfeil zurück", icon("refund", listOf("M9 14 4 9 l5 -5", "M4 9 h10.5 a5.5 5.5 0 0 1 5.5 5.5 5.5 5.5 0 0 1 -5.5 5.5 H11"))),
        Item("coins", "Geldhand", icon("coins", listOf("M11 15 h2 a2 2 0 1 0 0 -4 h-3 c-.6 0 -1.1 .2 -1.4 .6 L3 17", "m7 21 1.6 -1.4 c.3 -.4 .8 -.6 1.4 -.6 h4 c1.1 0 2.1 -.4 2.8 -1.2 l4.6 -4.4 a2 2 0 0 0 -2.75 -2.91 l-4.2 3.9", "m2 16 6 6", "M13.1 9 a2.9 2.9 0 1 0 5.8 0 a2.9 2.9 0 1 0 -5.8 0 z", "M3 5 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 z"))),
        Item("bitcoin", "Bitcoin", icon("bitcoin", listOf("M2 12 a10 10 0 1 0 20 0 a10 10 0 1 0 -20 0 z"), listOf("M11.767 19.089 c4.924 .868 6.14 -6.025 1.216 -6.894 m-1.216 6.894 L5.86 18.047 m5.908 1.042 -.347 1.97 m1.563 -8.864 c4.924 .869 6.14 -6.025 1.215 -6.893 m-1.215 6.893 -3.94 -.694 m5.155 -6.2 L8.29 4.26 m5.908 1.042 .348 -1.97 M7.48 20.364 l3.126 -17.727"), 0.62f)),
        Item("dots", "Drei Punkte", icon("dots", listOf("M11 12 a1 1 0 1 0 2 0 a1 1 0 1 0 -2 0 z", "M18 12 a1 1 0 1 0 2 0 a1 1 0 1 0 -2 0 z", "M4 12 a1 1 0 1 0 2 0 a1 1 0 1 0 -2 0 z"))),
    )
    private val byKey = all.associateBy { it.key }
    val Default: Item get() = byKey.getValue("dots")
    fun of(key: String?): Item? = key?.let { byKey[it] }

    /** Vorschlag aus dem Namen (für Kategorien ohne gewähltes Symbol). */
    fun guess(name: String): Item {
        val n = name.lowercase()
        val rules = listOf(
            "bitcoin" to "bitcoin", "rückerstatt" to "refund", "anteil" to "refund", "bonus" to "sparkles", "13." to "sparkles",
            "lohn" to "wallet", "nebenein" to "coins", "wohn" to "house", "miete" to "house", "haushalt" to "people",
            "lebensmittel" to "basket", "einkauf" to "basket", "restaurant" to "cutlery", "ausgang" to "cutlery",
            "kaffee" to "coffee", "bar" to "wine", "verkehr" to "car", "auto" to "car", "öv" to "train", "zug" to "train",
            "tank" to "fuel", "benzin" to "fuel", "krankenkasse" to "health", "gesundheit" to "health", "arzt" to "health",
            "versicherung" to "shield", "abo" to "phone", "telefon" to "phone", "handy" to "phone", "internet" to "wifi",
            "freizeit" to "ticket", "hobby" to "ticket", "sport" to "dumbbell", "fitness" to "dumbbell", "kleid" to "shirt",
            "ferien" to "suitcase", "reise" to "suitcase", "geschenk" to "gift", "steuer" to "tax", "strom" to "energy",
            "energie" to "energy", "repar" to "wrench", "tier" to "paw", "bildung" to "book", "kurs" to "book",
            "spende" to "donate", "gebühr" to "percent", "zins" to "percent", "spar" to "piggy",
        )
        return rules.firstOrNull { n.contains(it.first) }?.let { byKey[it.second] } ?: Default
    }

    /** Symbol einer Kategorie: gewähltes, sonst aus dem Namen erraten. */
    fun forCategory(name: String, key: String?): Item = of(key) ?: guess(name)
}

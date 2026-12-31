package ch.privat.budget.ui

import ch.privat.budget.util.trKey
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
 * Zahn und Parfum aus Tabler Icons (https://tabler.io/icons, MIT-Lizenz, siehe assets/tabler-license.txt).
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

private const val STAR = "M11.525 2.295 a.53 .53 0 0 1 .95 0 l2.31 4.679 a2.12 2.12 0 0 0 1.595 1.16 l5.166 .756 a.53 .53 0 0 1 .294 .904 l-3.736 3.638 a2.12 2.12 0 0 0 -.611 1.878 l.882 5.14 a.53 .53 0 0 1 -.771 .56 l-4.618 -2.428 a2.12 2.12 0 0 0 -1.973 0 L6.396 21.01 a.53 .53 0 0 1 -.77 -.56 l.881 -5.139 a2.12 2.12 0 0 0 -.611 -1.879 L2.16 9.795 a.53 .53 0 0 1 .294 -.906 l5.165 -.755 a2.12 2.12 0 0 0 1.597 -1.16 z"

/** Ausgefüllter Stern: diese Buchung ist schon ein Favorit (UM-27Q1-146) */
val StarFilled: ImageVector = ImageVector.Builder("starFilled", 24.dp, 24.dp, 24f, 24f).apply {
    addPath(
        pathData = addPathNodes(STAR), fill = SolidColor(Color.Black), stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
    )
}.build()

object CategoryIcons {
    class Item(val key: String, val label: String, val vector: ImageVector)

    /** Auswahl im Kategorie-Fenster, nach Themen geordnet (Yannic, 24.12.2026): 7 Symbole pro Zeile auf 384 dp */
    val groups: List<Pair<String, List<Item>>> = listOf(
        trKey("Wohnen") to listOf(
            Item("house", trKey("Haus"), icon("house", listOf("M15 21 v-8 a1 1 0 0 0 -1 -1 h-4 a1 1 0 0 0 -1 1 v8", "M3 10 a2 2 0 0 1 .709 -1.528 l7 -6 a2 2 0 0 1 2.582 0 l7 6 A2 2 0 0 1 21 10 v9 a2 2 0 0 1 -2 2 H5 a2 2 0 0 1 -2 -2 z"))),
            Item("energy", trKey("Blitz"), icon("energy", listOf("M15.914 4 a1.5 1.5 0 0 0 -2.474 -1.561 l-9 9 A1.5 1.5 0 0 0 5.5 14 h4.002 a.5 .5 0 0 1 .471 .666 L8.086 20 a1.5 1.5 0 0 0 2.475 1.56 l9 -9 A1.5 1.5 0 0 0 18.5 10 h-3.997 a.5 .5 0 0 1 -.472 -.667 z"))),
            Item("wrench", trKey("Schlüssel"), icon("wrench", listOf("M14.7 6.3 a1 1 0 0 0 0 1.4 l1.6 1.6 a1 1 0 0 0 1.4 0 l3.106 -3.105 c.32 -.322 .863 -.22 .983 .218 a6 6 0 0 1 -8.259 7.057 l-7.91 7.91 a1 1 0 0 1 -2.999 -3 l7.91 -7.91 a6 6 0 0 1 7.057 -8.259 c.438 .12 .54 .662 .219 .984 z"))),
            Item("sofa", trKey("Möbel"), icon("sofa", listOf("M20 9 V6 a2 2 0 0 0 -2 -2 H6 a2 2 0 0 0 -2 2 v3", "M2 16 a2 2 0 0 0 2 2 h16 a2 2 0 0 0 2 -2 v-5 a2 2 0 0 0 -4 0 v1.5 a.5 .5 0 0 1 -.5 .5 h-11 a.5 .5 0 0 1 -.5 -.5 V11 a2 2 0 0 0 -4 0 z", "M4 18 v2", "M20 18 v2", "M12 4 v9"))),
            Item("flame", trKey("Heizung"), icon("flame", listOf("M12 3 q1 4 4 6.5 t3 5.5 a1 1 0 0 1 -14 0 5 5 0 0 1 1 -3 1 1 0 0 0 5 0 c0 -2 -1.5 -3 -1.5 -5 q0 -2 2.5 -4"))),
            Item("washing-machine", trKey("Haushalt"), icon("washing-machine", listOf("M3 6 h3", "M17 6 h.01", "M5 2 h14 a2 2 0 0 1 2 2 v16 a2 2 0 0 1 -2 2 h-14 a2 2 0 0 1 -2 -2 v-16 a2 2 0 0 1 2 -2 z", "M7 13 a5 5 0 1 0 10 0 a5 5 0 1 0 -10 0 z", "M12 18 a2.5 2.5 0 0 0 0 -5 2.5 2.5 0 0 1 0 -5"))),
            Item("flower-2", trKey("Garten"), icon("flower-2", listOf("M12 5 a3 3 0 1 1 3 3 m-3 -3 a3 3 0 1 0 -3 3 m3 -3 v1 M9 8 a3 3 0 1 0 3 3 M9 8 h1 m5 0 a3 3 0 1 1 -3 3 m3 -3 h-1 m-2 3 v-1", "M10 8 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z", "M12 10 v12", "M12 22 c4.2 0 7 -1.667 7 -5 -4.2 0 -7 1.667 -7 5", "M12 22 c-4.2 0 -7 -1.667 -7 -5 4.2 0 7 1.667 7 5"))),
            Item("key-round", trKey("Miete"), icon("key-round", listOf("M2.586 17.414 A2 2 0 0 0 2 18.828 V21 a1 1 0 0 0 1 1 h3 a1 1 0 0 0 1 -1 v-1 a1 1 0 0 1 1 -1 h1 a1 1 0 0 0 1 -1 v-1 a1 1 0 0 1 1 -1 h.172 a2 2 0 0 0 1.414 -.586 l.814 -.814 a6.5 6.5 0 1 0 -4 -4 z", "M16 7.5 a0.5 0.5 0 1 0 1 0 a0.5 0.5 0 1 0 -1 0 z"))),
            Item("lamp", trKey("Einrichtung"), icon("lamp", listOf("M12 12 v6", "M4.077 10.615 A1 1 0 0 0 5 12 h14 a1 1 0 0 0 .923 -1.385 l-3.077 -7.384 A2 2 0 0 0 15 2 H9 a2 2 0 0 0 -1.846 1.23 Z", "M8 20 a2 2 0 0 1 2 -2 h4 a2 2 0 0 1 2 2 v1 a1 1 0 0 1 -1 1 H9 a1 1 0 0 1 -1 -1 z"))),
            Item("droplets", trKey("Wasser"), icon("droplets", listOf("M7 16.3 c2.2 0 4 -1.83 4 -4.05 0 -1.16 -.57 -2.26 -1.71 -3.19 S7.29 6.75 7 5.3 c-.29 1.45 -1.14 2.84 -2.29 3.76 S3 11.1 3 12.25 c0 2.22 1.8 4.05 4 4.05", "M12.56 6.6 A11 11 0 0 0 14 3.02 c.5 2.5 2 4.9 4 6.5 s3 3.5 3 5.5 a6.98 6.98 0 0 1 -11.91 4.97"))),
            Item("hammer", trKey("Heimwerken"), icon("hammer", listOf("m15 12 -9.373 9.373 a1 1 0 0 1 -3.001 -3 L12 9", "m18 15 4 -4", "m21.5 11.5 -1.914 -1.914 A2 2 0 0 1 19 8.172 v-.344 a2 2 0 0 0 -.586 -1.414 l-1.657 -1.657 A6 6 0 0 0 12.516 3 H9 l1.243 1.243 A6 6 0 0 1 12 8.485 V10 l2 2 h1.172 a2 2 0 0 1 1.414 .586 L18.5 14.5"))),
            Item("brush-cleaning", trKey("Putzen"), icon("brush-cleaning", listOf("m16 22 -1 -4", "M19 14 a1 1 0 0 0 1 -1 v-1 a2 2 0 0 0 -2 -2 h-3 a1 1 0 0 1 -1 -1 V4 a2 2 0 0 0 -4 0 v5 a1 1 0 0 1 -1 1 H6 a2 2 0 0 0 -2 2 v1 a1 1 0 0 0 1 1", "M19 14 H5 l-1.973 6.767 A1 1 0 0 0 4 22 h16 a1 1 0 0 0 .973 -1.233 z", "m8 22 1 -4"))),
            Item("trash-2", trKey("Abfall"), icon("trash-2", listOf("M10 11 v6", "M14 11 v6", "M19 6 v14 a2 2 0 0 1 -2 2 H7 a2 2 0 0 1 -2 -2 V6", "M3 6 h18", "M8 6 V4 a2 2 0 0 1 2 -2 h4 a2 2 0 0 1 2 2 v2"))),
            Item("truck", trKey("Umzug"), icon("truck", listOf("M14 18 V6 a2 2 0 0 0 -2 -2 H4 a2 2 0 0 0 -2 2 v11 a1 1 0 0 0 1 1 h2", "M15 18 H9", "M19 18 h2 a1 1 0 0 0 1 -1 v-3.65 a1 1 0 0 0 -.22 -.624 l-3.48 -4.35 A1 1 0 0 0 17.52 8 H14", "M15 18 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z", "M5 18 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z"))),
        ),
        trKey("Essen und Trinken") to listOf(
            Item("basket", trKey("Einkaufskorb"), icon("basket", listOf("m15 11 -1 9", "m19 11 -4 -7", "M2 11 h20", "m3.5 11 1.6 7.4 a2 2 0 0 0 2 1.6 h9.8 a2 2 0 0 0 2 -1.6 l1.7 -7.4", "M4.5 15.5 h15", "m5 11 4 -7", "m9 11 1 9"))),
            Item("cutlery", trKey("Besteck"), icon("cutlery", listOf("M5 3 v3.5 a3.5 3.5 0 0 0 7 0 V3 M7.33 3 v3 M9.67 3 v3 M8.5 10 v3", "M8.5 13 h0 a1.2 1.2 0 0 1 1.2 1.2 v5.6 a1.2 1.2 0 0 1 -1.2 1.2 h-0 a1.2 1.2 0 0 1 -1.2 -1.2 v-5.6 a1.2 1.2 0 0 1 1.2 -1.2 z", "M18 3 c-2 1 -3.3 3.6 -3.3 7.2 V12 H18 z", "M16.8 12.8 h0 a1.2 1.2 0 0 1 1.2 1.2 v5.8 a1.2 1.2 0 0 1 -1.2 1.2 h-0 a1.2 1.2 0 0 1 -1.2 -1.2 v-5.8 a1.2 1.2 0 0 1 1.2 -1.2 z"))),
            Item("coffee", trKey("Tasse"), icon("coffee", listOf("M10 2 v2", "M14 2 v2", "M16 8 a1 1 0 0 1 1 1 v8 a4 4 0 0 1 -4 4 H7 a4 4 0 0 1 -4 -4 V9 a1 1 0 0 1 1 -1 h14 a4 4 0 1 1 0 8 h-1", "M6 2 v2"))),
            Item("wine", trKey("Glas"), icon("wine", listOf("M8 22 h8", "M7 10 h10", "M12 15 v7", "M12 15 a5 5 0 0 0 5 -5 c0 -2 -.5 -4 -2 -8 H9 c-1.5 4 -2 6 -2 8 a5 5 0 0 0 5 5"))),
            Item("pizza", trKey("Take-away"), icon("pizza", listOf("m12 14 -1 1", "m13.75 18.25 -1.25 1.42", "M17.775 5.654 a15.68 15.68 0 0 0 -12.121 12.12", "M18.8 9.3 a1 1 0 0 0 2.1 7.7", "M21.964 20.732 a1 1 0 0 1 -1.232 1.232 l-18 -5 a1 1 0 0 1 -.695 -1.232 A19.68 19.68 0 0 1 15.732 2.037 a1 1 0 0 1 1.232 .695 z"))),
            Item("croissant", trKey("Bäckerei"), icon("croissant", listOf("M10.2 18 H4.774 a1.5 1.5 0 0 1 -1.352 -.97 11 11 0 0 1 .132 -6.487", "M18 10.2 V4.774 a1.5 1.5 0 0 0 -.97 -1.352 11 11 0 0 0 -6.486 .132", "M18 5 a4 3 0 0 1 4 3 2 2 0 0 1 -2 2 10 10 0 0 0 -5.139 1.42", "M5 18 a3 4 0 0 0 3 4 2 2 0 0 0 2 -2 10 10 0 0 1 1.42 -5.14", "M8.709 2.554 a10 10 0 0 0 -6.155 6.155 1.5 1.5 0 0 0 .676 1.626 l9.807 5.42 a2 2 0 0 0 2.718 -2.718 l-5.42 -9.807 a1.5 1.5 0 0 0 -1.626 -.676"))),
            Item("beer", trKey("Bier"), icon("beer", listOf("M17 11 h1 a3 3 0 0 1 0 6 h-1", "M9 12 v6", "M13 12 v6", "M14 7.5 c-1 0 -1.44 .5 -3 .5 s-2 -.5 -3 -.5 -1.72 .5 -2.5 .5 a2.5 2.5 0 0 1 0 -5 c.78 0 1.57 .5 2.5 .5 S9.44 2 11 2 s2 1.5 3 1.5 1.72 -.5 2.5 -.5 a2.5 2.5 0 0 1 0 5 c-.78 0 -1.5 -.5 -2.5 -.5", "M5 8 v12 a2 2 0 0 0 2 2 h8 a2 2 0 0 0 2 -2 V8"))),
            Item("cup-soda", trKey("Getränke"), icon("cup-soda", listOf("m6 8 1.75 12.28 a2 2 0 0 0 2 1.72 h4.54 a2 2 0 0 0 2 -1.72 L18 8", "M5 8 h14", "M7 15 a6.47 6.47 0 0 1 5 0 6.47 6.47 0 0 0 5 0", "m12 8 1 -6 h2"))),
            Item("sandwich", trKey("Znüni"), icon("sandwich", listOf("m2.37 11.223 8.372 -6.777 a2 2 0 0 1 2.516 0 l8.371 6.777", "M21 15 a1 1 0 0 1 1 1 v2 a1 1 0 0 1 -1 1 h-5.25", "M3 15 a1 1 0 0 0 -1 1 v2 a1 1 0 0 0 1 1 h9", "m6.67 15 6.13 4.6 a2 2 0 0 0 2.8 -.4 l3.15 -4.2", "M3 11 h18 a1 1 0 0 1 1 1 v2 a1 1 0 0 1 -1 1 h-18 a1 1 0 0 1 -1 -1 v-2 a1 1 0 0 1 1 -1 z"))),
            Item("apple", trKey("Früchte"), icon("apple", listOf("M12 6.528 V3 a1 1 0 0 1 1 -1", "M18.237 21 A15 15 0 0 0 22 11 a6 6 0 0 0 -10 -4.472 A6 6 0 0 0 2 11 a15.1 15.1 0 0 0 3.763 10 3 3 0 0 0 3.648 .648 5.5 5.5 0 0 1 5.178 0 A3 3 0 0 0 18.237 21"))),
            Item("beef", trKey("Metzgerei"), icon("beef", listOf("M16.4 13.7 A6.5 6.5 0 1 0 6.28 6.6 c-1.1 3.13 -.78 3.9 -3.18 6.08 A3 3 0 0 0 5 18 c4 0 8.4 -1.8 11.4 -4.3", "m18.5 6 1.754 3.5 a6.48 6.48 0 0 1 -1.854 8.2 C15.4 20.2 11 22 7 22 a3 3 0 0 1 -2.68 -1.66 L2.4 16.5", "M10 8.5 a2.5 2.5 0 1 0 5 0 a2.5 2.5 0 1 0 -5 0 z"))),
            Item("candy", trKey("Süsses"), icon("candy", listOf("M10 7 v10.9", "M14 6.1 V17", "M16 7 V3 a1 1 0 0 1 1.707 -.707 2.5 2.5 0 0 0 2.152 .717 1 1 0 0 1 1.131 1.131 2.5 2.5 0 0 0 .717 2.152 A1 1 0 0 1 21 8 h-4", "M16.536 7.465 a5 5 0 0 0 -7.072 0 l-2 2 a5 5 0 0 0 0 7.07 5 5 0 0 0 7.072 0 l2 -2 a5 5 0 0 0 0 -7.07", "M8 17 v4 a1 1 0 0 1 -1.707 .707 2.5 2.5 0 0 0 -2.152 -.717 1 1 0 0 1 -1.131 -1.131 2.5 2.5 0 0 0 -.717 -2.152 A1 1 0 0 1 3 16 h4"))),
            Item("ice-cream-cone", trKey("Glace"), icon("ice-cream-cone", listOf("m7 11 4.08 10.35 a1 1 0 0 0 1.84 0 L17 11", "M17 7 A5 5 0 0 0 7 7", "M17 7 a2 2 0 0 1 0 4 H7 a2 2 0 0 1 0 -4"))),
        ),
        trKey("Unterwegs") to listOf(
            Item("car", trKey("Auto"), icon("car", listOf("M19 17 h2 c.6 0 1 -.4 1 -1 v-3 c0 -.9 -.7 -1.7 -1.5 -1.9 C18.7 10.6 16 10 16 10 s-1.3 -1.4 -2.2 -2.3 c-.5 -.4 -1.1 -.7 -1.8 -.7 H5 c-.6 0 -1.1 .4 -1.4 .9 l-1.4 2.9 A3.7 3.7 0 0 0 2 12 v4 c0 .6 .4 1 1 1 h2", "M5 17 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z", "M9 17 h6", "M15 17 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z"))),
            Item("train", trKey("Zug"), icon("train", listOf("M8 3.1 V7 a4 4 0 0 0 8 0 V3.1", "m9 15 -1 -1", "m15 15 1 -1", "M9 19 c-2.8 0 -5 -2.2 -5 -5 v-4 a8 8 0 0 1 16 0 v4 c0 2.8 -2.2 5 -5 5 Z", "m8 19 -2 3", "m16 19 2 3"))),
            Item("fuel", trKey("Zapfsäule"), icon("fuel", listOf("M14 13 h2 a2 2 0 0 1 2 2 v2 a2 2 0 0 0 4 0 v-6.998 a2 2 0 0 0 -.59 -1.42 L18 5", "M14 21 V5 a2 2 0 0 0 -2 -2 H5 a2 2 0 0 0 -2 2 v16", "M2 21 h13", "M3 9 h11"))),
            Item("suitcase", trKey("Koffer"), icon("suitcase", listOf("M5.5 7 h13 a2.5 2.5 0 0 1 2.5 2.5 v8 a2.5 2.5 0 0 1 -2.5 2.5 h-13 a2.5 2.5 0 0 1 -2.5 -2.5 v-8 a2.5 2.5 0 0 1 2.5 -2.5 z", "M9 7 V5.5 A1.5 1.5 0 0 1 10.5 4 h3 A1.5 1.5 0 0 1 15 5.5 V7 M8 7 v13 M16 7 v13"))),
            Item("bike", trKey("Velo"), icon("bike", listOf("M12 17.5 v-2.672 a2 2 0 0 0 -.586 -1.414 l-2.006 -2.006 a.5 .5 0 0 1 .053 -.754 l3.116 -2.337 a.5 .5 0 0 1 .716 .123 l1.113 1.67 a2 2 0 0 0 1.664 .89 H17", "M15 5 a1 1 0 1 0 2 0 a1 1 0 1 0 -2 0 z", "M15 17.5 a3.5 3.5 0 1 0 7 0 a3.5 3.5 0 1 0 -7 0 z", "M2 17.5 a3.5 3.5 0 1 0 7 0 a3.5 3.5 0 1 0 -7 0 z"))),
            Item("square-parking", trKey("Parkieren"), icon("square-parking", listOf("M9 12 h4 a2 2 0 0 0 0 -4 H9.5 a.5 .5 0 0 0 -.5 .5 V16", "M5 3 h14 a2 2 0 0 1 2 2 v14 a2 2 0 0 1 -2 2 h-14 a2 2 0 0 1 -2 -2 v-14 a2 2 0 0 1 2 -2 z"))),
            Item("plane", trKey("Flug"), icon("plane", listOf("M17.8 19.2 16 11 l3.5 -3.5 C21 6 21.5 4 21 3 c-1 -.5 -3 0 -4.5 1.5 L13 8 4.8 6.2 c-.5 -.1 -.9 .1 -1.1 .5 l-.3 .5 c-.2 .5 -.1 1 .3 1.3 L9 12 l-2 3 H4 l-1 1 3 2 2 3 1 -1 v-3 l3 -2 3.5 5.3 c.3 .4 .8 .5 1.3 .3 l.5 -.2 c.4 -.3 .6 -.7 .5 -1.2"))),
            Item("bus", trKey("Bus"), icon("bus", listOf("M8 6 v6", "M15 6 v6", "M2 12 h19.6", "M18 18 h3 s.5 -1.7 .8 -2.8 c.1 -.4 .2 -.8 .2 -1.2 s-.1 -.8 -.2 -1.2 l-1.4 -5 C20.1 6.8 19.1 6 18 6 H4 a2 2 0 0 0 -2 2 v10 h3", "M5 18 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z", "M9 18 h5", "M14 18 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z"))),
            Item("motorbike", trKey("Töff"), icon("motorbike", listOf("m18 14 -1 -3", "m3 9 6 2 a2 2 0 0 1 2 -2 h2 a2 2 0 0 1 1.99 1.81", "M8 17 h3 a1 1 0 0 0 1 -1 6 6 0 0 1 6 -6 1 1 0 0 0 1 -1 v-.75 A5 5 0 0 0 17 5", "M16 17 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 z", "M2 17 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 z"))),
            Item("car-taxi-front", trKey("Taxi"), icon("car-taxi-front", listOf("M10 2 h4", "m21 8 -2 2 -1.5 -3.7 A2 2 0 0 0 15.646 5 H8.4 a2 2 0 0 0 -1.903 1.257 L5 10 3 8", "M7 14 h.01", "M17 14 h.01", "M5 10 h14 a2 2 0 0 1 2 2 v4 a2 2 0 0 1 -2 2 h-14 a2 2 0 0 1 -2 -2 v-4 a2 2 0 0 1 2 -2 z", "M5 18 v2", "M19 18 v2"))),
            Item("ev-charger", trKey("Laden"), icon("ev-charger", listOf("M14 13 h2 a2 2 0 0 1 2 2 v2 a2 2 0 0 0 4 0 v-6.998 a2 2 0 0 0 -.59 -1.42 L18 5", "M14 21 V5 a2 2 0 0 0 -2 -2 H5 a2 2 0 0 0 -2 2 v16", "M2 21 h13", "M3 7 h11", "m9 11 -2 3 h3 l-2 3"))),
            Item("cable-car", trKey("Bergbahn"), icon("cable-car", listOf("M10 3 h.01", "M14 2 h.01", "m2 9 20 -5", "M12 12 V6.5", "M7 12 h10 a3 3 0 0 1 3 3 v4 a3 3 0 0 1 -3 3 h-10 a3 3 0 0 1 -3 -3 v-4 a3 3 0 0 1 3 -3 z", "M9 12 v5", "M15 12 v5", "M4 17 h16"))),
            Item("ship", trKey("Schiff"), icon("ship", listOf("M12 2 v2", "M12 9.189 V13", "M19 12 V6 a2 2 0 0 0 -2 -2 H7 a2 2 0 0 0 -2 2 v6", "M19.38 19 A11.6 11.6 0 0 0 21 13 l-8.188 -3.639 a2 2 0 0 0 -1.624 0 L3 13.001 a11.6 11.6 0 0 0 2.81 7.76", "M2 20 c.6 .5 1.2 1 2.5 1 2.5 0 2.5 -2 5 -2 1.3 0 1.9 .5 2.5 1 s1.2 1 2.5 1 c2.5 0 2.5 -2 5 -2 1.3 0 1.9 .5 2.5 1"))),
            Item("bed-double", trKey("Hotel"), icon("bed-double", listOf("M2 20 v-8 a2 2 0 0 1 2 -2 h16 a2 2 0 0 1 2 2 v8", "M4 10 V6 a2 2 0 0 1 2 -2 h12 a2 2 0 0 1 2 2 v4", "M12 4 v6", "M2 18 h20"))),
        ),
        trKey("Gesundheit und Pflege") to listOf(
            Item("health", trKey("Herz mit Plus"), icon("health", listOf("m14.479 19.374 -.971 .939 a2 2 0 0 1 -3 .019 L5 15 c-1.5 -1.5 -3 -3.2 -3 -5.5 a5.5 5.5 0 0 1 9.591 -3.676 .56 .56 0 0 0 .818 0 A5.49 5.49 0 0 1 22 9.5 a5.2 5.2 0 0 1 -.219 1.49", "M15 15 h6", "M18 12 v6"))),
            Item("dumbbell", trKey("Hantel"), icon("dumbbell", listOf("M3.5 9 h0.5 a1 1 0 0 1 1 1 v4 a1 1 0 0 1 -1 1 h-0.5 a1 1 0 0 1 -1 -1 v-4 a1 1 0 0 1 1 -1 z", "M7 6.5 h1 a1 1 0 0 1 1 1 v9 a1 1 0 0 1 -1 1 h-1 a1 1 0 0 1 -1 -1 v-9 a1 1 0 0 1 1 -1 z", "M16 6.5 h1 a1 1 0 0 1 1 1 v9 a1 1 0 0 1 -1 1 h-1 a1 1 0 0 1 -1 -1 v-9 a1 1 0 0 1 1 -1 z", "M20 9 h0.5 a1 1 0 0 1 1 1 v4 a1 1 0 0 1 -1 1 h-0.5 a1 1 0 0 1 -1 -1 v-4 a1 1 0 0 1 1 -1 z", "M9 12 h6"))),
            Item("dental", trKey("Zahnarzt"), icon("dental", listOf("M12 5.5 c-1.074 -.586 -2.583 -1.5 -4 -1.5 c-2.1 0 -4 1.247 -4 5 c0 4.899 1.056 8.41 2.671 10.537 c.573 .756 1.97 .521 2.567 -.236 c.398 -.505 .819 -1.439 1.262 -2.801 c.292 -.771 .892 -1.504 1.5 -1.5 c.602 0 1.21 .737 1.5 1.5 c.443 1.362 .864 2.295 1.262 2.8 c.597 .759 2 .993 2.567 .237 c1.615 -2.127 2.671 -5.637 2.671 -10.537 c0 -3.74 -1.908 -5 -4 -5 c-1.423 0 -2.92 .911 -4 1.5", "M12 5.5 l3 1.5"))),
            Item("pill", trKey("Medikamente"), icon("pill", listOf("m10.5 20.5 10 -10 a4.95 4.95 0 1 0 -7 -7 l-10 10 a4.95 4.95 0 1 0 7 7", "m8.5 8.5 7 7"))),
            Item("glasses", trKey("Optiker"), icon("glasses", listOf("M2 15 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 z", "M14 15 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 z", "M14 15 a2 2 0 0 0 -2 -2 2 2 0 0 0 -2 2", "M2.5 13 5 7 c.7 -1.3 1.4 -2 3 -2", "M21.5 13 19 7 c-.7 -1.3 -1.5 -2 -3 -2"))),
            Item("scissors", trKey("Coiffeur"), icon("scissors", listOf("M3 6 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 z", "M8.12 8.12 12 12", "M20 4 8.12 15.88", "M3 18 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 z", "M14.8 14.8 20 20"))),
            Item("bath", trKey("Körperpflege"), icon("bath", listOf("M10 4 8 6", "M17 19 v2", "M2 12 h20", "M7 19 v2", "M9 5 7.621 3.621 A2.121 2.121 0 0 0 4 5 v12 a2 2 0 0 0 2 2 h12 a2 2 0 0 0 2 -2 v-5"))),
            Item("perfume", trKey("Kosmetik"), icon("perfume", listOf("M10 6 v3", "M14 6 v3", "M5 11 a2 2 0 0 1 2 -2 h10 a2 2 0 0 1 2 2 v8 a2 2 0 0 1 -2 2 h-10 a2 2 0 0 1 -2 -2 l0 -8", "M10 15 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0", "M9 3 h6 v3 h-6 l0 -3"))),
            Item("stethoscope", trKey("Arzt"), icon("stethoscope", listOf("M11 2 v2", "M5 2 v2", "M5 3 H4 a2 2 0 0 0 -2 2 v4 a6 6 0 0 0 12 0 V5 a2 2 0 0 0 -2 -2 h-1", "M8 15 a6 6 0 0 0 12 0 v-3", "M18 10 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z"))),
            Item("hospital", trKey("Spital"), icon("hospital", listOf("M12 7 v4", "M14 21 v-3 a2 2 0 0 0 -4 0 v3", "M14 9 h-4", "M18 11 h2 a2 2 0 0 1 2 2 v6 a2 2 0 0 1 -2 2 H4 a2 2 0 0 1 -2 -2 v-9 a2 2 0 0 1 2 -2 h2", "M18 21 V5 a2 2 0 0 0 -2 -2 H8 a2 2 0 0 0 -2 2 v16"))),
            Item("syringe", trKey("Impfung"), icon("syringe", listOf("m18 2 4 4", "m17 7 3 -3", "M19 9 8.7 19.3 c-1 1 -2.5 1 -3.4 0 l-.6 -.6 c-1 -1 -1 -2.5 0 -3.4 L15 5", "m9 11 4 4", "m5 19 -3 3", "m14 4 6 6"))),
            Item("bone", trKey("Physio"), icon("bone", listOf("M17 10 c.7 -.7 1.69 0 2.5 0 a2.5 2.5 0 1 0 0 -5 .5 .5 0 0 1 -.5 -.5 2.5 2.5 0 1 0 -5 0 c0 .81 .7 1.8 0 2.5 l-7 7 c-.7 .7 -1.69 0 -2.5 0 a2.5 2.5 0 0 0 0 5 c.28 0 .5 .22 .5 .5 a2.5 2.5 0 1 0 5 0 c0 -.81 -.7 -1.8 0 -2.5 Z"))),
            Item("brain", trKey("Therapie"), icon("brain", listOf("M12 18 V5", "M15 13 a4.17 4.17 0 0 1 -3 -4 4.17 4.17 0 0 1 -3 4", "M17.707 6.294 A3 3 0 1 0 12 5 a3 3 0 1 0 -5.707 1.294", "M17.996 5.125 a4 4 0 0 1 2.526 5.77", "M18 18 a4 4 0 0 0 2 -7.465", "M19.967 17.482 a4 4 0 1 1 -7.967 .517 4 4 0 1 1 -7.967 -.517", "M6 18 a4 4 0 0 1 -2 -7.465", "M6.004 5.125 a4 4 0 0 0 -2.526 5.77"))),
            Item("cigarette", trKey("Tabak"), icon("cigarette", listOf("M17 12 H3 a1 1 0 0 0 -1 1 v2 a1 1 0 0 0 1 1 h14", "M18 8 c0 -2.5 -2 -2.5 -2 -5", "M21 16 a1 1 0 0 0 1 -1 v-2 a1 1 0 0 0 -1 -1", "M22 8 c0 -2.5 -2 -2.5 -2 -5", "M7 12 v4"))),
        ),
        trKey("Familie und Geschenke") to listOf(
            Item("people", trKey("Zwei Personen"), icon("people", listOf("M16 21 v-2 a4 4 0 0 0 -4 -4 H6 a4 4 0 0 0 -4 4 v2", "M16 3.128 a4 4 0 0 1 0 7.744", "M22 21 v-2 a4 4 0 0 0 -3 -3.87", "M5 7 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 z"))),
            Item("paw", trKey("Pfote"), icon("paw", listOf("M9 4 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z", "M16 8 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z", "M18 16 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z", "M9 10 a5 5 0 0 1 5 5 v3.5 a3.5 3.5 0 0 1 -6.84 1.045 q-.64 -2.065 -2.7 -2.705 A3.5 3.5 0 0 1 5.5 10 Z"))),
            Item("gift", trKey("Geschenk"), icon("gift", listOf("M12 7 v14", "M20 11 v8 a2 2 0 0 1 -2 2 H6 a2 2 0 0 1 -2 -2 v-8", "M7.5 7 a1 1 0 0 1 0 -5 A4.8 8 0 0 1 12 7 a4.8 8 0 0 1 4.5 -5 1 1 0 0 1 0 5", "M4 7 h16 a1 1 0 0 1 1 1 v2 a1 1 0 0 1 -1 1 h-16 a1 1 0 0 1 -1 -1 v-2 a1 1 0 0 1 1 -1 z"))),
            Item("donate", trKey("Handschlag"), icon("donate", listOf("M19.414 14.414 C21 12.828 22 11.5 22 9.5 a5.5 5.5 0 0 0 -9.591 -3.676 .6 .6 0 0 1 -.818 .001 A5.5 5.5 0 0 0 2 9.5 c0 2.3 1.5 4 3 5.5 l5.535 5.362 a2 2 0 0 0 2.879 .052 2.12 2.12 0 0 0 -.004 -3 2.124 2.124 0 1 0 3 -3 2.124 2.124 0 0 0 3.004 0 2 2 0 0 0 0 -2.828 l-1.881 -1.882 a2.41 2.41 0 0 0 -3.409 0 l-1.71 1.71 a2 2 0 0 1 -2.828 0 2 2 0 0 1 0 -2.828 l2.823 -2.762"))),
            Item("baby", trKey("Kinder"), icon("baby", listOf("M10 16 c.5 .3 1.2 .5 2 .5 s1.5 -.2 2 -.5", "M15 12 h.01", "M19.38 6.813 A9 9 0 0 1 20.8 10.2 a2 2 0 0 1 0 3.6 9 9 0 0 1 -17.6 0 2 2 0 0 1 0 -3.6 A9 9 0 0 1 12 3 c2 0 3.5 1.1 3.5 2.5 s-.9 2.5 -2 2.5 c-.8 0 -1.5 -.4 -1.5 -1", "M9 12 h.01"))),
            Item("party-popper", trKey("Feste"), icon("party-popper", listOf("M10 2.015 a3 3 0 0 1 .836 3.216", "M14.53 8.849 c0 -.798 .37 -1.596 1.755 -1.596 1.126 0 1.855 -.515 1.855 -1.684 C18.153 2.948 20.6 2 22 2", "M15 2 h.01", "M21 16 h.01", "M22 11.764 a3 3 0 0 0 -4.246 .247", "M22 7 h.01", "M3.828 15.828 8.13 20.13", "m5.46 11.462 7.001 7", "M6 3 h.01", "M6.591 8.465 a1 1 0 0 1 1.585 -.249 l7.595 7.454 a1 1 0 0 1 -.341 1.646 l-12.134 4.68 A1 1 0 0 1 2 20.713 L6.54 8.579 z"))),
            Item("heart", trKey("Partnerschaft"), icon("heart", listOf("M2 9.5 a5.5 5.5 0 0 1 9.591 -3.676 .56 .56 0 0 0 .818 0 A5.49 5.49 0 0 1 22 9.5 c0 2.29 -1.5 4 -3 5.5 l-5.492 5.313 a2 2 0 0 1 -3 .019 L5 15 c-1.5 -1.5 -3 -3.2 -3 -5.5"))),
            Item("cake", trKey("Geburtstag"), icon("cake", listOf("M20 21 v-8 a2 2 0 0 0 -2 -2 H6 a2 2 0 0 0 -2 2 v8", "M4 16 s.5 -1 2 -1 2.5 2 4 2 2.5 -2 4 -2 2.5 2 4 2 2 -1 2 -1", "M2 21 h20", "M7 8 v3", "M12 8 v3", "M17 8 v3", "M7 4 h.01", "M12 4 h.01", "M17 4 h.01"))),
            Item("gem", trKey("Hochzeit"), icon("gem", listOf("M10.5 3 8 9 l4 13 4 -13 -2.5 -6", "M17 3 a2 2 0 0 1 1.6 .8 l3 4 a2 2 0 0 1 .013 2.382 l-7.99 10.986 a2 2 0 0 1 -3.247 0 l-7.99 -10.986 A2 2 0 0 1 2.4 7.8 l2.998 -3.997 A2 2 0 0 1 7 3 z", "M2 9 h20"))),
            Item("toy-brick", trKey("Spielzeug"), icon("toy-brick", listOf("M4 8 h16 a1 1 0 0 1 1 1 v10 a1 1 0 0 1 -1 1 h-16 a1 1 0 0 1 -1 -1 v-10 a1 1 0 0 1 1 -1 z", "M10 8 V5 c0 -.6 -.4 -1 -1 -1 H6 a1 1 0 0 0 -1 1 v3", "M19 8 V5 c0 -.6 -.4 -1 -1 -1 h-3 a1 1 0 0 0 -1 1 v3"))),
            Item("school", trKey("Schule"), icon("school", listOf("M14 21 v-3 a2 2 0 0 0 -4 0 v3", "M18 4.933 V21", "m4 6 7.106 -3.79 a2 2 0 0 1 1.788 0 L20 6", "m6 11 -3.52 2.147 a1 1 0 0 0 -.48 .854 V19 a2 2 0 0 0 2 2 h16 a2 2 0 0 0 2 -2 v-5 a1 1 0 0 0 -.48 -.853 L18 11", "M6 4.933 V21", "M10 9 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z"))),
            Item("dog", trKey("Hund"), icon("dog", listOf("M11.25 16.25 h1.5 L12 17 z", "M16 14 v.5", "M4.42 11.247 A13.2 13.2 0 0 0 4 14.556 C4 18.728 7.582 21 12 21 s8 -2.272 8 -6.444 a11.7 11.7 0 0 0 -.493 -3.309", "M8 14 v.5", "M8.5 8.5 c-.384 1.05 -1.083 2.028 -2.344 2.5 -1.931 .722 -3.576 -.297 -3.656 -1 -.113 -.994 1.177 -6.53 4 -7 1.923 -.321 3.651 .845 3.651 2.235 A7.5 7.5 0 0 1 14 5.277 c0 -1.39 1.844 -2.598 3.767 -2.277 2.823 .47 4.113 6.006 4 7 -.08 .703 -1.725 1.722 -3.656 1 -1.261 -.472 -1.855 -1.45 -2.239 -2.5"))),
            Item("cat", trKey("Katze"), icon("cat", listOf("M12 5 c.67 0 1.35 .09 2 .26 1.78 -2 5.03 -2.84 6.42 -2.26 1.4 .58 -.42 7 -.42 7 .57 1.07 1 2.24 1 3.44 C21 17.9 16.97 21 12 21 s-9 -3 -9 -7.56 c0 -1.25 .5 -2.4 1 -3.44 0 0 -1.89 -6.42 -.5 -7 s4.72 .23 6.5 2.23 A9 9 0 0 1 12 5", "M8 14 v.5", "M16 14 v.5", "M11.25 16.25 h1.5 L12 17 z"))),
            Item("church", trKey("Kirche"), icon("church", listOf("M10 9 h4", "M12 7 v5", "M14 21 v-3 a2 2 0 0 0 -4 0 v3", "m18 9 3.52 2.147 a1 1 0 0 1 .48 .854 V19 a2 2 0 0 1 -2 2 H4 a2 2 0 0 1 -2 -2 v-6.999 a1 1 0 0 1 .48 -.854 L6 9", "M6 21 V7 a1 1 0 0 1 .376 -.782 l5 -3.999 a1 1 0 0 1 1.249 .001 l5 4 A1 1 0 0 1 18 7 v14"))),
        ),
        trKey("Freizeit") to listOf(
            Item("ticket", trKey("Ticket"), icon("ticket", listOf("M2 9 a3 3 0 0 1 0 6 v2 a2 2 0 0 0 2 2 h16 a2 2 0 0 0 2 -2 v-2 a3 3 0 0 1 0 -6 V7 a2 2 0 0 0 -2 -2 H4 a2 2 0 0 0 -2 2 Z", "M13 5 v2", "M13 17 v2", "M13 11 v2"))),
            Item("book", trKey("Buch"), icon("book", listOf("M12 5 v16", "M20.001 19 A2 2 0 0 0 22 17 V5 a2 2 0 0 0 -1.999 -2 L16 3.002 A5 5 0 0 0 12 5 a5 5 0 0 0 -4 -2 H4 a2 2 0 0 0 -2 2 v12 a2 2 0 0 0 1.999 2 H8 a5 5 0 0 1 4 2 5 5 0 0 1 4 -2 z"))),
            Item("tv", trKey("Streaming"), icon("tv", listOf("m17 2 -5 5 -5 -5", "M4 7 h16 a2 2 0 0 1 2 2 v11 a2 2 0 0 1 -2 2 h-16 a2 2 0 0 1 -2 -2 v-11 a2 2 0 0 1 2 -2 z"))),
            Item("music", trKey("Musik"), icon("music", listOf("M21 16 V3 a1 1 0 0 0 -1.28 -.96 l-10 2.917 a1 1 0 0 0 -.72 .96 V19", "M15 16 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 z", "M3 19 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 z"))),
            Item("gamepad-2", trKey("Games"), icon("gamepad-2", listOf("M6 11 L10 11", "M8 9 L8 13", "M15 12 L15.01 12", "M18 10 L18.01 10", "M17.32 5 H6.68 a4 4 0 0 0 -3.978 3.59 l-.017 .152 C2.604 9.416 2 14.456 2 16 a3 3 0 0 0 3 3 c1 0 1.5 -.5 2 -1 l1.414 -1.414 A2 2 0 0 1 9.828 16 h4.344 a2 2 0 0 1 1.414 .586 L17 18 c.5 .5 1 1 2 1 a3 3 0 0 0 3 -3 c0 -1.545 -.604 -6.584 -.685 -7.258 q-.01 -.075 -.017 -.151 A4 4 0 0 0 17.32 5"))),
            Item("palette", trKey("Hobby"), icon("palette", listOf("M12 22 a1 1 0 0 1 0 -20 10 9 0 0 1 10 9 5 5 0 0 1 -5 5 h-2.25 a1.75 1.75 0 0 0 -1.4 2.8 l.3 .4 a1.75 1.75 0 0 1 -1.4 2.8 z", "M13 6.5 a0.5 0.5 0 1 0 1 0 a0.5 0.5 0 1 0 -1 0 z", "M17 10.5 a0.5 0.5 0 1 0 1 0 a0.5 0.5 0 1 0 -1 0 z", "M6 12.5 a0.5 0.5 0 1 0 1 0 a0.5 0.5 0 1 0 -1 0 z", "M8 7.5 a0.5 0.5 0 1 0 1 0 a0.5 0.5 0 1 0 -1 0 z"))),
            Item("mountain-snow", trKey("Berge, Ski"), icon("mountain-snow", listOf("m4.557 12.585 3.161 3.1 a1 1 0 0 0 1.475 -.082 l1.835 -2.248 a1 1 0 0 1 1.49 -.068 l1.407 1.438 a1 1 0 0 0 1.347 .076 l3.821 -3.114", "M9.895 2.553 a1 1 0 0 0 -1.777 -.021 l-.06 .135 -6 17 A1 1 0 0 0 3.001 21 h18 a1 1 0 0 0 .941 -1.336 l-5 -14 a1 1 0 0 0 -1.717 -.296 l-1.208 1.993 a1 1 0 0 1 -1.752 -.067 z"))),
            Item("clapperboard", trKey("Kino"), icon("clapperboard", listOf("m12.296 3.464 3.02 3.956", "M20.2 6 3 11 l-.9 -2.4 c-.3 -1.1 .3 -2.2 1.3 -2.5 l13.5 -4 c1.1 -.3 2.2 .3 2.5 1.3 z", "M3 11 h18 v8 a2 2 0 0 1 -2 2 H5 a2 2 0 0 1 -2 -2 z", "m6.18 5.276 3.1 3.899"))),
            Item("camera", trKey("Foto"), icon("camera", listOf("M13.997 4 a2 2 0 0 1 1.76 1.05 l.486 .9 A2 2 0 0 0 18.003 7 H20 a2 2 0 0 1 2 2 v9 a2 2 0 0 1 -2 2 H4 a2 2 0 0 1 -2 -2 V9 a2 2 0 0 1 2 -2 h1.997 a2 2 0 0 0 1.759 -1.048 l.489 -.904 A2 2 0 0 1 10.004 4 z", "M9 13 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 z"))),
            Item("newspaper", trKey("Zeitung"), icon("newspaper", listOf("M15 18 h-5", "M18 14 h-8", "M4 22 h16 a2 2 0 0 0 2 -2 V4 a2 2 0 0 0 -2 -2 H8 a2 2 0 0 0 -2 2 v16 a2 2 0 0 1 -4 0 v-9 a2 2 0 0 1 2 -2 h2", "M11 6 h6 a1 1 0 0 1 1 1 v2 a1 1 0 0 1 -1 1 h-6 a1 1 0 0 1 -1 -1 v-2 a1 1 0 0 1 1 -1 z"))),
            Item("volleyball", trKey("Verein"), icon("volleyball", listOf("M11 7 a16 16 20 0 1 10.98 4.362", "M12 12 a13 13 0 0 1 -8.66 5", "M16.83 13.634 a16 16 0 0 1 -9.267 7.328", "M20.66 17 A13 13 0 0 0 12 12 a13 13 0 0 1 0 -10", "M8.17 15.366 a16 16 0 0 1 -1.713 -11.69", "M2 12 a10 10 0 1 0 20 0 a10 10 0 1 0 -20 0 z"))),
            Item("waves-ladder", trKey("Badi"), icon("waves-ladder", listOf("M19 5 a2 2 0 0 0 -2 2 v11", "M2 18 c.6 .5 1.2 1 2.5 1 2.5 0 2.5 -2 5 -2 2.6 0 2.4 2 5 2 2.5 0 2.5 -2 5 -2 1.3 0 1.9 .5 2.5 1", "M7 13 h10", "M7 9 h10", "M9 5 a2 2 0 0 0 -2 2 v11"))),
            Item("tent", trKey("Camping"), icon("tent", listOf("M3.5 21 14 3", "M20.5 21 10 3", "M15.5 21 12 15 l-3.5 6", "M2 21 h20"))),
            Item("dices", trKey("Lotto"), icon("dices", listOf("M4 10 h8 a2 2 0 0 1 2 2 v8 a2 2 0 0 1 -2 2 h-8 a2 2 0 0 1 -2 -2 v-8 a2 2 0 0 1 2 -2 z", "m17.92 14 3.5 -3.5 a2.24 2.24 0 0 0 0 -3 l-5 -4.92 a2.24 2.24 0 0 0 -3 0 L10 6", "M6 18 h.01", "M10 14 h.01", "M15 6 h.01", "M18 9 h.01"))),
        ),
        trKey("Einkaufen und Technik") to listOf(
            Item("shirt", trKey("T-Shirt"), icon("shirt", listOf("M20.38 3.46 16 2 a4 4 0 0 1 -8 0 L3.62 3.46 a2 2 0 0 0 -1.34 2.23 l.58 3.47 a1 1 0 0 0 .99 .84 H6 v10 c0 1.1 .9 2 2 2 h8 a2 2 0 0 0 2 -2 V10 h2.15 a1 1 0 0 0 .99 -.84 l.58 -3.47 a2 2 0 0 0 -1.34 -2.23"))),
            Item("phone", trKey("Handy"), icon("phone", listOf("M8 2 h8 a2 2 0 0 1 2 2 v16 a2 2 0 0 1 -2 2 h-8 a2 2 0 0 1 -2 -2 v-16 a2 2 0 0 1 2 -2 z", "M12 18 h.01"))),
            Item("wifi", trKey("WLAN"), icon("wifi", listOf("M12 20 h.01", "M2 8.82 a15 15 0 0 1 20 0", "M5 12.859 a10 10 0 0 1 14 0", "M8.5 16.429 a5 5 0 0 1 7 0"))),
            Item("shopping-bag", trKey("Shopping"), icon("shopping-bag", listOf("M16 10 a4 4 0 0 1 -8 0", "M3.103 6.034 h17.794", "M3.4 5.467 a2 2 0 0 0 -.4 1.2 V20 a2 2 0 0 0 2 2 h14 a2 2 0 0 0 2 -2 V6.667 a2 2 0 0 0 -.4 -1.2 l-2 -2.667 A2 2 0 0 0 17 2 H7 a2 2 0 0 0 -1.6 .8 z"))),
            Item("laptop", trKey("Elektronik"), icon("laptop", listOf("M18 5 a2 2 0 0 1 2 2 v8.526 a2 2 0 0 0 .212 .897 l1.068 2.127 a1 1 0 0 1 -.9 1.45 H3.62 a1 1 0 0 1 -.9 -1.45 l1.068 -2.127 A2 2 0 0 0 4 15.526 V7 a2 2 0 0 1 2 -2 z", "M20.054 15.987 H3.946"))),
            Item("repeat", trKey("Abos"), icon("repeat", listOf("m17 2 4 4 -4 4", "M3 11 v-1 a4 4 0 0 1 4 -4 h14", "m7 22 -4 -4 4 -4", "M21 13 v1 a4 4 0 0 1 -4 4 H3"))),
            Item("footprints", trKey("Schuhe"), icon("footprints", listOf("M4 16 v-2.38 C4 11.5 2.97 10.5 3 8 c.03 -2.72 1.49 -6 4.5 -6 C9.37 2 10 3.8 10 5.5 c0 3.11 -2 5.66 -2 8.68 V16 a2 2 0 1 1 -4 0", "M20 20 v-2.38 c0 -2.12 1.03 -3.12 1 -5.62 -.03 -2.72 -1.49 -6 -4.5 -6 C14.63 6 14 7.8 14 9.5 c0 3.11 2 5.66 2 8.68 V20 a2 2 0 1 0 4 0", "M16 17 h4", "M4 13 h4"))),
            Item("handbag", trKey("Taschen"), icon("handbag", listOf("M2.048 18.566 A2 2 0 0 0 4 21 h16 a2 2 0 0 0 1.952 -2.434 l-2 -9 A2 2 0 0 0 18 8 H6 a2 2 0 0 0 -1.952 1.566 z", "M8 11 V6 a4 4 0 0 1 8 0 v5"))),
            Item("watch", trKey("Uhren"), icon("watch", listOf("M12 10 v2.2 l1.6 1", "m16.13 7.66 -.81 -4.05 a2 2 0 0 0 -2 -1.61 h-2.68 a2 2 0 0 0 -2 1.61 l-.78 4.05", "m7.88 16.36 .8 4 a2 2 0 0 0 2 1.61 h2.72 a2 2 0 0 0 2 -1.61 l.81 -4.05", "M6 12 a6 6 0 1 0 12 0 a6 6 0 1 0 -12 0 z"))),
            Item("package", trKey("Pakete"), icon("package", listOf("M11 21.73 a2 2 0 0 0 2 0 l7 -4 A2 2 0 0 0 21 16 V8 a2 2 0 0 0 -1 -1.73 l-7 -4 a2 2 0 0 0 -2 0 l-7 4 A2 2 0 0 0 3 8 v8 a2 2 0 0 0 1 1.73 z", "M12 22 V12", "M3.29 7 12 12 20.71 7", "m7.5 4.27 9 5.15"))),
            Item("headphones", trKey("Audio"), icon("headphones", listOf("M3 14 h3 a2 2 0 0 1 2 2 v3 a2 2 0 0 1 -2 2 H5 a2 2 0 0 1 -2 -2 v-7 a9 9 0 0 1 18 0 v7 a2 2 0 0 1 -2 2 h-1 a2 2 0 0 1 -2 -2 v-3 a2 2 0 0 1 2 -2 h3"))),
            Item("printer", trKey("Büro"), icon("printer", listOf("M6 18 H4 a2 2 0 0 1 -2 -2 v-5 a2 2 0 0 1 2 -2 h16 a2 2 0 0 1 2 2 v5 a2 2 0 0 1 -2 2 h-2", "M6 9 V3 a1 1 0 0 1 1 -1 h10 a1 1 0 0 1 1 1 v6", "M7 14 h10 a1 1 0 0 1 1 1 v6 a1 1 0 0 1 -1 1 h-10 a1 1 0 0 1 -1 -1 v-6 a1 1 0 0 1 1 -1 z"))),
            Item("cloud", trKey("Cloud"), icon("cloud", listOf("M17.5 19 H9 a7 7 0 1 1 6.71 -9 h1.79 a4.5 4.5 0 1 1 0 9"))),
            Item("bot", trKey("KI-Dienste"), icon("bot", listOf("M12 8 V4 H8", "M6 8 h12 a2 2 0 0 1 2 2 v8 a2 2 0 0 1 -2 2 h-12 a2 2 0 0 1 -2 -2 v-8 a2 2 0 0 1 2 -2 z", "M2 14 h2", "M20 14 h2", "M15 13 v2", "M9 13 v2"))),
        ),
        trKey("Geld und Arbeit") to listOf(
            Item("wallet", trKey("Portemonnaie"), icon("wallet", listOf("M19 7 V4 a1 1 0 0 0 -1 -1 H5 a2 2 0 0 0 0 4 h15 a1 1 0 0 1 1 1 v4 h-3 a2 2 0 0 0 0 4 h3 a1 1 0 0 0 1 -1 v-2 a1 1 0 0 0 -1 -1", "M3 5 v14 a2 2 0 0 0 2 2 h15 a1 1 0 0 0 1 -1 v-4"))),
            Item("coins", trKey("Geldhand"), icon("coins", listOf("M11 15 h2 a2 2 0 1 0 0 -4 h-3 c-.6 0 -1.1 .2 -1.4 .6 L3 17", "m7 21 1.6 -1.4 c.3 -.4 .8 -.6 1.4 -.6 h4 c1.1 0 2.1 -.4 2.8 -1.2 l4.6 -4.4 a2 2 0 0 0 -2.75 -2.91 l-4.2 3.9", "m2 16 6 6", "M13.1 9 a2.9 2.9 0 1 0 5.8 0 a2.9 2.9 0 1 0 -5.8 0 z", "M3 5 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 z"))),
            Item("piggy", trKey("Sparschwein"), icon("piggy", listOf("M11 17 h3 v2 a1 1 0 0 0 1 1 h2 a1 1 0 0 0 1 -1 v-3 a3.16 3.16 0 0 0 2 -2 h1 a1 1 0 0 0 1 -1 v-2 a1 1 0 0 0 -1 -1 h-1 a5 5 0 0 0 -2 -4 V3 a4 4 0 0 0 -3.2 1.6 l-.3 .4 H11 a6 6 0 0 0 -6 6 v1 a5 5 0 0 0 2 4 v3 a1 1 0 0 0 1 1 h2 a1 1 0 0 0 1 -1 z", "M16 10 h.01", "M2 8 v1 a2 2 0 0 0 2 2 h1"))),
            Item("percent", trKey("Prozent"), icon("percent", listOf("M19 5 L5 19", "M4 6.5 a2.5 2.5 0 1 0 5 0 a2.5 2.5 0 1 0 -5 0 z", "M15 17.5 a2.5 2.5 0 1 0 5 0 a2.5 2.5 0 1 0 -5 0 z"))),
            Item("tax", trKey("Amtsgebäude"), icon("tax", listOf("M10 18 v-7", "M11.119 2.205 a2 2 0 0 1 1.762 0 l7.84 3.846 A.5 .5 0 0 1 20.5 7 h-17 a.5 .5 0 0 1 -.22 -.949 z", "M14 18 v-7", "M18 18 v-7", "M3 22 h18", "M6 18 v-7"))),
            Item("shield", trKey("Schild"), icon("shield", listOf("M20 13 c0 5 -3.5 7.5 -7.66 8.95 a1 1 0 0 1 -.67 -.01 C7.5 20.5 4 18 4 13 V6 a1 1 0 0 1 1 -1 c2 0 4.5 -1.2 6.24 -2.72 a1.17 1.17 0 0 1 1.52 0 C14.51 3.81 17 5 19 5 a1 1 0 0 1 1 1 z", "m9 12 2 2 4 -4"))),
            Item("refund", trKey("Pfeil zurück"), icon("refund", listOf("M9 14 4 9 l5 -5", "M4 9 h10.5 a5.5 5.5 0 0 1 5.5 5.5 5.5 5.5 0 0 1 -5.5 5.5 H11"))),
            Item("sparkles", trKey("Funkeln"), icon("sparkles", listOf("M11.017 2.814 a1 1 0 0 1 1.966 0 l1.051 5.558 a2 2 0 0 0 1.594 1.594 l5.558 1.051 a1 1 0 0 1 0 1.966 l-5.558 1.051 a2 2 0 0 0 -1.594 1.594 l-1.051 5.558 a1 1 0 0 1 -1.966 0 l-1.051 -5.558 a2 2 0 0 0 -1.594 -1.594 l-5.558 -1.051 a1 1 0 0 1 0 -1.966 l5.558 -1.051 a2 2 0 0 0 1.594 -1.594 z", "M20 2 v4", "M22 4 h-4", "M2 20 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z"))),
            Item("bitcoin", trKey("Bitcoin"), AppIcons.BitcoinLogo),
            Item("receipt-text", trKey("Rechnungen"), icon("receipt-text", listOf("M13 16 H8", "M14 8 H8", "M16 12 H8", "M4 3 a1 1 0 0 1 1 -1 1.3 1.3 0 0 1 .7 .2 l.933 .6 a1.3 1.3 0 0 0 1.4 0 l.934 -.6 a1.3 1.3 0 0 1 1.4 0 l.933 .6 a1.3 1.3 0 0 0 1.4 0 l.933 -.6 a1.3 1.3 0 0 1 1.4 0 l.934 .6 a1.3 1.3 0 0 0 1.4 0 l.933 -.6 A1.3 1.3 0 0 1 19 2 a1 1 0 0 1 1 1 v18 a1 1 0 0 1 -1 1 1.3 1.3 0 0 1 -.7 -.2 l-.933 -.6 a1.3 1.3 0 0 0 -1.4 0 l-.934 .6 a1.3 1.3 0 0 1 -1.4 0 l-.933 -.6 a1.3 1.3 0 0 0 -1.4 0 l-.933 .6 a1.3 1.3 0 0 1 -1.4 0 l-.934 -.6 a1.3 1.3 0 0 0 -1.4 0 l-.933 .6 a1.3 1.3 0 0 1 -.7 .2 1 1 0 0 1 -1 -1 z"))),
            Item("credit-card", trKey("Kredit"), icon("credit-card", listOf("M4 5 h16 a2 2 0 0 1 2 2 v10 a2 2 0 0 1 -2 2 h-16 a2 2 0 0 1 -2 -2 v-10 a2 2 0 0 1 2 -2 z", "M2 10 L22 10", "M6 14 h2"))),
            Item("trending-up", trKey("Anlagen"), icon("trending-up", listOf("M16 7 h6 v6", "m22 7 -8.5 8.5 -5 -5 L2 17"))),
            Item("graduation-cap", trKey("Weiterbildung"), icon("graduation-cap", listOf("M21.42 10.922 a1 1 0 0 0 -.019 -1.838 L12.83 5.18 a2 2 0 0 0 -1.66 0 L2.6 9.08 a1 1 0 0 0 0 1.832 l8.57 3.908 a2 2 0 0 0 1.66 0 z", "M22 10 v6", "M6 12.5 V16 a6 3 0 0 0 12 0 v-3.5"))),
            Item("banknote", trKey("Bargeld"), icon("banknote", listOf("M4 6 h16 a2 2 0 0 1 2 2 v8 a2 2 0 0 1 -2 2 h-16 a2 2 0 0 1 -2 -2 v-8 a2 2 0 0 1 2 -2 z", "M10 12 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 z", "M6 12 h.01 M18 12 h.01"))),
            Item("umbrella", trKey("Vorsorge"), icon("umbrella", listOf("M12 13 v7 a2 2 0 0 0 4 0", "M12 2 v2", "M20.992 13 a1 1 0 0 0 .97 -1.274 10.284 10.284 0 0 0 -19.923 0 A1 1 0 0 0 3 13 z"))),
            Item("building-2", trKey("Firma"), icon("building-2", listOf("M10 12 h4", "M10 8 h4", "M14 21 v-3 a2 2 0 0 0 -4 0 v3", "M6 10 H4 a2 2 0 0 0 -2 2 v7 a2 2 0 0 0 2 2 h16 a2 2 0 0 0 2 -2 V9 a2 2 0 0 0 -2 -2 h-2", "M6 21 V5 a2 2 0 0 1 2 -2 h8 a2 2 0 0 1 2 2 v16"))),
            Item("file-text", trKey("Verträge"), icon("file-text", listOf("M6 22 a2 2 0 0 1 -2 -2 V4 a2 2 0 0 1 2 -2 h8 a2.4 2.4 0 0 1 1.704 .706 l3.588 3.588 A2.4 2.4 0 0 1 20 8 v12 a2 2 0 0 1 -2 2 z", "M14 2 v5 a1 1 0 0 0 1 1 h5", "M10 9 H8", "M16 13 H8", "M16 17 H8"))),
            Item("scale", trKey("Recht"), icon("scale", listOf("M12 3 v18", "m19 8 3 8 a5 5 0 0 1 -6 0 z V7", "M3 7 h1 a17 17 0 0 0 8 -2 17 17 0 0 0 8 2 h1", "m5 8 3 8 a5 5 0 0 1 -6 0 z V7", "M7 21 h10"))),
            Item("mail", trKey("Post"), icon("mail", listOf("m22 7 -8.991 5.727 a2 2 0 0 1 -2.009 0 L2 7", "M4 4 h16 a2 2 0 0 1 2 2 v12 a2 2 0 0 1 -2 2 h-16 a2 2 0 0 1 -2 -2 v-12 a2 2 0 0 1 2 -2 z"))),
            Item("star", trKey("Wichtig"), icon("star", listOf("M11.525 2.295 a.53 .53 0 0 1 .95 0 l2.31 4.679 a2.12 2.12 0 0 0 1.595 1.16 l5.166 .756 a.53 .53 0 0 1 .294 .904 l-3.736 3.638 a2.12 2.12 0 0 0 -.611 1.878 l.882 5.14 a.53 .53 0 0 1 -.771 .56 l-4.618 -2.428 a2.12 2.12 0 0 0 -1.973 0 L6.396 21.01 a.53 .53 0 0 1 -.77 -.56 l.881 -5.139 a2.12 2.12 0 0 0 -.611 -1.879 L2.16 9.795 a.53 .53 0 0 1 .294 -.906 l5.165 -.755 a2.12 2.12 0 0 0 1.597 -1.16 z"))),
            Item("dots", trKey("Drei Punkte"), icon("dots", listOf("M11 12 a1 1 0 1 0 2 0 a1 1 0 1 0 -2 0 z", "M18 12 a1 1 0 1 0 2 0 a1 1 0 1 0 -2 0 z", "M4 12 a1 1 0 1 0 2 0 a1 1 0 1 0 -2 0 z"))),
        ),
    )
    val all: List<Item> = groups.flatMap { it.second }
    private val byKey = all.associateBy { it.key }
    val Default: Item get() = byKey.getValue("dots")
    fun of(key: String?): Item? = key?.let { byKey[it] }

    /**
     * Wörter im Namen einer Kategorie, die erste passende Zeile gilt. Leerschlag davor = Wortanfang, danach = Wortende
     * (sonst fände «zug» den Umzug, «bar» das Bargeld und «sport» den Transport).
     */
    private val rules: List<Pair<String, String>> = listOf(
        "bitcoin" to "bitcoin",
        "rückerstatt" to "refund", "rückzahl" to "refund", "anteil" to "refund",
        "bonus" to "sparkles", "13." to "sparkles",
        "lohn" to "wallet", "gehalt" to "wallet",
        "nebenein" to "coins", "nebenverdienst" to "coins",
        "taschengeld" to "banknote", "bargeld" to "banknote", "bancomat" to "banknote",
        "umzug" to "truck", "transport" to "truck", "zügel" to "truck",
        "sparziel" to "piggy", "sparkonto" to "piggy",
        "geschenk" to "gift",
        "haushaltskonto" to "people", "gemeinsam" to "people",
        "tierarzt" to "paw", "haustier" to "paw",
        "spielzeug" to "toy-brick",
        "kinder" to "baby", "kita " to "baby", "krippe" to "baby", "baby" to "baby", "windel" to "baby",
        "krankenkasse" to "health", "krankenversicherung" to "health", "gesundheit" to "health",
        "versicherung" to "shield",
        "steuer" to "tax",
        "parkier" to "square-parking", "parkplatz" to "square-parking", "parkhaus" to "square-parking", "parking" to "square-parking",
        "e auto" to "ev-charger", "elektroauto" to "ev-charger", "ladestation" to "ev-charger", "ladekarte" to "ev-charger",
        "wohn" to "house", "hypothek" to "house",
        "miete" to "key-round",
        "heiz" to "flame", "gas " to "flame",
        "haushalt" to "washing-machine", "wäsche" to "washing-machine",
        "znüni" to "sandwich", "zvieri" to "sandwich", "zmittag" to "sandwich", "mittagessen" to "sandwich", "lunch" to "sandwich", "kantine" to "sandwich",
        "take away" to "pizza", "takeaway" to "pizza", "pizza" to "pizza", "kebab" to "pizza", "lieferdienst" to "pizza",
        "bäcker" to "croissant", "brot" to "croissant",
        "metzger" to "beef", "fleisch" to "beef",
        "früchte" to "apple", "gemüse" to "apple", " obst" to "apple",
        "süss" to "candy", "schoggi" to "candy",
        "glace" to "ice-cream-cone", "gelat" to "ice-cream-cone",
        "getränk" to "cup-soda",
        "lebensmittel" to "basket", "einkauf" to "basket", "supermarkt" to "basket",
        "restaurant" to "cutlery", "ausgang" to "cutlery",
        "kaffee" to "coffee", "café" to "coffee",
        " bier" to "beer",
        " bar " to "wine", " bars " to "wine", " wein" to "wine", "apéro" to "wine",
        "bergbahn" to "cable-car", "seilbahn" to "cable-car", "skiabo" to "cable-car", "skipass" to "cable-car",
        " velo" to "bike", "fahrrad" to "bike", "e bike" to "bike",
        "motorrad" to "motorbike", "töff" to "motorbike", "roller" to "motorbike",
        "taxi" to "car-taxi-front", " uber " to "car-taxi-front",
        "verkehr" to "car", "auto" to "car", "fahrschul" to "car", "fahrstund" to "car",
        " bus " to "bus", " busse " to "bus",
        " öv " to "train", " zug " to "train", " züge" to "train", " bahn" to "train", " sbb " to "train", " halbtax" to "train", " generalabo" to "train", " ga " to "train",
        "tank" to "fuel", "benzin" to "fuel", "diesel" to "fuel",
        "ausflug" to "ticket", "ausflüge" to "ticket", "freizeit" to "ticket",
        " flug" to "plane", " flüge" to "plane",
        "schiff" to "ship", "fähre" to "ship", "kreuzfahrt" to "ship",
        "hotel" to "bed-double", "unterkunft" to "bed-double", "airbnb" to "bed-double",
        "zahn" to "dental", "dental" to "dental",
        "optiker" to "glasses", "brille" to "glasses", "linsen" to "glasses",
        "medikament" to "pill", "apothek" to "pill",
        "spital" to "hospital",
        "impf" to "syringe",
        "physio" to "bone", "massage" to "bone",
        "therapie" to "brain", "psycho" to "brain", "coaching" to "brain",
        "arzt" to "stethoscope", "ärzt" to "stethoscope",
        "coiffeur" to "scissors", "friseur" to "scissors", "frisör" to "scissors", "haare" to "scissors", "barbier" to "scissors",
        "kosmetik" to "perfume", "parfum" to "perfume", "parfüm" to "perfume", "beauty" to "perfume", "make up" to "perfume",
        "körperpflege" to "bath", "drogerie" to "bath", "hygiene" to "bath",
        "tabak" to "cigarette", "zigarett" to "cigarette", "rauch" to "cigarette", "snus" to "cigarette",
        "telefon" to "phone", "handy" to "phone", "natel" to "phone", "mobile" to "phone",
        "internet" to "wifi", "wlan" to "wifi",
        " kino" to "clapperboard",
        "streaming" to "tv", "netflix" to "tv", "fernseh" to "tv", " tv " to "tv", " serafe" to "tv",
        "musik" to "music", "spotify" to "music", "konzert" to "music", "instrument" to "music",
        " game" to "gamepad-2", "gaming" to "gamepad-2", "playstation" to "gamepad-2", "nintendo" to "gamepad-2",
        " foto" to "camera", "kamera" to "camera",
        "zeitung" to "newspaper", "zeitschrift" to "newspaper",
        " badi " to "waves-ladder", "schwimm" to "waves-ladder", "hallenbad" to "waves-ladder",
        "camping" to "tent", "zelt" to "tent",
        " ski " to "mountain-snow", " berg" to "mountain-snow", "wander" to "mountain-snow", "snowboard" to "mountain-snow",
        "lotto" to "dices", "glücksspiel" to "dices", "casino" to "dices",
        "verein" to "volleyball", "fussball" to "volleyball", "volleyball" to "volleyball", "tennis" to "volleyball",
        " ki " to "bot", "chatgpt" to "bot", "claude" to "bot",
        "cloud" to "cloud",
        "hobby" to "palette", "basteln" to "palette",
        " abo" to "repeat",
        "sport" to "dumbbell", "fitness" to "dumbbell", " gym " to "dumbbell",
        "schuh" to "footprints",
        "tasche" to "handbag",
        " uhr " to "watch", "uhren" to "watch",
        "kleid" to "shirt", "mode " to "shirt",
        "ferien" to "suitcase", "reise" to "suitcase",
        "kopfhörer" to "headphones", "audio" to "headphones",
        "elektronik" to "laptop", "computer" to "laptop", "laptop" to "laptop", "technik" to "laptop",
        "büro" to "printer", "drucker" to "printer",
        "paket" to "package", "onlineshop" to "package", "online shop" to "package",
        "shopping" to "shopping-bag", "galaxus" to "shopping-bag", "zalando" to "shopping-bag",
        "strom" to "energy", "energie" to "energy",
        "wasser" to "droplets",
        "abfall" to "trash-2", "kehricht" to "trash-2", "entsorg" to "trash-2",
        "heimwerk" to "hammer", "werkzeug" to "hammer", "baumarkt" to "hammer", "renovat" to "hammer",
        "repar" to "wrench", "unterhalt" to "wrench",
        "putz" to "brush-cleaning", "reinig" to "brush-cleaning",
        "einricht" to "lamp", "dekor" to "lamp",
        "möbel" to "sofa",
        "garten" to "flower-2", "pflanz" to "flower-2", "blumen" to "flower-2",
        " hund " to "dog",
        " katze" to "cat",
        " tier" to "paw",
        "weiterbildung" to "graduation-cap", "studium" to "graduation-cap", "ausbildung" to "graduation-cap",
        "schule" to "school", "schulmat" to "school",
        "bildung" to "book", "kurs" to "book", "buch " to "book", "bücher" to "book",
        "hochzeit" to "gem", "schmuck" to "gem",
        "geburtstag" to "cake",
        "party" to "party-popper", " fest " to "party-popper", " feste " to "party-popper", "weihnacht" to "party-popper", "silvester" to "party-popper",
        "partner" to "heart", "beziehung" to "heart",
        "spende" to "donate",
        "kirche" to "church",
        "rechnung" to "receipt-text",
        "kredit" to "credit-card", "leasing" to "credit-card", "raten " to "credit-card",
        "anlage" to "trending-up", "aktien" to "trending-up", " etf" to "trending-up", "invest" to "trending-up", "wertschrift" to "trending-up",
        "vorsorge" to "umbrella", "säule" to "umbrella", " 3a " to "umbrella", "pension" to "umbrella",
        "firma" to "building-2", "geschäft" to "building-2",
        "vertrag" to "file-text", "verträge" to "file-text",
        "anwalt" to "scale", " recht " to "scale", " rechts" to "scale",
        " post " to "mail", "briefmarke" to "mail",
        "gebühr" to "percent", "zins" to "percent", "spesen" to "percent",
        "spar" to "piggy",
    )

    /** Vorschlag aus dem Namen (für Kategorien ohne gewähltes Symbol). */
    fun guess(name: String): Item {
        val n = " " + name.lowercase().replace(Regex("[^\\p{L}\\p{N}.]+"), " ") + " "
        return rules.firstOrNull { n.contains(it.first) }?.let { byKey[it.second] } ?: Default
    }

    /** Symbol einer Kategorie: gewähltes, sonst aus dem Namen erraten. */
    fun forCategory(name: String, key: String?): Item = of(key) ?: guess(name)
}

package ch.privat.budget.util

/** Ausgaben nach Geschäft (Nr. 11), ohne Geschäft nach «Wofür»: gleiche Namen zählen zusammen, Gross/klein egal. */
object ShopRanking {
    /** [amount] ist der eigene Anteil, bei Rückerstattungen negativ ([purchase] = false) */
    data class Use(val note: String, val date: Long, val categoryId: Long?, val amount: Long, val purchase: Boolean = true)

    /** [name] leer = Buchungen ohne Bezeichnung; [amount] unter 0 = nur oder vor allem Rückerstattungen */
    data class Shop(val name: String, val count: Int, val amount: Long)

    fun compute(uses: List<Use>): List<Shop> = uses.groupBy { BookingName.key(it.note) }.map { (_, l) ->
        Shop(
            // Schreibweise der neusten Buchung
            name = BookingName.title(l.maxBy { it.date }.note),
            // Ein auf zwei Kategorien aufgeteilter Einkauf (gleicher Tag, gleicher Text) zählt als ein Mal
            count = l.filter { it.purchase }.groupBy { it.date to it.note.trim().lowercase() }
                .values.sumOf { same -> same.groupBy { it.categoryId }.values.maxOf { it.size } },
            amount = l.sumOf { it.amount },
        )
    }.filter { it.amount != 0L }.sortedByDescending { it.amount }
}

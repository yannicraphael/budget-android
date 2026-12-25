package ch.privat.budget.data

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import ch.privat.budget.util.tr

/** Automatische Sicherungen in einem Ordner: neue schreiben, alte aufräumen */
interface AutoBackupStore {
    /** Eigene Sicherungen im Ordner: Dateiname und Kennung */
    fun list(): List<Pair<String, String>>
    fun write(name: String, json: String)
    fun delete(id: String)

    /**
     * Zuerst die neue Datei schreiben, erst danach alte löschen: Bricht das Schreiben ab, bleibt die bisherige Sicherung da.
     * Vom gleichen Tag bleibt nur die neue, insgesamt höchstens [KEEP].
     */
    fun save(day: String, json: String) {
        val old = list()
        val base = PREFIX + day
        val taken = old.map { it.first }.toSet()
        val name = generateSequence(1) { it + 1 }.map { if (it == 1) "$base.json" else "$base-$it.json" }.first { it !in taken }
        write(name, json)
        val (sameDay, earlier) = old.partition { it.first.startsWith(base) }
        // Der Name enthält das Datum, darum alphabetisch = zeitlich
        (sameDay + earlier.sortedByDescending { it.first }.drop(KEEP - 1)).forEach { runCatching { delete(it.second) } }
    }

    companion object {
        const val PREFIX = "SpendSense-Auto-"
        const val KEEP = 8
    }
}

/** Der Ordner, den Yannic in den Einstellungen gewählt hat */
class AutoBackupFolder(private val resolver: ContentResolver, private val tree: Uri) : AutoBackupStore {
    private val treeId = DocumentsContract.getTreeDocumentId(tree)
    private fun uri(id: String) = DocumentsContract.buildDocumentUriUsingTree(tree, id)

    override fun list(): List<Pair<String, String>> {
        val own = mutableListOf<Pair<String, String>>()
        val columns = arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_DOCUMENT_ID)
        resolver.query(DocumentsContract.buildChildDocumentsUriUsingTree(tree, treeId), columns, null, null, null)?.use { c ->
            while (c.moveToNext()) {
                val name = c.getString(0) ?: continue
                if (name.startsWith(AutoBackupStore.PREFIX) && name.endsWith(".json")) own += name to c.getString(1)
            }
        }
        return own
    }

    override fun write(name: String, json: String) {
        val file = DocumentsContract.createDocument(resolver, uri(treeId), "application/json", name)
            ?: error(tr("Datei konnte nicht angelegt werden"))
        try {
            resolver.openOutputStream(file, "wt")?.use { it.write(json.toByteArray(Charsets.UTF_8)) } ?: error(tr("Datei konnte nicht geöffnet werden"))
        } catch (e: Exception) {
            // Keine halbe Datei liegen lassen, sie sähe wie eine gültige Sicherung aus
            runCatching { DocumentsContract.deleteDocument(resolver, file) }
            throw e
        }
    }

    override fun delete(id: String) {
        DocumentsContract.deleteDocument(resolver, uri(id))
    }
}

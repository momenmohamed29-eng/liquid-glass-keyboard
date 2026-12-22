package com.liquidglass.keyboard

data class ClipboardSearchEntry(
    val text: String,
    val isSaved: Boolean
)

object ClipboardSearch {
    fun filter(entries: List<ClipboardSearchEntry>, query: String): List<ClipboardSearchEntry> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return entries
        return entries.filter { it.text.lowercase().contains(needle) }
    }
}

/** Local folder metadata for saved snippets. Existing snippets remain valid without assignments. */
object ClipboardFolderPolicy {
    const val DEFAULT_FOLDER = "عام"

    fun normalizeFolder(value: String): String =
        value.trim().replace(Regex("\\s+"), " ").take(24)

    fun sanitizeFolders(values: Iterable<String>): Set<String> =
        (values.map(::normalizeFolder).filter { it.isNotEmpty() } + DEFAULT_FOLDER).toSortedSet()

    fun assign(assignments: Map<String, String>, snippet: String, folder: String): Map<String, String> {
        val cleanSnippet = snippet.trim()
        val cleanFolder = normalizeFolder(folder).ifBlank { DEFAULT_FOLDER }
        if (cleanSnippet.isEmpty()) return assignments
        return assignments.toMutableMap().apply { put(cleanSnippet, cleanFolder) }
    }

    fun folderFor(assignments: Map<String, String>, snippet: String): String =
        assignments[snippet] ?: DEFAULT_FOLDER

    fun filterByFolder(
        snippets: Iterable<String>,
        assignments: Map<String, String>,
        folder: String?
    ): List<String> = snippets.filter { folder == null || folderFor(assignments, it) == folder }

    fun encodeAssignments(assignments: Map<String, String>): Set<String> {
        val encoder = java.util.Base64.getUrlEncoder().withoutPadding()
        return assignments.map { (snippet, folder) ->
            encoder.encodeToString(snippet.toByteArray(Charsets.UTF_8)) + "." +
                encoder.encodeToString(folder.toByteArray(Charsets.UTF_8))
        }.toSet()
    }

    fun decodeAssignments(values: Iterable<String>): Map<String, String> {
        val decoder = java.util.Base64.getUrlDecoder()
        return values.mapNotNull { row ->
            val split = row.indexOf('.')
            if (split <= 0 || split == row.lastIndex) null
            else runCatching {
                val snippet = String(decoder.decode(row.substring(0, split)), Charsets.UTF_8)
                val folder = normalizeFolder(String(decoder.decode(row.substring(split + 1)), Charsets.UTF_8))
                if (snippet.isBlank() || folder.isBlank()) null else snippet to folder
            }.getOrNull()
        }.toMap()
    }
}

package com.liquidglass.keyboard

internal enum class PersonalEntryKind { WORD, EMAIL, PHONE }

internal data class PersonalEntry(
    val value: String,
    val kind: PersonalEntryKind,
    val count: Int
)

internal object PersonalLexiconPolicy {
    private val emailPattern = Regex("""[A-Za-z0-9.!#$%&'*+/=?^`{|}~-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")
    private val phonePattern = Regex("""\+?[0-9][0-9 .()\-]{5,}[0-9]$""")
    private val wordPattern = Regex("""[\p{L}][\p{L}\p{M}'’\-]{1,30}$""")

    fun completedToken(textBeforeCursor: String): String? {
        if (textBeforeCursor.isEmpty() || textBeforeCursor.last().isLetterOrDigit()) return null
        val withoutSeparator = textBeforeCursor.dropLast(1).trimEnd()
        if (withoutSeparator.isBlank()) return null
        return when {
            emailPattern.containsMatchIn(withoutSeparator) ->
                emailPattern.find(withoutSeparator)?.value
            phonePattern.containsMatchIn(withoutSeparator) ->
                phonePattern.find(withoutSeparator)?.value
            wordPattern.containsMatchIn(withoutSeparator) ->
                wordPattern.find(withoutSeparator)?.value
            else -> null
        }
    }

    fun classify(value: String, allowPersonalData: Boolean, allowWords: Boolean = true): PersonalEntryKind? {
        val token = value.trim()
        return when {
            emailPattern.matches(token) && allowPersonalData -> PersonalEntryKind.EMAIL
            phonePattern.matches(token) && allowPersonalData -> PersonalEntryKind.PHONE
            wordPattern.matches(token) && allowWords -> PersonalEntryKind.WORD
            else -> null
        }
    }

    fun shouldSuggest(entry: PersonalEntry): Boolean =
        entry.kind != PersonalEntryKind.WORD || entry.count >= 2

    fun matchesPrefix(entry: PersonalEntry, prefix: String): Boolean =
        KeyboardTextNormalizer.normalize(entry.value)
            .startsWith(KeyboardTextNormalizer.normalize(prefix))
}

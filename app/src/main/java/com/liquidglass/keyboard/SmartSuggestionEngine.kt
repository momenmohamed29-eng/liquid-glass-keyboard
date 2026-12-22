package com.liquidglass.keyboard

/**
 * Lightweight on-device phrase and completion suggestions.
 * This is an initial local engine, not a generative AI model.
 */
object SmartSuggestionEngine {
    private val arabic = mapOf(
        "هاي" to listOf("إزيك؟", "عامل إيه؟", "أخبارك إيه؟"),
        "هلا" to listOf("أهلًا وسهلًا", "كيف حالك؟", "منور"),
        "سلام" to listOf("السلام عليكم", "وعليكم السلام", "سلام عليكم"),
        "صباح" to listOf("صباح الخير", "صباح الفل", "صباح النور"),
        "مساء" to listOf("مساء الخير", "مساء النور", "مساء الفل"),
        "شكرا" to listOf("شكرًا جدًا", "متشكر ليك", "العفو"),
        "شكراً" to listOf("شكرًا جدًا", "متشكر ليك", "العفو"),
        "تمام" to listOf("تمام الحمد لله", "زي الفل", "اتفقنا"),
        "معلش" to listOf("ولا يهمك", "حصل خير", "متقلقش"),
        "مبروك" to listOf("ألف مبروك", "تستاهل كل خير", "ربنا يفرحك"),
        "ازيك" to listOf("إزيك عامل إيه؟", "أخبارك إيه؟", "يا رب تكون بخير"),
        "ازيك؟" to listOf("الحمد لله، إنت عامل إيه؟", "كويس الحمد لله، أخبارك؟")
    )
    private val english = mapOf(
        "hello" to listOf("How are you?", "Hope you're doing well", "What's up?"),
        "hi" to listOf("How are you?", "Good to hear from you", "What's up?"),
        "good" to listOf("Good morning", "Good evening", "Good to know"),
        "thanks" to listOf("Thanks a lot", "I appreciate it", "You're welcome"),
        "thank" to listOf("Thank you so much", "Thanks a lot", "I appreciate it"),
        "sorry" to listOf("No worries", "It's all good", "I apologize"),
        "please" to listOf("Please let me know", "Whenever you can", "Thank you"),
        "congrats" to listOf("Congratulations!", "Well deserved!", "So happy for you"),
        "see" to listOf("See you soon", "See you later", "See you tomorrow"),
        "love" to listOf("Love that!", "Lovely to hear", "That's wonderful")
    )
    private val arabicCompletions = listOf(
        "الحمد لله", "إن شاء الله", "ربنا يكرمك", "بإذن الله", "عامل إيه", "أخبارك إيه"
    )
    private val englishCompletions = listOf(
        "actually", "amazing", "because", "definitely", "exactly", "hopefully", "interesting", "probably"
    )

    fun suggest(word: String, isArabic: Boolean): List<String> {
        val normalized = word.trim().lowercase()
        if (normalized.isEmpty()) return emptyList()
        val exact = (if (isArabic) arabic else english)[normalized]
        if (exact != null) return exact.take(3)
        val source = if (isArabic) arabicCompletions else englishCompletions
        val completions = source.filter { it.startsWith(normalized, ignoreCase = true) }
        return completions.take(3)
    }
}

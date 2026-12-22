package com.liquidglass.keyboard

/**
 * Offline, privacy-preserving suggestion layer.
 *
 * This is deliberately a fast local baseline, not generative AI. Cloud or on-device
 * language models can be added behind the same small interface in a later stage.
 */
data class KeyboardSuggestion(
    val text: String,
    /** Number of UTF-16 code units to replace immediately before the cursor. */
    val replaceLength: Int
)

object SmartSuggestionEngine {
    private val arabic = mapOf(
        "هاي" to listOf("إزيك؟", "عامل إيه؟", "أخبارك إيه؟"),
        "هلا" to listOf("أهلًا وسهلًا", "كيف حالك؟", "منور"),
        "سلام" to listOf("السلام عليكم", "وعليكم السلام", "سلام عليكم"),
        "صباح" to listOf("صباح الخير", "صباح الفل", "صباح النور"),
        "مساء" to listOf("مساء الخير", "مساء النور", "مساء الفل"),
        "شكرا" to listOf("شكرًا جدًا", "متشكر ليك", "العفو"),
        "تمام" to listOf("تمام الحمد لله", "زي الفل", "اتفقنا"),
        "معلش" to listOf("ولا يهمك", "حصل خير", "متقلقش"),
        "صبا" to listOf("صباح الخير", "صباح الفل", "صباح النور"),
        "مبروك" to listOf("ألف مبروك", "تستاهل كل خير", "ربنا يفرحك"),
        "ازيك" to listOf("إزيك عامل إيه؟", "أخبارك إيه؟", "يا رب تكون بخير"),
        "إزيك" to listOf("الحمد لله، إنت عامل إيه؟", "كويس الحمد لله، أخبارك؟"),
        "الحمد" to listOf("الحمد لله", "الحمد لله على كل حال", "الحمد لله دائمًا"),
        "ان" to listOf("إن شاء الله", "أنا", "إن شاء الله خير"),
        "إن" to listOf("إن شاء الله", "إن شاء الله خير", "إن شاء الله قريب"),
        "ربنا" to listOf("ربنا يكرمك", "ربنا يخليك", "ربنا يوفقك"),
        "محتاج" to listOf("محتاج مساعدتك", "محتاج أعرف", "محتاج منك خدمة"),
        "ممكن" to listOf("ممكن تساعدني؟", "ممكن توضحلي؟", "ممكن نتكلم؟"),
        "بكره" to listOf("بكرة إن شاء الله", "بكرة مناسب؟", "بكرة نتفق"),
        "النهارده" to listOf("النهارده إن شاء الله", "النهارده مناسب", "النهارده نتكلم"),
        "بحبك" to listOf("ربنا يخليك", "وأنا كمان", "كلامك جميل"),
        "موافق" to listOf("موافق تمامًا", "اتفقنا", "تمام، نبدأ")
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
        "love" to listOf("Love that!", "Lovely to hear", "That's wonderful"),
        "how" to listOf("How are you?", "How can I help?", "How does that sound?"),
        "what" to listOf("What do you think?", "What's happening?", "What can I do?"),
        "i" to listOf("I think so", "I understand", "I will check"),
        "can" to listOf("Can you help me?", "Can we talk?", "Can you explain?")
    )

    private val arabicPhrases = mapOf(
        "شكرا ليك" to listOf("متشكر ليك جدًا", "ألف شكر ليك", "ربنا يخليك"),
        "صباح الخير" to listOf("صباح النور", "صباح الفل", "صباح الورد"),
        "ان شاء الله" to listOf("إن شاء الله خير", "بإذن الله", "ربنا يسهل")
    )

    private val englishPhrases = mapOf(
        "thank you" to listOf("Thank you so much", "I really appreciate it", "Thanks a lot"),
        "good morning" to listOf("Good morning! How are you?", "Hope you have a great day"),
        "see you" to listOf("See you soon", "See you tomorrow", "Talk to you later")
    )

    private val arabicCompletions = listOf(
        "الحمد لله", "إن شاء الله", "ربنا يكرمك", "بإذن الله", "عامل إيه", "أخبارك إيه",
        "من فضلك", "لو سمحت", "على فكرة", "في أقرب وقت", "أنا معاك", "تحت أمرك"
    )
    private val englishCompletions = listOf(
        "actually", "amazing", "because", "definitely", "exactly", "hopefully",
        "interesting", "probably", "understand", "appreciate", "tomorrow", "together"
    )

    /**
     * Uses the text immediately before the cursor. A two-word phrase match takes
     * priority; otherwise suggestions are based on the final word. The returned
     * replacement length ensures the IME replaces exactly the text that matched.
     */
    fun suggest(textBeforeCursor: String, isArabic: Boolean): List<KeyboardSuggestion> {
        val suffix = Regex("[\\p{L}]+(?:\\s+[\\p{L}]+)?$")
            .find(textBeforeCursor.trimEnd())
            ?.value
            ?: return emptyList()

        val normalized = normalize(suffix)
        if (normalized.isEmpty()) return emptyList()

        val phraseDictionary = if (isArabic) arabicPhrases else englishPhrases
        phraseDictionary[normalized]?.let { phrases ->
            return phrases.take(3).map { KeyboardSuggestion(it, suffix.length) }
        }

        val lastWord = suffix.trim().split(Regex("\\s+")).last().let(::normalize)
        if (lastWord.isEmpty()) return emptyList()

        val dictionary = if (isArabic) arabic else english
        dictionary[lastWord]?.let { matches ->
            return matches.take(3).map { KeyboardSuggestion(it, lastWord.length) }
        }

        val candidates = (if (isArabic) arabicCompletions else englishCompletions)
            .filter { it.startsWith(lastWord, ignoreCase = true) }
            .take(3)
        return candidates.map { KeyboardSuggestion(it, lastWord.length) }
    }

    private fun normalize(value: String): String = value.trim()
        .lowercase()
        .replace(Regex("[ًٌٍَُِّْـ]"), "")
}

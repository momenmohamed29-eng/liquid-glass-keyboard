package com.liquidglass.keyboard

/**
 * First offline suggestion layer for MOZERA.
 * It provides phrase completions and common conversational continuations without
 * sending typed text to a server. It is intentionally transparent, not generative AI.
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
        "موافق" to listOf("موافق تمامًا", "اتفقنا", "تمام، نبدأ"),
        "شكرا ليك" to listOf("العفو، تحت أمرك", "ده واجبي", "ولا يهمك")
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
        "can" to listOf("Can you help me?", "Can we talk?", "Can you explain?"),
        "see you" to listOf("See you soon", "See you tomorrow", "Talk to you later"),
        "good morning" to listOf("Good morning! How are you?", "Hope you have a great day")
    )
    private val arabicCompletions = listOf(
        "الحمد لله", "إن شاء الله", "ربنا يكرمك", "بإذن الله", "عامل إيه", "أخبارك إيه",
        "من فضلك", "لو سمحت", "على فكرة", "في أقرب وقت", "أنا معاك", "تحت أمرك"
    )
    private val englishCompletions = listOf(
        "actually", "amazing", "because", "definitely", "exactly", "hopefully",
        "interesting", "probably", "understand", "appreciate", "tomorrow", "together"
    )

    fun suggest(input: String, isArabic: Boolean): List<String> {
        val normalized = input.trim()
            .lowercase()
            .replace(Regex("[ًٌٍَُِّْـ]"), "")
            .trimEnd('؟', '?', '!', '.', ',', '،', ':', ';')
        if (normalized.isEmpty()) return emptyList()
        val dictionary = if (isArabic) arabic else english
        dictionary[normalized]?.let { return it.take(3) }
        val candidates = (if (isArabic) arabicCompletions else englishCompletions)
            .filter { it.startsWith(normalized, ignoreCase = true) }
        return candidates.take(3)
    }
}

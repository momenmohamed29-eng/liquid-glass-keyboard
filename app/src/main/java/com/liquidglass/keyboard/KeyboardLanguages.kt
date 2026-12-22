package com.liquidglass.keyboard

/**
 * Built-in keyboard language profiles. Regional Arabic profiles intentionally share
 * the Arabic 101 letter layout while keeping locale and default digit behavior per country.
 */
data class KeyboardLanguage(
    val id: String,
    val name: String,
    val localeTag: String,
    val rows: List<List<String>>,
    val isArabic: Boolean = false,
    val useWesternDigitsByDefault: Boolean = true
)

object KeyboardLanguages {
    private val arabicRows = listOf(
        listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د"),
        listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط", "ة"),
        listOf("ذ", "ئ", "ء", "ؤ", "ر", "لا", "ى", "و", "ز", "ظ")
    )
    private val qwerty = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("z", "x", "c", "v", "b", "n", "m")
    )
    private val azerty = listOf(
        listOf("a", "z", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("q", "s", "d", "f", "g", "h", "j", "k", "l", "m"),
        listOf("w", "x", "c", "v", "b", "n")
    )
    private val qwertz = listOf(
        listOf("q", "w", "e", "r", "t", "z", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("y", "x", "c", "v", "b", "n", "m")
    )
    private val russian = listOf(
        listOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з"),
        listOf("ф", "ы", "в", "а", "п", "р", "о", "л", "д", "ж", "э"),
        listOf("я", "ч", "с", "м", "и", "т", "ь", "б", "ю")
    )
    private val ukrainian = listOf(
        listOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з"),
        listOf("ф", "і", "в", "а", "п", "р", "о", "л", "д", "ж", "є"),
        listOf("я", "ч", "с", "м", "и", "т", "ь", "б", "ю")
    )
    private val persian = listOf(
        listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
        listOf("ش", "س", "ی", "ب", "ل", "ا", "ت", "ن", "م", "ک", "گ"),
        listOf("ظ", "ط", "ز", "ر", "ذ", "د", "پ", "و")
    )
    private val urdu = listOf(
        listOf("ٹ", "ث", "ئ", "ڑ", "ف", "غ", "ع", "ہ", "خ", "ح", "ج"),
        listOf("ش", "س", "ی", "ب", "ل", "ا", "ت", "ن", "م", "ک", "گ"),
        listOf("ظ", "ط", "ز", "ر", "ذ", "د", "و")
    )
    private val hindi = listOf(
        listOf("ौ", "ै", "ा", "ी", "ू", "ब", "ह", "ग", "द", "ज", "ड"),
        listOf("ो", "े", "्", "ि", "ु", "प", "र", "क", "त", "च"),
        listOf("ं", "म", "न", "व", "ल", "स", "य")
    )
    private val bengali = listOf(
        listOf("ৌ", "ৈ", "া", "ী", "ূ", "ব", "হ", "গ", "দ", "জ"),
        listOf("ো", "ে", "্", "ি", "ু", "প", "র", "ক", "ত", "চ"),
        listOf("ং", "ম", "ন", "ল", "স", "য", "য়")
    )

    private fun ar(id: String, name: String, locale: String, western: Boolean = false) =
        KeyboardLanguage(id, name, locale, arabicRows, true, western)

    private fun latin(id: String, name: String, locale: String, rows: List<List<String>> = qwerty) =
        KeyboardLanguage(id, name, locale, rows)

    val all: List<KeyboardLanguage> = listOf(
        ar("ar-EG", "العربية — مصر", "ar-EG", false),
        ar("ar-SA", "العربية — السعودية", "ar-SA"),
        ar("ar-AE", "العربية — الإمارات", "ar-AE"),
        ar("ar-MA", "العربية — المغرب", "ar-MA", true),
        ar("ar-DZ", "العربية — الجزائر", "ar-DZ"),
        ar("ar-TN", "العربية — تونس", "ar-TN"),
        ar("ar-LY", "العربية — ليبيا", "ar-LY"),
        ar("ar-SD", "العربية — السودان", "ar-SD"),
        ar("ar-IQ", "العربية — العراق", "ar-IQ"),
        ar("ar-JO", "العربية — الأردن", "ar-JO"),
        ar("ar-PS", "العربية — فلسطين", "ar-PS"),
        ar("ar-SY", "العربية — سوريا", "ar-SY"),
        ar("ar-LB", "العربية — لبنان", "ar-LB"),
        ar("ar-YE", "العربية — اليمن", "ar-YE"),
        ar("ar-OM", "العربية — عُمان", "ar-OM"),
        ar("ar-QA", "العربية — قطر", "ar-QA"),
        ar("ar-BH", "العربية — البحرين", "ar-BH"),
        ar("ar-KW", "العربية — الكويت", "ar-KW"),
        ar("ar-MR", "العربية — موريتانيا", "ar-MR"),
        latin("en-US", "English — US", "en-US"),
        latin("en-GB", "English — UK", "en-GB"),
        latin("fr-FR", "Français", "fr-FR", azerty),
        latin("de-DE", "Deutsch", "de-DE", qwertz),
        latin("es-ES", "Español — España", "es-ES"),
        latin("es-MX", "Español — Latinoamérica", "es-MX"),
        latin("pt-BR", "Português — Brasil", "pt-BR"),
        latin("pt-PT", "Português — Portugal", "pt-PT"),
        latin("it-IT", "Italiano", "it-IT"),
        latin("tr-TR", "Türkçe", "tr-TR"),
        latin("id-ID", "Bahasa Indonesia", "id-ID"),
        latin("nl-NL", "Nederlands", "nl-NL"),
        latin("pl-PL", "Polski", "pl-PL"),
        KeyboardLanguage("ru-RU", "Русский", "ru-RU", russian),
        KeyboardLanguage("uk-UA", "Українська", "uk-UA", ukrainian),
        KeyboardLanguage("fa-IR", "فارسی", "fa-IR", persian, true),
        KeyboardLanguage("ur-PK", "اردو", "ur-PK", urdu, true),
        KeyboardLanguage("hi-IN", "हिन्दी", "hi-IN", hindi),
        KeyboardLanguage("bn-BD", "বাংলা", "bn-BD", bengali)
    )

    /**
     * Returns a brand-specific key map. The three profiles intentionally change
     * Arabic key placement as well as key geometry; they are not cosmetic aliases.
     */
    fun rowsForStyle(language: KeyboardLanguage, style: String): List<List<String>> {
        if (!language.isArabic) return language.rows
        return when (style) {
            "google" -> listOf(
                listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
                // Keep alif directly beneath ha, matching the requested Google-style reference.
                listOf("ش", "س", "ي", "ب", "ل", "ت", "ن", "ا", "م", "ك", "ة"),
                // Arabic rows render right-to-left, so dal is first to place it at bottom-right.
                listOf("د", "ء", "ئ", "ؤ", "لا", "ى", "و", "ز", "ظ", "ط", "ذ")
            )
            "ios" -> listOf(
                listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د"),
                listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ة"),
                listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "و", "ز", "ظ", "ذ")
            )
            "samsung" -> listOf(
                listOf("ذ", "ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
                listOf("د", "ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك"),
                listOf("ة", "ظ", "ط", "ز", "ر", "و", "ى", "لا", "ؤ", "ئ", "ء")
            )
            else -> language.rows
        }
    }

    fun find(id: String?): KeyboardLanguage =
        all.firstOrNull { it.id == id } ?: all.first()
}

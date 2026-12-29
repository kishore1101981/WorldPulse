package com.example.data.model

enum class LanguageRegion(val title: String) {
    INDIAN_MAJOR("Major Indian Languages"),
    ASIA_PACIFIC("Asia & Pacific"),
    MIDDLE_EAST("Middle East"),
    EUROPE("Europe"),
    AFRICA_AMERICAS("Africa & Americas")
}

/**
 * Curated catalog of major international and major Indian languages,
 * each backed by neural on-device (ML Kit) or full-sentence NMT translation.
 */
data class LanguageOption(
    val code: String,
    val label: String,
    val shortCode: String,
    val bcp47: String,
    val nativeName: String = label,
    val region: LanguageRegion = LanguageRegion.EUROPE,
    val isOralOrPhonetic: Boolean = false,
    val scriptNote: String = "",
    val mlKitTag: String? = null,
    val nmtTag: String? = code,
    val cognateCode: String? = null,
    val searchAliases: String = "",
    val helloGreeting: String = "Hello"
) {
    val isIndianPriority: Boolean
        get() = region == LanguageRegion.INDIAN_MAJOR

    val hasMlKitOfflineModel: Boolean
        get() = mlKitTag != null

    val packTypeLabel: String
        get() = when {
            mlKitTag != null -> "On-device Neural + Phrasebook (~30 MB)"
            nmtTag != null -> "Offline Phrasebook + Live NMT (~180 KB)"
            else -> "Offline Phrasebook (~120 KB)"
        }

    val estimatedPackSizeLabel: String
        get() = if (mlKitTag != null) "~30 MB" else "~180 KB"

    companion object {
        val supported: List<LanguageOption>
            get() = LanguageCatalog.all

        fun byCode(code: String): LanguageOption = LanguageCatalog.byCode(code)
    }
}

object LanguageCatalog {
    val all: List<LanguageOption> = listOf(
        // ==================== MAJOR INDIAN LANGUAGES (12) ====================
        LanguageOption(
            code = "hi",
            label = "Hindi",
            shortCode = "HI",
            bcp47 = "hi-IN",
            nativeName = "हिन्दी",
            region = LanguageRegion.INDIAN_MAJOR,
            scriptNote = "Devanagari + Romanized",
            mlKitTag = "hi",
            nmtTag = "hi",
            searchAliases = "india bharat devanagari",
            helloGreeting = "नमस्ते (Namaste)"
        ),
        LanguageOption(
            code = "bn",
            label = "Bengali",
            shortCode = "BN",
            bcp47 = "bn-IN",
            nativeName = "বাংলা",
            region = LanguageRegion.INDIAN_MAJOR,
            scriptNote = "Bengali script + Romanized",
            mlKitTag = "bn",
            nmtTag = "bn",
            searchAliases = "bangla kolkata india bangladesh",
            helloGreeting = "নমস্কার (Nomoshkar)"
        ),
        LanguageOption(
            code = "ta",
            label = "Tamil",
            shortCode = "TA",
            bcp47 = "ta-IN",
            nativeName = "தமிழ்",
            region = LanguageRegion.INDIAN_MAJOR,
            scriptNote = "Tamil script + Romanized",
            mlKitTag = "ta",
            nmtTag = "ta",
            searchAliases = "chennai madurai tamilnadu india srilanka singapore",
            helloGreeting = "வணக்கம் (Vanakkam)"
        ),
        LanguageOption(
            code = "te",
            label = "Telugu",
            shortCode = "TE",
            bcp47 = "te-IN",
            nativeName = "తెలుగు",
            region = LanguageRegion.INDIAN_MAJOR,
            scriptNote = "Telugu script + Romanized",
            mlKitTag = "te",
            nmtTag = "te",
            searchAliases = "hyderabad andhra telangana india",
            helloGreeting = "నమస్కారం (Namaskaram)"
        ),
        LanguageOption(
            code = "mr",
            label = "Marathi",
            shortCode = "MR",
            bcp47 = "mr-IN",
            nativeName = "मराठी",
            region = LanguageRegion.INDIAN_MAJOR,
            scriptNote = "Devanagari + Romanized",
            mlKitTag = "mr",
            nmtTag = "mr",
            searchAliases = "mumbai pune maharashtra india",
            helloGreeting = "नमस्कार (Namaskar)"
        ),
        LanguageOption(
            code = "gu",
            label = "Gujarati",
            shortCode = "GU",
            bcp47 = "gu-IN",
            nativeName = "ગુજરાતી",
            region = LanguageRegion.INDIAN_MAJOR,
            scriptNote = "Gujarati script + Romanized",
            mlKitTag = "gu",
            nmtTag = "gu",
            searchAliases = "ahmedabad surat gujarat india",
            helloGreeting = "નમસ્તે (Namaste)"
        ),
        LanguageOption(
            code = "kn",
            label = "Kannada",
            shortCode = "KN",
            bcp47 = "kn-IN",
            nativeName = "ಕನ್ನಡ",
            region = LanguageRegion.INDIAN_MAJOR,
            scriptNote = "Kannada script + Romanized",
            mlKitTag = "kn",
            nmtTag = "kn",
            searchAliases = "bengaluru bangalore karnataka india",
            helloGreeting = "ನಮಸ್ಕಾರ (Namaskara)"
        ),
        LanguageOption(
            code = "ml",
            label = "Malayalam",
            shortCode = "ML",
            bcp47 = "ml-IN",
            nativeName = "മലയാളം",
            region = LanguageRegion.INDIAN_MAJOR,
            scriptNote = "Malayalam script + Romanized",
            mlKitTag = null,
            nmtTag = "ml",
            cognateCode = "ta",
            searchAliases = "kochi kerala trivandrum india",
            helloGreeting = "നമസ്കാരം (Namaskaram)"
        ),
        LanguageOption(
            code = "pa",
            label = "Punjabi",
            shortCode = "PA",
            bcp47 = "pa-IN",
            nativeName = "ਪੰਜਾਬੀ",
            region = LanguageRegion.INDIAN_MAJOR,
            scriptNote = "Gurmukhi + Romanized",
            mlKitTag = null,
            nmtTag = "pa",
            cognateCode = "hi",
            searchAliases = "punjab chandigarh amritsar gurmukhi india",
            helloGreeting = "ਸਤ ਸ੍ਰੀ ਅਕਾਲ (Sat Sri Akal)"
        ),
        LanguageOption(
            code = "or",
            label = "Odia",
            shortCode = "OR",
            bcp47 = "or-IN",
            nativeName = "ଓଡ଼ିଆ",
            region = LanguageRegion.INDIAN_MAJOR,
            scriptNote = "Odia script + Romanized",
            mlKitTag = null,
            nmtTag = "or",
            cognateCode = "bn",
            searchAliases = "odia odiya oriya bhubaneswar odisha india",
            helloGreeting = "ନମସ୍କାର (Namaskar)"
        ),
        LanguageOption(
            code = "as",
            label = "Assamese",
            shortCode = "AS",
            bcp47 = "as-IN",
            nativeName = "অসমীয়া",
            region = LanguageRegion.INDIAN_MAJOR,
            scriptNote = "Assamese script + Romanized",
            mlKitTag = null,
            nmtTag = "as",
            cognateCode = "bn",
            searchAliases = "assam guwahati northeast india",
            helloGreeting = "নমস্কাৰ (Nomoskar)"
        ),
        LanguageOption(
            code = "ur",
            label = "Urdu",
            shortCode = "UR",
            bcp47 = "ur-IN",
            nativeName = "اردو",
            region = LanguageRegion.INDIAN_MAJOR,
            scriptNote = "Nastaliq + Romanized",
            mlKitTag = "ur",
            nmtTag = "ur",
            searchAliases = "india pakistan hyderabad lucknow",
            helloGreeting = "السلام علیکم (Assalam-o-Alaikum)"
        ),

        // ==================== MAJOR INTERNATIONAL: GLOBAL & ASIA-PACIFIC ====================
        LanguageOption("en", "English", "EN", "en-US", "English", LanguageRegion.EUROPE, mlKitTag = "en", nmtTag = "en", searchAliases = "uk usa australia canada india global", helloGreeting = "Hello"),
        LanguageOption("zh", "Chinese (Simplified)", "ZH", "zh-CN", "简体中文", LanguageRegion.ASIA_PACIFIC, scriptNote = "Hanzi + Pinyin", mlKitTag = "zh", nmtTag = "zh-CN", searchAliases = "mandarin china beijing shanghai", helloGreeting = "你好 (Nǐ hǎo)"),
        LanguageOption("zh-TW", "Chinese (Traditional)", "ZH-T", "zh-TW", "繁體中文", LanguageRegion.ASIA_PACIFIC, scriptNote = "Traditional Hanzi + Pinyin", mlKitTag = "zh", nmtTag = "zh-TW", searchAliases = "taiwan hongkong mandarin", helloGreeting = "你好 (Nǐ hǎo)"),
        LanguageOption("ja", "Japanese", "JA", "ja-JP", "日本語", LanguageRegion.ASIA_PACIFIC, scriptNote = "Kanji/Kana + Romaji", mlKitTag = "ja", nmtTag = "ja", searchAliases = "tokyo osaka japan", helloGreeting = "こんにちは (Konnichiwa)"),
        LanguageOption("ko", "Korean", "KO", "ko-KR", "한국어", LanguageRegion.ASIA_PACIFIC, scriptNote = "Hangul + Romanized", mlKitTag = "ko", nmtTag = "ko", searchAliases = "seoul korea", helloGreeting = "안녕하세요 (Annyeonghaseyo)"),
        LanguageOption("th", "Thai", "TH", "th-TH", "ไทย", LanguageRegion.ASIA_PACIFIC, scriptNote = "Thai script + Romanized", mlKitTag = "th", nmtTag = "th", searchAliases = "bangkok thailand", helloGreeting = "สวัสดี (Sawasdee)"),
        LanguageOption("vi", "Vietnamese", "VI", "vi-VN", "Tiếng Việt", LanguageRegion.ASIA_PACIFIC, mlKitTag = "vi", nmtTag = "vi", searchAliases = "hanoi hochiminh vietnam", helloGreeting = "Xin chào"),
        LanguageOption("id", "Indonesian", "ID", "id-ID", "Bahasa Indonesia", LanguageRegion.ASIA_PACIFIC, mlKitTag = "id", nmtTag = "id", searchAliases = "jakarta bali indonesia", helloGreeting = "Halo"),
        LanguageOption("ms", "Malay", "MS", "ms-MY", "Bahasa Melayu", LanguageRegion.ASIA_PACIFIC, mlKitTag = "ms", nmtTag = "ms", searchAliases = "kualalumpur malaysia singapore brunei", helloGreeting = "Hai / Selamat Pagi"),
        LanguageOption("tl", "Filipino (Tagalog)", "TL", "fil-PH", "Tagalog", LanguageRegion.ASIA_PACIFIC, mlKitTag = "tl", nmtTag = "tl", searchAliases = "manila philippines", helloGreeting = "Kamusta"),

        // ==================== MAJOR INTERNATIONAL: MIDDLE EAST ====================
        LanguageOption("ar", "Arabic", "AR", "ar-SA", "العربية", LanguageRegion.MIDDLE_EAST, scriptNote = "Arabic script + Romanized", mlKitTag = "ar", nmtTag = "ar", searchAliases = "dubai uae saudi egypt", helloGreeting = "مرحباً (Marhaban)"),
        LanguageOption("tr", "Turkish", "TR", "tr-TR", "Türkçe", LanguageRegion.MIDDLE_EAST, mlKitTag = "tr", nmtTag = "tr", searchAliases = "istanbul turkey turkiye", helloGreeting = "Merhaba"),
        LanguageOption("fa", "Persian (Farsi)", "FA", "fa-IR", "فارسی", LanguageRegion.MIDDLE_EAST, scriptNote = "Persian script + Romanized", mlKitTag = "fa", nmtTag = "fa", searchAliases = "iran tehran farsi", helloGreeting = "سلام (Salaam)"),
        LanguageOption("he", "Hebrew", "HE", "he-IL", "עברית", LanguageRegion.MIDDLE_EAST, scriptNote = "Hebrew + Romanized", mlKitTag = "he", nmtTag = "he", searchAliases = "israel telaviv jerusalem", helloGreeting = "שלום (Shalom)"),

        // ==================== MAJOR INTERNATIONAL: EUROPE ====================
        LanguageOption("es", "Spanish", "ES", "es-ES", "Español", LanguageRegion.EUROPE, mlKitTag = "es", nmtTag = "es", searchAliases = "spain madrid mexico latam", helloGreeting = "Hola"),
        LanguageOption("fr", "French", "FR", "fr-FR", "Français", LanguageRegion.EUROPE, mlKitTag = "fr", nmtTag = "fr", searchAliases = "france paris canada", helloGreeting = "Bonjour"),
        LanguageOption("de", "German", "DE", "de-DE", "Deutsch", LanguageRegion.EUROPE, mlKitTag = "de", nmtTag = "de", searchAliases = "germany berlin munich austria swiss", helloGreeting = "Guten Morgen"),
        LanguageOption("it", "Italian", "IT", "it-IT", "Italiano", LanguageRegion.EUROPE, mlKitTag = "it", nmtTag = "it", searchAliases = "italy rome milan", helloGreeting = "Ciao"),
        LanguageOption("pt", "Portuguese", "PT", "pt-PT", "Português", LanguageRegion.EUROPE, mlKitTag = "pt", nmtTag = "pt", searchAliases = "portugal brazil lisbon", helloGreeting = "Olá"),
        LanguageOption("ru", "Russian", "RU", "ru-RU", "Русский", LanguageRegion.EUROPE, scriptNote = "Cyrillic + Romanized", mlKitTag = "ru", nmtTag = "ru", searchAliases = "russia moscow", helloGreeting = "Здравствуйте (Zdravstvuyte)"),
        LanguageOption("nl", "Dutch", "NL", "nl-NL", "Nederlands", LanguageRegion.EUROPE, mlKitTag = "nl", nmtTag = "nl", searchAliases = "netherlands amsterdam belgium", helloGreeting = "Hallo"),
        LanguageOption("pl", "Polish", "PL", "pl-PL", "Polski", LanguageRegion.EUROPE, mlKitTag = "pl", nmtTag = "pl", searchAliases = "poland warsaw", helloGreeting = "Cześć"),
        LanguageOption("uk", "Ukrainian", "UK", "uk-UA", "Українська", LanguageRegion.EUROPE, mlKitTag = "uk", nmtTag = "uk", searchAliases = "ukraine kyiv", helloGreeting = "Привіт (Pryvit)"),
        LanguageOption("sv", "Swedish", "SV", "sv-SE", "Svenska", LanguageRegion.EUROPE, mlKitTag = "sv", nmtTag = "sv", searchAliases = "sweden stockholm", helloGreeting = "Hej"),
        LanguageOption("no", "Norwegian", "NO", "nb-NO", "Norsk", LanguageRegion.EUROPE, mlKitTag = "no", nmtTag = "no", searchAliases = "norway oslo", helloGreeting = "Hei"),
        LanguageOption("da", "Danish", "DA", "da-DK", "Dansk", LanguageRegion.EUROPE, mlKitTag = "da", nmtTag = "da", searchAliases = "denmark copenhagen", helloGreeting = "Hej"),
        LanguageOption("fi", "Finnish", "FI", "fi-FI", "Suomi", LanguageRegion.EUROPE, mlKitTag = "fi", nmtTag = "fi", searchAliases = "finland helsinki", helloGreeting = "Hei"),
        LanguageOption("el", "Greek", "EL", "el-GR", "Ελληνικά", LanguageRegion.EUROPE, scriptNote = "Greek + Romanized", mlKitTag = "el", nmtTag = "el", searchAliases = "greece athens", helloGreeting = "Γεια σου (Yia sou)"),
        LanguageOption("cs", "Czech", "CS", "cs-CZ", "Čeština", LanguageRegion.EUROPE, mlKitTag = "cs", nmtTag = "cs", searchAliases = "prague czechia", helloGreeting = "Ahoj"),
        LanguageOption("ro", "Romanian", "RO", "ro-RO", "Română", LanguageRegion.EUROPE, mlKitTag = "ro", nmtTag = "ro", searchAliases = "romania bucharest", helloGreeting = "Salut"),
        LanguageOption("hu", "Hungarian", "HU", "hu-HU", "Magyar", LanguageRegion.EUROPE, mlKitTag = "hu", nmtTag = "hu", searchAliases = "hungary budapest", helloGreeting = "Szia"),

        // ==================== MAJOR INTERNATIONAL: AFRICA & AMERICAS ====================
        LanguageOption("sw", "Swahili", "SW", "sw-KE", "Kiswahili", LanguageRegion.AFRICA_AMERICAS, mlKitTag = "sw", nmtTag = "sw", searchAliases = "kenya tanzania east africa", helloGreeting = "Habari"),
        LanguageOption("af", "Afrikaans", "AF", "af-ZA", "Afrikaans", LanguageRegion.AFRICA_AMERICAS, mlKitTag = "af", nmtTag = "af", searchAliases = "south africa", helloGreeting = "Hallo")
    )

    val indianCount: Int = all.count { it.isIndianPriority }

    fun byCode(code: String): LanguageOption =
        all.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: all.firstOrNull { it.code == "en" }
            ?: all.first()

    fun search(query: String, onlyIndian: Boolean = false, onlyOral: Boolean = false): List<LanguageOption> {
        val q = query.trim().lowercase()
        return all.filter { lang ->
            val regionMatch = !onlyIndian || lang.isIndianPriority
            val oralMatch = !onlyOral || lang.isOralOrPhonetic
            val textMatch = q.isEmpty() ||
                lang.label.lowercase().contains(q) ||
                lang.nativeName.lowercase().contains(q) ||
                lang.code.lowercase().contains(q) ||
                lang.shortCode.lowercase().contains(q) ||
                lang.scriptNote.lowercase().contains(q) ||
                lang.searchAliases.lowercase().contains(q) ||
                lang.region.title.lowercase().contains(q)
            regionMatch && oralMatch && textMatch
        }
    }
}

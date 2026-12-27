package com.example.data.model

enum class LanguageRegion(val title: String) {
    INDIAN_SCHEDULED("Indian Languages · Priority"),
    INDIAN_REGIONAL("Indian Oral & Regional Scripts"),
    ASIA_PACIFIC("Asia & Pacific"),
    MIDDLE_EAST("Middle East & Central Asia"),
    EUROPE("Europe"),
    AFRICA_AMERICAS("Africa & Americas")
}

/**
 * Rich metadata for worldwide translation languages, prioritizing all 22 Scheduled
 * Indian languages and oral / unwritten-script regional tongues alongside global languages.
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
    val searchAliases: String = ""
) {
    val isIndianPriority: Boolean
        get() = region == LanguageRegion.INDIAN_SCHEDULED || region == LanguageRegion.INDIAN_REGIONAL

    val hasMlKitOfflineModel: Boolean
        get() = mlKitTag != null

    val packTypeLabel: String
        get() = when {
            mlKitTag != null -> "On-device Neural + Phrasebook (~30 MB)"
            nmtTag != null -> "Offline Phrasebook + Live NMT (~180 KB)"
            else -> "Oral & Phonetic Offline Pack (~120 KB)"
        }

    val estimatedPackSizeLabel: String
        get() = if (mlKitTag != null) "~30 MB" else "~150 KB"

    companion object {
        val supported: List<LanguageOption>
            get() = LanguageCatalog.all

        fun byCode(code: String): LanguageOption = LanguageCatalog.byCode(code)
    }
}

object LanguageCatalog {
    val all: List<LanguageOption> = listOf(
        // ==================== PRIORITY 1: INDIAN SCHEDULED & TOP LANGUAGES ====================
        LanguageOption(
            code = "hi",
            label = "Hindi",
            shortCode = "HI",
            bcp47 = "hi-IN",
            nativeName = "हिन्दी",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Devanagari + Romanized",
            mlKitTag = "hi",
            nmtTag = "hi",
            searchAliases = "india bharat devanagari"
        ),
        LanguageOption(
            code = "bn",
            label = "Bengali",
            shortCode = "BN",
            bcp47 = "bn-IN",
            nativeName = "বাংলা",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Bengali script + Romanized",
            mlKitTag = "bn",
            nmtTag = "bn",
            searchAliases = "bangla kolkata india bangladesh"
        ),
        LanguageOption(
            code = "ta",
            label = "Tamil",
            shortCode = "TA",
            bcp47 = "ta-IN",
            nativeName = "தமிழ்",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Tamil script + Romanized",
            mlKitTag = "ta",
            nmtTag = "ta",
            searchAliases = "chennai madurai tamilnadu india srilanka"
        ),
        LanguageOption(
            code = "te",
            label = "Telugu",
            shortCode = "TE",
            bcp47 = "te-IN",
            nativeName = "తెలుగు",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Telugu script + Romanized",
            mlKitTag = "te",
            nmtTag = "te",
            searchAliases = "hyderabad andhra telangana india"
        ),
        LanguageOption(
            code = "mr",
            label = "Marathi",
            shortCode = "MR",
            bcp47 = "mr-IN",
            nativeName = "मराठी",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Devanagari + Romanized",
            mlKitTag = "mr",
            nmtTag = "mr",
            searchAliases = "mumbai pune maharashtra india"
        ),
        LanguageOption(
            code = "gu",
            label = "Gujarati",
            shortCode = "GU",
            bcp47 = "gu-IN",
            nativeName = "ગુજરાતી",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Gujarati script + Romanized",
            mlKitTag = "gu",
            nmtTag = "gu",
            searchAliases = "ahmedabad surat gujarat india"
        ),
        LanguageOption(
            code = "kn",
            label = "Kannada",
            shortCode = "KN",
            bcp47 = "kn-IN",
            nativeName = "ಕನ್ನಡ",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Kannada script + Romanized",
            mlKitTag = "kn",
            nmtTag = "kn",
            searchAliases = "bengaluru bangalore karnataka india"
        ),
        LanguageOption(
            code = "ml",
            label = "Malayalam",
            shortCode = "ML",
            bcp47 = "ml-IN",
            nativeName = "മലയാളം",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Malayalam script + Romanized",
            mlKitTag = null,
            nmtTag = "ml",
            cognateCode = "ta",
            searchAliases = "kochi kerala trivandrum india"
        ),
        LanguageOption(
            code = "or",
            label = "Odia (Odiya)",
            shortCode = "OR",
            bcp47 = "or-IN",
            nativeName = "ଓଡ଼ିଆ",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Odia script + Romanized",
            mlKitTag = null,
            nmtTag = "or",
            cognateCode = "bn",
            searchAliases = "odia odiya oriya bhubaneswar odisha india"
        ),
        LanguageOption(
            code = "pa",
            label = "Punjabi",
            shortCode = "PA",
            bcp47 = "pa-IN",
            nativeName = "ਪੰਜਾਬੀ",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Gurmukhi + Romanized",
            mlKitTag = null,
            nmtTag = "pa",
            cognateCode = "hi",
            searchAliases = "punjab chandigarh amritsar gurmukhi india"
        ),
        LanguageOption(
            code = "as",
            label = "Assamese",
            shortCode = "AS",
            bcp47 = "as-IN",
            nativeName = "অসমীয়া",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Assamese script + Romanized",
            mlKitTag = null,
            nmtTag = "as",
            cognateCode = "bn",
            searchAliases = "assam guwahati oxomiya northeast india"
        ),
        LanguageOption(
            code = "ur",
            label = "Urdu",
            shortCode = "UR",
            bcp47 = "ur-IN",
            nativeName = "اردو",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Nastaliq + Romanized",
            mlKitTag = "ur",
            nmtTag = "ur",
            searchAliases = "india pakistan hyderabad lucknow"
        ),
        LanguageOption(
            code = "mai",
            label = "Maithili",
            shortCode = "MAI",
            bcp47 = "hi-IN",
            nativeName = "मैथिली",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Devanagari / Tirhuta + Romanized",
            mlKitTag = null,
            nmtTag = "mai",
            cognateCode = "hi",
            searchAliases = "bihar mithila darbhanga nepal india"
        ),
        LanguageOption(
            code = "mni-Mtei",
            label = "Meitei (Manipuri)",
            shortCode = "MNI",
            bcp47 = "bn-IN",
            nativeName = "ꯃꯩꯇꯩꯂꯣꯟ",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Meitei Mayek & Romanized",
            mlKitTag = null,
            nmtTag = "mni-Mtei",
            cognateCode = "bn",
            searchAliases = "manipur imphal meitei manipuri northeast india"
        ),
        LanguageOption(
            code = "gom",
            label = "Konkani",
            shortCode = "GOM",
            bcp47 = "mr-IN",
            nativeName = "कोंकणी",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Devanagari / Roman + Phonetic",
            mlKitTag = null,
            nmtTag = "gom",
            cognateCode = "mr",
            searchAliases = "goa mangalore konkan india"
        ),
        LanguageOption(
            code = "doi",
            label = "Dogri",
            shortCode = "DOI",
            bcp47 = "hi-IN",
            nativeName = "डोगरी",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Devanagari + Romanized",
            mlKitTag = null,
            nmtTag = "doi",
            cognateCode = "hi",
            searchAliases = "jammu himachal dogra india"
        ),
        LanguageOption(
            code = "sat",
            label = "Santali (Ol Chiki)",
            shortCode = "SAT",
            bcp47 = "hi-IN",
            nativeName = "ᱥᱟᱱᱛᱟᱲᱤ",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Ol Chiki script + Oral Roman",
            mlKitTag = null,
            nmtTag = "sat",
            cognateCode = "sat-Latn",
            searchAliases = "santhali jharkhand odisha bengal india"
        ),
        LanguageOption(
            code = "brx",
            label = "Bodo",
            shortCode = "BRX",
            bcp47 = "hi-IN",
            nativeName = "बड़ो · Bodo",
            region = LanguageRegion.INDIAN_SCHEDULED,
            isOralOrPhonetic = true,
            scriptNote = "Devanagari & Roman Phonetic",
            mlKitTag = null,
            nmtTag = null,
            cognateCode = "hi",
            searchAliases = "bodoland assam northeast india oral"
        ),
        LanguageOption(
            code = "ks",
            label = "Kashmiri",
            shortCode = "KS",
            bcp47 = "ur-IN",
            nativeName = "कॉशुर · کٲشُر",
            region = LanguageRegion.INDIAN_SCHEDULED,
            isOralOrPhonetic = true,
            scriptNote = "Phonetic Roman, Perso-Arabic & Devanagari",
            mlKitTag = null,
            nmtTag = null,
            cognateCode = "ur",
            searchAliases = "kashmir srinagar koshur india"
        ),
        LanguageOption(
            code = "sd",
            label = "Sindhi",
            shortCode = "SD",
            bcp47 = "hi-IN",
            nativeName = "سنڌي · सिन्धी",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Arabic/Devanagari + Romanized",
            mlKitTag = null,
            nmtTag = "sd",
            cognateCode = "ur",
            searchAliases = "sindh ulhasnagar gandhidham india"
        ),
        LanguageOption(
            code = "ne",
            label = "Nepali",
            shortCode = "NE",
            bcp47 = "ne-NP",
            nativeName = "नेपाली",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Devanagari + Romanized",
            mlKitTag = null,
            nmtTag = "ne",
            cognateCode = "hi",
            searchAliases = "sikkim darjeeling kathmandu nepal india"
        ),
        LanguageOption(
            code = "sa",
            label = "Sanskrit",
            shortCode = "SA",
            bcp47 = "hi-IN",
            nativeName = "संस्कृतम्",
            region = LanguageRegion.INDIAN_SCHEDULED,
            scriptNote = "Devanagari + IAST Romanized",
            mlKitTag = null,
            nmtTag = "sa",
            cognateCode = "hi",
            searchAliases = "classical vedic india"
        ),

        // ==================== PRIORITY 2: INDIAN ORAL / UNWRITTEN-SCRIPT & REGIONAL ====================
        LanguageOption(
            code = "saz",
            label = "Saurashtra",
            shortCode = "SAZ",
            bcp47 = "ta-IN",
            nativeName = "Saurashtra · सौराष्ट्र",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "Oral-primary · Phonetic Roman & cognates",
            mlKitTag = null,
            nmtTag = null,
            cognateCode = "ta",
            searchAliases = "saurashtri sourashtra madurai thanjavur salem tamilnadu oral unwritten"
        ),
        LanguageOption(
            code = "tcy",
            label = "Tulu",
            shortCode = "TCY",
            bcp47 = "kn-IN",
            nativeName = "ತುಳು · Tulu",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "Oral-primary · Kannada & Roman Phonetic",
            mlKitTag = null,
            nmtTag = "tcy",
            cognateCode = "kn",
            searchAliases = "tuluva mangalore udupi karavali karnataka oral unwritten"
        ),
        LanguageOption(
            code = "sat-Latn",
            label = "Santali (Oral Phonetic)",
            shortCode = "SAT-R",
            bcp47 = "en-IN",
            nativeName = "Santali Romanized",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "Romanized spoken form",
            mlKitTag = null,
            nmtTag = "sat-Latn",
            cognateCode = "sat",
            searchAliases = "santhali roman oral tribal india"
        ),
        LanguageOption(
            code = "bho",
            label = "Bhojpuri",
            shortCode = "BHO",
            bcp47 = "hi-IN",
            nativeName = "भोजपुरी",
            region = LanguageRegion.INDIAN_REGIONAL,
            scriptNote = "Devanagari + Oral Roman",
            mlKitTag = null,
            nmtTag = "bho",
            cognateCode = "hi",
            searchAliases = "varanasi patna bihar purvanchal india"
        ),
        LanguageOption(
            code = "mwr",
            label = "Marwari / Rajasthani",
            shortCode = "MWR",
            bcp47 = "hi-IN",
            nativeName = "मारवाड़ी",
            region = LanguageRegion.INDIAN_REGIONAL,
            scriptNote = "Devanagari + Oral Roman",
            mlKitTag = null,
            nmtTag = "mwr",
            cognateCode = "hi",
            searchAliases = "jaipur jodhpur udaipur rajasthan india"
        ),
        LanguageOption(
            code = "awa",
            label = "Awadhi",
            shortCode = "AWA",
            bcp47 = "hi-IN",
            nativeName = "अवधी",
            region = LanguageRegion.INDIAN_REGIONAL,
            scriptNote = "Devanagari + Oral Roman",
            mlKitTag = null,
            nmtTag = "awa",
            cognateCode = "hi",
            searchAliases = "lucknow ayodhya prayagraj uttarpradesh india"
        ),
        LanguageOption(
            code = "kha",
            label = "Khasi",
            shortCode = "KHA",
            bcp47 = "en-IN",
            nativeName = "Ka Ktien Khasi",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "Oral-origin · Roman Phonetic",
            mlKitTag = null,
            nmtTag = "kha",
            cognateCode = null,
            searchAliases = "shillong meghalaya northeast india oral"
        ),
        LanguageOption(
            code = "lus",
            label = "Mizo",
            shortCode = "LUS",
            bcp47 = "en-IN",
            nativeName = "Mizo ṭawng",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "Oral-origin · Roman Phonetic",
            mlKitTag = null,
            nmtTag = "lus",
            cognateCode = null,
            searchAliases = "aizawl mizoram lushai northeast india oral"
        ),
        LanguageOption(
            code = "trp",
            label = "Kokborok (Tripuri)",
            shortCode = "TRP",
            bcp47 = "bn-IN",
            nativeName = "Kokborok",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "Oral-primary · Roman & Bengali",
            mlKitTag = null,
            nmtTag = "trp",
            cognateCode = "bn",
            searchAliases = "agartala tripura northeast india oral"
        ),
        LanguageOption(
            code = "kfa",
            label = "Kodava (Coorgi)",
            shortCode = "KFA",
            bcp47 = "kn-IN",
            nativeName = "Kodava Takk",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "No distinct script · Phonetic Roman",
            mlKitTag = null,
            nmtTag = null,
            cognateCode = "kn",
            searchAliases = "coorg madikeri kodagu karnataka oral unwritten"
        ),
        LanguageOption(
            code = "gon",
            label = "Gondi",
            shortCode = "GON",
            bcp47 = "hi-IN",
            nativeName = "Gondi · गोंडी",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "Oral-primary · Phonetic Roman",
            mlKitTag = null,
            nmtTag = null,
            cognateCode = "hi",
            searchAliases = "bastar vidarbha central india tribal oral unwritten"
        ),
        LanguageOption(
            code = "bfq",
            label = "Badaga",
            shortCode = "BFQ",
            bcp47 = "ta-IN",
            nativeName = "Badagu",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "No written script · Phonetic Roman",
            mlKitTag = null,
            nmtTag = null,
            cognateCode = "ta",
            searchAliases = "ooty nilgiris tamilnadu oral unwritten"
        ),
        LanguageOption(
            code = "bgc",
            label = "Haryanvi",
            shortCode = "BGC",
            bcp47 = "hi-IN",
            nativeName = "हरियाणवी",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "Oral-primary · Devanagari & Roman",
            mlKitTag = null,
            nmtTag = null,
            cognateCode = "hi",
            searchAliases = "haryana gurugram rohtak north india"
        ),
        LanguageOption(
            code = "hne",
            label = "Chhattisgarhi",
            shortCode = "HNE",
            bcp47 = "hi-IN",
            nativeName = "छत्तीसगढ़ी",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "Devanagari & Oral Roman",
            mlKitTag = null,
            nmtTag = null,
            cognateCode = "hi",
            searchAliases = "raipur bilaspur chhattisgarh india"
        ),
        LanguageOption(
            code = "mag",
            label = "Magahi",
            shortCode = "MAG",
            bcp47 = "hi-IN",
            nativeName = "मगही",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "Devanagari & Oral Roman",
            mlKitTag = null,
            nmtTag = null,
            cognateCode = "hi",
            searchAliases = "gaya patna magadh bihar india"
        ),
        LanguageOption(
            code = "grt",
            label = "Garo (A·chik)",
            shortCode = "GRT",
            bcp47 = "en-IN",
            nativeName = "A·chikku",
            region = LanguageRegion.INDIAN_REGIONAL,
            isOralOrPhonetic = true,
            scriptNote = "Oral-origin · Roman Phonetic",
            mlKitTag = null,
            nmtTag = null,
            cognateCode = null,
            searchAliases = "tura meghalaya northeast india oral"
        ),

        // ==================== GLOBAL CORE & ASIA-PACIFIC ====================
        LanguageOption("en", "English", "EN", "en-US", "English", LanguageRegion.EUROPE, mlKitTag = "en", nmtTag = "en", searchAliases = "uk usa australia india global"),
        LanguageOption("zh", "Chinese (Simplified)", "ZH", "zh-CN", "简体中文", LanguageRegion.ASIA_PACIFIC, scriptNote = "Hanzi + Pinyin", mlKitTag = "zh", nmtTag = "zh-CN", searchAliases = "mandarin china beijing shanghai"),
        LanguageOption("zh-TW", "Chinese (Traditional)", "ZH-T", "zh-TW", "繁體中文", LanguageRegion.ASIA_PACIFIC, scriptNote = "Traditional Hanzi + Pinyin", mlKitTag = "zh", nmtTag = "zh-TW", searchAliases = "taiwan hongkong mandarin"),
        LanguageOption("ja", "Japanese", "JA", "ja-JP", "日本語", LanguageRegion.ASIA_PACIFIC, scriptNote = "Kanji/Kana + Romaji", mlKitTag = "ja", nmtTag = "ja", searchAliases = "tokyo osaka japan"),
        LanguageOption("ko", "Korean", "KO", "ko-KR", "한국어", LanguageRegion.ASIA_PACIFIC, scriptNote = "Hangul + Romanized", mlKitTag = "ko", nmtTag = "ko", searchAliases = "seoul korea"),
        LanguageOption("th", "Thai", "TH", "th-TH", "ไทย", LanguageRegion.ASIA_PACIFIC, scriptNote = "Thai script + Romanized", mlKitTag = "th", nmtTag = "th", searchAliases = "bangkok thailand"),
        LanguageOption("vi", "Vietnamese", "VI", "vi-VN", "Tiếng Việt", LanguageRegion.ASIA_PACIFIC, mlKitTag = "vi", nmtTag = "vi", searchAliases = "hanoi hochiminh vietnam"),
        LanguageOption("id", "Indonesian", "ID", "id-ID", "Bahasa Indonesia", LanguageRegion.ASIA_PACIFIC, mlKitTag = "id", nmtTag = "id", searchAliases = "jakarta bali indonesia"),
        LanguageOption("ms", "Malay", "MS", "ms-MY", "Bahasa Melayu", LanguageRegion.ASIA_PACIFIC, mlKitTag = "ms", nmtTag = "ms", searchAliases = "kualalumpur malaysia brunei"),
        LanguageOption("tl", "Filipino (Tagalog)", "TL", "fil-PH", "Tagalog", LanguageRegion.ASIA_PACIFIC, mlKitTag = "tl", nmtTag = "tl", searchAliases = "manila philippines"),
        LanguageOption("my", "Burmese (Myanmar)", "MY", "my-MM", "မြန်မာစာ", LanguageRegion.ASIA_PACIFIC, scriptNote = "Myanmar script + Romanized", nmtTag = "my", searchAliases = "yangon myanmar burma"),
        LanguageOption("km", "Khmer", "KM", "km-KH", "ភាសាខ្មែរ", LanguageRegion.ASIA_PACIFIC, scriptNote = "Khmer script + Romanized", nmtTag = "km", searchAliases = "cambodia phnompenh"),
        LanguageOption("lo", "Lao", "LO", "lo-LA", "ພາສາລາວ", LanguageRegion.ASIA_PACIFIC, scriptNote = "Lao script + Romanized", nmtTag = "lo", searchAliases = "laos vientiane"),
        LanguageOption("si", "Sinhala", "SI", "si-LK", "සිංහල", LanguageRegion.ASIA_PACIFIC, scriptNote = "Sinhala script + Romanized", nmtTag = "si", searchAliases = "colombo srilanka"),
        LanguageOption("dz", "Dzongkha (Bhutia)", "DZ", "bo-CN", "རྫོང་ཁ", LanguageRegion.ASIA_PACIFIC, scriptNote = "Tibetan script + Romanized", nmtTag = "dz", searchAliases = "bhutan thimphu sikkim bhutia"),
        LanguageOption("new", "Newari (Nepal Bhasa)", "NEW", "ne-NP", "नेपाल भाषा", LanguageRegion.ASIA_PACIFIC, scriptNote = "Devanagari + Romanized", nmtTag = "new", searchAliases = "kathmandu patan nepal"),
        LanguageOption("mn", "Mongolian", "MN", "mn-MN", "Монгол", LanguageRegion.ASIA_PACIFIC, nmtTag = "mn", searchAliases = "ulaanbaatar mongolia"),
        LanguageOption("jv", "Javanese", "JV", "id-ID", "Basa Jawa", LanguageRegion.ASIA_PACIFIC, nmtTag = "jv", searchAliases = "java indonesia"),
        LanguageOption("su", "Sundanese", "SU", "id-ID", "Basa Sunda", LanguageRegion.ASIA_PACIFIC, nmtTag = "su", searchAliases = "bandung indonesia"),
        LanguageOption("ceb", "Cebuano", "CEB", "fil-PH", "Binisaya", LanguageRegion.ASIA_PACIFIC, nmtTag = "ceb", searchAliases = "cebu philippines"),
        LanguageOption("mi", "Māori", "MI", "en-NZ", "Te Reo Māori", LanguageRegion.ASIA_PACIFIC, nmtTag = "mi", searchAliases = "newzealand aotearoa"),
        LanguageOption("sm", "Samoan", "SM", "en-US", "Gagana Samoa", LanguageRegion.ASIA_PACIFIC, nmtTag = "sm", searchAliases = "samoa polynesia"),
        LanguageOption("haw", "Hawaiian", "HAW", "en-US", "ʻŌlelo Hawaiʻi", LanguageRegion.ASIA_PACIFIC, nmtTag = "haw", searchAliases = "hawaii"),

        // ==================== MIDDLE EAST & CENTRAL ASIA ====================
        LanguageOption("ar", "Arabic", "AR", "ar-SA", "العربية", LanguageRegion.MIDDLE_EAST, scriptNote = "Arabic script + Romanized", mlKitTag = "ar", nmtTag = "ar", searchAliases = "dubai uae saudi egypt"),
        LanguageOption("fa", "Persian (Farsi)", "FA", "fa-IR", "فارسی", LanguageRegion.MIDDLE_EAST, scriptNote = "Persian script + Romanized", mlKitTag = "fa", nmtTag = "fa", searchAliases = "iran tehran farsi"),
        LanguageOption("tr", "Turkish", "TR", "tr-TR", "Türkçe", LanguageRegion.MIDDLE_EAST, mlKitTag = "tr", nmtTag = "tr", searchAliases = "istanbul turkey turkiye"),
        LanguageOption("he", "Hebrew", "HE", "he-IL", "עברית", LanguageRegion.MIDDLE_EAST, scriptNote = "Hebrew + Romanized", mlKitTag = "he", nmtTag = "he", searchAliases = "israel telaviv jerusalem"),
        LanguageOption("az", "Azerbaijani", "AZ", "az-AZ", "Azərbaycan", LanguageRegion.MIDDLE_EAST, nmtTag = "az", searchAliases = "baku azerbaijan"),
        LanguageOption("hy", "Armenian", "HY", "hy-AM", "Հայերեն", LanguageRegion.MIDDLE_EAST, nmtTag = "hy", searchAliases = "yerevan armenia"),
        LanguageOption("ka", "Georgian", "KA", "ka-GE", "ქართული", LanguageRegion.MIDDLE_EAST, mlKitTag = "ka", nmtTag = "ka", searchAliases = "tbilisi georgia"),
        LanguageOption("kk", "Kazakh", "KK", "kk-KZ", "Қазақ тілі", LanguageRegion.MIDDLE_EAST, nmtTag = "kk", searchAliases = "almaty astana kazakhstan"),
        LanguageOption("uz", "Uzbek", "UZ", "uz-UZ", "Oʻzbek", LanguageRegion.MIDDLE_EAST, nmtTag = "uz", searchAliases = "tashkent samarkand uzbekistan"),
        LanguageOption("ky", "Kyrgyz", "KY", "ru-RU", "Кыргызча", LanguageRegion.MIDDLE_EAST, nmtTag = "ky", searchAliases = "bishkek kyrgyzstan"),
        LanguageOption("tg", "Tajik", "TG", "fa-IR", "Тоҷикӣ", LanguageRegion.MIDDLE_EAST, nmtTag = "tg", searchAliases = "dushanbe tajikistan"),
        LanguageOption("ps", "Pashto", "PS", "fa-IR", "پښتو", LanguageRegion.MIDDLE_EAST, nmtTag = "ps", searchAliases = "kabul afghanistan"),
        LanguageOption("ku", "Kurdish (Kurmanji)", "KU", "tr-TR", "Kurdî", LanguageRegion.MIDDLE_EAST, nmtTag = "ku", searchAliases = "kurdistan"),
        LanguageOption("ug", "Uyghur", "UG", "zh-CN", "ئۇيغۇرچە", LanguageRegion.MIDDLE_EAST, nmtTag = "ug", searchAliases = "uyghur"),

        // ==================== EUROPE ====================
        LanguageOption("es", "Spanish", "ES", "es-ES", "Español", LanguageRegion.EUROPE, mlKitTag = "es", nmtTag = "es", searchAliases = "spain madrid mexico latam"),
        LanguageOption("fr", "French", "FR", "fr-FR", "Français", LanguageRegion.EUROPE, mlKitTag = "fr", nmtTag = "fr", searchAliases = "france paris canada"),
        LanguageOption("de", "German", "DE", "de-DE", "Deutsch", LanguageRegion.EUROPE, mlKitTag = "de", nmtTag = "de", searchAliases = "germany berlin munich austria swiss"),
        LanguageOption("it", "Italian", "IT", "it-IT", "Italiano", LanguageRegion.EUROPE, mlKitTag = "it", nmtTag = "it", searchAliases = "italy rome milan"),
        LanguageOption("pt", "Portuguese", "PT", "pt-PT", "Português", LanguageRegion.EUROPE, mlKitTag = "pt", nmtTag = "pt", searchAliases = "portugal brazil lisbon"),
        LanguageOption("ru", "Russian", "RU", "ru-RU", "Русский", LanguageRegion.EUROPE, scriptNote = "Cyrillic + Romanized", mlKitTag = "ru", nmtTag = "ru", searchAliases = "russia moscow"),
        LanguageOption("nl", "Dutch", "NL", "nl-NL", "Nederlands", LanguageRegion.EUROPE, mlKitTag = "nl", nmtTag = "nl", searchAliases = "netherlands amsterdam belgium"),
        LanguageOption("pl", "Polish", "PL", "pl-PL", "Polski", LanguageRegion.EUROPE, mlKitTag = "pl", nmtTag = "pl", searchAliases = "poland warsaw"),
        LanguageOption("uk", "Ukrainian", "UK", "uk-UA", "Українська", LanguageRegion.EUROPE, mlKitTag = "uk", nmtTag = "uk", searchAliases = "ukraine kyiv"),
        LanguageOption("sv", "Swedish", "SV", "sv-SE", "Svenska", LanguageRegion.EUROPE, mlKitTag = "sv", nmtTag = "sv", searchAliases = "sweden stockholm"),
        LanguageOption("no", "Norwegian", "NO", "nb-NO", "Norsk", LanguageRegion.EUROPE, mlKitTag = "no", nmtTag = "no", searchAliases = "norway oslo"),
        LanguageOption("da", "Danish", "DA", "da-DK", "Dansk", LanguageRegion.EUROPE, mlKitTag = "da", nmtTag = "da", searchAliases = "denmark copenhagen"),
        LanguageOption("fi", "Finnish", "FI", "fi-FI", "Suomi", LanguageRegion.EUROPE, mlKitTag = "fi", nmtTag = "fi", searchAliases = "finland helsinki"),
        LanguageOption("el", "Greek", "EL", "el-GR", "Ελληνικά", LanguageRegion.EUROPE, scriptNote = "Greek + Romanized", mlKitTag = "el", nmtTag = "el", searchAliases = "greece athens"),
        LanguageOption("cs", "Czech", "CS", "cs-CZ", "Čeština", LanguageRegion.EUROPE, mlKitTag = "cs", nmtTag = "cs", searchAliases = "prague czechia"),
        LanguageOption("ro", "Romanian", "RO", "ro-RO", "Română", LanguageRegion.EUROPE, mlKitTag = "ro", nmtTag = "ro", searchAliases = "romania bucharest"),
        LanguageOption("hu", "Hungarian", "HU", "hu-HU", "Magyar", LanguageRegion.EUROPE, mlKitTag = "hu", nmtTag = "hu", searchAliases = "hungary budapest"),
        LanguageOption("bg", "Bulgarian", "BG", "bg-BG", "Български", LanguageRegion.EUROPE, mlKitTag = "bg", nmtTag = "bg", searchAliases = "bulgaria sofia"),
        LanguageOption("hr", "Croatian", "HR", "hr-HR", "Hrvatski", LanguageRegion.EUROPE, mlKitTag = "hr", nmtTag = "hr", searchAliases = "croatia zagreb"),
        LanguageOption("sr", "Serbian", "SR", "sr-RS", "Српски", LanguageRegion.EUROPE, nmtTag = "sr", searchAliases = "serbia belgrade"),
        LanguageOption("sk", "Slovak", "SK", "sk-SK", "Slovenčina", LanguageRegion.EUROPE, mlKitTag = "sk", nmtTag = "sk", searchAliases = "slovakia bratislava"),
        LanguageOption("sl", "Slovenian", "SL", "sl-SI", "Slovenščina", LanguageRegion.EUROPE, mlKitTag = "sl", nmtTag = "sl", searchAliases = "slovenia ljubljana"),
        LanguageOption("ca", "Catalan", "CA", "ca-ES", "Català", LanguageRegion.EUROPE, mlKitTag = "ca", nmtTag = "ca", searchAliases = "barcelona catalonia"),
        LanguageOption("eu", "Basque", "EU", "es-ES", "Euskara", LanguageRegion.EUROPE, nmtTag = "eu", searchAliases = "basque bilbao"),
        LanguageOption("gl", "Galician", "GL", "es-ES", "Galego", LanguageRegion.EUROPE, mlKitTag = "gl", nmtTag = "gl", searchAliases = "galicia spain"),
        LanguageOption("ga", "Irish", "GA", "ga-IE", "Gaeilge", LanguageRegion.EUROPE, mlKitTag = "ga", nmtTag = "ga", searchAliases = "ireland dublin"),
        LanguageOption("cy", "Welsh", "CY", "cy-GB", "Cymraeg", LanguageRegion.EUROPE, mlKitTag = "cy", nmtTag = "cy", searchAliases = "wales cardiff"),
        LanguageOption("gd", "Scottish Gaelic", "GD", "en-GB", "Gàidhlig", LanguageRegion.EUROPE, nmtTag = "gd", searchAliases = "scotland edinburgh"),
        LanguageOption("is", "Icelandic", "IS", "is-IS", "Íslenska", LanguageRegion.EUROPE, mlKitTag = "is", nmtTag = "is", searchAliases = "iceland reykjavik"),
        LanguageOption("et", "Estonian", "ET", "et-EE", "Eesti", LanguageRegion.EUROPE, mlKitTag = "et", nmtTag = "et", searchAliases = "estonia tallinn"),
        LanguageOption("lv", "Latvian", "LV", "lv-LV", "Latviešu", LanguageRegion.EUROPE, mlKitTag = "lv", nmtTag = "lv", searchAliases = "latvia riga"),
        LanguageOption("lt", "Lithuanian", "LT", "lt-LT", "Lietuvių", LanguageRegion.EUROPE, mlKitTag = "lt", nmtTag = "lt", searchAliases = "lithuania vilnius"),
        LanguageOption("sq", "Albanian", "SQ", "sq-AL", "Shqip", LanguageRegion.EUROPE, mlKitTag = "sq", nmtTag = "sq", searchAliases = "albania tirana"),
        LanguageOption("mk", "Macedonian", "MK", "mk-MK", "Македонски", LanguageRegion.EUROPE, mlKitTag = "mk", nmtTag = "mk", searchAliases = "macedonia skopje"),
        LanguageOption("be", "Belarusian", "BE", "ru-RU", "Беларуская", LanguageRegion.EUROPE, mlKitTag = "be", nmtTag = "be", searchAliases = "belarus minsk"),
        LanguageOption("mt", "Maltese", "MT", "en-GB", "Malti", LanguageRegion.EUROPE, mlKitTag = "mt", nmtTag = "mt", searchAliases = "malta valletta"),
        LanguageOption("lb", "Luxembourgish", "LB", "de-DE", "Lëtzebuergesch", LanguageRegion.EUROPE, nmtTag = "lb", searchAliases = "luxembourg"),
        LanguageOption("la", "Latin", "LA", "it-IT", "Latina", LanguageRegion.EUROPE, nmtTag = "la", searchAliases = "rome classical"),
        LanguageOption("eo", "Esperanto", "EO", "en-US", "Esperanto", LanguageRegion.EUROPE, mlKitTag = "eo", nmtTag = "eo", searchAliases = "constructed international"),

        // ==================== AFRICA & AMERICAS ====================
        LanguageOption("sw", "Swahili", "SW", "sw-KE", "Kiswahili", LanguageRegion.AFRICA_AMERICAS, mlKitTag = "sw", nmtTag = "sw", searchAliases = "kenya tanzania east africa"),
        LanguageOption("af", "Afrikaans", "AF", "af-ZA", "Afrikaans", LanguageRegion.AFRICA_AMERICAS, mlKitTag = "af", nmtTag = "af", searchAliases = "south africa"),
        LanguageOption("am", "Amharic", "AM", "en-US", "አማርኛ", LanguageRegion.AFRICA_AMERICAS, scriptNote = "Ge'ez + Romanized", nmtTag = "am", searchAliases = "ethiopia addisababa"),
        LanguageOption("ha", "Hausa", "HA", "en-US", "Hausa", LanguageRegion.AFRICA_AMERICAS, nmtTag = "ha", searchAliases = "nigeria niger west africa"),
        LanguageOption("yo", "Yoruba", "YO", "en-US", "Yorùbá", LanguageRegion.AFRICA_AMERICAS, nmtTag = "yo", searchAliases = "nigeria lagos"),
        LanguageOption("ig", "Igbo", "IG", "en-US", "Igbo", LanguageRegion.AFRICA_AMERICAS, nmtTag = "ig", searchAliases = "nigeria"),
        LanguageOption("zu", "Zulu", "ZU", "en-ZA", "isiZulu", LanguageRegion.AFRICA_AMERICAS, nmtTag = "zu", searchAliases = "south africa durban"),
        LanguageOption("xh", "Xhosa", "XH", "en-ZA", "isiXhosa", LanguageRegion.AFRICA_AMERICAS, nmtTag = "xh", searchAliases = "south africa capetown"),
        LanguageOption("so", "Somali", "SO", "en-US", "Soomaali", LanguageRegion.AFRICA_AMERICAS, nmtTag = "so", searchAliases = "somalia mogadishu"),
        LanguageOption("sn", "Shona", "SN", "en-US", "chiShona", LanguageRegion.AFRICA_AMERICAS, nmtTag = "sn", searchAliases = "zimbabwe harare"),
        LanguageOption("mg", "Malagasy", "MG", "fr-FR", "Malagasy", LanguageRegion.AFRICA_AMERICAS, nmtTag = "mg", searchAliases = "madagascar"),
        LanguageOption("ny", "Chichewa", "NY", "en-US", "Chichewa", LanguageRegion.AFRICA_AMERICAS, nmtTag = "ny", searchAliases = "malawi zambia"),
        LanguageOption("ht", "Haitian Creole", "HT", "fr-FR", "Kreyòl Ayisyen", LanguageRegion.AFRICA_AMERICAS, mlKitTag = "ht", nmtTag = "ht", searchAliases = "haiti caribbean"),
        LanguageOption("qu", "Quechua", "QU", "es-PE", "Runasimi", LanguageRegion.AFRICA_AMERICAS, nmtTag = "qu", searchAliases = "peru cusco andes"),
        LanguageOption("gn", "Guarani", "GN", "es-PY", "Avañe'ẽ", LanguageRegion.AFRICA_AMERICAS, nmtTag = "gn", searchAliases = "paraguay")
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

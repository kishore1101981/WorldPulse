package com.example.data.model

/**
 * Curated offline phrasebook entries with native script + spoken phonetics
 * for the major Indian languages supported by WorldPulse.
 */
data class LexiconEntry(
    val en: String,
    val nativeText: String,
    val phonetic: String = ""
)

object IndianSpokenLexicon {

    /**
     * Core travel, dining, shopping, direction, emergency, and conversational phrases
     * used for immediate offline phrase lookups and hydrating downloadable language packs.
     */
    val coreSeedPhrases: List<String> = listOf(
        "Hello",
        "Good morning",
        "Good evening",
        "Thank you",
        "Thank you very much",
        "Please",
        "Sorry",
        "Excuse me",
        "Yes",
        "No",
        "How are you?",
        "I am fine",
        "What is your name?",
        "My name is",
        "Nice to meet you",
        "Goodbye",
        "See you soon",
        "Welcome",
        "Help",
        "Please help me",
        "Where is the airport?",
        "Where is the train station?",
        "Where is the bus stop?",
        "Where is the hotel?",
        "Where is the hospital?",
        "Where is the restroom?",
        "How much does this cost?",
        "Too expensive",
        "Can you lower the price?",
        "I want to buy this",
        "Bill please",
        "Do you accept card?",
        "Water",
        "Drinking water",
        "Food",
        "Vegetarian food",
        "Not spicy",
        "Tea",
        "Coffee",
        "Rice",
        "Delicious",
        "I am hungry",
        "I need a doctor",
        "Call the police",
        "I lost my bag",
        "I do not understand",
        "Do you speak English?",
        "Speak slowly please",
        "Left",
        "Right",
        "Straight ahead",
        "Stop here",
        "How far is it?",
        "Today",
        "Tomorrow",
        "Now",
        "Morning",
        "Night",
        "Friend",
        "Family",
        "Good",
        "Bad",
        "Big",
        "Small",
        "Hot",
        "Cold",
        "Money",
        "Taxi",
        "One",
        "Two",
        "Three",
        "Four",
        "Five",
        "Ten",
        "Hundred"
    )

    private val entriesByCode: Map<String, List<LexiconEntry>> by lazy {
        mapOf(
            "hi" to listOf(
                LexiconEntry("hello", "नमस्ते", "Namaste"),
                LexiconEntry("thank you", "धन्यवाद", "Dhanyavaad"),
                LexiconEntry("please", "कृपया", "Kripaya"),
                LexiconEntry("yes", "हाँ", "Haan"),
                LexiconEntry("no", "नहीं", "Nahi"),
                LexiconEntry("how are you?", "आप कैसे हैं?", "Aap kaise hain?"),
                LexiconEntry("i am fine", "मैं ठीक हूँ", "Main theek hoon"),
                LexiconEntry("water", "पानी", "Paani"),
                LexiconEntry("food", "खाना", "Khaana"),
                LexiconEntry("how much?", "कितने का है?", "Kitne ka hai?")
            ),
            "bn" to listOf(
                LexiconEntry("hello", "নমস্কার / হ্যালো", "Namaskar"),
                LexiconEntry("thank you", "ধন্যবাদ", "Dhanyabad"),
                LexiconEntry("please", "দয়া করে", "Doya kore"),
                LexiconEntry("yes", "হ্যাঁ", "Hyan"),
                LexiconEntry("no", "না", "Na"),
                LexiconEntry("how are you?", "কেমন আছেন?", "Kemon achhen?"),
                LexiconEntry("i am fine", "আমি ভালো আছি", "Ami bhalo achhi"),
                LexiconEntry("water", "জল", "Jol"),
                LexiconEntry("food", "খাবার", "Khabar"),
                LexiconEntry("how much?", "দাম কত?", "Daam koto?")
            ),
            "ta" to listOf(
                LexiconEntry("hello", "வணக்கம்", "Vanakkam"),
                LexiconEntry("thank you", "நன்றி", "Nandri"),
                LexiconEntry("please", "தயவுசெய்து", "Thayavuseithu"),
                LexiconEntry("yes", "ஆம்", "Aam"),
                LexiconEntry("no", "இல்லை", "Illai"),
                LexiconEntry("how are you?", "எப்படி இருக்கீங்க?", "Eppadi irukkeenga?"),
                LexiconEntry("i am fine", "நல்லா இருக்கேன்", "Nalla irukken"),
                LexiconEntry("water", "தண்ணீர்", "Thanneer"),
                LexiconEntry("food", "சாப்பாடு", "Saappaadu"),
                LexiconEntry("how much?", "எவ்வளவு?", "Evvalavu?")
            ),
            "te" to listOf(
                LexiconEntry("hello", "నమస్కారం", "Namaskaram"),
                LexiconEntry("thank you", "ధన్యవాదాలు", "Dhanyavadalu"),
                LexiconEntry("yes", "అవును", "Avunu"),
                LexiconEntry("no", "కాదు", "Kaadu"),
                LexiconEntry("water", "నీళ్ళు", "Neellu"),
                LexiconEntry("food", "భోజనం", "Bhojanam"),
                LexiconEntry("how much?", "ఎంత?", "Entha?")
            ),
            "mr" to listOf(
                LexiconEntry("hello", "नमस्कार", "Namaskar"),
                LexiconEntry("thank you", "धन्यवाद", "Dhanyavad"),
                LexiconEntry("yes", "होय", "Hoy"),
                LexiconEntry("no", "नाही", "Nahi"),
                LexiconEntry("water", "पाणी", "Paani"),
                LexiconEntry("food", "जेवण", "Jevan"),
                LexiconEntry("how much?", "किती पैसे?", "Kiti paise?")
            ),
            "gu" to listOf(
                LexiconEntry("hello", "નમસ્તે", "Namaste"),
                LexiconEntry("thank you", "આભાર", "Aabhar"),
                LexiconEntry("yes", "હા", "Ha"),
                LexiconEntry("no", "ના", "Na"),
                LexiconEntry("water", "પાણી", "Paani"),
                LexiconEntry("food", "જમવાનું", "Jamvanu"),
                LexiconEntry("how much?", "કેટલા રૂપિયા?", "Ketla rupiya?")
            ),
            "kn" to listOf(
                LexiconEntry("hello", "ನಮಸ್ಕಾರ", "Namaskara"),
                LexiconEntry("thank you", "ಧನ್ಯವಾದಗಳು", "Dhanyavadagalu"),
                LexiconEntry("yes", "ಹೌದು", "Haudu"),
                LexiconEntry("no", "ಇಲ್ಲ", "Illa"),
                LexiconEntry("water", "ನೀರು", "Neeru"),
                LexiconEntry("food", "ಊಟ", "Oota"),
                LexiconEntry("how much?", "ಎಷ್ಟು?", "Eshtu?")
            ),
            "ml" to listOf(
                LexiconEntry("hello", "നമസ്കാരം", "Namaskaram"),
                LexiconEntry("thank you", "നന്ദി", "Nandi"),
                LexiconEntry("yes", "അതെ", "Athe"),
                LexiconEntry("no", "അല്ല", "Alla"),
                LexiconEntry("water", "വെള്ളം", "Vellam"),
                LexiconEntry("food", "ഭക്ഷണം", "Bhakshanam"),
                LexiconEntry("how much?", "എത്ര രൂപ?", "Ethra roopa?")
            ),
            "pa" to listOf(
                LexiconEntry("hello", "ਸਤ ਸ੍ਰੀ ਅਕਾਲ", "Sat Sri Akal"),
                LexiconEntry("thank you", "ਧੰਨਵਾਦ", "Dhanvaad"),
                LexiconEntry("yes", "ਹਾਂਜੀ", "Haanji"),
                LexiconEntry("no", "ਨਹੀਂ", "Nahi"),
                LexiconEntry("water", "ਪਾਣੀ", "Paani"),
                LexiconEntry("food", "ਖਾਣਾ", "Khaana")
            ),
            "or" to listOf(
                LexiconEntry("hello", "ନମସ୍କାର", "Namaskāra"),
                LexiconEntry("good morning", "ଶୁଭ ସକାଳ", "Śubha sakāḷa"),
                LexiconEntry("thank you", "ଧନ୍ୟବାଦ", "Dhanyabād"),
                LexiconEntry("please", "ଦୟାକରି", "Dayākari"),
                LexiconEntry("sorry", "କ୍ଷମା କରନ୍ତୁ", "Kṣamā karantu"),
                LexiconEntry("yes", "ହଁ", "Haṅ"),
                LexiconEntry("no", "ନା", "Nā"),
                LexiconEntry("how are you?", "ଆପଣ କେମିତି ଅଛନ୍ତି?", "Āpaṇa kemiti achhanti?"),
                LexiconEntry("i am fine", "ମୁଁ ଭଲ ଅଛି", "Muṅ bhala achhi"),
                LexiconEntry("water", "ପାଣି", "Pāṇi"),
                LexiconEntry("food", "ଖାଦ୍ୟ", "Khādya"),
                LexiconEntry("how much?", "କେତେ ଟଙ୍କା?", "Kete ṭaṅkā?"),
                LexiconEntry("help", "ସାହାଯ୍ୟ", "Sāhāyya"),
                LexiconEntry("today", "ଆଜି", "Āji"),
                LexiconEntry("tomorrow", "କାଲି", "Kāli")
            ),
            "as" to listOf(
                LexiconEntry("hello", "নমস্কাৰ", "Nomoskar"),
                LexiconEntry("thank you", "ধন্যবাদ", "Dhanyabad"),
                LexiconEntry("water", "পানী", "Paani"),
                LexiconEntry("food", "খাদ্য", "Khaadya")
            ),
            "ur" to listOf(
                LexiconEntry("hello", "السلام علیکم", "Assalam-o-Alaikum"),
                LexiconEntry("thank you", "شکریہ", "Shukriya"),
                LexiconEntry("please", "براہ کرم", "Bara-e-karam"),
                LexiconEntry("yes", "جی ہاں", "Jee haan"),
                LexiconEntry("no", "نہیں", "Nahi"),
                LexiconEntry("how are you?", "آپ کیسے ہیں؟", "Aap kaise hain?"),
                LexiconEntry("i am fine", "میں ٹھیک ہوں", "Main theek hoon"),
                LexiconEntry("water", "پانی", "Paani"),
                LexiconEntry("food", "کھانا", "Khaana")
            )
        )
    }

    fun builtInEntriesFor(code: String): List<LexiconEntry> =
        entriesByCode[code].orEmpty()

    /**
     * Exact normalized phrase offline lookup supporting both En->Lang and Lang->En.
     */
    fun lookupOffline(
        text: String,
        sourceCode: String,
        targetCode: String,
        downloadedPackEntries: List<LexiconEntry>
    ): LexiconEntry? {
        val norm = normalizeQuery(text)
        if (norm.isBlank()) return null

        val targetAll = (downloadedPackEntries + builtInEntriesFor(targetCode))
        val sourceAll = (downloadedPackEntries + builtInEntriesFor(sourceCode))

        if (sourceCode.equals("en", ignoreCase = true)) {
            targetAll.firstOrNull { normalizeQuery(it.en) == norm }?.let { return it }
        } else if (targetCode.equals("en", ignoreCase = true)) {
            sourceAll.firstOrNull { entry ->
                normalizeQuery(entry.nativeText) == norm ||
                    normalizeQuery(entry.phonetic) == norm ||
                    entry.nativeText.split("/").any { normalizeQuery(it) == norm } ||
                    entry.phonetic.split("/").any { normalizeQuery(it) == norm }
            }?.let { found ->
                val enDisplay = found.en.replaceFirstChar { c -> c.uppercase() }
                return LexiconEntry(en = enDisplay, nativeText = enDisplay, phonetic = found.phonetic)
            }
        } else {
            val enKey = sourceAll.firstOrNull { entry ->
                normalizeQuery(entry.nativeText) == norm ||
                    normalizeQuery(entry.phonetic) == norm
            }?.en
            if (enKey != null) {
                targetAll.firstOrNull { normalizeQuery(it.en) == normalizeQuery(enKey) }?.let { return it }
            }
        }
        return null
    }

    internal fun normalizeQuery(raw: String): String =
        raw.trim()
            .lowercase()
            .replace(Regex("[?!.,।]+$"), "")
            .replace(Regex("\\s+"), " ")
}

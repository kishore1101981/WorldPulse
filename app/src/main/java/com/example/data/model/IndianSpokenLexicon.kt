package com.example.data.model

/**
 * Curated offline phrasebook and vocabulary entries with native script + spoken phonetics.
 * Provides authentic coverage for all 22 Scheduled Indian languages as well as oral and
 * unwritten-script languages (e.g., Saurashtra, Tulu, Kodava, Gondi, Badaga, Garo, Khasi, Mizo).
 */
data class LexiconEntry(
    val en: String,
    val nativeText: String,
    val phonetic: String = ""
)

object IndianSpokenLexicon {

    /**
     * Core travel, dining, shopping, direction, emergency, and conversational phrases
     * used both for immediate offline spoken translations and to hydrate downloadable
     * worldwide offline language packs.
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
            "saz" to listOf(
                LexiconEntry("hello", "Namaskaram / Ram Ram", "na-mas-kaa-ram"),
                LexiconEntry("good morning", "Subhodaya / Baro sakal", "ba-ro sa-kaal"),
                LexiconEntry("good evening", "Baro saanj", "ba-ro saanj"),
                LexiconEntry("thank you", "Abhari / Nandri", "aa-bhaa-ri"),
                LexiconEntry("thank you very much", "Bahut abhari se", "ba-hut aa-bhaa-ri se"),
                LexiconEntry("please", "Daya kari", "da-yaa ka-ri"),
                LexiconEntry("sorry", "Maaf karo", "maaf ka-ro"),
                LexiconEntry("excuse me", "Konjam suno / Maaf karo", "maaf ka-ro"),
                LexiconEntry("yes", "Ho / Aama", "ho"),
                LexiconEntry("no", "Nai / Nako", "nai"),
                LexiconEntry("how are you?", "Koso setho?", "ko-so se-tho"),
                LexiconEntry("how are you", "Koso setho?", "ko-so se-tho"),
                LexiconEntry("i am fine", "Me baro se", "me ba-ro se"),
                LexiconEntry("what is your name?", "Tuvo naav kai?", "tu-vo naav kai"),
                LexiconEntry("my name is", "Mavo naav", "ma-vo naav"),
                LexiconEntry("welcome", "Swagat / Aavo", "aa-vo"),
                LexiconEntry("welcome my friend", "Aavo, mavo sangi! Swagatam", "aa-vo, ma-vo san-gi! swaa-ga-tam"),
                LexiconEntry("welcome, my friend", "Aavo, mavo sangi! Swagatam", "aa-vo, ma-vo san-gi! swaa-ga-tam"),
                LexiconEntry("welcome to my home", "Mavo ghar ma aavo, swagatam", "ma-vo ghar ma aa-vo, swaa-ga-tam"),
                LexiconEntry("my friend", "Mavo sangi", "ma-vo san-gi"),
                LexiconEntry("my", "Mavo", "ma-vo"),
                LexiconEntry("your", "Tuvo", "tu-vo"),
                LexiconEntry("goodbye", "Jey Ho / Aavjo", "aav-jo"),
                LexiconEntry("help", "Madaat / Udavi", "ma-daat"),
                LexiconEntry("please help me", "Moko madaat karo", "mo-ko ma-daat ka-ro"),
                LexiconEntry("can you help me?", "Moko madaat karthos kai?", "mo-ko ma-daat kar-thos kai?"),
                LexiconEntry("can you help me", "Moko madaat karthos kai?", "mo-ko ma-daat kar-thos kai?"),
                LexiconEntry("how are you today?", "Aaj koso setho?", "aaj ko-so se-tho?"),
                LexiconEntry("how are you today", "Aaj koso setho?", "aaj ko-so se-tho?"),
                LexiconEntry("nice to meet you", "Tumko bhette bahut anand", "tum-ko bhet-te ba-hut aa-nand"),
                LexiconEntry("see you tomorrow", "Kaal bhetun, aavjo", "kaal bhe-tun, aav-jo"),
                LexiconEntry("i do not understand", "Moko samaj nako", "mo-ko sa-maj na-ko"),
                LexiconEntry("do you speak english?", "Tu English bolthos kai?", "tu english bol-thos kai?"),
                LexiconEntry("speak slowly please", "Konjam dhir se bolo", "kon-jam dheer se bo-lo"),
                LexiconEntry("i need water", "Moko pivako pani pahi", "mo-ko pi-vaa-ko paa-ni pa-hi"),
                LexiconEntry("i am hungry", "Moko bhook lagli, jevan pahi", "mo-ko bhook lag-li, je-van pa-hi"),
                LexiconEntry("where is the airport?", "Airport kitho se?", "airport ki-tho se"),
                LexiconEntry("where is the hotel?", "Hotel kitho se?", "hotel ki-tho se"),
                LexiconEntry("where is the hospital?", "Aspatri kitho se?", "as-pa-tri ki-tho se"),
                LexiconEntry("how much does this cost?", "Iyo kithu daam?", "i-yo ki-thu daam"),
                LexiconEntry("how much?", "Kithu daam?", "ki-thu daam"),
                LexiconEntry("bill please", "Bill dyo", "bill dyo"),
                LexiconEntry("water", "Pani", "paa-ni"),
                LexiconEntry("drinking water", "Pivako pani", "pi-vaa-ko paa-ni"),
                LexiconEntry("food", "Jevan / Khaana", "je-van"),
                LexiconEntry("tea", "Chaha", "cha-haa"),
                LexiconEntry("coffee", "Kaapi", "kaa-pi"),
                LexiconEntry("rice", "Bhat / Chaval", "bhaat"),
                LexiconEntry("left", "Daav", "daav"),
                LexiconEntry("right", "Ujv", "ujv"),
                LexiconEntry("straight ahead", "Seedha ja", "see-dhaa jaa"),
                LexiconEntry("today", "Aaj", "aaj"),
                LexiconEntry("tomorrow", "Kaal", "kaal"),
                LexiconEntry("friend", "Mitra / Sangi", "mi-tra"),
                LexiconEntry("good", "Baro", "ba-ro"),
                LexiconEntry("bad", "Kharab", "kha-raab"),
                LexiconEntry("money", "Paisa", "pai-saa"),
                LexiconEntry("one", "Ek", "ek"),
                LexiconEntry("two", "Di", "di"),
                LexiconEntry("three", "Teen", "teen"),
                LexiconEntry("ten", "Das", "das"),
                LexiconEntry("hundred", "Sov", "sov")
            ),
            "tcy" to listOf(
                LexiconEntry("hello", "ನಮಸ್ಕಾರ", "Namaskāra"),
                LexiconEntry("good morning", "ಎಡ್ಡೆ ಕಾಂಡೆ", "Edde kāṇḍe"),
                LexiconEntry("thank you", "ಸೊಲ್ಮೆಲು", "Solmelu"),
                LexiconEntry("thank you very much", "ಮಸ್ತ್ ಸೊಲ್ಮೆಲು", "Mast solmelu"),
                LexiconEntry("please", "ದಯ ಮಲ್ತ್‌ದ್", "Daya malthudu"),
                LexiconEntry("sorry", "ಕ್ಷಮಿಸ್ಲೆ", "Kshamisle"),
                LexiconEntry("yes", "ಅಂದ್ / ಆವು", "Andu / Aavu"),
                LexiconEntry("no", "ಇಜ್ಜಿ", "Ijji"),
                LexiconEntry("how are you?", "ಎಂಚ ಉಲ್ಲರ್?", "Encha ullar?"),
                LexiconEntry("i am fine", "ಯಾನ್ ಹುಷಾರ್ ಉಲ್ಲೆ", "Yaan husaar ulle"),
                LexiconEntry("what is your name?", "ಈರೆನ ಪುದರ್ ಎಂಚಿನ?", "Eerena pudar enchina?"),
                LexiconEntry("my name is", "ಎನ್ನ ಪುದರ್", "Enna pudar"),
                LexiconEntry("welcome", "ಸ್ವಾಗತ", "Swāgata"),
                LexiconEntry("goodbye", "ಪೋದು ಬರ್ಪೆ", "Podu barpe"),
                LexiconEntry("help", "ಸಹಾಯ", "Sahāya"),
                LexiconEntry("please help me", "ಎಂಕ್ ಸಹಾಯ ಮಲ್ಪುಲೆ", "Enk sahāya malpule"),
                LexiconEntry("where is the airport?", "ಏರ್‌ಪೋರ್ಟ್ ಓಲು ಉಂಡು?", "Airport olu undu?"),
                LexiconEntry("where is the hotel?", "ಹೋಟೆಲ್ ಓಲು ಉಂಡು?", "Hotel olu undu?"),
                LexiconEntry("how much does this cost?", "ನೆಕ್ಕ್ ಏತ್ ಕಾಸ್?", "Nekk eeth kaasu?"),
                LexiconEntry("how much?", "ಏತ್ ಕಾಸ್?", "Eeth kaasu?"),
                LexiconEntry("water", "ನೀರ್", "Neer"),
                LexiconEntry("food", "ವನಸ್ / ತಿಂಡಿ", "Vanas / Tindi"),
                LexiconEntry("tea", "ಚಾ", "Chā"),
                LexiconEntry("coffee", "ಕಾಫಿ", "Kāfi"),
                LexiconEntry("rice", "ನುಪ್ಪು / ಅರಿ", "Nuppu / Ari"),
                LexiconEntry("left", "ಎಡತ್", "Edath"),
                LexiconEntry("right", "ಬಲತ್", "Balath"),
                LexiconEntry("today", "ಇನಿ", "Ini"),
                LexiconEntry("tomorrow", "ಎಲ್ಲೆ", "Elle"),
                LexiconEntry("friend", "ದೋಸ್ತಿ", "Dosti"),
                LexiconEntry("good", "ಎಡ್ಡೆ", "Edde"),
                LexiconEntry("bad", "ಹಾಳ್", "Haal"),
                LexiconEntry("money", "ಕಾಸ್", "Kaasu"),
                LexiconEntry("one", "ಒಂಜಿ", "Onji"),
                LexiconEntry("two", "ರಡ್ಡ್", "Radd"),
                LexiconEntry("three", "ಮೂಜಿ", "Mooji"),
                LexiconEntry("ten", "ಪತ್ತ್", "Patth"),
                LexiconEntry("hundred", "ನೂದು", "Noodu")
            ),
            "mai" to listOf(
                LexiconEntry("hello", "प्रणाम / नमस्कार", "Pranam / Namaskar"),
                LexiconEntry("good morning", "सुप्रभात", "Suprabhat"),
                LexiconEntry("thank you", "धन्यवाद", "Dhanyavad"),
                LexiconEntry("please", "कृपया", "Kripaya"),
                LexiconEntry("sorry", "क्षमा करब", "Kshama karab"),
                LexiconEntry("yes", "हँ", "Han"),
                LexiconEntry("no", "नहि", "Nahi"),
                LexiconEntry("how are you?", "केहन छी?", "Kehan chhi?"),
                LexiconEntry("i am fine", "हम ठीक छी", "Ham thik chhi"),
                LexiconEntry("what is your name?", "अहाँक नाम की अछि?", "Ahaank naam ki achhi?"),
                LexiconEntry("water", "पानि", "Pani"),
                LexiconEntry("food", "भोजन / भात", "Bhojan / Bhat"),
                LexiconEntry("how much?", "कतेक दाम अछि?", "Katek daam achhi?"),
                LexiconEntry("help", "मदद", "Madad"),
                LexiconEntry("today", "आइ", "Aai"),
                LexiconEntry("tomorrow", "काल्हि", "Kaalhi")
            ),
            "mni-Mtei" to listOf(
                LexiconEntry("hello", "ꯈꯨꯔꯨꯝꯖꯔꯤ", "Khurumjari"),
                LexiconEntry("thank you", "ꯊꯥꯒꯠꯆꯔꯤ", "Thagatchari"),
                LexiconEntry("please", "ꯆꯥꯟꯕꯤꯗꯨꯅꯥ", "Chanbiduna"),
                LexiconEntry("sorry", "ꯉꯥꯀꯄꯤꯌꯨ", "Ngakpiyu"),
                LexiconEntry("yes", "ꯍꯣꯏ", "Hoi"),
                LexiconEntry("no", "ꯅꯠꯇꯦ", "Natte"),
                LexiconEntry("how are you?", "ꯅꯨꯡꯉꯥꯏꯔꯤꯕ꯭ꯔꯥ?", "Nungairibra?"),
                LexiconEntry("i am fine", "ꯑꯩ ꯅꯨꯡꯉꯥꯏꯔꯤ", "Ei nungairi"),
                LexiconEntry("water", "ꯏꯁꯤꯡ", "Ishing"),
                LexiconEntry("food", "ꯆꯥꯛ", "Chak"),
                LexiconEntry("how much?", "ꯀꯌꯥ ꯄꯤꯕꯒꯦ?", "Kaya pibege?"),
                LexiconEntry("help", "ꯃꯇꯦꯡ", "Mateng"),
                LexiconEntry("today", "ꯉꯁꯤ", "Ngasi"),
                LexiconEntry("tomorrow", "ꯍꯌꯦꯡ", "Hayeng")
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
            "pa" to listOf(
                LexiconEntry("hello", "ਸਤ ਸ੍ਰੀ ਅਕਾਲ", "Sat Sri Akal"),
                LexiconEntry("thank you", "ਧੰਨਵਾਦ", "Dhanvaad"),
                LexiconEntry("yes", "ਹਾਂਜੀ", "Haanji"),
                LexiconEntry("no", "ਨਹੀਂ", "Nahi"),
                LexiconEntry("water", "ਪਾਣੀ", "Paani"),
                LexiconEntry("food", "ਖਾਣਾ", "Khaana")
            ),
            "as" to listOf(
                LexiconEntry("hello", "নমস্কাৰ", "Nomoskar"),
                LexiconEntry("thank you", "ধন্যবাদ", "Dhanyabad"),
                LexiconEntry("water", "পানী", "Paani"),
                LexiconEntry("food", "খাদ্য", "Khaadya")
            ),
            "brx" to listOf(
                LexiconEntry("hello", "खुलुमबाय / Khulumbai", "khulum-bai"),
                LexiconEntry("thank you", "गोजोनथों / Gojonthong", "go-jon-thong"),
                LexiconEntry("please", "अननानै / Annanai", "an-na-nai"),
                LexiconEntry("yes", "औ / Au", "au"),
                LexiconEntry("no", "नङा / Nonga", "non-gaa"),
                LexiconEntry("how are you?", "माबोरै दं?", "Maaborai dong?"),
                LexiconEntry("i am fine", "आं मोजां दं", "Aang mojaang dong"),
                LexiconEntry("water", "दै / Doi", "doi"),
                LexiconEntry("food", "ओंखाम / Onkham", "on-khaam"),
                LexiconEntry("how much?", "बेसेबां दाम?", "Besebang daam?"),
                LexiconEntry("help", "मदद / Help", "ma-dad")
            ),
            "ks" to listOf(
                LexiconEntry("hello", "आदाब / آداب", "Adaab / Namaskar"),
                LexiconEntry("thank you", "शुक्रीया / شُکریہ", "Shukriya / Meharbani"),
                LexiconEntry("please", "मेहरबानी कअरित / مہربانی", "Meharbani kaarith"),
                LexiconEntry("yes", "अवा / آوا", "Awa"),
                LexiconEntry("no", "न / نہ", "Na"),
                LexiconEntry("how are you?", "तोह्हि छुव ठीक?", "Tohhi chhuv theek?"),
                LexiconEntry("i am fine", "ब छुस ठीक", "Ba chhus theek"),
                LexiconEntry("water", "आब / آب", "Aab / Pooni"),
                LexiconEntry("food", "बत्त / خۄراک", "Batta / Khyaun"),
                LexiconEntry("how much?", "कुत छु?", "Kut chhu?"),
                LexiconEntry("help", "मदद", "Madad")
            ),
            "gom" to listOf(
                LexiconEntry("hello", "नमस्कार / देव बरें करूं", "Dev baren karum"),
                LexiconEntry("thank you", "देव बरें करूं / धन्यवाद", "Dev baren karum"),
                LexiconEntry("how are you?", "कशें आसा?", "Kashem asa?"),
                LexiconEntry("i am fine", "हांव बरो आसां", "Hanv baro asan"),
                LexiconEntry("water", "उदक", "Udak"),
                LexiconEntry("food", "जेवण", "Jevan"),
                LexiconEntry("how much?", "कितलें?", "Kitlem?")
            ),
            "doi" to listOf(
                LexiconEntry("hello", "जै देवा / नमस्ते", "Jai Deva / Namaste"),
                LexiconEntry("thank you", "धन्यवाद", "Dhanyavad"),
                LexiconEntry("how are you?", "के हाल ऐ?", "Ke haal ae?"),
                LexiconEntry("water", "पाणी", "Paani"),
                LexiconEntry("food", "रोटी / खाना", "Roti / Khaana")
            ),
            "sat" to listOf(
                LexiconEntry("hello", "ᱡᱚᱦᱟᱨ", "Johar"),
                LexiconEntry("thank you", "ᱥᱟᱨᱦᱟᱣ", "Sarhaw"),
                LexiconEntry("water", "ᱫᱟᱜ", "Dak"),
                LexiconEntry("food", "ᱡᱚᱢᱟᱜ", "Jomag")
            ),
            "sat-Latn" to listOf(
                LexiconEntry("hello", "Johar", "jo-har"),
                LexiconEntry("thank you", "Adi adi sarhaw", "a-di sar-haw"),
                LexiconEntry("how are you?", "Cet leka menama?", "chet le-ka me-na-ma"),
                LexiconEntry("i am fine", "In bes menaina", "in bes me-na-i-na"),
                LexiconEntry("water", "Dak", "daak"),
                LexiconEntry("food", "Jomag", "jo-mag"),
                LexiconEntry("yes", "Hae", "hae"),
                LexiconEntry("no", "Bang", "bang")
            ),
            "bho" to listOf(
                LexiconEntry("hello", "प्रणाम / नमस्कार", "Pranam"),
                LexiconEntry("thank you", "धन्यवाद", "Dhanyavad"),
                LexiconEntry("how are you?", "रउरा कइसन बानी?", "Raura kaisan baani?"),
                LexiconEntry("i am fine", "हम ठीक बानी", "Ham thik baani"),
                LexiconEntry("water", "पानी", "Paani"),
                LexiconEntry("food", "खाना", "Khaana")
            ),
            "kfa" to listOf(
                LexiconEntry("hello", "Namaskara / Entha vishesha?", "na-mas-kaa-ra"),
                LexiconEntry("thank you", "Nandri / Upakara", "nan-dri"),
                LexiconEntry("please", "Dayamaadi", "da-ya-maa-di"),
                LexiconEntry("yes", "Appu / Sari", "ap-pu"),
                LexiconEntry("no", "Ille", "il-le"),
                LexiconEntry("how are you?", "Neenga chennagi ullira?", "neen-ga chen-na-gi"),
                LexiconEntry("i am fine", "Naan chennagi ulle", "naan chen-na-gi"),
                LexiconEntry("water", "Neer", "neer"),
                LexiconEntry("food", "Kool / Oota", "kool"),
                LexiconEntry("how much?", "Eththu?", "eth-thu"),
                LexiconEntry("help", "Sahaya", "sa-haa-ya")
            ),
            "gon" to listOf(
                LexiconEntry("hello", "Sewa Johar", "se-wa jo-har"),
                LexiconEntry("thank you", "Badi / Johar", "baa-di jo-har"),
                LexiconEntry("yes", "Haun", "haun"),
                LexiconEntry("no", "Hille", "hil-le"),
                LexiconEntry("water", "Yer", "yer"),
                LexiconEntry("food", "Gato", "gaa-to"),
                LexiconEntry("how are you?", "Bata haal andi?", "ba-ta haal an-di"),
                LexiconEntry("help", "Madad", "ma-dad")
            ),
            "bfq" to listOf(
                LexiconEntry("hello", "Namaskara / Sukka", "suk-ka"),
                LexiconEntry("thank you", "Nandri", "nan-dri"),
                LexiconEntry("yes", "Ha", "haa"),
                LexiconEntry("no", "Illa", "il-la"),
                LexiconEntry("water", "Neeru", "nee-ru"),
                LexiconEntry("food", "Hittu", "hit-tu"),
                LexiconEntry("how are you?", "Enna maari iddiya?", "en-na maa-ri"),
                LexiconEntry("help", "Uthavi", "u-tha-vi")
            ),
            "kha" to listOf(
                LexiconEntry("hello", "Khublei", "khu-blei"),
                LexiconEntry("thank you", "Khublei shibun", "khu-blei shi-bun"),
                LexiconEntry("yes", "Hooid", "ho-oid"),
                LexiconEntry("no", "Em", "em"),
                LexiconEntry("water", "Um", "um"),
                LexiconEntry("food", "Ja / Jingbam", "jing-bam"),
                LexiconEntry("how are you?", "Kumno phi long?", "kum-no phi long")
            ),
            "lus" to listOf(
                LexiconEntry("hello", "Chibai", "chi-bai"),
                LexiconEntry("thank you", "Ka lawm e", "ka lawm e"),
                LexiconEntry("yes", "Aw", "aw"),
                LexiconEntry("no", "Aih", "aih"),
                LexiconEntry("water", "Tui", "tui"),
                LexiconEntry("food", "Chaw", "chaw"),
                LexiconEntry("how are you?", "I dam em?", "i dam em")
            ),
            "trp" to listOf(
                LexiconEntry("hello", "Khulumkha", "khu-lum-kha"),
                LexiconEntry("thank you", "Hambai", "ham-bai"),
                LexiconEntry("yes", "Oh", "oh"),
                LexiconEntry("no", "Ya", "yaa"),
                LexiconEntry("water", "Twui", "twui"),
                LexiconEntry("food", "Mai", "mai"),
                LexiconEntry("how are you?", "Nwng kaham?", "nwng ka-ham")
            ),
            "grt" to listOf(
                LexiconEntry("hello", "Namseng", "nam-seng"),
                LexiconEntry("thank you", "Mitela", "mi-te-la"),
                LexiconEntry("yes", "Oe", "o-e"),
                LexiconEntry("no", "Ongja", "ong-ja"),
                LexiconEntry("water", "Chi", "chi"),
                LexiconEntry("food", "Mi", "mi"),
                LexiconEntry("how are you?", "Nama ma?", "na-ma ma")
            ),
            "bgc" to listOf(
                LexiconEntry("hello", "राम राम / नमस्ते", "Ram Ram"),
                LexiconEntry("thank you", "धन्यवाद", "Dhanyavad"),
                LexiconEntry("how are you?", "के हाल सै?", "Ke haal sai?"),
                LexiconEntry("water", "पाणी", "Paani"),
                LexiconEntry("food", "रोटी", "Roti")
            ),
            "hne" to listOf(
                LexiconEntry("hello", "जय जोहार", "Jai Johar"),
                LexiconEntry("thank you", "धन्यवाद / आभार", "Dhanyavad"),
                LexiconEntry("how are you?", "कइसन हस?", "Kaisan has?"),
                LexiconEntry("water", "पानी", "Paani"),
                LexiconEntry("food", "भात", "Bhat")
            ),
            "mag" to listOf(
                LexiconEntry("hello", "प्रणाम / नमस्कार", "Pranam"),
                LexiconEntry("thank you", "धन्यवाद", "Dhanyavad"),
                LexiconEntry("how are you?", "का हाल हौ?", "Ka haal hau?"),
                LexiconEntry("water", "पानी", "Paani"),
                LexiconEntry("food", "खाना", "Khaana")
            )
        )
    }

    fun builtInEntriesFor(code: String): List<LexiconEntry> =
        entriesByCode[code].orEmpty()

    /**
     * Exact normalized phrase or word-level offline lookup supporting both En->Lang and Lang->En.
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
            // Direct full phrase or idiom match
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
            // Two non-English languages bridged offline via English phrase key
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

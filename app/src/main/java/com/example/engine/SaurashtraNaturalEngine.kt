package com.example.engine

import java.util.Locale

/**
 * Natural conversational sentence translation engine for Saurashtra (saz).
 * Translates complete sentences naturally preserving grammar, context, and Subject-Object-Verb order,
 * outputting authentic spoken Saurashtra text alongside easy-to-read Roman phonetic pronunciation.
 */
object SaurashtraNaturalEngine {

    data class SaurashtraSentenceResult(
        val nativeText: String,
        val phonetic: String
    )

    // Curated conversational sentence patterns & idioms (English -> Saurashtra)
    private val sentenceTemplates: List<Pair<Regex, (MatchResult) -> SaurashtraSentenceResult>> = listOf(
        // Welcoming & greetings
        Regex("(?i)^welcome[,\\s]+my\\s+friend[s]?$") to { _ ->
            SaurashtraSentenceResult("Aavo, mavo sangi! Swagatam", "aa-vo, ma-vo san-gi! swaa-ga-tam")
        },
        Regex("(?i)^welcome[,\\s]+my.*$") to { _ ->
            SaurashtraSentenceResult("Aavo, mavo sangi! Swagatam", "aa-vo, ma-vo san-gi! swaa-ga-tam")
        },
        Regex("(?i)^welcome\\s+to\\s+(our|my)\\s+home.*$") to { _ ->
            SaurashtraSentenceResult("Mavo ghar ma aavo, swagatam", "ma-vo ghar ma aa-vo, swaa-ga-tam")
        },
        Regex("(?i)^welcome\\s+to\\s+(.*)$") to { m ->
            val place = m.groupValues[1].trim()
            SaurashtraSentenceResult("$place ma aavo, swagatam", "$place ma aa-vo, swaa-ga-tam")
        },
        Regex("(?i)^welcome$") to { _ ->
            SaurashtraSentenceResult("Swagat / Aavo", "swaa-gat / aa-vo")
        },
        Regex("(?i)^(good\\s+morning)[,!\\s]*(how\\s+are\\s+you.*)?$") to { m ->
            val hasHow = m.groupValues[2].isNotBlank()
            if (hasHow) {
                SaurashtraSentenceResult("Baro sakal, koso setho?", "ba-ro sa-kaal, ko-so se-tho?")
            } else {
                SaurashtraSentenceResult("Baro sakal", "ba-ro sa-kaal")
            }
        },
        Regex("(?i)^good\\s+evening.*$") to { _ ->
            SaurashtraSentenceResult("Baro saanj", "ba-ro saanj")
        },
        Regex("(?i)^how\\s+are\\s+you(\\s+today)?.*$") to { m ->
            val today = m.groupValues[1].isNotBlank()
            if (today) {
                SaurashtraSentenceResult("Aaj koso setho?", "aaj ko-so se-tho?")
            } else {
                SaurashtraSentenceResult("Koso setho?", "ko-so se-tho?")
            }
        },
        Regex("(?i)^i\\s+am\\s+fine[,!\\s]*(thank\\s+you.*)?$") to { m ->
            val hasThanks = m.groupValues[1].isNotBlank()
            if (hasThanks) {
                SaurashtraSentenceResult("Me baro se, bahut abhari", "me ba-ro se, ba-hut aa-bhaa-ri")
            } else {
                SaurashtraSentenceResult("Me baro se", "me ba-ro se")
            }
        },
        Regex("(?i)^what\\s+is\\s+your\\s+name.*$") to { _ ->
            SaurashtraSentenceResult("Tuvo naav kai?", "tu-vo naav kai?")
        },
        Regex("(?i)^my\\s+name\\s+is\\s+(.*)$") to { m ->
            val name = m.groupValues[1].trim()
            SaurashtraSentenceResult("Mavo naav $name", "ma-vo naav $name")
        },
        Regex("(?i)^nice\\s+to\\s+meet\\s+you.*$") to { _ ->
            SaurashtraSentenceResult("Tumko bhette bahut anand", "tum-ko bhet-te ba-hut aa-nand")
        },
        Regex("(?i)^where\\s+are\\s+you\\s+going.*$") to { _ ->
            SaurashtraSentenceResult("Tu kitho jathos?", "tu ki-tho ja-thos?")
        },
        Regex("(?i)^where\\s+is\\s+the\\s+(airport|hotel|hospital|train\\s+station|station|restroom|toilet|bus\\s+stop).*$") to { m ->
            val place = m.groupValues[1].lowercase()
            val sazPlace = when {
                place.contains("airport") -> "Airport"
                place.contains("hotel") -> "Hotel"
                place.contains("hospital") -> "Aspatri"
                place.contains("train") || place.contains("station") -> "Station"
                place.contains("restroom") || place.contains("toilet") -> "Kakkoos"
                place.contains("bus") -> "Bus stop"
                else -> place.replaceFirstChar { it.uppercase() }
            }
            SaurashtraSentenceResult("$sazPlace kitho se?", "${sazPlace.lowercase()} ki-tho se?")
        },
        Regex("(?i)^where\\s+is\\s+(.*)$") to { m ->
            val item = m.groupValues[1].trim().removeSuffix("?").trim()
            SaurashtraSentenceResult("$item kitho se?", "${item.lowercase()} ki-tho se?")
        },
        Regex("(?i)^how\\s+much\\s+(does\\s+this\\s+cost|is\\s+this|is\\s+the\\s+price).*$") to { _ ->
            SaurashtraSentenceResult("Iyo kithu daam se?", "i-yo ki-thu daam se?")
        },
        Regex("(?i)^can\\s+you\\s+(please\\s+)?(help\\s+me|assist\\s+me).*$") to { _ ->
            SaurashtraSentenceResult("Daya kari moko madaat karo", "da-yaa ka-ri mo-ko ma-daat ka-ro")
        },
        Regex("(?i)^i\\s+need\\s+(drinking\\s+)?water.*$") to { _ ->
            SaurashtraSentenceResult("Moko pivako pani pahi", "mo-ko pi-vaa-ko paa-ni pa-hi")
        },
        Regex("(?i)^i\\s+am\\s+hungry.*$") to { _ ->
            SaurashtraSentenceResult("Moko bhook lagli, jevan pahi", "mo-ko bhook lag-li, je-van pa-hi")
        },
        Regex("(?i)^thank\\s+you(\\s+very\\s+much)?.*$") to { m ->
            if (m.groupValues[1].isNotBlank()) {
                SaurashtraSentenceResult("Bahut abhari se", "ba-hut aa-bhaa-ri se")
            } else {
                SaurashtraSentenceResult("Abhari / Nandri", "aa-bhaa-ri / nan-dri")
            }
        },
        Regex("(?i)^i\\s+do\\s+not\\s+understand.*$") to { _ ->
            SaurashtraSentenceResult("Moko samaj nako", "mo-ko sa-maj na-ko")
        },
        Regex("(?i)^do\\s+you\\s+speak\\s+english.*$") to { _ ->
            SaurashtraSentenceResult("Tu English bolthos kai?", "tu english bol-thos kai?")
        },
        Regex("(?i)^speak\\s+slowly(\\s+please)?.*$") to { _ ->
            SaurashtraSentenceResult("Konjam dhir se bolo", "kon-jam dheer se bo-lo")
        },
        Regex("(?i)^see\\s+you\\s+tomorrow.*$") to { _ ->
            SaurashtraSentenceResult("Kaal bhetun, aavjo", "kaal bhe-tun, aav-jo")
        },
        Regex("(?i)^goodbye.*$") to { _ ->
            SaurashtraSentenceResult("Jey Ho / Aavjo", "aav-jo")
        },
        Regex("(?i)^can\\s+you\\s+lower\\s+the\\s+price.*$") to { _ ->
            SaurashtraSentenceResult("Daam konjam kami karthos kai?", "daam kon-jam ka-mi kar-thos kai?")
        },
        Regex("(?i)^i\\s+want\\s+to\\s+buy\\s+this.*$") to { _ ->
            SaurashtraSentenceResult("Moko iyo ghedi karno se", "mo-ko i-yo ghe-di kar-no se")
        },
        Regex("(?i)^bill\\s+please.*$") to { _ ->
            SaurashtraSentenceResult("Bill dyo daya kari", "bill dyo da-yaa ka-ri")
        },
        Regex("(?i)^call\\s+the\\s+police.*$") to { _ ->
            SaurashtraSentenceResult("Police ko phone karo!", "police ko phone ka-ro!")
        },
        Regex("(?i)^i\\s+lost\\s+my\\s+bag.*$") to { _ ->
            SaurashtraSentenceResult("Mavo bag nathi milo / Harayo", "ma-vo bag na-thi mi-lo")
        }
    )

    fun translateEnglishSentence(input: String): SaurashtraSentenceResult? {
        val clean = input.trim()
        if (clean.isBlank()) return null

        for ((regex, builder) in sentenceTemplates) {
            val match = regex.matchEntire(clean)
            if (match != null) {
                return builder(match)
            }
        }
        return null
    }

    /**
     * Adapts an Indo-Aryan base sentence (translated from Gujarati or Hindi via NMT)
     * into genuine spoken Saurashtra vocabulary and phonetic structure.
     */
    fun adaptIndoAryanToSaurashtra(rawBase: String, originalEn: String): SaurashtraSentenceResult {
        // First check if the English sentence has a natural conversational template
        val templateHit = translateEnglishSentence(originalEn)
        if (templateHit != null) return templateHit

        var text = rawBase

        // Lexical & morphological replacements from Gujarati/Indo-Aryan to Saurashtra
        val replacements = listOf(
            // Pronouns
            Regex("(?i)\\b(hu|hun|main)\\b") to "me",
            Regex("(?i)\\b(maro|mari|maru|mera|meri)\\b") to "mavo",
            Regex("(?i)\\b(taro|tari|taru|tera|teri)\\b") to "tuvo",
            Regex("(?i)\\b(tamaro|tamari|tamaru|aapka|aapki)\\b") to "tumvo",
            Regex("(?i)\\b(tame|aap)\\b") to "tum",
            Regex("(?i)\\b(amne|humein|mujhe)\\b") to "moko",
            Regex("(?i)\\b(teno|teni|uska|uski)\\b") to "tenvo",
            Regex("(?i)\\b(tene|use|usko)\\b") to "tenko",
            // Auxiliaries
            Regex("(?i)\\b(chhe|hai|chhu|hoon)\\b") to "se",
            Regex("(?i)\\b(chho|ho)\\b") to "setho",
            Regex("(?i)\\b(nathi|nahi hai|nahin)\\b") to "nako",
            Regex("(?i)\\b(hatoo|tha|thi)\\b") to "hotho",
            // Interrogatives
            Regex("(?i)\\b(kya|kahan)\\b") to "kitho",
            Regex("(?i)\\b(kem|kaise)\\b") to "koso",
            Regex("(?i)\\b(shu|kya)\\b") to "kai",
            Regex("(?i)\\b(kyare|kab)\\b") to "khedo",
            Regex("(?i)\\b(ketlu|kitna)\\b") to "kithu",
            // Greetings / Verbs
            Regex("(?i)\\b(aavo|aao|padharo)\\b") to "aavo",
            Regex("(?i)\\b(aavjo|alvida)\\b") to "aavjo",
            Regex("(?i)\\b(aabhar|dhanyavad|sukriya)\\b") to "abhari",
            Regex("(?i)\\b(pani|paani)\\b") to "pani",
            Regex("(?i)\\b(khana|bhojan|jamvanu)\\b") to "jevan",
            Regex("(?i)\\b(aapjo|dijiye|do)\\b") to "dyo",
            Regex("(?i)\\b(madad|sahay)\\b") to "madaat"
        )

        for ((pattern, replacement) in replacements) {
            text = pattern.replace(text, replacement)
        }

        // Clean up formatting
        text = text.replace(Regex("\\s+"), " ").trim()
        val capitalized = text.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }

        // Generate smooth spoken phonetic representation
        val phonetic = buildPhonetic(capitalized)

        return SaurashtraSentenceResult(nativeText = capitalized, phonetic = phonetic)
    }

    private fun buildPhonetic(str: String): String {
        return str
            .replace("swagat", "swaa-gat")
            .replace("Swagat", "Swaa-gat")
            .replace("mavo", "ma-vo")
            .replace("Mavo", "Ma-vo")
            .replace("tuvo", "tu-vo")
            .replace("Tuvo", "Tu-vo")
            .replace("koso", "ko-so")
            .replace("Koso", "Ko-so")
            .replace("setho", "se-tho")
            .replace("abhari", "aa-bhaa-ri")
            .replace("Abhari", "Aa-bhaa-ri")
            .replace("kitho", "ki-tho")
            .replace("Kitho", "Ki-tho")
            .replace("madaat", "ma-daat")
            .replace("Madaat", "Ma-daat")
            .replace("pani", "paa-ni")
            .replace("Pani", "Paa-ni")
            .replace("aavjo", "aav-jo")
            .replace("Aavjo", "Aav-jo")
            .replace("sangi", "san-gi")
            .replace("Sangi", "San-gi")
    }
}

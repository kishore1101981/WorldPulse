package com.example.data.model

import com.example.ui.screens.CountryZone
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

data class CityTimeSeed(
    val country: String,
    val flag: String,
    val city: String,
    val isCapital: Boolean,
    val zoneIdString: String,
    val abbreviation: String,
    val region: String,
    val zoneLabel: String = ""
)

/**
 * Global time-zone directory covering 140+ countries & territories across all world UTC offsets.
 * Cities and countries sharing the same active UTC offset are grouped chronologically (UTC-11:00 to UTC+14:00).
 */
object WorldTimeDirectory {

    val allCitySeeds: List<CityTimeSeed> = listOf(
        // UTC-11:00 (Samoa Standard Time / Niue)
        CityTimeSeed("American Samoa", "🇦🇸", "Pago Pago", true, "Pacific/Pago_Pago", "SST", "Oceania"),
        CityTimeSeed("Niue", "🇳🇺", "Alofi", true, "Pacific/Niue", "NUT", "Oceania"),

        // UTC-10:00 (Hawaii, Tahiti, Cook Islands)
        CityTimeSeed("United States", "🇺🇸", "Honolulu", false, "Pacific/Honolulu", "HST", "Americas", "Hawaii"),
        CityTimeSeed("French Polynesia", "🇵🇫", "Papeete (Tahiti)", true, "Pacific/Tahiti", "TAHT", "Oceania"),
        CityTimeSeed("Cook Islands", "🇨🇰", "Avarua", true, "Pacific/Rarotonga", "CKT", "Oceania"),

        // UTC-09:30 (Marquesas Islands)
        CityTimeSeed("French Polynesia", "🇵🇫", "Taiohae (Marquesas)", false, "Pacific/Marquesas", "MART", "Oceania"),

        // UTC-09:00 (Alaska)
        CityTimeSeed("United States", "🇺🇸", "Anchorage", false, "America/Anchorage", "AKST/AKDT", "Americas", "Alaska"),

        // UTC-08:00 (Pacific Time)
        CityTimeSeed("United States", "🇺🇸", "Los Angeles", false, "America/Los_Angeles", "PST/PDT", "Americas", "Pacific"),
        CityTimeSeed("United States", "🇺🇸", "San Francisco", false, "America/Los_Angeles", "PST/PDT", "Americas", "Pacific"),
        CityTimeSeed("United States", "🇺🇸", "Seattle", false, "America/Los_Angeles", "PST/PDT", "Americas", "Pacific"),
        CityTimeSeed("Canada", "🇨🇦", "Vancouver", false, "America/Vancouver", "PST/PDT", "Americas", "Pacific"),
        CityTimeSeed("Mexico", "🇲🇽", "Tijuana", false, "America/Tijuana", "PST/PDT", "Americas"),

        // UTC-07:00 (Mountain Time)
        CityTimeSeed("United States", "🇺🇸", "Denver", false, "America/Denver", "MST/MDT", "Americas", "Mountain"),
        CityTimeSeed("United States", "🇺🇸", "Phoenix", false, "America/Phoenix", "MST", "Americas", "Mountain"),
        CityTimeSeed("Canada", "🇨🇦", "Calgary", false, "America/Edmonton", "MST/MDT", "Americas", "Mountain"),

        // UTC-06:00 (Central Time & Central America)
        CityTimeSeed("United States", "🇺🇸", "Chicago", false, "America/Chicago", "CST/CDT", "Americas", "Central"),
        CityTimeSeed("United States", "🇺🇸", "Dallas", false, "America/Chicago", "CST/CDT", "Americas", "Central"),
        CityTimeSeed("Canada", "🇨🇦", "Winnipeg", false, "America/Winnipeg", "CST/CDT", "Americas", "Central"),
        CityTimeSeed("Mexico", "🇲🇽", "Mexico City", true, "America/Mexico_City", "CST", "Americas"),
        CityTimeSeed("Costa Rica", "🇨🇷", "San José", true, "America/Costa_Rica", "CST", "Americas"),
        CityTimeSeed("Guatemala", "🇬🇹", "Guatemala City", true, "America/Guatemala", "CST", "Americas"),
        CityTimeSeed("Honduras", "🇭🇳", "Tegucigalpa", true, "America/Tegucigalpa", "CST", "Americas"),
        CityTimeSeed("El Salvador", "🇸🇻", "San Salvador", true, "America/El_Salvador", "CST", "Americas"),
        CityTimeSeed("Nicaragua", "🇳🇮", "Managua", true, "America/Managua", "CST", "Americas"),
        CityTimeSeed("Belize", "🇧🇿", "Belmopan", true, "America/Belize", "CST", "Americas"),

        // UTC-05:00 (Eastern Time, Andes, Western Caribbean)
        CityTimeSeed("United States", "🇺🇸", "Washington, D.C.", true, "America/New_York", "EST/EDT", "Americas", "Eastern"),
        CityTimeSeed("United States", "🇺🇸", "New York", false, "America/New_York", "EST/EDT", "Americas", "Eastern"),
        CityTimeSeed("United States", "🇺🇸", "Miami", false, "America/New_York", "EST/EDT", "Americas", "Eastern"),
        CityTimeSeed("Canada", "🇨🇦", "Toronto", false, "America/Toronto", "EST/EDT", "Americas", "Eastern"),
        CityTimeSeed("Canada", "🇨🇦", "Montreal", false, "America/Toronto", "EST/EDT", "Americas", "Eastern"),
        CityTimeSeed("Colombia", "🇨🇴", "Bogotá", true, "America/Bogota", "COT", "Americas"),
        CityTimeSeed("Peru", "🇵🇪", "Lima", true, "America/Lima", "PET", "Americas"),
        CityTimeSeed("Ecuador", "🇪🇨", "Quito", true, "America/Guayaquil", "ECT", "Americas"),
        CityTimeSeed("Panama", "🇵🇦", "Panama City", true, "America/Panama", "EST", "Americas"),
        CityTimeSeed("Cuba", "🇨🇺", "Havana", true, "America/Havana", "CST/CDT", "Americas"),
        CityTimeSeed("Jamaica", "🇯🇲", "Kingston", true, "America/Jamaica", "EST", "Americas"),
        CityTimeSeed("Bahamas", "🇧🇸", "Nassau", true, "America/Nassau", "EST/EDT", "Americas"),
        CityTimeSeed("Haiti", "🇭🇹", "Port-au-Prince", true, "America/Port-au-Prince", "EST/EDT", "Americas"),

        // UTC-04:00 (Atlantic Time, Southern Andes, Eastern Caribbean)
        CityTimeSeed("Canada", "🇨🇦", "Halifax", false, "America/Halifax", "AST/ADT", "Americas", "Atlantic"),
        CityTimeSeed("Dominican Republic", "🇩🇴", "Santo Domingo", true, "America/Santo_Domingo", "AST", "Americas"),
        CityTimeSeed("Puerto Rico", "🇵🇷", "San Juan", true, "America/Puerto_Rico", "AST", "Americas"),
        CityTimeSeed("Venezuela", "🇻🇪", "Caracas", true, "America/Caracas", "VET", "Americas"),
        CityTimeSeed("Bolivia", "🇧🇴", "La Paz", true, "America/La_Paz", "BOT", "Americas"),
        CityTimeSeed("Chile", "🇨🇱", "Santiago", true, "America/Santiago", "CLT/CLST", "Americas"),
        CityTimeSeed("Paraguay", "🇵🇾", "Asunción", true, "America/Asuncion", "PYT/PYST", "Americas"),
        CityTimeSeed("Trinidad & Tobago", "🇹🇹", "Port of Spain", true, "America/Port_of_Spain", "AST", "Americas"),
        CityTimeSeed("Barbados", "🇧🇧", "Bridgetown", true, "America/Barbados", "AST", "Americas"),
        CityTimeSeed("Guyana", "🇬🇾", "Georgetown", true, "America/Guyana", "GYT", "Americas"),
        CityTimeSeed("Bermuda", "🇧🇲", "Hamilton", true, "Atlantic/Bermuda", "AST/ADT", "Americas"),

        // UTC-03:30 (Newfoundland)
        CityTimeSeed("Canada", "🇨🇦", "St. John's (Newfoundland)", false, "America/St_Johns", "NST/NDT", "Americas", "Newfoundland"),

        // UTC-03:00 (Brazil, Argentina, Uruguay, Antarctica Palmer)
        CityTimeSeed("Brazil", "🇧🇷", "Brasília", true, "America/Sao_Paulo", "BRT", "Americas"),
        CityTimeSeed("Brazil", "🇧🇷", "São Paulo", false, "America/Sao_Paulo", "BRT", "Americas"),
        CityTimeSeed("Brazil", "🇧🇷", "Rio de Janeiro", false, "America/Sao_Paulo", "BRT", "Americas"),
        CityTimeSeed("Argentina", "🇦🇷", "Buenos Aires", true, "America/Argentina/Buenos_Aires", "ART", "Americas"),
        CityTimeSeed("Uruguay", "🇺🇾", "Montevideo", true, "America/Montevideo", "UYT", "Americas"),
        CityTimeSeed("Suriname", "🇸🇷", "Paramaribo", true, "America/Paramaribo", "SRT", "Americas"),
        CityTimeSeed("French Guiana", "🇬🇫", "Cayenne", true, "America/Cayenne", "GFT", "Americas"),
        CityTimeSeed("Antarctica", "🇦🇶", "Palmer Station", false, "Antarctica/Palmer", "ART", "Antarctica"),

        // UTC-02:00 (Greenland, South Georgia)
        CityTimeSeed("Greenland", "🇬🇱", "Nuuk", true, "America/Nuuk", "WGT", "Americas"),
        CityTimeSeed("South Georgia", "🇬🇸", "Grytviken", true, "Atlantic/South_Georgia", "GST", "Americas"),

        // UTC-01:00 (Cabo Verde, Azores)
        CityTimeSeed("Cabo Verde", "🇨🇻", "Praia", true, "Atlantic/Cape_Verde", "CVT", "Africa"),
        CityTimeSeed("Portugal", "🇵🇹", "Ponta Delgada (Azores)", false, "Atlantic/Azores", "AZOT", "Europe"),

        // UTC+00:00 (GMT / UTC / West Africa)
        CityTimeSeed("United Kingdom", "🇬🇧", "London", true, "Europe/London", "GMT/BST", "Europe"),
        CityTimeSeed("United Kingdom", "🇬🇧", "Manchester", false, "Europe/London", "GMT/BST", "Europe"),
        CityTimeSeed("United Kingdom", "🇬🇧", "Edinburgh", false, "Europe/London", "GMT/BST", "Europe"),
        CityTimeSeed("Ireland", "🇮🇪", "Dublin", true, "Europe/Dublin", "GMT/IST", "Europe"),
        CityTimeSeed("Portugal", "🇵🇹", "Lisbon", true, "Europe/Lisbon", "WET/WEST", "Europe"),
        CityTimeSeed("Iceland", "🇮🇸", "Reykjavík", true, "Atlantic/Reykjavik", "GMT", "Europe"),
        CityTimeSeed("Ghana", "🇬🇭", "Accra", true, "Africa/Accra", "GMT", "Africa"),
        CityTimeSeed("Senegal", "🇸🇳", "Dakar", true, "Africa/Dakar", "GMT", "Africa"),
        CityTimeSeed("Ivory Coast", "🇨🇮", "Abidjan", false, "Africa/Abidjan", "GMT", "Africa"),
        CityTimeSeed("Mali", "🇲🇱", "Bamako", true, "Africa/Bamako", "GMT", "Africa"),
        CityTimeSeed("Burkina Faso", "🇧🇫", "Ouagadougou", true, "Africa/Ouagadougou", "GMT", "Africa"),
        CityTimeSeed("Guinea", "🇬🇳", "Conakry", true, "Africa/Conakry", "GMT", "Africa"),

        // UTC+01:00 (Central European & West Central Africa)
        CityTimeSeed("Germany", "🇩🇪", "Berlin", true, "Europe/Berlin", "CET/CEST", "Europe"),
        CityTimeSeed("Germany", "🇩🇪", "Frankfurt", false, "Europe/Berlin", "CET/CEST", "Europe"),
        CityTimeSeed("Germany", "🇩🇪", "Munich", false, "Europe/Berlin", "CET/CEST", "Europe"),
        CityTimeSeed("France", "🇫🇷", "Paris", true, "Europe/Paris", "CET/CEST", "Europe"),
        CityTimeSeed("France", "🇫🇷", "Lyon", false, "Europe/Paris", "CET/CEST", "Europe"),
        CityTimeSeed("Spain", "🇪🇸", "Madrid", true, "Europe/Madrid", "CET/CEST", "Europe"),
        CityTimeSeed("Spain", "🇪🇸", "Barcelona", false, "Europe/Madrid", "CET/CEST", "Europe"),
        CityTimeSeed("Italy", "🇮🇹", "Rome", true, "Europe/Rome", "CET/CEST", "Europe"),
        CityTimeSeed("Italy", "🇮🇹", "Milan", false, "Europe/Rome", "CET/CEST", "Europe"),
        CityTimeSeed("Switzerland", "🇨🇭", "Zurich", false, "Europe/Zurich", "CET/CEST", "Europe"),
        CityTimeSeed("Switzerland", "🇨🇭", "Geneva", false, "Europe/Zurich", "CET/CEST", "Europe"),
        CityTimeSeed("Netherlands", "🇳🇱", "Amsterdam", true, "Europe/Amsterdam", "CET/CEST", "Europe"),
        CityTimeSeed("Belgium", "🇧🇪", "Brussels", true, "Europe/Brussels", "CET/CEST", "Europe"),
        CityTimeSeed("Austria", "🇦🇹", "Vienna", true, "Europe/Vienna", "CET/CEST", "Europe"),
        CityTimeSeed("Poland", "🇵🇱", "Warsaw", true, "Europe/Warsaw", "CET/CEST", "Europe"),
        CityTimeSeed("Sweden", "🇸🇪", "Stockholm", true, "Europe/Stockholm", "CET/CEST", "Europe"),
        CityTimeSeed("Norway", "🇳🇴", "Oslo", true, "Europe/Oslo", "CET/CEST", "Europe"),
        CityTimeSeed("Denmark", "🇩🇰", "Copenhagen", true, "Europe/Copenhagen", "CET/CEST", "Europe"),
        CityTimeSeed("Czechia", "🇨🇿", "Prague", true, "Europe/Prague", "CET/CEST", "Europe"),
        CityTimeSeed("Hungary", "🇭🇺", "Budapest", true, "Europe/Budapest", "CET/CEST", "Europe"),
        CityTimeSeed("Croatia", "🇭🇷", "Zagreb", true, "Europe/Zagreb", "CET/CEST", "Europe"),
        CityTimeSeed("Serbia", "🇷🇸", "Belgrade", true, "Europe/Belgrade", "CET/CEST", "Europe"),
        CityTimeSeed("Slovakia", "🇸🇰", "Bratislava", true, "Europe/Bratislava", "CET/CEST", "Europe"),
        CityTimeSeed("Slovenia", "🇸🇮", "Ljubljana", true, "Europe/Ljubljana", "CET/CEST", "Europe"),
        CityTimeSeed("Luxembourg", "🇱🇺", "Luxembourg City", true, "Europe/Luxembourg", "CET/CEST", "Europe"),
        CityTimeSeed("Malta", "🇲🇹", "Valletta", true, "Europe/Malta", "CET/CEST", "Europe"),
        CityTimeSeed("Albania", "🇦🇱", "Tirana", true, "Europe/Tirane", "CET/CEST", "Europe"),
        CityTimeSeed("Nigeria", "🇳🇬", "Lagos", false, "Africa/Lagos", "WAT", "Africa"),
        CityTimeSeed("Morocco", "🇲🇦", "Casablanca", false, "Africa/Casablanca", "WEST", "Africa"),
        CityTimeSeed("Algeria", "🇩🇿", "Algiers", true, "Africa/Algiers", "CET", "Africa"),
        CityTimeSeed("Tunisia", "🇹🇳", "Tunis", true, "Africa/Tunis", "CET", "Africa"),
        CityTimeSeed("Angola", "🇦🇴", "Luanda", true, "Africa/Luanda", "WAT", "Africa"),
        CityTimeSeed("Cameroon", "🇨🇲", "Douala", false, "Africa/Douala", "WAT", "Africa"),

        // UTC+02:00 (Eastern Europe, Levant, Southern Africa)
        CityTimeSeed("Egypt", "🇪🇬", "Cairo", true, "Africa/Cairo", "EET", "Africa"),
        CityTimeSeed("South Africa", "🇿🇦", "Johannesburg", false, "Africa/Johannesburg", "SAST", "Africa"),
        CityTimeSeed("South Africa", "🇿🇦", "Cape Town", false, "Africa/Johannesburg", "SAST", "Africa"),
        CityTimeSeed("Greece", "🇬🇷", "Athens", true, "Europe/Athens", "EET/EEST", "Europe"),
        CityTimeSeed("Finland", "🇫🇮", "Helsinki", true, "Europe/Helsinki", "EET/EEST", "Europe"),
        CityTimeSeed("Romania", "🇷🇴", "Bucharest", true, "Europe/Bucharest", "EET/EEST", "Europe"),
        CityTimeSeed("Bulgaria", "🇧🇬", "Sofia", true, "Europe/Sofia", "EET/EEST", "Europe"),
        CityTimeSeed("Ukraine", "🇺🇦", "Kyiv", true, "Europe/Kyiv", "EET/EEST", "Europe"),
        CityTimeSeed("Estonia", "🇪🇪", "Tallinn", true, "Europe/Tallinn", "EET/EEST", "Europe"),
        CityTimeSeed("Latvia", "🇱🇻", "Riga", true, "Europe/Riga", "EET/EEST", "Europe"),
        CityTimeSeed("Lithuania", "🇱🇹", "Vilnius", true, "Europe/Vilnius", "EET/EEST", "Europe"),
        CityTimeSeed("Cyprus", "🇨🇾", "Nicosia", true, "Asia/Nicosia", "EET/EEST", "Europe"),
        CityTimeSeed("Israel", "🇮🇱", "Tel Aviv", false, "Asia/Jerusalem", "IST/IDT", "Middle East"),
        CityTimeSeed("Lebanon", "🇱🇧", "Beirut", true, "Asia/Beirut", "EET/EEST", "Middle East"),
        CityTimeSeed("Botswana", "🇧🇼", "Gaborone", true, "Africa/Gaborone", "CAT", "Africa"),
        CityTimeSeed("Namibia", "🇳🇦", "Windhoek", true, "Africa/Windhoek", "CAT", "Africa"),
        CityTimeSeed("Zambia", "🇿🇲", "Lusaka", true, "Africa/Lusaka", "CAT", "Africa"),
        CityTimeSeed("Zimbabwe", "🇿🇼", "Harare", true, "Africa/Harare", "CAT", "Africa"),
        CityTimeSeed("Rwanda", "🇷🇼", "Kigali", true, "Africa/Kigali", "CAT", "Africa"),
        CityTimeSeed("Mozambique", "🇲🇿", "Maputo", true, "Africa/Maputo", "CAT", "Africa"),

        // UTC+03:00 (Turkey, Moscow, Gulf AST, East Africa)
        CityTimeSeed("Turkey", "🇹🇷", "Istanbul", false, "Europe/Istanbul", "TRT", "Europe"),
        CityTimeSeed("Turkey", "🇹🇷", "Ankara", true, "Europe/Istanbul", "TRT", "Europe"),
        CityTimeSeed("Saudi Arabia", "🇸🇦", "Riyadh", true, "Asia/Riyadh", "AST", "Middle East"),
        CityTimeSeed("Qatar", "🇶🇦", "Doha", true, "Asia/Qatar", "AST", "Middle East"),
        CityTimeSeed("Kuwait", "🇰🇼", "Kuwait City", true, "Asia/Kuwait", "AST", "Middle East"),
        CityTimeSeed("Bahrain", "🇧🇭", "Manama", true, "Asia/Bahrain", "AST", "Middle East"),
        CityTimeSeed("Jordan", "🇯🇴", "Amman", true, "Asia/Amman", "AST", "Middle East"),
        CityTimeSeed("Iraq", "🇮🇶", "Baghdad", true, "Asia/Baghdad", "AST", "Middle East"),
        CityTimeSeed("Yemen", "🇾🇪", "Sana'a", true, "Asia/Aden", "AST", "Middle East"),
        CityTimeSeed("Russia", "🇷🇺", "Moscow", true, "Europe/Moscow", "MSK", "Europe"),
        CityTimeSeed("Belarus", "🇧🇾", "Minsk", true, "Europe/Minsk", "MSK", "Europe"),
        CityTimeSeed("Kenya", "🇰🇪", "Nairobi", true, "Africa/Nairobi", "EAT", "Africa"),
        CityTimeSeed("Tanzania", "🇹🇿", "Dar es Salaam", false, "Africa/Dar_es_Salaam", "EAT", "Africa"),
        CityTimeSeed("Ethiopia", "🇪🇹", "Addis Ababa", true, "Africa/Addis_Ababa", "EAT", "Africa"),
        CityTimeSeed("Uganda", "🇺🇬", "Kampala", true, "Africa/Kampala", "EAT", "Africa"),
        CityTimeSeed("Madagascar", "🇲🇬", "Antananarivo", true, "Indian/Antananarivo", "EAT", "Africa"),

        // UTC+03:30 (Iran)
        CityTimeSeed("Iran", "🇮🇷", "Tehran", true, "Asia/Tehran", "IRST", "Middle East"),

        // UTC+04:00 (Gulf GST, Caucasus, Indian Ocean)
        CityTimeSeed("United Arab Emirates", "🇦🇪", "Dubai", false, "Asia/Dubai", "GST", "Middle East"),
        CityTimeSeed("United Arab Emirates", "🇦🇪", "Abu Dhabi", true, "Asia/Dubai", "GST", "Middle East"),
        CityTimeSeed("Oman", "🇴🇲", "Muscat", true, "Asia/Muscat", "GST", "Middle East"),
        CityTimeSeed("Georgia", "🇬🇪", "Tbilisi", true, "Asia/Tbilisi", "GET", "Europe"),
        CityTimeSeed("Armenia", "🇦🇲", "Yerevan", true, "Asia/Yerevan", "AMT", "Asia"),
        CityTimeSeed("Azerbaijan", "🇦🇿", "Baku", true, "Asia/Baku", "AZT", "Asia"),
        CityTimeSeed("Mauritius", "🇲🇺", "Port Louis", true, "Indian/Mauritius", "MUT", "Africa"),
        CityTimeSeed("Seychelles", "🇸🇨", "Victoria", true, "Indian/Mahe", "SCT", "Africa"),

        // UTC+04:30 (Afghanistan)
        CityTimeSeed("Afghanistan", "🇦🇫", "Kabul", true, "Asia/Kabul", "AFT", "Asia"),

        // UTC+05:00 (Pakistan, Central Asia, Maldives)
        CityTimeSeed("Pakistan", "🇵🇰", "Islamabad", true, "Asia/Karachi", "PKT", "Asia"),
        CityTimeSeed("Pakistan", "🇵🇰", "Karachi", false, "Asia/Karachi", "PKT", "Asia"),
        CityTimeSeed("Pakistan", "🇵🇰", "Lahore", false, "Asia/Karachi", "PKT", "Asia"),
        CityTimeSeed("Uzbekistan", "🇺🇿", "Tashkent", true, "Asia/Tashkent", "UZT", "Asia"),
        CityTimeSeed("Kazakhstan", "🇰🇿", "Astana", true, "Asia/Almaty", "ALMT", "Asia"),
        CityTimeSeed("Kazakhstan", "🇰🇿", "Almaty", false, "Asia/Almaty", "ALMT", "Asia"),
        CityTimeSeed("Turkmenistan", "🇹🇲", "Ashgabat", true, "Asia/Ashgabat", "TMT", "Asia"),
        CityTimeSeed("Tajikistan", "🇹🇯", "Dushanbe", true, "Asia/Dushanbe", "TJT", "Asia"),
        CityTimeSeed("Maldives", "🇲🇻", "Malé", true, "Indian/Maldives", "MVT", "Asia"),

        // UTC+05:30 (India & Sri Lanka)
        CityTimeSeed("India", "🇮🇳", "New Delhi", true, "Asia/Kolkata", "IST", "Asia"),
        CityTimeSeed("India", "🇮🇳", "Mumbai", false, "Asia/Kolkata", "IST", "Asia"),
        CityTimeSeed("India", "🇮🇳", "Bengaluru", false, "Asia/Kolkata", "IST", "Asia"),
        CityTimeSeed("India", "🇮🇳", "Chennai", false, "Asia/Kolkata", "IST", "Asia"),
        CityTimeSeed("Sri Lanka", "🇱🇰", "Colombo", true, "Asia/Colombo", "SLST", "Asia"),

        // UTC+05:45 (Nepal)
        CityTimeSeed("Nepal", "🇳🇵", "Kathmandu", true, "Asia/Kathmandu", "NPT", "Asia"),

        // UTC+06:00 (Bangladesh, Bhutan, Kyrgyzstan)
        CityTimeSeed("Bangladesh", "🇧🇩", "Dhaka", true, "Asia/Dhaka", "BST", "Asia"),
        CityTimeSeed("Bhutan", "🇧🇹", "Thimphu", true, "Asia/Thimphu", "BTT", "Asia"),
        CityTimeSeed("Kyrgyzstan", "🇰🇬", "Bishkek", true, "Asia/Bishkek", "KGT", "Asia"),

        // UTC+06:30 (Myanmar)
        CityTimeSeed("Myanmar", "🇲🇲", "Yangon", false, "Asia/Yangon", "MMT", "Asia"),
        CityTimeSeed("Myanmar", "🇲🇲", "Naypyidaw", true, "Asia/Yangon", "MMT", "Asia"),

        // UTC+07:00 (Indochina & Western Indonesia WIB)
        CityTimeSeed("Thailand", "🇹🇭", "Bangkok", true, "Asia/Bangkok", "ICT", "Asia"),
        CityTimeSeed("Thailand", "🇹🇭", "Phuket", false, "Asia/Bangkok", "ICT", "Asia"),
        CityTimeSeed("Vietnam", "🇻🇳", "Hanoi", true, "Asia/Ho_Chi_Minh", "ICT", "Asia"),
        CityTimeSeed("Vietnam", "🇻🇳", "Ho Chi Minh City", false, "Asia/Ho_Chi_Minh", "ICT", "Asia"),
        CityTimeSeed("Cambodia", "🇰🇭", "Phnom Penh", true, "Asia/Phnom_Penh", "ICT", "Asia"),
        CityTimeSeed("Laos", "🇱🇦", "Vientiane", true, "Asia/Vientiane", "ICT", "Asia"),
        CityTimeSeed("Indonesia", "🇮🇩", "Jakarta", true, "Asia/Jakarta", "WIB", "Asia", "WIB"),
        CityTimeSeed("Indonesia", "🇮🇩", "Surabaya", false, "Asia/Jakarta", "WIB", "Asia", "WIB"),
        CityTimeSeed("Indonesia", "🇮🇩", "Bandung", false, "Asia/Jakarta", "WIB", "Asia", "WIB"),
        CityTimeSeed("Indonesia", "🇮🇩", "Medan", false, "Asia/Jakarta", "WIB", "Asia", "WIB"),

        // UTC+08:00 (Greater China, Singapore, Malaysia, Philippines, WITA, Western Australia)
        CityTimeSeed("China", "🇨🇳", "Beijing", true, "Asia/Shanghai", "CST", "Asia"),
        CityTimeSeed("China", "🇨🇳", "Shanghai", false, "Asia/Shanghai", "CST", "Asia"),
        CityTimeSeed("China", "🇨🇳", "Changzhou", false, "Asia/Shanghai", "CST", "Asia"),
        CityTimeSeed("China", "🇨🇳", "Wuxi", false, "Asia/Shanghai", "CST", "Asia"),
        CityTimeSeed("Singapore", "🇸🇬", "Singapore", true, "Asia/Singapore", "SGT", "Asia"),
        CityTimeSeed("Malaysia", "🇲🇾", "Kuala Lumpur", true, "Asia/Kuala_Lumpur", "MYT", "Asia"),
        CityTimeSeed("Philippines", "🇵🇭", "Manila", true, "Asia/Manila", "PHT", "Asia"),
        CityTimeSeed("Hong Kong", "🇭🇰", "Hong Kong", true, "Asia/Hong_Kong", "HKT", "Asia"),
        CityTimeSeed("Macau", "🇲🇴", "Macau", true, "Asia/Macau", "MOP", "Asia"),
        CityTimeSeed("Taiwan", "🇹🇼", "Taipei", true, "Asia/Taipei", "CST", "Asia"),
        CityTimeSeed("Brunei", "🇧🇳", "Bandar Seri Begawan", true, "Asia/Brunei", "BNT", "Asia"),
        CityTimeSeed("Mongolia", "🇲🇳", "Ulaanbaatar", true, "Asia/Ulaanbaatar", "ULAT", "Asia"),
        CityTimeSeed("Indonesia", "🇮🇩", "Bali (Denpasar)", false, "Asia/Makassar", "WITA", "Asia", "WITA"),
        CityTimeSeed("Indonesia", "🇮🇩", "Makassar", false, "Asia/Makassar", "WITA", "Asia", "WITA"),
        CityTimeSeed("Australia", "🇦🇺", "Perth", false, "Australia/Perth", "AWST", "Oceania", "Western"),

        // UTC+08:45 (Australia Central Western)
        CityTimeSeed("Australia", "🇦🇺", "Eucla", false, "Australia/Eucla", "ACWST", "Oceania"),

        // UTC+09:00 (Japan, South Korea, Timor-Leste, Palau, Eastern Indonesia WIT)
        CityTimeSeed("Japan", "🇯🇵", "Tokyo", true, "Asia/Tokyo", "JST", "Asia"),
        CityTimeSeed("Japan", "🇯🇵", "Osaka", false, "Asia/Tokyo", "JST", "Asia"),
        CityTimeSeed("South Korea", "🇰🇷", "Seoul", true, "Asia/Seoul", "KST", "Asia"),
        CityTimeSeed("South Korea", "🇰🇷", "Busan", false, "Asia/Seoul", "KST", "Asia"),
        CityTimeSeed("Timor-Leste", "🇹🇱", "Dili", true, "Asia/Dili", "TLT", "Asia"),
        CityTimeSeed("Palau", "🇵🇼", "Ngerulmud", true, "Pacific/Palau", "PWT", "Oceania"),
        CityTimeSeed("Indonesia", "🇮🇩", "Jayapura", false, "Asia/Jayapura", "WIT", "Asia", "WIT"),
        CityTimeSeed("Indonesia", "🇮🇩", "Ambon", false, "Asia/Jayapura", "WIT", "Asia", "WIT"),

        // UTC+09:30 (Australia Central - Adelaide / Darwin)
        CityTimeSeed("Australia", "🇦🇺", "Adelaide", false, "Australia/Adelaide", "ACST/ACDT", "Oceania", "Central"),
        CityTimeSeed("Australia", "🇦🇺", "Darwin", false, "Australia/Darwin", "ACST", "Oceania", "Northern Territory"),

        // UTC+10:00 (Australia Eastern, Papua New Guinea, Guam, Micronesia)
        CityTimeSeed("Australia", "🇦🇺", "Sydney", false, "Australia/Sydney", "AEST/AEDT", "Oceania", "Eastern"),
        CityTimeSeed("Australia", "🇦🇺", "Melbourne", false, "Australia/Sydney", "AEST/AEDT", "Oceania", "Eastern"),
        CityTimeSeed("Australia", "🇦🇺", "Canberra", true, "Australia/Sydney", "AEST/AEDT", "Oceania", "Eastern"),
        CityTimeSeed("Australia", "🇦🇺", "Brisbane", false, "Australia/Brisbane", "AEST", "Oceania", "Queensland"),
        CityTimeSeed("Papua New Guinea", "🇵🇬", "Port Moresby", true, "Pacific/Port_Moresby", "PGT", "Oceania"),
        CityTimeSeed("Guam", "🇬🇺", "Hagåtña", true, "Pacific/Guam", "ChST", "Oceania"),

        // UTC+10:30 (Lord Howe Island)
        CityTimeSeed("Australia", "🇦🇺", "Lord Howe Island", false, "Australia/Lord_Howe", "LHST/LHDT", "Oceania"),

        // UTC+11:00 (Solomon Islands, Vanuatu, New Caledonia)
        CityTimeSeed("Solomon Islands", "🇸🇧", "Honiara", true, "Pacific/Guadalcanal", "SBT", "Oceania"),
        CityTimeSeed("Vanuatu", "🇻🇺", "Port Vila", true, "Pacific/Efate", "VUT", "Oceania"),
        CityTimeSeed("New Caledonia", "🇳🇨", "Nouméa", true, "Pacific/Noumea", "NCT", "Oceania"),

        // UTC+12:00 (New Zealand, Fiji, Kiribati Tarawa, Antarctica McMurdo)
        CityTimeSeed("New Zealand", "🇳🇿", "Auckland", false, "Pacific/Auckland", "NZST/NZDT", "Oceania"),
        CityTimeSeed("New Zealand", "🇳🇿", "Wellington", true, "Pacific/Auckland", "NZST/NZDT", "Oceania"),
        CityTimeSeed("Fiji", "🇫🇯", "Suva", true, "Pacific/Fiji", "FJT", "Oceania"),
        CityTimeSeed("Tuvalu", "🇹🇻", "Funafuti", true, "Pacific/Funafuti", "TVT", "Oceania"),
        CityTimeSeed("Nauru", "🇳🇷", "Yaren", true, "Pacific/Nauru", "NRT", "Oceania"),
        CityTimeSeed("Marshall Islands", "🇲🇭", "Majuro", true, "Pacific/Majuro", "MHT", "Oceania"),
        CityTimeSeed("Antarctica", "🇦🇶", "McMurdo Station", false, "Antarctica/McMurdo", "NZST", "Antarctica"),

        // UTC+12:45 (Chatham Islands)
        CityTimeSeed("New Zealand", "🇳🇿", "Chatham Islands", false, "Pacific/Chatham", "CHAST/CHADT", "Oceania"),

        // UTC+13:00 (Samoa, Tonga)
        CityTimeSeed("Samoa", "🇼🇸", "Apia", true, "Pacific/Apia", "WST", "Oceania"),
        CityTimeSeed("Tonga", "🇹🇴", "Nukuʻalofa", true, "Pacific/Tongatapu", "TOT", "Oceania"),

        // UTC+14:00 (Kiribati Line Islands)
        CityTimeSeed("Kiribati", "🇰🇮", "Kiritimati (Line Islands)", false, "Pacific/Kiritimati", "LINT", "Oceania")
    )

    val totalCountriesCount: Int by lazy {
        allCitySeeds.map { it.country }.distinct().size
    }

    private val windows11ZoneTitles: Map<Int, String> = mapOf(
        -39600 to "(UTC-11:00) Samoa & Niue",
        -36000 to "(UTC-10:00) Hawaii, Tahiti & Cook Islands",
        -34200 to "(UTC-09:30) Marquesas Islands",
        -32400 to "(UTC-09:00) Alaska Time · Anchorage",
        -28800 to "(UTC-08:00) Pacific Time (US, Canada & Baja)",
        -25200 to "(UTC-07:00) Mountain Time (US & Canada)",
        -21600 to "(UTC-06:00) Central Time & Central America",
        -18000 to "(UTC-05:00) Eastern Time, Andes & Western Caribbean",
        -14400 to "(UTC-04:00) Atlantic Time, Chile & Caribbean",
        -12600 to "(UTC-03:30) Newfoundland Time",
        -10800 to "(UTC-03:00) South America East & Antarctica Palmer",
        -7200 to "(UTC-02:00) Greenland & South Atlantic",
        -3600 to "(UTC-01:00) Cabo Verde & Azores",
        0 to "(UTC+00:00) UK, Ireland, Portugal, Iceland & West Africa",
        3600 to "(UTC+01:00) Central Europe & West-Central Africa",
        7200 to "(UTC+02:00) Eastern Europe, Levant & Southern Africa",
        10800 to "(UTC+03:00) Turkey, Arabia, Moscow & East Africa",
        12600 to "(UTC+03:30) Iran Standard Time",
        14400 to "(UTC+04:00) Gulf Time, Caucasus & Indian Ocean",
        16200 to "(UTC+04:30) Afghanistan Time",
        18000 to "(UTC+05:00) Pakistan, Central Asia & Maldives",
        19800 to "(UTC+05:30) India & Sri Lanka",
        20700 to "(UTC+05:45) Nepal Time",
        21600 to "(UTC+06:00) Bangladesh, Bhutan & Kyrgyzstan",
        23400 to "(UTC+06:30) Myanmar Time",
        25200 to "(UTC+07:00) Indochina & Western Indonesia (WIB)",
        28800 to "(UTC+08:00) China, SE Asia, Perth & Central Indonesia",
        31500 to "(UTC+08:45) Australia Central Western (Eucla)",
        32400 to "(UTC+09:00) Japan, South Korea & Eastern Indonesia",
        34200 to "(UTC+09:30) Australia Central Time",
        36000 to "(UTC+10:00) Australia Eastern, PNG & Micronesia",
        37800 to "(UTC+10:30) Lord Howe Island",
        39600 to "(UTC+11:00) Solomon Islands, Vanuatu & New Caledonia",
        43200 to "(UTC+12:00) New Zealand, Fiji & Antarctica McMurdo",
        45900 to "(UTC+12:45) Chatham Islands",
        46800 to "(UTC+13:00) Samoa & Tonga",
        50400 to "(UTC+14:00) Kiribati Line Islands"
    )

    /**
     * Groups cities and countries based on their active UTC offset category,
     * sorted chronologically by UTC offset (ascending from West to East).
     */
    fun filterAndGroup(
        query: String,
        normalizedLocalZone: String,
        localOffsetSeconds: Int,
        currentInstant: Instant
    ): List<CountryZone> {
        val trimmed = query.trim()

        val groupedByZone = allCitySeeds
            .groupBy { seed ->
                val z = runCatching { ZoneId.of(seed.zoneIdString) }.getOrNull()
                z?.let { currentInstant.atZone(it).offset.totalSeconds } ?: 0
            }
            .map { (offsetSeconds, seedsInZone) ->
                val offsetHours = offsetSeconds / 3600
                val offsetMins = (kotlin.math.abs(offsetSeconds) % 3600) / 60
                val offsetLabel = if (offsetSeconds >= 0) {
                    if (offsetMins == 0) String.format(Locale.US, "UTC+%02d:00", offsetHours)
                    else String.format(Locale.US, "UTC+%02d:%02d", offsetHours, offsetMins)
                } else {
                    if (offsetMins == 0) String.format(Locale.US, "UTC-%02d:00", kotlin.math.abs(offsetHours))
                    else String.format(Locale.US, "UTC-%02d:%02d", kotlin.math.abs(offsetHours), offsetMins)
                }

                val windowsTitle = windows11ZoneTitles[offsetSeconds] ?: "($offsetLabel) Global Time Zone"
                val flags = seedsInZone.map { it.flag }.distinct().take(4).joinToString(" ")
                val primaryZoneId = seedsInZone.first().zoneIdString
                val region = seedsInZone.first().region

                // Include flag + country + major cities for EVERY country in the timezone so wrapping shows all of them cleanly
                val countriesSummary = seedsInZone.groupBy { it.country }
                    .map { (country, cities) ->
                        val countryFlag = cities.first().flag
                        val cityNames = cities.map { it.city }.distinct().take(3).joinToString(", ")
                        "$countryFlag $country ($cityNames)"
                    }.joinToString(" · ")

                CountryZone(
                    country = windowsTitle,
                    flag = flags,
                    primaryCity = countriesSummary,
                    zoneIdString = primaryZoneId,
                    abbreviation = offsetLabel,
                    region = region
                )
            }
            .sortedBy { zone ->
                val z = runCatching { ZoneId.of(zone.zoneIdString) }.getOrNull()
                z?.let { currentInstant.atZone(it).offset.totalSeconds } ?: 0
            }

        return if (trimmed.isBlank()) {
            groupedByZone.filter { zone ->
                val itemZone = runCatching { ZoneId.of(zone.zoneIdString) }.getOrNull() ?: return@filter true
                val itemOffset = currentInstant.atZone(itemZone).offset.totalSeconds
                itemOffset != localOffsetSeconds
            }
        } else {
            val q = trimmed.lowercase(Locale.ROOT)
            groupedByZone.filter { zone ->
                zone.country.lowercase(Locale.ROOT).contains(q) ||
                    zone.primaryCity.lowercase(Locale.ROOT).contains(q) ||
                    zone.abbreviation.lowercase(Locale.ROOT).contains(q) ||
                    zone.region.lowercase(Locale.ROOT).contains(q) ||
                    zone.zoneIdString.lowercase(Locale.ROOT).contains(q)
            }
        }
    }
}

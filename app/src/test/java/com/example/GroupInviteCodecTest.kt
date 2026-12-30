package com.example

import com.example.data.model.ConverterCategory
import com.example.data.model.CurrencyMeta
import com.example.data.model.GroupEntity
import com.example.data.model.GroupInviteCodec
import com.example.data.model.LanguageOption
import com.example.data.model.UnitConverterEngine
import com.example.data.model.WorldTimeDirectory
import com.example.data.remote.AirportDirectory
import com.example.data.remote.AmenityCategory
import com.example.data.remote.FlightRoute
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightRadarService
import com.example.data.remote.LiveFlightStatus
import com.example.ui.theme.AppTheme
import com.example.ui.theme.GeminiLightColorScheme
import com.example.ui.theme.resolveThemeTokens
import com.example.ui.theme.tabular
import androidx.compose.ui.text.TextStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupInviteCodecTest {

    @Test
    fun defaultCurrency_isInr() {
        assertEquals("INR", CurrencyMeta.DEFAULT_HOME_CURRENCY)
        assertEquals("₹", CurrencyMeta.byCode("INR").symbol)
    }

    @Test
    fun encodeAndParseInvite_roundTripsGroupDetails() {
        val original = GroupEntity(
            name = "Goa Weekend",
            emoji = "🏖️",
            isPersonal = false,
            currency = "INR",
            membersCsv = "You,Aarav,Priya",
            joinCode = "QP-GOA4"
        )
        val encoded = GroupInviteCodec.encodeInvite(original)
        val decoded = GroupInviteCodec.parseJoinInput(encoded, fallbackCurrency = "INR")

        assertNotNull(decoded)
        assertEquals("Goa Weekend", decoded!!.name)
        assertEquals("INR", decoded.currency)
        assertEquals("QP-GOA4", decoded.joinCode)
        assertEquals("🏖️", decoded.emoji)
        assertTrue(decoded.members.contains("Aarav"))
        assertTrue(decoded.members.contains("You"))
    }

    @Test
    fun buildJoinLink_roundTripsThroughParseJoinInput() {
        val original = GroupEntity(
            name = "Bangkok Trip",
            emoji = "🇹🇭",
            isPersonal = false,
            currency = "THB",
            membersCsv = "You,Karthik,Senthil",
            joinCode = "QP-BKK9"
        )
        val link = GroupInviteCodec.buildJoinLink(original)
        assertTrue(link.startsWith(GroupInviteCodec.JOIN_LINK_BASE))

        val decoded = GroupInviteCodec.parseJoinInput(link, fallbackCurrency = "INR")
        assertNotNull(decoded)
        assertEquals("Bangkok Trip", decoded!!.name)
        assertEquals("THB", decoded.currency)
        assertEquals("QP-BKK9", decoded.joinCode)
        assertTrue(decoded.members.contains("Karthik"))
    }

    @Test
    fun parseJoinInput_acceptsShortInviteCode() {
        val decoded = GroupInviteCodec.parseJoinInput("flt2ab", fallbackCurrency = "INR")
        assertNotNull(decoded)
        assertEquals("QP-FLT2AB", decoded!!.joinCode)
        assertEquals("INR", decoded.currency)
    }

    @Test
    fun translateLanguagesIncludeThai() {
        val thai = LanguageOption.supported.firstOrNull { it.code == "th" }
        assertNotNull(thai)
        assertEquals("Thai", thai!!.label)
        assertEquals("th-TH", thai.bcp47)
    }

    @Test
    fun travelThemeSystem_hasAll21UniqueThemes9GlassPacksAndGlobalAirports() {
        assertEquals(23, AppTheme.entries.size)
        assertEquals(7, com.example.ui.theme.AppearanceMode.entries.size)
        assertTrue(
            AppTheme.entries.containsAll(
                listOf(
                    AppTheme.MATERIAL_YOU,
                    AppTheme.OLED_DARK,
                    AppTheme.MINIMALIST_FLAT,
                    AppTheme.GLASSMORPHISM,
                    AppTheme.NEUMORPHISM,
                    AppTheme.EDITORIAL_MAGAZINE,
                    AppTheme.NEO_BRUTALISM,
                    AppTheme.WARM_EARTHY,
                    AppTheme.CYBERPUNK_NEON,
                    AppTheme.PASTEL_COZY,
                    AppTheme.CORPORATE_FINTECH,
                    AppTheme.RETRO_Y2K,
                    AppTheme.MONOCHROME,
                    AppTheme.ILLUSTRATED_STORYTELLING,
                    AppTheme.GLASS_CRYSTAL_MIST,
                    AppTheme.GLASS_OBSIDIAN_SMOKE,
                    AppTheme.GLASS_OCEAN_ABYSS,
                    AppTheme.GLASS_ROSE_QUARTZ,
                    AppTheme.GLASS_EMERALD_AURORA,
                    AppTheme.GLASS_SUNSET_AMBER,
                    AppTheme.ORBIT_HUD,
                    AppTheme.COLOUR_OS,
                    AppTheme.AURORA_FLOW
                )
            )
        )
        assertEquals(AppTheme.entries.size, AppTheme.entries.map { it.id }.toSet().size)
        assertEquals(AppTheme.entries.size, AppTheme.entries.map { it.displayName }.toSet().size)
        assertTrue(AppTheme.entries.count { it.isGlassEffect } >= 10)
        assertEquals(AppTheme.COLOUR_OS, AppTheme.fromId("unknown_theme"))
        assertEquals(AppTheme.MINIMALIST_FLAT, AppTheme.fromId("high_contrast"))
        assertEquals(AppTheme.OLED_DARK, AppTheme.fromId("red_eye_cockpit"))
        assertEquals(AppTheme.GLASS_CRYSTAL_MIST, AppTheme.fromId("glass_crystal_mist"))
        assertEquals(AppTheme.GLASS_OCEAN_ABYSS, AppTheme.fromId("glass_ocean_abyss"))
        assertEquals("tnum", TextStyle.Default.tabular().fontFeatureSettings)

        val countries = LiveFlightRadarService.knownAirports.map { it.country }.distinct()
        assertTrue(countries.size >= 115)
        assertTrue(countries.contains("Antarctica"))
        assertTrue(countries.contains("Greenland"))
        assertTrue(LiveFlightRadarService.knownAirports.any { it.city == "Changzhou" && it.iata == "CZX" })
        assertTrue(LiveFlightRadarService.knownAirports.any { it.city == "Wuxi" && it.iata == "WUX" })

        val (_, weilerNearest) = LiveFlightRadarService.suggestNearestAirports("Weiler", 0.0, 0.0)
        assertTrue(weilerNearest.any { it.first.iata == "FDH" })
        val (_, sykeNearest) = LiveFlightRadarService.suggestNearestAirports("Syke", 0.0, 0.0)
        assertTrue(sykeNearest.any { it.first.iata == "BRE" })

        val tokens = resolveThemeTokens(AppTheme.RETRO_Y2K, isDark = true, colorScheme = GeminiLightColorScheme)
        assertTrue(tokens.hasCenterSplitFlaps)
        val glassTokens = resolveThemeTokens(AppTheme.GLASS_OCEAN_ABYSS, isDark = true, colorScheme = GeminiLightColorScheme)
        assertTrue(glassTokens.isGlassEffect)
        assertEquals(4, listOf(tokens.sunriseGradient, tokens.daylightGradient, tokens.duskGradient, tokens.nightGradient).size)
    }

    @Test
    fun worldTimeDirectory_groupsGermanyAndIndonesiaTimeZonesOnSearch() {
        val now = java.time.Instant.ofEpochSecond(1_735_100_000L)
        val germany = WorldTimeDirectory.filterAndGroup(
            query = "Germany",
            normalizedLocalZone = "Asia/Kolkata",
            localOffsetSeconds = 19800,
            currentInstant = now
        )
        assertEquals(1, germany.size)
        assertTrue(germany.first().country.contains("UTC+01:00"))
        assertTrue(germany.first().primaryCity.contains("Germany"))
        assertTrue(germany.first().primaryCity.contains("Berlin"))

        val indonesia = WorldTimeDirectory.filterAndGroup(
            query = "indonesia",
            normalizedLocalZone = "Asia/Kolkata",
            localOffsetSeconds = 19800,
            currentInstant = now
        )
        assertEquals(3, indonesia.size)
        assertTrue(indonesia.any { it.primaryCity.contains("Jakarta") })
        assertTrue(indonesia.any { it.primaryCity.contains("Bali") })
        assertTrue(indonesia.any { it.primaryCity.contains("Jayapura") })

        val allZones = WorldTimeDirectory.filterAndGroup(
            query = "",
            normalizedLocalZone = "Asia/Kolkata",
            localOffsetSeconds = 19800,
            currentInstant = now
        )
        assertTrue("Expected >= 30 global timezone rows, was ${allZones.size}", allZones.size >= 30)
        assertTrue("Expected >= 100 countries, was ${WorldTimeDirectory.totalCountriesCount}", WorldTimeDirectory.totalCountriesCount >= 100)
        assertTrue(allZones.any { it.primaryCity.contains("Nepal") })
        assertTrue(allZones.any { it.primaryCity.contains("New Zealand") })
    }

    @Test
    fun unitConverterEngine_convertsLinearTempAndNumberSystemsAccurately() {
        val kmToM = UnitConverterEngine.convert(ConverterCategory.LENGTH, "km", "m", "1.5")
        assertEquals("1,500", kmToM)

        val cToF = UnitConverterEngine.convert(ConverterCategory.TEMPERATURE, "c", "f", "100")
        assertEquals("212", cToF)

        val decToHex = UnitConverterEngine.convert(ConverterCategory.NUMBER_SYSTEM, "dec", "hex", "255")
        assertEquals("FF", decToHex)

        val hexToBin = UnitConverterEngine.convert(ConverterCategory.NUMBER_SYSTEM, "hex", "bin", "1A")
        assertEquals("11010", hexToBin)
    }

    @Test
    fun airportDirectory_returnsAmenitiesAndFoodForMajorHubs() {
        val fra = AirportDirectory.detailsForRouteCode("FRA", "Frankfurt", "Frankfurt Airport", "Germany")
        assertEquals("FRA", fra.iata)
        assertTrue(fra.amenities.any { it.category == AmenityCategory.FOOD })
        assertTrue(fra.amenities.any { it.category == AmenityCategory.LOUNGE })
    }

    @Test
    fun curatedFlightLookup_returnsNullForUnknownAndComputesMandatoryTimes() {
        assertNull(LiveFlightRadarService.generateCuratedFlight("ZZ9999", 12.9941, 80.1709))

        val sq529 = LiveFlightRadarService.generateCuratedFlight("SQ529", 12.9941, 80.1709)
        assertNotNull(sq529)
        assertTrue(sq529!!.isInternational())
        val times = sq529.computeScheduleTimes(nowMillis = 1_735_000_000_000L)
        assertTrue(times.gateDepartureDisplay.isNotBlank())
        assertTrue(times.takeoffDisplay.isNotBlank())
        assertTrue(times.landingDisplay.isNotBlank())
        assertTrue(times.gateArrivalDisplay.isNotBlank())
        assertTrue(times.directDistanceLabel.contains("km"))
    }

    @Test
    fun domesticFlight_isNotMarkedInternational() {
        val domestic = LiveAircraftFlight(
            hex = "test_dom",
            callsign = "IGO214",
            iataCode = "6E214",
            airline = "IndiGo",
            aircraftType = "Airbus A320neo",
            registration = "VT-IZK",
            altitudeFeet = 34000,
            groundSpeedKmh = 790,
            headingDeg = 140,
            verticalRateFpm = 0,
            distanceKm = 45,
            latitude = 15.0,
            longitude = 77.0,
            status = LiveFlightStatus.IN_AIR,
            phaseDetail = "Cruising",
            isCargo = false,
            squawk = "2145",
            route = FlightRoute(
                originIata = "BOM",
                originCity = "Mumbai",
                originName = "CSMIA",
                destinationIata = "MAA",
                destinationCity = "Chennai",
                destinationName = "Chennai Intl",
                originLat = 19.0896,
                originLon = 72.8656,
                destinationLat = 12.9941,
                destinationLon = 80.1709,
                originCountry = "India",
                destinationCountry = "India"
            )
        )
        assertFalse(domestic.isInternational())
    }

    @Test
    fun longDomesticRoute_maaToDel_isNotMarkedInternational() {
        val domesticLongHaul = LiveAircraftFlight(
            hex = "test_maa_del",
            callsign = "AIC440",
            iataCode = "AI440",
            airline = "Air India",
            aircraftType = "Airbus A321neo",
            registration = "VT-RTD",
            altitudeFeet = 36000,
            groundSpeedKmh = 840,
            headingDeg = 350,
            verticalRateFpm = 0,
            distanceKm = 120,
            latitude = 20.5,
            longitude = 78.6,
            status = LiveFlightStatus.IN_AIR,
            phaseDetail = "Cruising",
            isCargo = false,
            squawk = "4401",
            route = FlightRoute(
                originIata = "MAA",
                originCity = "Chennai",
                originName = "Chennai International",
                destinationIata = "DEL",
                destinationCity = "New Delhi",
                destinationName = "Indira Gandhi International",
                originLat = 12.9941,
                originLon = 80.1709,
                destinationLat = 28.5562,
                destinationLon = 77.1000,
                originCountry = "India",
                destinationCountry = "India"
            )
        )
        assertFalse(domesticLongHaul.isInternational())
    }

    @Test
    fun openMapProjection_roundTripsAndComputesAutoFitZoom() {
        val sampleLat = 13.0827
        val sampleLon = 80.2707
        val zoom = 6.0
        val worldX = com.example.ui.screens.lonToWorldX(sampleLon, zoom)
        val worldY = com.example.ui.screens.latToWorldY(sampleLat, zoom)
        val roundLon = com.example.ui.screens.worldXToLon(worldX, zoom)
        val roundLat = com.example.ui.screens.worldYToLat(worldY, zoom)

        assertEquals(sampleLon, roundLon, 0.0001)
        assertEquals(sampleLat, roundLat, 0.0001)

        val autoZoomShort = com.example.ui.screens.computeAutoFitZoom(
            minLat = 12.9,
            maxLat = 13.2,
            minLon = 77.6,
            maxLon = 80.2,
            widthPx = 1080f,
            heightPx = 640f
        )
        val autoZoomLong = com.example.ui.screens.computeAutoFitZoom(
            minLat = -33.8,
            maxLat = 51.5,
            minLon = -0.1,
            maxLon = 151.2,
            widthPx = 1080f,
            heightPx = 640f
        )
        assertTrue(autoZoomShort in 2.0f..9.0f)
        assertTrue(autoZoomLong in 2.0f..9.0f)
        assertTrue(autoZoomShort > autoZoomLong)
        assertEquals(com.example.ui.screens.FlightMapLayer.DARK_RADAR.label, "Dark")
    }

    @Test
    fun translationCatalog_containsOnlyMajorInternationalAndIndianLanguages() {
        val all = com.example.data.model.LanguageCatalog.all
        assertTrue("Expected curated major catalog (35..60), was ${all.size}", all.size in 35..60)

        val requiredMajorIndian = listOf(
            "hi", "bn", "ta", "te", "mr", "gu", "kn", "ml", "pa", "or", "as", "ur"
        )
        requiredMajorIndian.forEach { code ->
            val opt = all.firstOrNull { it.code == code }
            assertNotNull("Missing major Indian language: $code", opt)
            assertTrue("Expected $code to be Indian priority", opt!!.isIndianPriority)
        }

        val requiredMajorGlobal = listOf(
            "en", "es", "fr", "de", "it", "pt", "ru", "zh", "ja", "ko", "ar", "th", "vi", "id"
        )
        requiredMajorGlobal.forEach { code ->
            assertNotNull("Missing major international language: $code", all.firstOrNull { it.code == code })
        }

        val removedRegionalCodes = listOf(
            "saz", "tcy", "bho", "kha", "lus", "kfa", "gon", "bfq", "bgc", "hne", "mag", "grt", "sat-Latn", "haw", "eo", "la"
        )
        removedRegionalCodes.forEach { code ->
            assertTrue("Expected less widely spoken language $code to be removed", all.none { it.code == code })
        }

        val hiHit = com.example.data.model.IndianSpokenLexicon.lookupOffline(
            text = "How are you?",
            sourceCode = "en",
            targetCode = "hi",
            downloadedPackEntries = emptyList()
        )
        assertNotNull(hiHit)
        assertTrue(hiHit!!.nativeText.contains("कैसे"))
    }

    @Test
    fun liveGoogleFlights_thailandRouteCalibrationRejectsImpossibleDetoursAndUpdatesByDate() {
        val maa = LiveFlightRadarService.knownAirports.first { it.iata == "MAA" }
        val dmk = LiveFlightRadarService.knownAirports.first { it.iata == "DMK" }
        val bkk = LiveFlightRadarService.knownAirports.first { it.iata == "BKK" }

        val peakSoon = com.example.data.remote.LiveGoogleFlightsService.buildCalibratedCorridorQuote(
            origin = maa,
            dest = dmk,
            departureDate = java.time.LocalDate.now().plusDays(2),
            returnDate = java.time.LocalDate.now().plusDays(7),
            tripType = com.example.data.remote.ServiceTripType.ROUND_TRIP,
            passengers = 1,
            cabin = com.example.data.remote.ServiceCabinClass.ECONOMY
        )
        val advanceFeb = com.example.data.remote.LiveGoogleFlightsService.buildCalibratedCorridorQuote(
            origin = maa,
            dest = dmk,
            departureDate = java.time.LocalDate.now().plusDays(35),
            returnDate = java.time.LocalDate.now().plusDays(40),
            tripType = com.example.data.remote.ServiceTripType.ROUND_TRIP,
            passengers = 1,
            cabin = com.example.data.remote.ServiceCabinClass.ECONOMY
        )

        // Different booking dates must dynamically update fares
        assertTrue(
            "Expected near-term departure fare (${peakSoon.lowestPriceLocal}) > 35-day advance (${advanceFeb.lowestPriceLocal})",
            peakSoon.lowestPriceLocal > advanceFeb.lowestPriceLocal
        )

        // Real MAA -> DMK nonstop carrier is Thai AirAsia (FD), never Singapore Airlines nonstop or IST/DXB/DOH detours
        assertTrue(peakSoon.offers.any { it.carrierCode == "FD" && it.isNonstop })
        assertTrue(peakSoon.offers.none { it.transitHubIata in setOf("IST", "DXB", "DOH", "FRA") })
        assertTrue(peakSoon.offers.all { offer ->
            offer.isNonstop || offer.durationMinutes >= 340
        })

        // MAA -> BKK should surface real nonstop operators (6E / AI / TG)
        val bkkQuote = com.example.data.remote.LiveGoogleFlightsService.buildCalibratedCorridorQuote(
            origin = maa,
            dest = bkk,
            departureDate = java.time.LocalDate.now().plusDays(15),
            returnDate = java.time.LocalDate.now().plusDays(20),
            tripType = com.example.data.remote.ServiceTripType.ROUND_TRIP,
            passengers = 1,
            cabin = com.example.data.remote.ServiceCabinClass.ECONOMY
        )
        assertTrue(bkkQuote.offers.any { it.isNonstop && it.carrierCode in setOf("6E", "AI", "TG") })
        assertTrue(peakSoon.googleFlightsUrl.startsWith("https://www.google.com/travel/flights?tfs="))
        assertTrue(peakSoon.googleFlightsUrl.contains("curr=INR"))
    }

    @Test
    fun liveGoogleFlights_parsesEmbeddedDs1PayloadAccurately() {
        val maa = LiveFlightRadarService.knownAirports.first { it.iata == "MAA" }
        val dmk = LiveFlightRadarService.knownAirports.first { it.iata == "DMK" }
        val depDate = java.time.LocalDate.of(2027, 1, 12)
        val retDate = java.time.LocalDate.of(2027, 1, 17)

        val mockDs1Html = """
            <html><head></head><body><script>
            AF_initDataCallback({key: 'ds:1', hash: '1', data: [
              null,
              null,
              [[
                [[null, ["FD"], [
                  [null, null, null, "MAA", null, null, "DMK", null, [23, 5], null, [4, 25], 200, null, null, null, null, null, "Airbus A320", null, null, null, null, ["FD", "154", null, "Thai AirAsia"]],
                ], null, null, null, null, null, null, 200, null, null, null, [], null, null, null, null, null, null, null, null, [null, null, null, null, -8]],
                [null, 17850]],
                [[null, ["6E"], [
                  [null, null, null, "MAA", null, null, "BLR", null, [6, 15], null, [7, 25], 70, null, null, null, null, null, "Airbus A320neo", null, null, null, null, ["6E", "412", null, "IndiGo"]],
                  [null, null, null, "BLR", null, null, "DMK", null, [9, 30], null, [14, 55], 235, null, null, null, null, null, "Airbus A320neo", null, null, null, null, ["6E", "1053", null, "IndiGo"]]
                ], null, null, null, null, null, null, 430, null, null, null, [[125]], null, null, null, null, null, null, null, null, [null, null, null, null, 0]],
                [null, 21400]]
              ]],
              null,
              null,
              [[16900], [24800]]
            ], sideChannel: {}});
            </script></body></html>
        """.trimIndent()

        val parsed = com.example.data.remote.LiveGoogleFlightsService.parseGoogleFlightsHtml(
            html = mockDs1Html,
            origin = maa,
            dest = dmk,
            departureDate = depDate,
            returnDate = retDate,
            tripType = com.example.data.remote.ServiceTripType.ROUND_TRIP,
            passengers = 1,
            cabin = com.example.data.remote.ServiceCabinClass.ECONOMY,
            currency = com.example.data.remote.CurrencyDescriptor("INR", "₹", 85.5),
            usdRate = 85.5,
            isLiveFx = true,
            distanceKm = 2212,
            isDomestic = false,
            googleUrl = "https://www.google.com/travel/flights?tfs=mock"
        )

        assertNotNull(parsed)
        assertEquals(com.example.data.remote.FareDataSource.LIVE_GOOGLE_FLIGHTS, parsed!!.dataSource)
        assertEquals(17850, parsed.lowestPriceLocal)
        assertEquals(2, parsed.offers.size)
        assertEquals("FD", parsed.offers.first().carrierCode)
        assertEquals("Thai AirAsia", parsed.offers.first().airline)
        assertTrue(parsed.offers.first().isNonstop)
        assertEquals("11:05 PM", parsed.offers.first().departTime)
        assertEquals("6E", parsed.offers[1].carrierCode)
        assertEquals("BLR", parsed.offers[1].transitHubIata)
        assertEquals(16900, parsed.typicalLowLocal)
        assertEquals(24800, parsed.typicalHighLocal)
    }

    @Test
    fun liveGoogleFlights_parsesRealNestedDs1FormatWithInsightsAndOvernight() {
        val maa = LiveFlightRadarService.knownAirports.first { it.iata == "MAA" }
        val dmk = LiveFlightRadarService.knownAirports.first { it.iata == "DMK" }
        val depDate = java.time.LocalDate.of(2027, 1, 12)
        val retDate = java.time.LocalDate.of(2027, 1, 17)

        // Mirrors exact live Google Flights SSR HTML structure observed for MAA -> DMK
        val realDs1Html = """
            <html><head></head><body><script>
            AF_initDataCallback({key: 'ds:1', hash: '9', data: [
              null,
              null,
              null,
              [[
                [[null, ["FD"], [
                  [null, null, null, "MAA", null, null, "DMK", null, [23, 35], null, [4, 25], 200, null, null, null, null, null, "Airbus A320", null, null, null, null, ["FD", "154", null, "Thai AirAsia"]]
                ], null, null, null, null, null, null, 200, null, null, null, null, null, null, null, null, null, null, null, null, [null, null, 1, -43, null, 1, 1, 220000, 386000]],
                [[null, 53410], "CjRISjlvdGZocnZwcjhBUzg0ZlFCRw=="]]
              ]],
              null,
              [5, [null, 53410], [null, 29143], [null, -24267], [null, 21500], [null, 46500], 1]
            ], sideChannel: {}});
            </script></body></html>
        """.trimIndent()

        val parsed = com.example.data.remote.LiveGoogleFlightsService.parseGoogleFlightsHtml(
            html = realDs1Html,
            origin = maa,
            dest = dmk,
            departureDate = depDate,
            returnDate = retDate,
            tripType = com.example.data.remote.ServiceTripType.ROUND_TRIP,
            passengers = 1,
            cabin = com.example.data.remote.ServiceCabinClass.ECONOMY,
            currency = com.example.data.remote.CurrencyDescriptor("INR", "₹", 85.5),
            usdRate = 85.5,
            isLiveFx = true,
            distanceKm = 2212,
            isDomestic = false,
            googleUrl = "https://www.google.com/travel/flights?tfs=mock"
        )

        assertNotNull(parsed)
        assertEquals(com.example.data.remote.FareDataSource.LIVE_GOOGLE_FLIGHTS, parsed!!.dataSource)
        assertEquals(53410, parsed.lowestPriceLocal)
        assertEquals(53410, parsed.startingBenchmarkPriceLocal)
        assertEquals(1, parsed.offers.size)
        assertEquals("FD", parsed.offers.first().carrierCode)
        assertEquals("Thai AirAsia", parsed.offers.first().airline)
        assertEquals("11:35 PM", parsed.offers.first().departTime)
        assertEquals("4:25 AM+1", parsed.offers.first().arriveTime)
        assertEquals(-43, parsed.offers.first().emissionsDeltaPct)
        assertEquals(220, parsed.offers.first().co2eKg)
        assertEquals(21500, parsed.typicalLowLocal)
        assertEquals(46500, parsed.typicalHighLocal)
        assertEquals("high", parsed.priceTier)
    }

    @Test
    fun liveGoogleFlights_filtersOutBackwardDubaiDetourOnIndiaToThailandAndFixesCarrierCodes() {
        val maa = LiveFlightRadarService.knownAirports.first { it.iata == "MAA" }
        val dmk = LiveFlightRadarService.knownAirports.first { it.iata == "DMK" }
        val lhr = LiveFlightRadarService.knownAirports.first { it.iata == "LHR" }
        val bkk = LiveFlightRadarService.knownAirports.first { it.iata == "BKK" }
        val depDate = java.time.LocalDate.of(2027, 1, 12)
        val retDate = java.time.LocalDate.of(2027, 1, 17)

        val maaToDmkWithDubaiDetourHtml = """
            <html><head></head><body><script>
            AF_initDataCallback({key: 'ds:1', hash: '9', data: [
              null,
              null,
              [[
                [[null, ["Thai AirAsia"], [
                  [null, null, null, "MAA", null, null, "DMK", null, [23, 35], null, [4, 25], 200, null, null, null, null, null, "Airbus A320", null, null, null, null, ["FD", "154", null, "Thai AirAsia"]]
                ], null, null, null, null, null, null, 200, null, null, null, null, null, null, null, null, null, null, null, null, [null, null, 1, -43]],
                [[null, 53410]]],
                [[null, ["Emirates"], [
                  [null, null, null, "MAA", null, null, "DXB", null, [3, 55], null, [6, 30], 245, null, null, null, null, null, "Boeing 777", null, null, null, null, ["EK", "543", null, "Emirates"]],
                  [null, null, null, "DXB", null, null, "DMK", null, [10, 35], null, [20, 10], 395, null, null, null, null, null, "Boeing 737 MAX", null, null, null, null, ["FZ", "1345", null, "flydubai"]]
                ], null, null, null, null, null, null, 885, null, null, null, [[245]], null, null, null, null, null, null, null, null, [null, null, 1, 60]],
                [[null, 214122]]]
              ]],
              null,
              null,
              [5, [null, 53410], [null, 29143], [null, -24267], [null, 21500], [null, 46500], 1]
            ], sideChannel: {}});
            </script></body></html>
        """.trimIndent()

        val parsedMaaDmk = com.example.data.remote.LiveGoogleFlightsService.parseGoogleFlightsHtml(
            html = maaToDmkWithDubaiDetourHtml,
            origin = maa,
            dest = dmk,
            departureDate = depDate,
            returnDate = retDate,
            tripType = com.example.data.remote.ServiceTripType.ROUND_TRIP,
            passengers = 1,
            cabin = com.example.data.remote.ServiceCabinClass.ECONOMY,
            currency = com.example.data.remote.CurrencyDescriptor("INR", "₹", 85.5),
            usdRate = 85.5,
            isLiveFx = true,
            distanceKm = 2212,
            isDomestic = false,
            googleUrl = "https://www.google.com/travel/flights?tfs=mock"
        )

        assertNotNull(parsedMaaDmk)
        assertEquals(1, parsedMaaDmk!!.filteredDetourCount)
        assertEquals(1, parsedMaaDmk.offers.size)
        assertEquals("FD", parsedMaaDmk.offers.first().carrierCode)
        assertEquals("Thai AirAsia", parsedMaaDmk.offers.first().airline)

        val lhrToBkkEmiratesHtml = """
            <html><head></head><body><script>
            AF_initDataCallback({key: 'ds:1', hash: '9', data: [
              null,
              null,
              [[
                [[null, ["Emirates"], [
                  [null, null, null, "LHR", null, null, "DXB", null, [14, 15], null, [1, 10], 415, null, null, null, null, null, "Airbus A380", null, null, null, null, ["EK", "2", null, "Emirates"]],
                  [null, null, null, "DXB", null, null, "BKK", null, [3, 30], null, [12, 35], 365, null, null, null, null, null, "Airbus A380", null, null, null, null, ["EK", "376", null, "Emirates"]]
                ], null, null, null, null, null, null, 920, null, null, null, [[140]], null, null, null, null, null, null, null, null, [null, null, 1, 5]],
                [[null, 795]]]
              ]],
              null,
              null,
              [[680], [950]]
            ], sideChannel: {}});
            </script></body></html>
        """.trimIndent()

        val lhrBkkDistance = LiveFlightRadarService.haversineKm(lhr.lat, lhr.lon, bkk.lat, bkk.lon).toInt()
        val parsedLhrBkk = com.example.data.remote.LiveGoogleFlightsService.parseGoogleFlightsHtml(
            html = lhrToBkkEmiratesHtml,
            origin = lhr,
            dest = bkk,
            departureDate = depDate,
            returnDate = retDate,
            tripType = com.example.data.remote.ServiceTripType.ROUND_TRIP,
            passengers = 1,
            cabin = com.example.data.remote.ServiceCabinClass.ECONOMY,
            currency = com.example.data.remote.CurrencyDescriptor("GBP", "£", 0.79),
            usdRate = 0.79,
            isLiveFx = true,
            distanceKm = lhrBkkDistance,
            isDomestic = false,
            googleUrl = "https://www.google.com/travel/flights?tfs=mock"
        )

        assertNotNull(parsedLhrBkk)
        assertEquals(0, parsedLhrBkk!!.filteredDetourCount)
        assertEquals(1, parsedLhrBkk.offers.size)
        assertEquals("EK", parsedLhrBkk.offers.first().carrierCode)
        assertEquals("DXB", parsedLhrBkk.offers.first().transitHubIata)
    }

    @Test
    fun appMode_defaultsToHomeAndResolvesUpgradePhases() {
        assertEquals(com.example.data.model.AppMode.HOME, com.example.data.model.AppMode.fromKey(null))
        assertEquals(com.example.data.model.AppMode.HOME, com.example.data.model.AppMode.fromKey("home"))
        assertEquals(com.example.data.model.AppMode.FLIGHTS, com.example.data.model.AppMode.fromKey("flights"))

        assertEquals(
            com.example.ui.components.UpgradeFlightPhase.TAKEOFF,
            com.example.ui.components.resolveUpgradeFlightPhase(0.15f)
        )
        assertEquals(
            com.example.ui.components.UpgradeFlightPhase.LANDING,
            com.example.ui.components.resolveUpgradeFlightPhase(0.45f)
        )
        assertEquals(
            com.example.ui.components.UpgradeFlightPhase.GATE,
            com.example.ui.components.resolveUpgradeFlightPhase(0.85f)
        )
        assertEquals(
            com.example.ui.components.UpgradeFlightPhase.LANDED,
            com.example.ui.components.resolveUpgradeFlightPhase(1.0f)
        )
    }

}

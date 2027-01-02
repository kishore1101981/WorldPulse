package com.example

import com.example.data.remote.FareDataSource
import com.example.data.remote.LiveFlightRadarService
import com.example.data.remote.LiveGoogleFlightsService
import com.example.data.remote.ServiceCabinClass
import com.example.data.remote.ServiceTripType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LiveGoogleFlightsExtractorTest {

    @Test
    fun `test real fetchRouteQuote for MAA to DEN`() = runTest {
        assumeTrue(
            "Skipping live Google Flights network check on CI runner",
            !System.getenv("CI").equals("true", ignoreCase = true)
        )
        val origin = LiveFlightRadarService.knownAirports.first { it.iata == "MAA" }
        val dest = LiveFlightRadarService.knownAirports.first { it.iata == "DEN" }
        val quote = LiveGoogleFlightsService.fetchRouteQuote(
            origin = origin,
            dest = dest,
            departureDate = LocalDate.of(2027, 5, 13),
            returnDate = LocalDate.of(2027, 5, 24),
            tripType = ServiceTripType.ROUND_TRIP,
            passengers = 1,
            cabin = ServiceCabinClass.ECONOMY,
            forceRefresh = true
        )
        println("=== REAL ROUND TRIP RESULT ===")
        println("dataSource: ${quote.dataSource}")
        println("offers count: ${quote.offers.size}")
        println("lowestPrice: ₹${quote.lowestPriceLocal}")
        println("summary: ${quote.verificationSummary}")
        if (quote.offers.isNotEmpty()) {
            quote.offers.take(4).forEach {
                println("  Offer: ${it.airline} (${it.carrierCode}) ${it.departTime} -> ${it.arriveTime}, stops: ${it.stopSummary}, fare: ₹${it.priceLocal}, transit: ${it.transitLayoverText}")
            }
        }
        assertEquals(FareDataSource.LIVE_GOOGLE_FLIGHTS, quote.dataSource)
        assertTrue("Offers must not be empty", quote.offers.isNotEmpty())
        assertTrue("Lowest price must be positive", quote.lowestPriceLocal > 10000)
    }

    @Test
    fun `parses rendered DOM flight cards for MAA to DEN accurately`() = runTest {
        val origin = LiveFlightRadarService.knownAirports.first { it.iata == "MAA" }
        val dest = LiveFlightRadarService.knownAirports.first { it.iata == "DEN" }

        val domJson = """
            {
              "status": "dom",
              "priceTier": "typical",
              "typicalLow": 135000,
              "typicalHigh": 175000,
              "cards": [
                {
                  "lines": [
                    "3:55 AM – 2:40 PM+1",
                    "Emirates",
                    "24 hr 15 min",
                    "MAA–DEN",
                    "1 stop",
                    "3 hr 15 min DXB",
                    "-8% emissions",
                    "₹1,42,500",
                    "round trip"
                  ],
                  "aria": "From 142500 Indian rupees. 1 stop flight with Emirates. Leaves Chennai at 3:55 AM and arrives at Denver at 2:40 PM+1. Total duration 24 hr 15 min. Layover (3 hr 15 min) in Dubai."
                },
                {
                  "lines": [
                    "1:45 AM – 3:20 PM+1",
                    "Lufthansa, United Airlines",
                    "28 hr 5 min",
                    "MAA–DEN",
                    "1 stop",
                    "4 hr 10 min FRA",
                    "Avg emissions",
                    "₹1,58,200",
                    "round trip"
                  ],
                  "aria": "From 158200 Indian rupees. 1 stop flight with Lufthansa, United Airlines. Leaves Chennai at 1:45 AM and arrives at Denver at 3:20 PM+1. Total duration 28 hr 5 min. Layover (4 hr 10 min) in Frankfurt."
                }
              ]
            }
        """.trimIndent()

        val quote = LiveGoogleFlightsService.parseWebViewExtractedPayload(
            rawJson = domJson,
            origin = origin,
            dest = dest,
            departureDate = LocalDate.of(2027, 5, 13),
            returnDate = LocalDate.of(2027, 5, 24),
            tripType = ServiceTripType.ROUND_TRIP,
            passengers = 1,
            cabin = ServiceCabinClass.ECONOMY,
            googleUrl = "https://www.google.com/travel/flights"
        )

        assertNotNull(quote)
        assertEquals(FareDataSource.LIVE_GOOGLE_FLIGHTS, quote!!.dataSource)
        assertEquals(2, quote.offers.size)
        assertEquals(142500, quote.lowestPriceLocal)
        assertEquals("typical", quote.priceTier)

        val first = quote.offers[0]
        assertEquals("Emirates", first.airline)
        assertEquals("EK", first.carrierCode)
        assertEquals("3:55 AM", first.departTime)
        assertEquals("1 stop", first.stopSummary)
        assertEquals("DXB", first.transitHubIata)
        assertEquals(-8, first.emissionsDeltaPct)
        assertTrue(first.durationMinutes == 24 * 60 + 15)
    }

    @Test
    fun `parses GetShoppingResults wrb_fr chunked multi-stop MAA to DEN payload accurately`() {
        val origin = LiveFlightRadarService.knownAirports.first { it.iata == "MAA" }
        val dest = LiveFlightRadarService.knownAirports.first { it.iata == "DEN" }
        val currency = LiveGoogleFlightsService.currencyForCountry(origin.country)

        val innerDs1 = """
            [
              null,
              null,
              [
                [
                  [
                    [
                      "multi",
                      ["Qatar Airways", "JetBlue"],
                      [
                        [null, null, null, "MAA", "Chennai International Airport", "Hamad International Airport", "DOH", null, [4, 20], null, [6, 5], 255, null, 1, null, null, 1, "Boeing 787", [1], 0, [2027, 5, 13], [2027, 5, 13], ["QR", "529", null, "Qatar Airways"]],
                        [null, null, null, "DOH", "Hamad International Airport", "John F. Kennedy International Airport", "JFK", null, [8, 5], null, [15, 10], 845, null, 1, null, null, 1, "Boeing 777", null, 0, [2027, 5, 13], [2027, 5, 13], ["QR", "701", null, "Qatar Airways"]],
                        [null, null, null, "JFK", "John F. Kennedy International Airport", "Denver International Airport", "DEN", null, [19, 58], null, [22, 46], 288, null, 3, null, null, 1, "Airbus A220", null, 0, [2027, 5, 13], [2027, 5, 13], ["B6", "97", null, "JetBlue"]]
                      ],
                      "MAA", [2027, 5, 13], [4, 20],
                      "DEN", [2027, 5, 13], [22, 46],
                      1796, null, null, 0,
                      [
                        [120, "DOH", "DOH", null, "Hamad International Airport", "Doha"],
                        [288, "JFK", "JFK", null, "John F. Kennedy International Airport", "New York"]
                      ],
                      null, null, null, null, null, 1, null, null,
                      [null, null, 3, 46, null, 1, 1, 1656000, 1136000]
                    ],
                    [null, 142500]
                  ]
                ]
              ],
              null,
              null,
              [2, [null, 142500], [null, 142500], [null, 0], [null, 135000], [null, 185000], 1]
            ]
        """.trimIndent().replace("\n", "").replace(Regex("""\s+"""), " ")

        val escapedInner = org.json.JSONObject.quote(innerDs1)
        val chunkedResponse = ")]}'\n12345\n[[\"wrb.fr\",null,$escapedInner,null,null,null,\"generic\"]]\n25\n[[\"e\",4,null,null,123]]"

        val quote = LiveGoogleFlightsService.parseGetShoppingResultsResponse(
            responseText = chunkedResponse,
            origin = origin,
            dest = dest,
            departureDate = LocalDate.of(2027, 5, 13),
            returnDate = LocalDate.of(2027, 5, 24),
            tripType = ServiceTripType.ROUND_TRIP,
            passengers = 1,
            cabin = ServiceCabinClass.ECONOMY,
            currency = currency,
            usdRate = 85.5,
            isLiveFx = true,
            distanceKm = 14117,
            isDomestic = false,
            googleUrl = "https://www.google.com/travel/flights"
        )

        assertNotNull(quote)
        assertEquals(FareDataSource.LIVE_GOOGLE_FLIGHTS, quote!!.dataSource)
        assertEquals(142500, quote.lowestPriceLocal)
        assertEquals(135000, quote.typicalLowLocal)
        assertEquals(185000, quote.typicalHighLocal)
        assertEquals("low", quote.priceTier)
        assertEquals(1, quote.offers.size)

        val offer = quote.offers.first()
        assertEquals("QR", offer.carrierCode)
        assertEquals("2 stops", offer.stopSummary)
        assertEquals(3, offer.legs.size)
        assertEquals("4:20 AM", offer.departTime)
        assertEquals("10:46 PM", offer.arriveTime)
        assertEquals(46, offer.emissionsDeltaPct)
        assertTrue(offer.transitLayoverText.orEmpty().contains("DOH"))
        assertTrue(offer.transitLayoverText.orEmpty().contains("JFK"))
    }
}

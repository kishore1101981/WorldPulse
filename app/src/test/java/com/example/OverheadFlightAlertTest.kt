package com.example

import com.example.data.remote.FlightRoute
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightStatus
import com.example.update.OverheadFlightAlertManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OverheadFlightAlertTest {

    private fun sampleFlight(
        hex: String,
        callsign: String = "AIC101",
        iata: String = "AI101",
        lat: Double = 13.00,
        lon: Double = 80.18,
        altitudeFeet: Int? = 32_000,
        status: LiveFlightStatus = LiveFlightStatus.IN_AIR,
        distanceKm: Int = 5,
        route: FlightRoute? = null
    ) = LiveAircraftFlight(
        hex = hex,
        callsign = callsign,
        iataCode = iata,
        airline = "Air India",
        aircraftType = "Boeing 777-300ER",
        registration = "VT-ALN",
        altitudeFeet = altitudeFeet,
        groundSpeedKmh = 860,
        headingDeg = 315,
        verticalRateFpm = 0,
        distanceKm = distanceKm,
        latitude = lat,
        longitude = lon,
        status = status,
        phaseDetail = "Cruising",
        isCargo = false,
        squawk = "2341",
        route = route
    )

    @Test
    fun selectsClosestAirborneOverheadFlightWithinRadius() {
        val userLat = 12.9941
        val userLon = 80.1709
        val now = 1_000_000_000L

        val far = sampleFlight(hex = "AAA111", lat = 13.50, lon = 80.50) // ~66 km away
        val mid = sampleFlight(hex = "BBB222", lat = 13.08, lon = 80.22) // ~11 km away
        val near = sampleFlight(hex = "CCC333", lat = 13.01, lon = 80.18) // ~2 km away
        val grounded = sampleFlight(hex = "DDD444", lat = 12.995, lon = 80.171, altitudeFeet = 100)
        val arrived = sampleFlight(hex = "EEE555", lat = 12.995, lon = 80.171, status = LiveFlightStatus.ARRIVED)

        val candidates = OverheadFlightAlertManager.selectNewOverheadFlights(
            flights = listOf(far, mid, grounded, arrived, near),
            userLat = userLat,
            userLon = userLon,
            radiusKm = 25,
            notifiedAtByHex = emptyMap(),
            nowMs = now
        )

        assertEquals(listOf("CCC333", "BBB222"), candidates.map { it.flight.hex })
        assertTrue(candidates[0].distanceKm < candidates[1].distanceKm)
    }

    @Test
    fun respectsCooldownAndAllowsRealertAfterExpiry() {
        val userLat = 12.9941
        val userLon = 80.1709
        val now = 10_000_000L
        val cooldown = OverheadFlightAlertManager.COOLDOWN_MS

        val flight = sampleFlight(hex = "ABC123", lat = 13.00, lon = 80.18)

        val suppressed = OverheadFlightAlertManager.selectNewOverheadFlights(
            flights = listOf(flight),
            userLat = userLat,
            userLon = userLon,
            radiusKm = 25,
            notifiedAtByHex = mapOf("ABC123" to (now - cooldown + 1_000L)),
            nowMs = now
        )
        assertTrue(suppressed.isEmpty())

        val expired = OverheadFlightAlertManager.selectNewOverheadFlights(
            flights = listOf(flight),
            userLat = userLat,
            userLon = userLon,
            radiusKm = 25,
            notifiedAtByHex = mapOf("ABC123" to (now - cooldown - 1_000L)),
            nowMs = now
        )
        assertEquals(1, expired.size)
        assertEquals("ABC123", expired.first().flight.hex)
    }

    @Test
    fun capsNotificationsPerCheck() {
        val userLat = 12.9941
        val userLon = 80.1709
        val flights = (1..5).map { idx ->
            sampleFlight(hex = "HEX00$idx", lat = 12.995 + idx * 0.005, lon = 80.171)
        }
        val selected = OverheadFlightAlertManager.selectNewOverheadFlights(
            flights = flights,
            userLat = userLat,
            userLon = userLon,
            radiusKm = 25,
            notifiedAtByHex = emptyMap(),
            nowMs = 1_000_000L,
            maxAlerts = 2
        )
        assertEquals(2, selected.size)
    }

    @Test
    fun formatsRichFlightNotificationWithRouteAndTelemetry() {
        val route = FlightRoute(
            originIata = "DEL",
            originCity = "Delhi",
            originName = "Indira Gandhi Intl",
            destinationIata = "JFK",
            destinationCity = "New York",
            destinationName = "John F Kennedy Intl",
            officialAirline = "Air India"
        )
        val flight = sampleFlight(hex = "A1B2C3", route = route)
        val (title, body) = OverheadFlightAlertManager.formatFlightNotificationContent(flight, 3.4)

        assertTrue(title.contains("AI101"))
        assertTrue(title.contains("3.4 km"))
        assertTrue(body.contains("DEL → JFK"))
        assertTrue(body.contains("Delhi → New York"))
        assertTrue(body.contains("32,000 ft"))
        assertTrue(body.contains("860 km/h"))
        assertTrue(body.contains("315° NW"))
        assertTrue(body.contains("Boeing 777-300ER"))
    }
}

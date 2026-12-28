package com.example.ui.screens

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.AirportMeta
import com.example.data.remote.LiveFlightRadarService
import kotlin.math.ln

internal data class MapCityLabelSeed(
    val name: String,
    val lat: Double,
    val lon: Double,
    val tier: Int // 1 = global mega-city, 2 = major metro/capital, 3 = regional/10km metro city
)

/**
 * Density-aware Slippy tile zoom shift so baked raster labels remain readable
 * at high screen densities (2.6x–3.5x) without breaking Web Mercator alignment.
 */
internal fun computeDensityTileZoomShift(screenDensity: Float): Float {
    val effectiveScale = (screenDensity * 0.78f).coerceIn(1.45f, 2.35f)
    return (ln(effectiveScale.toDouble()) / ln(2.0)).toFloat()
}

internal fun computeReadableScaleBarKm(rawKm: Double): Int = when {
    rawKm >= 1200 -> 1000
    rawKm >= 600 -> 500
    rawKm >= 300 -> 250
    rawKm >= 150 -> 100
    rawKm >= 70 -> 50
    rawKm >= 32 -> 25
    rawKm >= 14 -> 10
    rawKm >= 6.5 -> 5
    rawKm >= 3.0 -> 2
    else -> 1
}

internal object WorldCityLabelDirectory {
    private val curatedCities: List<MapCityLabelSeed> = listOf(
        // Tier 1: Global Mega-Cities & Aviation Capitals
        MapCityLabelSeed("London", 51.5074, -0.1278, 1),
        MapCityLabelSeed("New York", 40.7128, -74.0060, 1),
        MapCityLabelSeed("Tokyo", 35.6762, 139.6503, 1),
        MapCityLabelSeed("Paris", 48.8566, 2.3522, 1),
        MapCityLabelSeed("Singapore", 1.3521, 103.8198, 1),
        MapCityLabelSeed("Dubai", 25.2048, 55.2708, 1),
        MapCityLabelSeed("Los Angeles", 34.0522, -118.2437, 1),
        MapCityLabelSeed("San Francisco", 37.7749, -122.4194, 1),
        MapCityLabelSeed("Chicago", 41.8781, -87.6298, 1),
        MapCityLabelSeed("Mumbai", 19.0760, 72.8777, 1),
        MapCityLabelSeed("New Delhi", 28.6139, 77.2090, 1),
        MapCityLabelSeed("Bengaluru", 12.9716, 77.5946, 1),
        MapCityLabelSeed("Chennai", 13.0827, 80.2707, 1),
        MapCityLabelSeed("Hong Kong", 22.3193, 114.1694, 1),
        MapCityLabelSeed("Seoul", 37.5665, 126.9780, 1),
        MapCityLabelSeed("Sydney", -33.8688, 151.2093, 1),
        MapCityLabelSeed("Toronto", 43.6532, -79.3832, 1),
        MapCityLabelSeed("Frankfurt", 50.1109, 8.6821, 1),
        MapCityLabelSeed("Istanbul", 41.0082, 28.9784, 1),
        MapCityLabelSeed("Bangkok", 13.7563, 100.5018, 1),
        MapCityLabelSeed("Beijing", 39.9042, 116.4074, 1),
        MapCityLabelSeed("Shanghai", 31.2304, 121.4737, 1),
        MapCityLabelSeed("São Paulo", -23.5505, -46.6333, 1),
        MapCityLabelSeed("Mexico City", 19.4326, -99.1332, 1),
        MapCityLabelSeed("Cairo", 30.0444, 31.2357, 1),

        // Tier 2: Major Metros & Capitals
        MapCityLabelSeed("Doha", 25.2854, 51.5310, 2),
        MapCityLabelSeed("Abu Dhabi", 24.4539, 54.3773, 2),
        MapCityLabelSeed("Riyadh", 24.7136, 46.6753, 2),
        MapCityLabelSeed("Muscat", 23.5880, 58.3829, 2),
        MapCityLabelSeed("Kuwait City", 29.3759, 47.9774, 2),
        MapCityLabelSeed("Bahrain", 26.2285, 50.5860, 2),
        MapCityLabelSeed("Amman", 31.9454, 35.9284, 2),
        MapCityLabelSeed("Tel Aviv", 32.0853, 34.7818, 2),
        MapCityLabelSeed("Hyderabad", 17.3850, 78.4867, 2),
        MapCityLabelSeed("Kolkata", 22.5726, 88.3639, 2),
        MapCityLabelSeed("Pune", 18.5204, 73.8567, 2),
        MapCityLabelSeed("Ahmedabad", 23.0225, 72.5714, 2),
        MapCityLabelSeed("Kochi", 9.9312, 76.2673, 2),
        MapCityLabelSeed("Coimbatore", 11.0168, 76.9558, 2),
        MapCityLabelSeed("Madurai", 9.9252, 78.1198, 2),
        MapCityLabelSeed("Tiruchirappalli", 10.7905, 78.7047, 2),
        MapCityLabelSeed("Thiruvananthapuram", 8.5241, 76.9366, 2),
        MapCityLabelSeed("Visakhapatnam", 17.6868, 83.2185, 2),
        MapCityLabelSeed("Jaipur", 26.9124, 75.7873, 2),
        MapCityLabelSeed("Lucknow", 26.8467, 80.9462, 2),
        MapCityLabelSeed("Chandigarh", 30.7333, 76.7794, 2),
        MapCityLabelSeed("Colombo", 6.9271, 79.8612, 2),
        MapCityLabelSeed("Malé", 4.1755, 73.5093, 2),
        MapCityLabelSeed("Kuala Lumpur", 3.1390, 101.6869, 2),
        MapCityLabelSeed("Jakarta", -6.2088, 106.8456, 2),
        MapCityLabelSeed("Manila", 14.5995, 120.9842, 2),
        MapCityLabelSeed("Ho Chi Minh City", 10.8231, 106.6297, 2),
        MapCityLabelSeed("Hanoi", 21.0278, 105.8342, 2),
        MapCityLabelSeed("Phuket", 7.8804, 98.3923, 2),
        MapCityLabelSeed("Taipei", 25.0330, 121.5654, 2),
        MapCityLabelSeed("Osaka", 34.6937, 135.5023, 2),
        MapCityLabelSeed("Nagoya", 35.1815, 136.9066, 2),
        MapCityLabelSeed("Sapporo", 43.0618, 141.3545, 2),
        MapCityLabelSeed("Melbourne", -37.8136, 144.9631, 2),
        MapCityLabelSeed("Brisbane", -27.4698, 153.0251, 2),
        MapCityLabelSeed("Perth", -31.9505, 115.8605, 2),
        MapCityLabelSeed("Auckland", -36.8485, 174.7633, 2),
        MapCityLabelSeed("Amsterdam", 52.3676, 4.9041, 2),
        MapCityLabelSeed("Brussels", 50.8503, 4.3517, 2),
        MapCityLabelSeed("Munich", 48.1351, 11.5820, 2),
        MapCityLabelSeed("Berlin", 52.5200, 13.4050, 2),
        MapCityLabelSeed("Zurich", 47.3769, 8.5417, 2),
        MapCityLabelSeed("Geneva", 46.2044, 6.1432, 2),
        MapCityLabelSeed("Vienna", 48.2082, 16.3738, 2),
        MapCityLabelSeed("Milan", 45.4642, 9.1900, 2),
        MapCityLabelSeed("Rome", 41.9028, 12.4964, 2),
        MapCityLabelSeed("Madrid", 40.4168, -3.7038, 2),
        MapCityLabelSeed("Barcelona", 41.3874, 2.1686, 2),
        MapCityLabelSeed("Lisbon", 38.7223, -9.1393, 2),
        MapCityLabelSeed("Dublin", 53.3498, -6.2603, 2),
        MapCityLabelSeed("Manchester", 53.4808, -2.2426, 2),
        MapCityLabelSeed("Edinburgh", 55.9533, -3.1883, 2),
        MapCityLabelSeed("Copenhagen", 55.6761, 12.5683, 2),
        MapCityLabelSeed("Stockholm", 59.3293, 18.0686, 2),
        MapCityLabelSeed("Oslo", 59.9139, 10.7522, 2),
        MapCityLabelSeed("Helsinki", 60.1699, 24.9384, 2),
        MapCityLabelSeed("Athens", 37.9838, 23.7275, 2),
        MapCityLabelSeed("Warsaw", 52.2297, 21.0122, 2),
        MapCityLabelSeed("Prague", 50.0755, 14.4378, 2),
        MapCityLabelSeed("Seattle", 47.6062, -122.3321, 2),
        MapCityLabelSeed("Denver", 39.7392, -104.9903, 2),
        MapCityLabelSeed("Dallas", 32.7767, -96.7970, 2),
        MapCityLabelSeed("Houston", 29.7604, -95.3698, 2),
        MapCityLabelSeed("Atlanta", 33.7490, -84.3880, 2),
        MapCityLabelSeed("Miami", 25.7617, -80.1918, 2),
        MapCityLabelSeed("Boston", 42.3601, -71.0589, 2),
        MapCityLabelSeed("Washington, D.C.", 38.9072, -77.0369, 2),
        MapCityLabelSeed("Philadelphia", 39.9526, -75.1652, 2),
        MapCityLabelSeed("Phoenix", 33.4484, -112.0740, 2),
        MapCityLabelSeed("Las Vegas", 36.1699, -115.1398, 2),
        MapCityLabelSeed("Vancouver", 49.2827, -123.1207, 2),
        MapCityLabelSeed("Montreal", 45.5017, -73.5673, 2),
        MapCityLabelSeed("Calgary", 51.0447, -114.0719, 2),
        MapCityLabelSeed("Honolulu", 21.3069, -157.8583, 2),
        MapCityLabelSeed("Anchorage", 61.2181, -149.9003, 2),
        MapCityLabelSeed("Bogotá", 4.7110, -74.0721, 2),
        MapCityLabelSeed("Lima", -12.0464, -77.0428, 2),
        MapCityLabelSeed("Santiago", -33.4489, -70.6693, 2),
        MapCityLabelSeed("Buenos Aires", -34.6037, -58.3816, 2),
        MapCityLabelSeed("Rio de Janeiro", -22.9068, -43.1729, 2),
        MapCityLabelSeed("Johannesburg", -26.2041, 28.0473, 2),
        MapCityLabelSeed("Cape Town", -33.9249, 18.4241, 2),
        MapCityLabelSeed("Nairobi", -1.2921, 36.8219, 2),
        MapCityLabelSeed("Addis Ababa", 9.0320, 38.7469, 2),
        MapCityLabelSeed("Casablanca", 33.5731, -7.5898, 2),
        MapCityLabelSeed("Lagos", 6.5244, 3.3792, 2),

        // Tier 3: Regional Cities, Satellites & Metro Districts visible at 5–50 km scale
        // Chennai / Tamil Nadu Corridor
        MapCityLabelSeed("Tambaram", 12.9249, 80.1000, 3),
        MapCityLabelSeed("Avadi", 13.1067, 80.0970, 3),
        MapCityLabelSeed("Ambattur", 13.1143, 80.1548, 3),
        MapCityLabelSeed("Velachery", 12.9815, 80.2180, 3),
        MapCityLabelSeed("Sholinganallur", 12.9010, 80.2279, 3),
        MapCityLabelSeed("Sriperumbudur", 12.9675, 79.9419, 3),
        MapCityLabelSeed("Chengalpattu", 12.6819, 79.9888, 3),
        MapCityLabelSeed("Mahabalipuram", 12.6208, 80.1945, 3),
        MapCityLabelSeed("Kanchipuram", 12.8342, 79.7036, 3),
        MapCityLabelSeed("Tiruvallur", 13.1438, 79.9089, 3),
        MapCityLabelSeed("Ennore", 13.2146, 80.3203, 3),
        MapCityLabelSeed("Puducherry", 11.9416, 79.8083, 3),
        MapCityLabelSeed("Vellore", 12.9165, 79.1325, 3),
        MapCityLabelSeed("Tirupati", 13.6288, 79.4192, 3),
        MapCityLabelSeed("Nellore", 14.4426, 79.9865, 3),
        MapCityLabelSeed("Salem", 11.6643, 78.1460, 3),
        // Bengaluru / Karnataka
        MapCityLabelSeed("Yelahanka", 13.1007, 77.5963, 3),
        MapCityLabelSeed("Whitefield", 12.9698, 77.7500, 3),
        MapCityLabelSeed("Electronic City", 12.8452, 77.6602, 3),
        MapCityLabelSeed("Devanahalli", 13.2466, 77.7124, 3),
        MapCityLabelSeed("Hosur", 12.7409, 77.8253, 3),
        MapCityLabelSeed("Tumakuru", 13.3379, 77.1173, 3),
        MapCityLabelSeed("Mysuru", 12.2958, 76.6394, 3),
        MapCityLabelSeed("Kolar", 13.1362, 78.1291, 3),
        // Mumbai / Pune
        MapCityLabelSeed("Thane", 19.2183, 72.9781, 3),
        MapCityLabelSeed("Navi Mumbai", 19.0330, 73.0297, 3),
        MapCityLabelSeed("Kalyan", 19.2403, 73.1305, 3),
        MapCityLabelSeed("Panvel", 18.9894, 73.1175, 3),
        MapCityLabelSeed("Vasai-Virar", 19.3919, 72.8397, 3),
        MapCityLabelSeed("Lonavala", 18.7557, 73.4091, 3),
        // Delhi NCR
        MapCityLabelSeed("Gurugram", 28.4595, 77.0266, 3),
        MapCityLabelSeed("Noida", 28.5355, 77.3910, 3),
        MapCityLabelSeed("Faridabad", 28.4089, 77.3178, 3),
        MapCityLabelSeed("Ghaziabad", 28.6692, 77.4538, 3),
        MapCityLabelSeed("Greater Noida", 28.4744, 77.5040, 3),
        // Bay Area & California
        MapCityLabelSeed("San Jose", 37.3382, -121.8863, 3),
        MapCityLabelSeed("Oakland", 37.8044, -122.2712, 3),
        MapCityLabelSeed("Palo Alto", 37.4419, -122.1430, 3),
        MapCityLabelSeed("Mountain View", 37.3861, -122.0839, 3),
        MapCityLabelSeed("San Mateo", 37.5630, -122.3255, 3),
        MapCityLabelSeed("Fremont", 37.5485, -121.9886, 3),
        MapCityLabelSeed("Santa Rosa", 38.4404, -122.7141, 3),
        MapCityLabelSeed("Sacramento", 38.5816, -121.4944, 3),
        MapCityLabelSeed("Burbank", 34.1808, -118.3090, 3),
        MapCityLabelSeed("Santa Monica", 34.0195, -118.4912, 3),
        MapCityLabelSeed("Long Beach", 33.7701, -118.1937, 3),
        MapCityLabelSeed("Anaheim", 33.8366, -117.9143, 3),
        MapCityLabelSeed("San Diego", 32.7157, -117.1611, 3),
        // NYC Metro
        MapCityLabelSeed("Brooklyn", 40.6782, -73.9442, 3),
        MapCityLabelSeed("Queens", 40.7282, -73.7949, 3),
        MapCityLabelSeed("Newark", 40.7357, -74.1724, 3),
        MapCityLabelSeed("Jersey City", 40.7178, -74.0431, 3),
        MapCityLabelSeed("White Plains", 41.0340, -73.7629, 3),
        MapCityLabelSeed("Stamford", 41.0534, -73.5387, 3),
        // London Metro
        MapCityLabelSeed("Croydon", 51.3762, -0.0982, 3),
        MapCityLabelSeed("Watford", 51.6565, -0.3903, 3),
        MapCityLabelSeed("Windsor", 51.4816, -0.6044, 3),
        MapCityLabelSeed("Reading", 51.4543, -0.9781, 3),
        MapCityLabelSeed("Oxford", 51.7520, -1.2577, 3),
        MapCityLabelSeed("Cambridge", 52.2053, 0.1218, 3),
        MapCityLabelSeed("Brighton", 50.8225, -0.1372, 3),
        MapCityLabelSeed("Crawley", 51.1091, -0.1872, 3),
        // Singapore / Malaysia / Tokyo / Dubai Metros
        MapCityLabelSeed("Jurong", 1.3329, 103.7436, 3),
        MapCityLabelSeed("Changi", 1.3644, 103.9915, 3),
        MapCityLabelSeed("Woodlands", 1.4382, 103.7890, 3),
        MapCityLabelSeed("Johor Bahru", 1.4927, 103.7414, 3),
        MapCityLabelSeed("Batam", 1.0456, 104.0305, 3),
        MapCityLabelSeed("Yokohama", 35.4437, 139.6380, 3),
        MapCityLabelSeed("Kawasaki", 35.5308, 139.7036, 3),
        MapCityLabelSeed("Chiba", 35.6074, 140.1065, 3),
        MapCityLabelSeed("Narita", 35.7767, 140.3189, 3),
        MapCityLabelSeed("Saitama", 35.8617, 139.6455, 3),
        MapCityLabelSeed("Sharjah", 25.3463, 55.4209, 3),
        MapCityLabelSeed("Ajman", 25.4052, 55.5136, 3),
        MapCityLabelSeed("Jebel Ali", 24.9857, 55.0273, 3)
    )

    fun allCities(extraAirport: AirportMeta? = null): List<MapCityLabelSeed> {
        val seen = HashSet<String>(240)
        val combined = ArrayList<MapCityLabelSeed>(240)
        if (extraAirport != null && seen.add(extraAirport.city.lowercase())) {
            combined.add(MapCityLabelSeed(extraAirport.city, extraAirport.lat, extraAirport.lon, tier = 1))
        }
        curatedCities.forEach { c ->
            if (seen.add(c.name.lowercase())) {
                combined.add(c)
            }
        }
        LiveFlightRadarService.knownAirports.forEach { ap ->
            if (seen.add(ap.city.lowercase())) {
                combined.add(MapCityLabelSeed(ap.city, ap.lat, ap.lon, tier = 2))
            }
        }
        return combined
    }
}

/**
 * Renders sharp, high-contrast vector city labels with automatic collision avoidance
 * and zoom-adaptive typography so city names stay crisp and legible at all scales
 * (especially 5–25 km zoomed views).
 */
internal fun DrawScope.drawCrispCityLabels(
    textMeasurer: TextMeasurer,
    cities: List<MapCityLabelSeed>,
    zoomFloat: Float,
    project: (Double, Double) -> Offset,
    avoidZones: List<Rect> = emptyList()
) {
    val maxTier = when {
        zoomFloat >= 8.2f -> 3
        zoomFloat >= 4.4f -> 2
        else -> 1
    }
    val placedBoxes = ArrayList<Rect>(avoidZones.size + 32)
    placedBoxes.addAll(avoidZones)

    val marginPx = 6.dp.toPx()
    val minGapPx = 8.dp.toPx()

    // Scale label font cleanly upward as the user zooms into 10 km / 25 km scale
    val zoomBoostSp = when {
        zoomFloat >= 11.5f -> 3.0f
        zoomFloat >= 9.5f -> 2.2f
        zoomFloat >= 7.0f -> 1.2f
        else -> 0f
    }

    for (city in cities) {
        if (city.tier > maxTier) continue
        val pt = project(city.lat, city.lon)
        if (pt.x < -30f || pt.x > size.width + 30f || pt.y < -20f || pt.y > size.height + 20f) continue

        val baseSp = when (city.tier) {
            1 -> 12.2f
            2 -> 11.2f
            else -> 10.6f
        }
        val fontSize = (baseSp + zoomBoostSp).sp
        val measured = textMeasurer.measure(
            text = city.name,
            style = TextStyle(
                color = if (city.tier == 1) Color(0xFFF8FAFC) else Color(0xFFE2E8F0),
                fontSize = fontSize,
                fontWeight = if (city.tier == 1) FontWeight.ExtraBold else FontWeight.Bold,
                letterSpacing = 0.25.sp
            )
        )

        val padX = 5.5.dp.toPx()
        val padY = 2.2.dp.toPx()
        val boxW = measured.size.width + padX * 2f
        val boxH = measured.size.height + padY * 2f
        val lx = pt.x - boxW / 2f
        val ly = pt.y + 5.5.dp.toPx()

        if (lx < marginPx || lx + boxW > size.width - marginPx ||
            ly < marginPx || ly + boxH > size.height - marginPx
        ) {
            continue
        }

        val candidate = Rect(
            left = lx - minGapPx,
            top = ly - minGapPx,
            right = lx + boxW + minGapPx,
            bottom = ly + boxH + minGapPx
        )
        if (placedBoxes.any { it.overlaps(candidate) }) {
            continue
        }
        placedBoxes.add(candidate)

        // City dot beacon
        drawCircle(
            color = Color(0xFF05070D),
            radius = (if (city.tier == 1) 4.0f else 3.2f).dp.toPx(),
            center = pt
        )
        drawCircle(
            color = if (city.tier == 1) Color(0xFF38BDF8) else Color(0xFF94A3B8),
            radius = (if (city.tier == 1) 2.5f else 2.0f).dp.toPx(),
            center = pt
        )

        // Crisp high-contrast label pill
        drawRoundRect(
            color = Color(0xFF060912).copy(alpha = 0.84f),
            topLeft = Offset(lx, ly),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        )
        drawRoundRect(
            color = if (city.tier == 1) Color(0xFF38BDF8).copy(alpha = 0.32f) else Color.White.copy(alpha = 0.16f),
            topLeft = Offset(lx, ly),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.75.dp.toPx())
        )
        drawText(
            textLayoutResult = measured,
            topLeft = Offset(lx + padX, ly + padY)
        )
    }
}

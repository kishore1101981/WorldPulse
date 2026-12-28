package com.example.ui.components

import androidx.compose.ui.graphics.Color
import com.example.BuildConfig

/**
 * Structured changelog entry for every WorldPulse version showcased in the
 * Version Evolution flashcard Easter egg.
 */
data class VersionEvolutionEntry(
    val version: String,
    val uniqueName: String,
    val releaseDate: String,
    val flashHighlights: List<String>,
    val tagline: String,
    val newFeatures: List<String>,
    val improvements: List<String>,
    val fixes: List<String>,
    val accentColor: Color
)

/**
 * Compatibility data class consumed by unit tests and legacy references.
 */
data class AppEvolutionMilestone(
    val shortVersion: String,
    val releaseDate: String,
    val title: String,
    val eraTag: String,
    val summary: String,
    val highlights: List<String>,
    val developerNote: String,
    val thenVsNowBadge: String
)

object AppEvolutionTimeline {
    val entries: List<VersionEvolutionEntry> by lazy {
        listOf(
            VersionEvolutionEntry(
                version = "v1.0",
                uniqueName = "First Light",
                releaseDate = "Jan 2026",
                flashHighlights = listOf(
                    "Offline FX currency converter",
                    "Local Pocket expense log",
                    "Zero-ads Material 3 UI"
                ),
                tagline = "The offline-first currency converter origin",
                newFeatures = listOf("Two-card FX converter", "Local SQLite Pocket log", "Offline DataStore cache"),
                improvements = listOf("Zero-ads Material 3 UI", "Fast cold launch"),
                fixes = listOf("Instant recalculation while typing"),
                accentColor = Color(0xFF60A5FA)
            ),
            VersionEvolutionEntry(
                version = "v1.1",
                uniqueName = "Shared Pocket",
                releaseDate = "Jan 2026",
                flashHighlights = listOf(
                    "Group expense split codes",
                    "Smart settlement optimizer",
                    "Recent conversion history"
                ),
                tagline = "Group trip expense splitting & quick history",
                newFeatures = listOf("Group sharing codes", "Settlement optimizer", "Conversion history"),
                improvements = listOf("Clear currency symbols in splits"),
                fixes = listOf("Fixed odd-amount split rounding"),
                accentColor = Color(0xFF3B82F6)
            ),
            VersionEvolutionEntry(
                version = "v2.0",
                uniqueName = "Glass Horizon",
                releaseDate = "Feb 2026",
                flashHighlights = listOf(
                    "Reborn as WorldPulse",
                    "14 frosted glass themes",
                    "GPS Time, Translate & Radar"
                ),
                tagline = "Reborn as WorldPulse — the global travel suite",
                newFeatures = listOf("14 Liquid Glass themes", "GPS World Time", "Voice Translate & Flight Radar"),
                improvements = listOf("GPU gradient glass surfaces"),
                fixes = listOf("Fixed border timezone refreshes"),
                accentColor = Color(0xFF38BDF8)
            ),
            VersionEvolutionEntry(
                version = "v3.0",
                uniqueName = "Skyline Hub",
                releaseDate = "Feb 2026",
                flashHighlights = listOf(
                    "Hotel, cab & food bookings",
                    "Hero jet launch animation",
                    "Auto GitHub update checks"
                ),
                tagline = "Location-aware bookings, jet splash & auto-updates",
                newFeatures = listOf("Location-aware bookings", "UTC grouping & lounge guides", "Hero jet splash"),
                improvements = listOf("One-tap APK sharing"),
                fixes = listOf("Fixed jet orientation on rotate"),
                accentColor = Color(0xFFF59E0B)
            ),
            VersionEvolutionEntry(
                version = "v3.2",
                uniqueName = "Wavy Velocity",
                releaseDate = "Mar 2026",
                flashHighlights = listOf(
                    "Wavy sinusoidal updater UI",
                    "Int'l & Domestic flight tabs",
                    "Compact 10–15 MB APK"
                ),
                tagline = "Theme-adaptive updater & smarter flight tabs",
                newFeatures = listOf("Wavy update progress screen", "Int'l & Domestic flight tabs"),
                improvements = listOf("Lighter 10–15 MB APK", "Smart voice auto-translate"),
                fixes = listOf("Stopped lingering mic sessions"),
                accentColor = Color(0xFFFB923C)
            ),
            VersionEvolutionEntry(
                version = "v3.3",
                uniqueName = "Global Fare Deck",
                releaseDate = "Mar 2026",
                flashHighlights = listOf(
                    "Cabin fare route search",
                    "55 currencies & markup tool",
                    "Home-screen live widgets"
                ),
                tagline = "55 currencies, cabin fare estimates & home widgets",
                newFeatures = listOf("Route & cabin class search", "55 currencies & markup estimator", "Home widgets"),
                improvements = listOf("Seasonal animated title emblem"),
                fixes = listOf("Instant vector currency flags"),
                accentColor = Color(0xFF2DD4BF)
            ),
            VersionEvolutionEntry(
                version = "v3.4",
                uniqueName = "Clean Dock",
                releaseDate = "Mar 2026",
                flashHighlights = listOf(
                    "Clean 4-tab bottom dock",
                    "Top-right Settings access",
                    "Dedicated Settings Back button"
                ),
                tagline = "Streamlined 4-tab bottom dock & top Settings flow",
                newFeatures = listOf("Dedicated Settings Back button", "Top-bar Settings toggle"),
                improvements = listOf("More reading space on phones"),
                fixes = listOf("Fixed Settings back-stack return"),
                accentColor = Color(0xFF818CF8)
            ),
            VersionEvolutionEntry(
                version = "v3.5",
                uniqueName = "Arcs & Open Map",
                releaseDate = "Apr 2026",
                flashHighlights = listOf(
                    "Live Map tab & layers",
                    "Parabolic flight route arcs",
                    "14-day dotted fare chart"
                ),
                tagline = "Parabolic route arcs, 14-day forecast & Live Map tab",
                newFeatures = listOf("Live Map tab", "FROM/TO stacked route arc", "14-day forecast chart"),
                improvements = listOf("Right-slide popup transitions"),
                fixes = listOf("Fixed dateline arc wrapping"),
                accentColor = Color(0xFF10B981)
            ),
            VersionEvolutionEntry(
                version = "v3.6",
                uniqueName = "Spring Physics",
                releaseDate = "Apr 2026",
                flashHighlights = listOf(
                    "Bouncy spring card morphs",
                    "Curved Bézier card connectors",
                    "Tactile haptic feedback cues"
                ),
                tagline = "Organic spring morphs, Bézier links & haptics",
                newFeatures = listOf("Bézier node connectors", "Tactile haptic cues"),
                improvements = listOf("Smooth spring size morphing"),
                fixes = listOf("Eliminated mid-expand clipping"),
                accentColor = Color(0xFF34D399)
            ),
            VersionEvolutionEntry(
                version = "v3.7",
                uniqueName = "Wide Horizons",
                releaseDate = "May 2026",
                flashHighlights = listOf(
                    "Full landscape mode fit",
                    "Global airport search sheet",
                    "Side-by-side split layouts"
                ),
                tagline = "Landscape mastery & global airport directory",
                newFeatures = listOf("Landscape cutout layout", "Inbuilt flight results sheet"),
                improvements = listOf("Faster global airport search"),
                fixes = listOf("Fixed notch overlap in landscape"),
                accentColor = Color(0xFF06B6D4)
            ),
            VersionEvolutionEntry(
                version = "v3.8",
                uniqueName = "Radar Pulse",
                releaseDate = "May 2026",
                flashHighlights = listOf(
                    "Rotating flight radar sweep",
                    "Auto-collapsing accordions",
                    "Bento fare comparison cards"
                ),
                tagline = "Animated radar sweep & bento fare architecture",
                newFeatures = listOf("Rotating radar sweep", "Single-open accordions", "Bento fare cards"),
                improvements = listOf("Auto-resizing cabin labels"),
                fixes = listOf("Smoothed radar sweep speed"),
                accentColor = Color(0xFFF43F5E)
            ),
            VersionEvolutionEntry(
                version = "v3.9",
                uniqueName = "Ticker & Glow",
                releaseDate = "Jun 2026",
                flashHighlights = listOf(
                    "Brand motto ticker header",
                    "Glowing Settings back pill",
                    "Faster jet splash launch"
                ),
                tagline = "Ambient navigation glow & brisk launch splash",
                newFeatures = listOf("Scrolling motto ticker", "Glowing back button"),
                improvements = listOf("Quicker launch splash"),
                fixes = listOf("Fixed ticker stutter on FX sync"),
                accentColor = Color(0xFFE879F9)
            ),
            VersionEvolutionEntry(
                version = "v3.11.0",
                uniqueName = "Luminous Matrix",
                releaseDate = "Jul 2026",
                flashHighlights = listOf(
                    "Dot-matrix route radar",
                    "Random Theme preview picker",
                    "Expanded display luminance"
                ),
                tagline = "Dot-matrix route radar, Random Theme & global reach",
                newFeatures = listOf("Dot-matrix radar", "Random Theme picker", "Display luminance modes"),
                improvements = listOf("Added Antarctica & Greenland"),
                fixes = listOf("Normalized map dot weights"),
                accentColor = Color(0xFFA855F7)
            ),
            VersionEvolutionEntry(
                version = "v3.12.0",
                uniqueName = "Obsidian Radar",
                releaseDate = "Aug 2026",
                flashHighlights = listOf(
                    "Dark radar & 1s aircraft ticks",
                    "Scroll crash bug fixed",
                    "Compact 5+ clock banner"
                ),
                tagline = "Dark live radar, crash fix & calibrated fares",
                newFeatures = listOf("Dark live radar", "1-second live aircraft vectors"),
                improvements = listOf("Calibrated flight fare tiers", "Compact World Time banner"),
                fixes = listOf("Fixed fast downward scroll crash"),
                accentColor = Color(0xFF94A3B8)
            ),
            VersionEvolutionEntry(
                version = "v3.12.1",
                uniqueName = "Chromatic Radar",
                releaseDate = "Aug 2026",
                flashHighlights = listOf(
                    "10 Flight Radar map themes",
                    "Synced across inline & Live Map"
                ),
                tagline = "10 synchronized radar & Live Map visual themes",
                newFeatures = listOf("10 radar themes incl. Amber HUD & ATC Green"),
                improvements = listOf("Unified inline & fullscreen theme sync"),
                fixes = listOf("Fixed mismatched map tile tint"),
                accentColor = Color(0xFF22D3EE)
            ),
            VersionEvolutionEntry(
                version = "v3.12.2",
                uniqueName = "Adaptive Airspace",
                releaseDate = "Aug 2026",
                flashHighlights = listOf(
                    "Theme-adaptive radar palette",
                    "Tighter GitHub release sync"
                ),
                tagline = "Theme-reactive radar surfaces & release sync",
                newFeatures = listOf("Adaptive radar color mapping"),
                improvements = listOf("Blends with all luminance modes"),
                fixes = listOf("Removed dark-mode open flash"),
                accentColor = Color(0xFF38BDF8)
            ),
            VersionEvolutionEntry(
                version = "v3.12.3",
                uniqueName = "Stealth Vector",
                releaseDate = "Sep 2026",
                flashHighlights = listOf(
                    "Nothing OS dark Open-Map",
                    "Auto launch update prompts"
                ),
                tagline = "Nothing OS dark Open-Map & launch update checks",
                newFeatures = listOf("Nothing OS radar styling", "Launch update prompts"),
                improvements = listOf("Smoother 1s aircraft interpolation"),
                fixes = listOf("Cleared stale route markers"),
                accentColor = Color(0xFFCBD5E1)
            ),
            VersionEvolutionEntry(
                version = "v3.12.4",
                uniqueName = "Zero-Key Skies",
                releaseDate = "Sep 2026",
                flashHighlights = listOf(
                    "Keyless Open Map & ADS-B",
                    "135+ wrapped world timezones",
                    "Maps SDK dependency removed"
                ),
                tagline = "Keyless open mapping & 135+ wrapped timezones",
                newFeatures = listOf("100% keyless Open Map tiles", "135+ countries across 37 UTC zones"),
                improvements = listOf("Removed Google Maps SDK bloat"),
                fixes = listOf("Fixed truncated timezone labels"),
                accentColor = Color(0xFF4ADE80)
            ),
            VersionEvolutionEntry(
                version = "v3.13.0",
                uniqueName = "Global Voices",
                releaseDate = "Oct 2026",
                flashHighlights = listOf(
                    "Offline Language Packs manager",
                    "Neural + NMT translation cache",
                    "Romanized pronunciation guides"
                ),
                tagline = "Offline language packs & neural translation",
                newFeatures = listOf("Offline Language Packs manager", "Multi-engine translator"),
                improvements = listOf("Automatic offline phrase cache"),
                fixes = listOf("Fixed stale switch results"),
                accentColor = Color(0xFF14B8A6)
            ),
            VersionEvolutionEntry(
                version = "v3.13.1",
                uniqueName = "Evolution Reel",
                releaseDate = "Nov 2026",
                flashHighlights = listOf(
                    "Hidden history showcase debut",
                    "Full v1.0 milestone tracking"
                ),
                tagline = "Hidden interactive history showcase debut",
                newFeatures = listOf("Tap-triggered Easter egg showcase"),
                improvements = listOf("Consolidated v1.0+ history"),
                fixes = listOf("Fixed gesture inset padding"),
                accentColor = Color(0xFFF472B6)
            ),
            VersionEvolutionEntry(
                version = "v3.13.12",
                uniqueName = "Chronicle Sync",
                releaseDate = "Nov 2026",
                flashHighlights = listOf(
                    "Complete version timeline sync",
                    "Aligned Settings & Update tags"
                ),
                tagline = "Complete multi-version timeline & changelog alignment",
                newFeatures = listOf("Unified version timeline entries"),
                improvements = listOf("Consistent version labels everywhere"),
                fixes = listOf("Restored missing minor releases"),
                accentColor = Color(0xFFC084FC)
            ),
            VersionEvolutionEntry(
                version = "v3.13.13",
                uniqueName = "Infinity Prelude",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "45 major global & Indian langs",
                    "Live Conversation voice mode",
                    "120 FPS Marvel Evolution debut"
                ),
                tagline = "Major languages & 120 FPS cinematic evolution debut",
                newFeatures = listOf("3-tap 120 FPS evolution reel", "5/4 synthesized cinema score"),
                improvements = listOf("Focused on 45 major languages", "Auto-updating timeline store"),
                fixes = listOf("Zero-asset audio keeps APK lean"),
                accentColor = Color(0xFF22D3EE)
            ),
            VersionEvolutionEntry(
                version = "v3.13.14",
                uniqueName = "Grand Finale",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "Prev / Pause / Next controls",
                    "Glowing timeline scrollbar",
                    "Logo & fireworks grand finale"
                ),
                tagline = "Interactive controls, glowing timeline & fireworks finale",
                newFeatures = listOf("Prev/Next/Pause reel controls", "WorldPulse logo fireworks finale"),
                improvements = listOf("Glowing synchronized timeline bar", "Rich era interface previews"),
                fixes = listOf("Removed buggy downgrade button"),
                accentColor = Color(0xFF38BDF8)
            ),
            VersionEvolutionEntry(
                version = "v3.13.15",
                uniqueName = "Turbo Pulse",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "Playback speed icon control",
                    "0.5× · 1× · 1.5× · 2× tempo",
                    "Synced animation & 5/4 score"
                ),
                tagline = "Variable playback speed synced to animation & audio",
                newFeatures = listOf("Speed toggle icon in Easter egg"),
                improvements = listOf("Smooth tempo-scaled 5/4 audio"),
                fixes = listOf("Seamless speed transitions"),
                accentColor = Color(0xFF818CF8)
            ),
            VersionEvolutionEntry(
                version = "v3.13.16",
                uniqueName = "Harmonic Drift",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "Movement-synced adaptive score",
                    "Era-by-era harmonic key lift",
                    "Major-key fireworks resolution"
                ),
                tagline = "Music evolves dynamically with version movement & flips",
                newFeatures = listOf("Adaptive version-motion soundtrack"),
                improvements = listOf("Dynamic key lift & shimmer layer", "Flip-energy harmonic swells"),
                fixes = listOf("Click-free scrubbing modulation"),
                accentColor = Color(0xFF38BDF8)
            ),
            VersionEvolutionEntry(
                version = "v3.13.17",
                uniqueName = "Hyper Drive",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "Speed controls up to 8×",
                    "Starts at 2× with normal audio",
                    "Tempo & SFX scale with speed"
                ),
                tagline = "Up to 8× speed with real-time tempo & SFX scaling",
                newFeatures = listOf("0.5× to 8× speed selector", "2× default launch speed"),
                improvements = listOf("Real-time resampled SFX & tempo"),
                fixes = listOf("Fixed speed audio cap at 2.5×"),
                accentColor = Color(0xFF34D399)
            ),
            VersionEvolutionEntry(
                version = "v3.13.18",
                uniqueName = "Skyline Alert",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "Overhead flight notifications",
                    "Live route, altitude & speed",
                    "10 / 25 / 50 km alert radius"
                ),
                tagline = "Instant notifications when flights pass overhead on radar",
                newFeatures = listOf("Overhead Flight Alerts", "Configurable 10–50 km radius", "Periodic radar job checks"),
                improvements = listOf("45-min per-aircraft cooldown", "Deep link directly to Flight Radar"),
                fixes = listOf("Separate alert channel protects pinned chips"),
                accentColor = Color(0xFF38BDF8)
            ),
            VersionEvolutionEntry(
                version = "v3.13.19",
                uniqueName = "Overhead Widget",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "Overhead home-screen widget",
                    "Toggle & radius inside Widgets",
                    "Live synced flight readout"
                ),
                tagline = "Overhead Flight Alerts directly inside Widgets & Home Screen",
                newFeatures = listOf("WorldPulse Overhead widget", "In-app Widgets alert controls"),
                improvements = listOf("2×2 pin grid with live status", "Syncs instantly with Settings"),
                fixes = listOf("One-tap Allow Notifications prompt"),
                accentColor = Color(0xFF22D3EE)
            ),
            VersionEvolutionEntry(
                version = "v3.13.20",
                uniqueName = "Piano Chronicle",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "Alternating horizontal timeline",
                    "Synced 3-octave piano keyboard",
                    "Volume slider & 45s sweep"
                ),
                tagline = "Left-to-right timeline synced to a 36-key grand piano sweep",
                newFeatures = listOf("3-octave piano sound & keyboard", "Alternating card timeline", "Real-time volume slider"),
                improvements = listOf("Ends cleanly on the final B5 key", "Tap any card to flip full details"),
                fixes = listOf("Synced 45s runtime at default 2× speed"),
                accentColor = Color(0xFFF59E0B)
            ),
            VersionEvolutionEntry(
                version = "v3.13.21",
                uniqueName = "Motto Finale",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "Keyboard MI 5/4 theme score",
                    "1× default speed & normal audio",
                    "App name, motto & evolution end"
                ),
                tagline = "Keyboard-played spy theme & grand WorldPulse motto finale",
                newFeatures = listOf("Mission: Impossible keyboard theme", "WorldPulse motto ending stage"),
                improvements = listOf("Cleaner full-height timeline", "Default 1× speed (46s runtime)"),
                fixes = listOf("Removed on-screen piano keys"),
                accentColor = Color(0xFF38BDF8)
            ),
            VersionEvolutionEntry(
                version = "v3.13.22",
                uniqueName = "Live Sky Sweep",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "0.5× calm default evolution speed",
                    "Live overhead flight pass animation",
                    "Animated home widget & radar strip"
                ),
                tagline = "Relaxed 0.5× timeline speed & live overhead jet pass-through",
                newFeatures = listOf("Animated Overhead home widget", "Live radar pass-through strip"),
                improvements = listOf("0.5× default speed with crisp normal audio", "Golden overhead proximity halo"),
                fixes = listOf("Animation pauses cleanly when alerts are off"),
                accentColor = Color(0xFFFBBF24)
            ),
            VersionEvolutionEntry(
                version = "v3.13.23",
                uniqueName = "Fanfare & Radar",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "Full-bleed animated Overhead widget",
                    "3D WorldPulse launch animation",
                    "Movie trumpet, applause & fireworks"
                ),
                tagline = "Full-card radar widget, 3D launch & cinema trumpet fanfare",
                newFeatures = listOf("Full-card animated Overhead widget", "3D animated splash wordmark", "Trumpet fanfare, applause & firecrackers"),
                improvements = listOf("Overhead alerts moved under Live Radar", "Larger title, matched icons & right version pill"),
                fixes = listOf("Removed Overhead controls from Widgets & Settings"),
                accentColor = Color(0xFF38BDF8)
            ),
            VersionEvolutionEntry(
                version = "v3.13.24",
                uniqueName = "Developer Studio",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "7-tap hidden Developer Options menu",
                    "14 Easter egg SFX & 14 animations",
                    "Overhead details widget & Live Map card"
                ),
                tagline = "7-tap Developer Options, 2× Timeline Zoom SFX & Overhead details",
                newFeatures = listOf("7-tap Developer Options (auto-hides on exit)", "11 bundled fonts, clear cache & diagnostics", "14 Easter egg sound FX & 14 animations"),
                improvements = listOf("2× default Easter egg with Timeline Zoom SFX", "Overhead flight details + animated label widget"),
                fixes = listOf("Added Overhead Flight Alerts under Live Radar tab"),
                accentColor = Color(0xFF34D399)
            ),
            VersionEvolutionEntry(
                version = "v3.13.25",
                uniqueName = "Dev Preview & Skyline",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "3-tap Developer Options + live preview",
                    "Collapsed randomizer cards & open FX",
                    "Realistic photography launch backdrop"
                ),
                tagline = "3-tap Dev Options, live Easter egg preview & realistic splash",
                newFeatures = listOf("Live Easter egg preview inside Developer Options", "Random entrance animation when Dev Options opens", "Sound Effects randomizer matching Animation FX"),
                improvements = listOf("3-tap Developer Options unlock", "All Dev Option sections collapsed by default", "Realistic aviation photography splash screen"),
                fixes = listOf("Removed 3D splash text while keeping WorldPulse & motto"),
                accentColor = Color(0xFFA78BFA)
            ),
            VersionEvolutionEntry(
                version = "v3.13.26",
                uniqueName = "Maverick 3D & Atlas",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "Readable map cities at 1–10 km scale",
                    "14 realistic 34s flight soundscapes",
                    "3D perspective runway, jet & card sheen"
                ),
                tagline = "Crisp readable map cities, 34s flight audio & 3D stage effects",
                newFeatures = listOf("Zoom-adaptive crisp city labels & @2x dark map tiles", "14 realistic 34-second aviation soundscapes", "3D perspective horizon grid, banking jet & specular card depth"),
                improvements = listOf("Readable scale down to 1 km / 2 km / 5 km / 10 km", "34s Easter egg runtime synced at 2× default speed", "Live 3D stage + audio timer inside Dev Preview"),
                fixes = listOf("Fixed tiny raster tile city labels on high-DPI phones"),
                accentColor = Color(0xFF38BDF8)
            ),
            VersionEvolutionEntry(
                version = "v3.13.27",
                uniqueName = "Runway 4K & Terminal",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "4K Airliner Takeoff & Landing Upgrade",
                    "50% Takeoff / 50% Landing + Arrival SFX",
                    "13 Airport Terminal Soundscapes"
                ),
                tagline = "4K-upscaled Upgrade flight cinema & airport terminal soundscapes",
                newFeatures = listOf(
                    "4K-upscaled Upgrade flight cinema (0–50% takeoff climb, 50–100% landing flare, reverse thrust & smooth arrival)",
                    "Progress-synced engine, gear, touchdown & completion chime audio"
                ),
                improvements = listOf(
                    "Interactive Flight Demo right on the Upgrade screen with mute toggle",
                    "Expanded Upgrade telemetry HUD with N1, airspeed & altitude"
                ),
                fixes = listOf("Polished cloud crossfade transition at 50% download mark"),
                accentColor = Color(0xFF34D399)
            ),
            VersionEvolutionEntry(
                version = "v3.13.28",
                uniqueName = "Glass Horizon & Ringtone Pulse",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "Keyless ArcGIS & OSM Live Radar Maps",
                    "13 Iconic Phone Brand Ringtone SFX + 1× 3D",
                    "20 Unique Themes · 8 Glass Effect Packs"
                ),
                tagline = "Keyless radar maps, 13 phone ringtone SFX, 1× larger 3D Easter egg, realistic Upgrade flight & 8 Glass Effect themes",
                newFeatures = listOf(
                    "13 iconic phone ringtone sound effects in Easter Egg & Developer Options (Nokia, Apple, Sony, Moto, Samsung, Oppo, Realme, Xiaomi, Vivo, iQOO, Huawei, RedMagic, OnePlus & Pixel) with silent default",
                    "6 new Glass Effect theme packs (Crystal Ice, Obsidian Smoke, Ocean Abyss, Rose Quartz, Emerald Aurora, Sunset Amber) + deduplicated 20-theme catalog"
                ),
                improvements = listOf(
                    "Keyless ArcGIS & OpenStreetMap Live Radar tiles replacing API-key watermarked sources",
                    "Larger 1× normal-speed Easter egg cards & 3D key-version timeline",
                    "Realistic animated widebody takeoff/landing cinema & enlarged non-overlapping Upgrade progress ring"
                ),
                fixes = listOf(
                    "Fixed Maps API key required banner",
                    "Removed brand model labels and takeoff/landing words inside the Upgrade ring",
                    "Removed redundant High-Contrast theme duplicate"
                ),
                accentColor = Color(0xFF38BDF8)
            ),
            VersionEvolutionEntry(
                version = "v${BuildConfig.VERSION_NAME}",
                uniqueName = "Live Airfare Sync",
                releaseDate = "Dec 2026",
                flashHighlights = listOf(
                    "Live Google Flights Airfare & FX Sync",
                    "Verified Regional Carriers & Hubs (No Fake Detours)",
                    "Date-Responsive 14-Day Forecast & Refresh"
                ),
                tagline = "Real-time Google Flights fare lookup, verified airline corridors, and date-responsive pricing",
                newFeatures = listOf(
                    "Live Google Flights search parser & tfs URL engine paired with real-time FX currency conversion",
                    "One-tap Refresh Fares controls in Flight Search and Search Results with live fetch status & timestamps"
                ),
                improvements = listOf(
                    "Corridor-accurate airlines for Thailand & SE Asia (Thai AirAsia on DMK, IndiGo/Air India/Thai Airways on BKK) plus real great-circle leg durations",
                    "14-day forecast bars and price advisories synced to travel dates and advance-booking seasonality"
                ),
                fixes = listOf(
                    "Fixed static frozen Thailand trip airfares that failed to update across dates",
                    "Removed geographically impossible westward transit detours and phantom nonstop carriers on regional routes"
                ),
                accentColor = Color(0xFF34D399)
            )
        )
    }

    val milestones: List<AppEvolutionMilestone> by lazy {
        entries.map { entry ->
            AppEvolutionMilestone(
                shortVersion = entry.version,
                releaseDate = entry.releaseDate,
                title = entry.uniqueName,
                eraTag = entry.tagline,
                summary = entry.tagline,
                highlights = entry.flashHighlights,
                developerNote = entry.fixes.joinToString(" • "),
                thenVsNowBadge = "${entry.version} · ${entry.releaseDate}"
            )
        }
    }
}

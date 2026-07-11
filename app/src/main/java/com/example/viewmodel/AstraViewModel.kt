package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiHelper
import com.example.data.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

// Data classes for visualizers and maps
data class SpacecraftSpec(
    val name: String,
    val category: String,
    val payloadKg: String,
    val engines: String,
    val mfgLocation: String,
    val specDetails: String,
    val performance: String,
    val status: String
)

data class MissionInfo(
    val id: String,
    val name: String,
    val vehicle: String,
    val payload: String,
    val destination: String,
    val window: String,
    val status: String, // "Active", "Scheduled", "Success", "Delayed"
    val countdownSeconds: Long,
    val description: String,
    val trajectory: String
)

data class SatelliteService(
    val id: String,
    val name: String,
    val serviceType: String,
    val resolution: String,
    val coverage: String,
    val orbit: String,
    val price: String
)

class AstraViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = AstraRepository(database.astraDao())

    // UI States from DB
    val tours: StateFlow<List<FactoryTourBook>> = repository.tours
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val applications: StateFlow<List<CareerApplication>> = repository.applications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quotes: StateFlow<List<QuoteRequest>> = repository.quotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteSpacecraft>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationLog>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Static Fleet / Specifications ---
    val spacecraftList = listOf(
        SpacecraftSpec(
            "Britannia Heavy Mk.I",
            "Heavy Lift Rocket",
            "25,000 kg (LEO) / 9,000 kg (GTO)",
            "7x Merlin-class Rolls-Royce Vesper engines (Methane-Oxygen)",
            "Derby, United Kingdom",
            "Fully reusable first stage, advanced carbon-composite matrix, custom aero-grids.",
            "Max Velocity: 27,500 km/h, Target Orbit: Geostationary",
            "Operational"
        ),
        SpacecraftSpec(
            "Vanguard-6",
            "Orbital Launch Vehicle",
            "8,500 kg (LEO)",
            "3x Merlin-class Rolls-Royce Vesper engines",
            "Belfast, Northern Ireland",
            "High reliability workhorse vehicle, serving UK and European orbital requirements.",
            "Max Velocity: 26,000 km/h, Sun-Synchronous orbits",
            "Ready for Flight"
        ),
        SpacecraftSpec(
            "Albion Micro",
            "Small Satellite Launcher",
            "500 kg (SSO)",
            "1x Vesper-Micro engine",
            "Glasgow, Scotland",
            "Dedicated small payload carrier, quick response launch capability within 48 hours.",
            "Max Velocity: 25,500 km/h, Polar Polar orbit",
            "Active"
        ),
        SpacecraftSpec(
            "Caelum LCV",
            "Lunar Cargo Vehicle",
            "4,000 kg (Translunar)",
            "2x Caelum Aero-thrusters (Nuclear Thermal prototype)",
            "Harwell, Oxfordshire",
            "Heavy lunar transfer stage, built to support future astronaut outposts on the moon.",
            "Hypergolic lunar injection system",
            "In Development"
        ),
        SpacecraftSpec(
            "Sentinel-X",
            "Earth Observation Satellite",
            "Payload: Synthetic Aperture Radar",
            "Electric Ion thrusters",
            "Bristol, United Kingdom",
            "0.15m sub-metric high-resolution optical and thermal mapping array.",
            "Sun-Synchronous 600km orbit",
            "Orbiting"
        )
    )

    // --- Static Mission Data ---
    val initialMissions = listOf(
        MissionInfo(
            "AB-001",
            "Britannia-I Maiden Orbital Flight",
            "Britannia Heavy Mk.I",
            "Sovereign Core-1 Telecom",
            "Geostationary Orbit",
            "Sept 15, 2026",
            "Scheduled",
            541200L, // Countdown
            "Testing the integrated first-stage recovery of Britannia Heavy on the ocean platform 'HMS Integrity'.",
            "Shetland Spaceport -> LEO -> GEO"
        ),
        MissionInfo(
            "AB-002",
            "Sovereign-IV Deployment",
            "Vanguard-6",
            "3x UK Maritime Sentinel Satellites",
            "Sun-Synchronous Orbit",
            "July 22, 2026",
            "Active",
            95400L,
            "Expanding coverage for North Sea shipping lanes and climate telemetry networks.",
            "Sutherland Spaceport -> SSO Polar"
        ),
        MissionInfo(
            "AB-003",
            "Lunanova Explorer Probe",
            "Caelum LCV",
            "Lunar South Pole Rover (Astra-Rover 1)",
            "Lunar South Pole",
            "Dec 03, 2026",
            "Scheduled",
            12480000L,
            "Joint mission with UK Space Agency to map hydrogen ice reserves in lunar permanently shadowed craters.",
            "Shetland Spaceport -> Earth Parking Orbit -> Trans-Lunar Injection"
        )
    )

    private val _missions = MutableStateFlow(initialMissions)
    val missions: StateFlow<List<MissionInfo>> = _missions.asStateFlow()

    // --- Static Satellite Services ---
    val satelliteServices = listOf(
        SatelliteService("S-01", "High-Res Radar Imagery", "Sentinel-X Active Radar", "0.25m / pixel", "Global Maritime & Land", "600km Polar", "£1,250 / task"),
        SatelliteService("S-02", "Agricultural Multispectral Analysis", "Sentinel-Y Infrared", "1.0m / pixel", "UK & Western Europe", "550km SSO", "£750 / task"),
        SatelliteService("S-03", "Maritime Traffic Tracking (AIS)", "Astra-AIS constellation", "Real-time vector telemetry", "Global Oceans", "Low Earth Orbit", "£450 / month")
    )

    // --- Real-Time Telemetry Simulation ---
    private val _telemetrySpeed = MutableStateFlow(27450.0)
    val telemetrySpeed: StateFlow<Double> = _telemetrySpeed.asStateFlow()

    private val _telemetryAltitude = MutableStateFlow(342.5)
    val telemetryAltitude: StateFlow<Double> = _telemetryAltitude.asStateFlow()

    private val _systemHealth = MutableStateFlow(99.4)
    val systemHealth: StateFlow<Double> = _systemHealth.asStateFlow()

    private val _missionTimeElapsed = MutableStateFlow("T+02:44:12")
    val missionTimeElapsed: StateFlow<String> = _missionTimeElapsed.asStateFlow()

    private val _activeConsoleLogs = MutableStateFlow(
        listOf(
            "SYS_OK: Rolls-Royce Vesper thrust vectors aligned.",
            "INFO: Signal lock acquired with Goonhilly Ground Station.",
            "TELEMETRY: Orbital insertion parameters verified.",
            "SYS_OK: Fuel cell thermal distribution stable."
        )
    )
    val activeConsoleLogs: StateFlow<List<String>> = _activeConsoleLogs.asStateFlow()

    // --- Careers Vacancies ---
    val careerList = listOf(
        "Senior Propulsion Engineer (Rolls-Royce Vesper Unit) - Derby",
        "Spacecraft Guidance & Navigation Specialist - Bristol",
        "Autonomous Flight Software Developer (Rust/C++) - Belfast",
        "Graduate Space Operations Programme - Harwell Space Hub",
        "Space Systems Engineering Apprentice - Glasgow"
    )

    // --- AI Assistant Prompt Flow ---
    private val _aiAnswers = MutableStateFlow<List<Pair<String, String>>>(
        listOf(
            "Astra Assistant" to "Good day, engineer. I am the Astra Britannia AI Mission Assistant, optimized to answer orbital launch specifications, spacecraft engineering topics, and regulatory guidelines. How may I assist you today?"
        )
    )
    val aiAnswers: StateFlow<List<Pair<String, String>>> = _aiAnswers.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    init {
        // Start live simulator ticks
        viewModelScope.launch(Dispatchers.Default) {
            var secs = 9852L
            while (true) {
                delay(1000)
                // Countdown decreases
                _missions.update { current ->
                    current.map {
                        if (it.countdownSeconds > 0) {
                            it.copy(countdownSeconds = it.countdownSeconds - 1)
                        } else it
                    }
                }

                // Live telemetry fluctuation
                _telemetrySpeed.update { it + Random.nextDouble(-1.5, 1.5) }
                _telemetryAltitude.update { it + Random.nextDouble(-0.05, 0.05) }
                _systemHealth.update { 
                    val change = Random.nextDouble(-0.1, 0.1)
                    (it + change).coerceIn(98.0, 100.0) 
                }

                secs++
                val h = secs / 3600
                val m = (secs % 3600) / 60
                val s = secs % 60
                _missionTimeElapsed.value = String.format("T+%02d:%02d:%02d", h, m, s)

                // Random telemetry logs
                if (Random.nextInt(5) == 0) {
                    val logs = listOf(
                        "TELEMETRY: Power bus grid voltage nominal (28.4V).",
                        "SYS_OK: Reusable core booster cold gas thrusters primed.",
                        "INFO: Sentinel-X optical sensor calibration cycle complete.",
                        "TELEMETRY: Solar panel array tilt adjusted to +34.2 degrees.",
                        "ALERT: Micro-meteoroid shield pressure status: NORMAL."
                    )
                    _activeConsoleLogs.update { current ->
                        (current + logs.random()).takeLast(15)
                    }
                }
            }
        }

        // Setup some default system notifications in the database log upon startup
        viewModelScope.launch {
            repository.logNotification(NotificationLog(title = "HMS Integrity Deployment", body = "Booster recovery ship HMS Integrity is departing Belfast Port towards landing zone coordinate 57.5°N.", category = "LAUNCH"))
            repository.logNotification(NotificationLog(title = "Annual Financial Release", body = "Astra Britannia Q2 financials report a 24% year-on-year increase in commercial satellite bookings.", category = "INVESTOR"))
            repository.logNotification(NotificationLog(title = "Sovereign-IV Weather Alert", body = "Sutherland Launchsite forecasts 95% visibility and calm wind speeds for upcoming scheduled liftoff.", category = "LAUNCH"))
        }
    }

    // --- Database Operations ---

    fun bookTour(name: String, email: String, date: String, count: Int, type: String) {
        viewModelScope.launch {
            repository.bookTour(FactoryTourBook(name = name, email = email, tourDate = date, guestCount = count, tourType = type))
            repository.logNotification(NotificationLog(
                title = "Tour Booked",
                body = "Factory Tour booking confirmed for $name on $date ($count guests).",
                category = "VISITOR"
            ))
        }
    }

    fun applyToCareer(name: String, email: String, title: String, cover: String) {
        viewModelScope.launch {
            repository.submitApplication(CareerApplication(applicantName = name, email = email, positionTitle = title, coverLetter = cover))
            repository.logNotification(NotificationLog(
                title = "Career Application Filed",
                body = "Application submitted by $name for '$title'. Good luck!",
                category = "INVESTOR"
            ))
        }
    }

    fun requestLaunchQuote(company: String, contact: String, email: String, type: String, weight: Int, orbit: String, details: String) {
        viewModelScope.launch {
            val priceEst = when (type) {
                "Satellite Launch" -> "£${weight * 15}k (Est.)"
                "Earth Observation" -> "£1,250 per pass"
                else -> "£850 / day engineering rate"
            }
            repository.submitQuote(QuoteRequest(
                companyName = company,
                contactName = contact,
                email = email,
                serviceType = type,
                payloadWeightKg = weight,
                orbitType = orbit,
                details = details,
                priceEstimate = priceEst
            ))
            repository.logNotification(NotificationLog(
                title = "Service Quote Requested",
                body = "Commercial launch proposal drafted for $company: $type ($orbit).",
                category = "LAUNCH"
            ))
        }
    }

    fun toggleFavorite(spec: SpacecraftSpec) {
        viewModelScope.launch {
            val currentList = favorites.value
            val found = currentList.find { it.name == spec.name }
            if (found != null) {
                repository.removeFavorite(found)
            } else {
                repository.addFavorite(FavoriteSpacecraft(name = spec.name, category = spec.category))
            }
        }
    }

    // --- AI Assistant Logic ---

    fun askAssistant(prompt: String) {
        if (prompt.isBlank()) return
        _isAiLoading.value = true
        _aiAnswers.update { it + ("User" to prompt) }

        viewModelScope.launch {
            val response = GeminiHelper.askGemini(prompt)
            val finalResponse = if (response == "MOCK_MODE_ACTIVE") {
                // Return high-fidelity offline British aerospace answers
                getMockResponseForQuery(prompt)
            } else response

            _aiAnswers.update { it + ("Astra Assistant" to finalResponse) }
            _isAiLoading.value = false
        }
    }

    private fun getMockResponseForQuery(query: String): String {
        val q = query.lowercase()
        return when {
            q.contains("rocket") || q.contains("heavy") || q.contains("vesper") -> {
                "The Britannia Heavy Mk.I rocket is powered by seven liquid methane-liquid oxygen Vesper engines developed in partnership with Rolls-Royce. First stage recovery takes place ocean-side on the barge 'HMS Integrity' in the Atlantic Ocean. Standard payload capacity is 25 metric tonnes to Low Earth Orbit."
            }
            q.contains("satellite") || q.contains("sentinel") || q.contains("observation") -> {
                "Our Sentinel Earth Observation platform features sub-metric Synthetic Aperture Radar (SAR) and high-density multispectral mapping cameras. These orbits cover polar passes from Glasgow and Shetland Ground Stations, offering immediate flood, maritime safety, and infrastructure analysis data."
            }
            q.contains("career") || q.contains("apply") || q.contains("job") -> {
                "Indeed, our engineering vacancies span our main rocket motor assembly line in Derby, flight computing centers in Belfast, and launcher platforms in Scotland. We encourage apprenticeships and graduate entries through our Harwell Innovation Space Hub."
            }
            q.contains("investor") || q.contains("dividend") || q.contains("financial") -> {
                "Astra Britannia plc (ASTB) is listed on the London Stock Exchange. In fiscal year 2026, we launched 14 payloads successfully and generated £1.4B in orbital contracts. Our dividend yield is 3.1% coupled with an A-rated Environmental, Social, and Governance (ESG) framework."
            }
            else -> {
                "Astra Britannia operational dispatch: That is a relevant inquiry regarding British commercial aerospace. Our current launch manifests show upcoming high-resolution weather arrays launching from Northern Scotland. Our engineers are tracking complete launch vehicle telemetry. What aerospace specs can I compile for you next?"
            }
        }
    }
}

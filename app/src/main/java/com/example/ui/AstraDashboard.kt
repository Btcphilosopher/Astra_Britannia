package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.database.*
import com.example.viewmodel.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AstraDashboard(
    viewModel: AstraViewModel = viewModel(),
    onThemeToggle: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(0) }
    var currentUtcTime by remember { mutableStateOf("") }

    // Live state collections
    val tours by viewModel.tours.collectAsStateWithLifecycle()
    val applications by viewModel.applications.collectAsStateWithLifecycle()
    val quotes by viewModel.quotes.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    // Clock ticker
    LaunchedEffect(Unit) {
        val sdf = SimpleDateFormat("dd MMM yyyy HH:mm:ss 'UTC'", Locale.UK)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        while (true) {
            currentUtcTime = sdf.format(Date()).uppercase()
            delay(1000)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_1783790585140),
                            contentDescription = "Astra Britannia Logo",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(
                                text = "ASTRA BRITANNIA",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "AEROSPACE & OPERATIONS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    letterSpacing = 2.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                actions = {
                    // Clock
                    Text(
                        text = currentUtcTime,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    IconButton(onClick = onThemeToggle) {
                        Icon(Icons.Default.Brightness6, contentDescription = "Toggle Theme")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                val tabItems = listOf(
                    Triple("Missions", Icons.Default.RocketLaunch, "tab_missions"),
                    Triple("Fleet CAD", Icons.Default.DirectionsCar, "tab_fleet"),
                    Triple("Services", Icons.Default.BusinessCenter, "tab_services"),
                    Triple("AI Assistant", Icons.Default.AutoAwesome, "tab_ai"),
                    Triple("Operations", Icons.Default.Dashboard, "tab_operations")
                )

                tabItems.forEachIndexed { index, (label, icon, testTag) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, style = MaterialTheme.typography.bodySmall, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag(testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                        )
                    )
                )
        ) {
            // Live news ticker at top of screens
            NewsTicker()

            Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                },
                label = "TabTransition"
            ) { targetTab ->
                when (targetTab) {
                    0 -> MissionCentreTab(viewModel)
                    1 -> FleetCadTab(viewModel, favorites)
                    2 -> ServicesPortalTab(viewModel)
                    3 -> AiAssistantTab(viewModel)
                    4 -> OperationsHubTab(viewModel, tours, applications, quotes, favorites, notifications)
                }
            }
        }
    }
}

// ========================================================
// REUSABLE TICKER BAR
// ========================================================
@Composable
fun NewsTicker() {
    val news = listOf(
        "BRITANNIA HEAVY ROCKET INTEGRATION EXCEEDS SPECS AT HARWELL ASSEMBLY",
        "NEW LUNAR CARGO PROPOSAL ACCEPTED BY UK SPACE AGENCY MANIFEST 2026",
        "SENTINEL-X RADAR TELEMETRY SENSING NOMINAL OVER MEDITERRANEAN SEA",
        "DIVIDEND APPORTIONMENT DECLARED AT LSE FOR ASTB PLC SHAREHOLDERS"
    )
    var activeIdx by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            activeIdx = (activeIdx + 1) % news.size
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(vertical = 6.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = "MANIFEST FEED",
                color = Color.White,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        AnimatedContent(
            targetState = news[activeIdx],
            transitionSpec = {
                slideInVertically { it } + fadeIn() togetherWith slideOutVertically { -it } + fadeOut()
            },
            label = "News"
        ) { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ========================================================
// TAB 1: MISSION CENTRE & FLIGHT COMMAND
// ========================================================
@Composable
fun MissionCentreTab(viewModel: AstraViewModel) {
    val scrollState = rememberScrollState()
    val telemetrySpeed by viewModel.telemetrySpeed.collectAsStateWithLifecycle()
    val telemetryAlt by viewModel.telemetryAltitude.collectAsStateWithLifecycle()
    val systemHealth by viewModel.systemHealth.collectAsStateWithLifecycle()
    val activeMissionTime by viewModel.missionTimeElapsed.collectAsStateWithLifecycle()
    val consoleLogs by viewModel.activeConsoleLogs.collectAsStateWithLifecycle()
    val missions by viewModel.missions.collectAsStateWithLifecycle()

    val currentActiveMission = missions.find { it.id == "AB-002" } ?: missions.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner_1783790597472),
                contentDescription = "Astra Britannia Launcher",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = "ACTIVE COMMAND manifesto",
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp)
                )
                Text(
                    text = "Launch Pad: Shetland Command Center Alpha",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Countdown card & Telemetry values with blueprint style and rich gradients
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    // Draw blueprint pattern background
                    val brush = Brush.linearGradient(
                        colors = listOf(SleekCountdownStart, SleekCountdownEnd)
                    )
                    drawRoundRect(
                        brush = brush,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx())
                    )
                    // Draw blueprint orbits/lines
                    drawCircle(
                        color = Color.White.copy(alpha = 0.05f),
                        radius = size.height * 1.2f,
                        center = Offset(size.width, size.height),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.04f),
                        radius = size.height * 0.9f,
                        center = Offset(size.width, size.height),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.03f),
                        start = Offset(0f, size.height * 0.5f),
                        end = Offset(size.width, size.height * 0.5f),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)), RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(SleekActiveGreenBg, RoundedCornerShape(4.dp))
                                    .border(1.dp, SleekActiveGreen.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "ACTIVE COUNTDOWN",
                                    color = SleekActiveGreen,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                )
                            }
                        }
                        Text(
                            text = currentActiveMission.name,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "Orbital Insertion Phase",
                            style = MaterialTheme.typography.bodySmall.copy(color = SleekTextSlate400)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        val days = currentActiveMission.countdownSeconds / 86400
                        val hours = (currentActiveMission.countdownSeconds % 86400) / 3600
                        val minutes = (currentActiveMission.countdownSeconds % 3600) / 60
                        val secs = currentActiveMission.countdownSeconds % 60
                        Text(
                            text = String.format("%02d:%02d:%02d", hours + (days * 24), minutes, secs),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Light,
                                color = Color.White,
                                letterSpacing = (-1).sp
                            )
                        )
                        Text(
                            text = "LAUNCH WINDOW",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                color = SleekTextSlate500,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Row matching specs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { /* Live Stream */ },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "LIVE STREAM",
                            color = SleekBackground,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    OutlinedButton(
                        onClick = { /* Specs */ },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text(
                            text = "SPECS",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Custom canvas visualizer: Interactive trajectory & radar sweep
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "SATELLITE & FLIGHT PATH RADAR",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(Color(0xFF020712))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    val trackerColor = MaterialTheme.colorScheme.primary
                    val pathColor = MaterialTheme.colorScheme.tertiary

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Background grid lines
                        val stepX = size.width / 10
                        val stepY = size.height / 6
                        for (i in 1..9) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.05f),
                                start = Offset(i * stepX, 0f),
                                end = Offset(i * stepX, size.height),
                                strokeWidth = 1f
                            )
                        }
                        for (i in 1..5) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.05f),
                                start = Offset(0f, i * stepY),
                                end = Offset(size.width, i * stepY),
                                strokeWidth = 1f
                            )
                        }

                        // Drawing curved earth boundary
                        drawCircle(
                            color = Color(0xFF001F4D),
                            radius = size.height * 0.8f,
                            center = Offset(size.width / 2, size.height * 1.6f)
                        )

                        // Ground station markers
                        drawCircle(color = Color.White, radius = 4f, center = Offset(size.width * 0.2f, size.height * 0.82f))
                        drawCircle(color = Color.White, radius = 4f, center = Offset(size.width * 0.5f, size.height * 0.8f))
                        drawCircle(color = Color.White, radius = 4f, center = Offset(size.width * 0.8f, size.height * 0.84f))

                        // Draw launch flight trajectory line
                        val path = Path().apply {
                            moveTo(size.width * 0.2f, size.height * 0.82f)
                            quadraticTo(
                                size.width * 0.4f, size.height * 0.2f,
                                size.width * 0.8f, size.height * 0.3f
                            )
                        }
                        drawPath(
                            path = path,
                            color = pathColor,
                            style = Stroke(width = 3f)
                        )

                        // Spacecraft target dot
                        drawCircle(
                            color = trackerColor,
                            radius = 6f,
                            center = Offset(size.width * 0.65f, size.height * 0.32f)
                        )
                        drawCircle(
                            color = trackerColor.copy(alpha = 0.3f),
                            radius = 16f,
                            center = Offset(size.width * 0.65f, size.height * 0.32f)
                        )
                    }

                    // Floating telemetry labels overlaying map
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(4.dp)
                    ) {
                        Text("SAT: BRITANNIA-1", color = Color.White, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                        Text("RANGE: ACTIVE (LSE LOCK)", color = Color.White, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                    }
                }
            }
        }

        // Live telemetry parameters meters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TelemetryParamCard(
                label = "VELOCITY",
                value = String.format("%.1f km/h", telemetrySpeed),
                status = "Nominal",
                modifier = Modifier.weight(1f)
            )
            TelemetryParamCard(
                label = "ALTITUDE",
                value = String.format("%.2f km", telemetryAlt),
                status = "Stable Orbit",
                modifier = Modifier.weight(1f)
            )
            TelemetryParamCard(
                label = "CORE HEALTH",
                value = String.format("%.2f %%", systemHealth),
                status = "A-Green",
                modifier = Modifier.weight(1f)
            )
        }

        // Command Console Log (Typewriter updates)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = "SECURE TELEMETRY FEED CONSOLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    consoleLogs.forEach { log ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = ">",
                                color = MaterialTheme.colorScheme.tertiary,
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = log,
                                color = Color.LightGray,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TelemetryParamCard(
    label: String,
    value: String,
    status: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SleekPrimaryBlue,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                fontSize = 13.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = status.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = SleekActiveGreen,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ========================================================
// TAB 2: SPACE FLEET CAD SPECIFICATIONS
// ========================================================
@Composable
fun FleetCadTab(viewModel: AstraViewModel, favorites: List<FavoriteSpacecraft>) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredFleet = viewModel.spacecraftList.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.category.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "ASTRA BRITANNIA FLEET REGISTRY",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("fleet_search"),
            label = { Text("Search Spacecraft & Satellites") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            )
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredFleet) { spec ->
                val isFav = favorites.any { it.name == spec.name }
                FleetSpecCard(
                    spec = spec,
                    isFavorite = isFav,
                    onFavToggle = { viewModel.toggleFavorite(spec) }
                )
            }
        }
    }
}

@Composable
fun FleetSpecCard(
    spec: SpacecraftSpec,
    isFavorite: Boolean,
    onFavToggle: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = spec.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onFavToggle) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Simple CAD Schematic canvas rendering
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color(0xFF030A1C))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Blue grid
                    for (i in 1..20) {
                        drawLine(Color.Blue.copy(alpha = 0.08f), Offset(i * (w / 20), 0f), Offset(i * (w / 20), h), 1f)
                    }
                    for (i in 1..8) {
                        drawLine(Color.Blue.copy(alpha = 0.08f), Offset(0f, i * (h / 8)), Offset(w, i * (h / 8)), 1f)
                    }

                    // Render mock vector silhouette outline depending on category
                    if (spec.category.contains("Satellite")) {
                        // Satellite vector
                        drawCircle(Color.LightGray.copy(alpha = 0.2f), 12f, Offset(w / 2, h / 2))
                        drawLine(Color.Cyan.copy(alpha = 0.4f), Offset(w / 2 - 30, h / 2), Offset(w / 2 + 30, h / 2), 2f)
                        drawRect(Color.Cyan.copy(alpha = 0.3f), Offset(w / 2 - 45, h / 2 - 8), androidx.compose.ui.geometry.Size(15f, 16f))
                        drawRect(Color.Cyan.copy(alpha = 0.3f), Offset(w / 2 + 30, h / 2 - 8), androidx.compose.ui.geometry.Size(15f, 16f))
                    } else {
                        // Rocket vector
                        val rocketPath = Path().apply {
                            moveTo(w / 2, h * 0.2f)
                            lineTo(w / 2 - 10, h * 0.35f)
                            lineTo(w / 2 - 10, h * 0.8f)
                            lineTo(w / 2 - 16, h * 0.85f)
                            lineTo(w / 2 + 16, h * 0.85f)
                            lineTo(w / 2 + 10, h * 0.8f)
                            lineTo(w / 2 + 10, h * 0.35f)
                            close()
                        }
                        drawPath(rocketPath, Color.LightGray.copy(alpha = 0.15f))
                        drawPath(rocketPath, Color.Cyan.copy(alpha = 0.5f), style = Stroke(width = 2f))
                    }
                }
                Text(
                    text = "CAD BLUEPRINT SPEC: SECURE ACCESS",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 7.sp,
                    color = Color.Cyan.copy(alpha = 0.5f),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tech specifications table
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("PAYLOAD", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    Text(spec.payloadKg, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("ENGINES", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    Text(spec.engines, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("MANUFACTURE", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    Text(spec.mfgLocation, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = spec.specDetails,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ========================================================
// TAB 3: SERVICES, QUOTES & CUSTOMER PORTAL
// ========================================================
@Composable
fun ServicesPortalTab(viewModel: AstraViewModel) {
    var isClientMode by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isClientMode) "ENTERPRISE CUSTOMER PORTAL" else "COMMERCIAL SPACE SOLUTIONS",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = { isClientMode = !isClientMode },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isClientMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (isClientMode) "View Launch Configurator" else "Switch to Portal Deck")
            }
        }

        if (!isClientMode) {
            // Launcher Configurator/Quotation Wizard
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "ORBITAL FREIGHT LAUNCH ESTIMATOR",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    var company by remember { mutableStateOf("") }
                    var contact by remember { mutableStateOf("") }
                    var email by remember { mutableStateOf("") }
                    var weight by remember { mutableStateOf(5000f) }
                    var serviceType by remember { mutableStateOf("Satellite Launch") }
                    var orbitType by remember { mutableStateOf("LEO") }
                    var details by remember { mutableStateOf("") }

                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        label = { Text("Company Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = contact,
                        onValueChange = { contact = it },
                        label = { Text("Contact Personnel") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Contact Email") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    // Slider
                    Column {
                        Text("Payload Weight: ${weight.toInt()} kg", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Slider(
                            value = weight,
                            onValueChange = { weight = it },
                            valueRange = 100f..25000f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    // Orbit Selector
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Target Celestial Orbit", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("LEO", "SSO", "GEO", "Lunar").forEach { orbit ->
                                FilterChip(
                                    selected = orbitType == orbit,
                                    onClick = { orbitType = orbit },
                                    label = { Text(orbit) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text("Payload Details & Special Instructions") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Quote Estimator Calculator
                    val estimateCost = (weight * 12.5f).toInt()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("COMMERCIAL PROPOSAL PROJECTION", style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                            Text("Estimated Launch Costs", style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(
                            text = "£${String.format("%,d", estimateCost)}",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            viewModel.requestLaunchQuote(company, contact, email, serviceType, weight.toInt(), orbitType, details)
                            // clear form
                            company = ""
                            contact = ""
                            email = ""
                            details = ""
                        },
                        enabled = company.isNotBlank() && email.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("submit_quote_button")
                    ) {
                        Text("Transmit Binding Commercial Request")
                    }
                }
            }
        } else {
            // Customer Portal tracking launch contracts
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "SECURE PORTAL DECK: BRITISH DEFENCE ORBITAL GROUP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Active Manifest File: ASTB-2026-UKG09", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Active Contract", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelSmall)
                    }

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                    // Pipeline milestones
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("PAYLOAD INTEGRATION PIPELINE STATUS", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        PipelineStep("1. Hardware Delivery & Docking", "Verified - Derby Depot", true)
                        PipelineStep("2. Structural Avionics Testing", "NOMINAL Complete", true)
                        PipelineStep("3. Fairing Enclosure", "Scheduled - July 18", false)
                        PipelineStep("4. Launch Pad Mount & Rollout", "Pending", false)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("FINANCIAL BALANCE DECK", style = MaterialTheme.typography.labelSmall)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Amount Billed: £12.4M", style = MaterialTheme.typography.bodySmall)
                        Text("Payment Received: Fully Settled", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PipelineStep(
    title: String,
    status: String,
    isComplete: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (isComplete) Icons.Default.CheckCircle else Icons.Default.Circle,
                contentDescription = null,
                tint = if (isComplete) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp)
            )
            Text(title, style = MaterialTheme.typography.bodySmall, fontWeight = if (isComplete) FontWeight.SemiBold else FontWeight.Normal)
        }
        Text(status, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ========================================================
// TAB 4: AI MISSION ASSISTANT (Powered by Gemini)
// ========================================================
@Composable
fun AiAssistantTab(viewModel: AstraViewModel) {
    val aiAnswers by viewModel.aiAnswers.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    var currentPrompt by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(aiAnswers.size) {
        if (aiAnswers.isNotEmpty()) {
            listState.animateScrollToItem(aiAnswers.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "AI MISSION ASSISTANT MANIFEST",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(aiAnswers) { (sender, msg) ->
                        val isUser = sender == "User"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .border(
                                        1.dp,
                                        if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(10.dp)
                                    .widthIn(max = 260.dp)
                            ) {
                                Column {
                                    Text(
                                        text = sender.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    if (isAiLoading) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Text("Awaiting secure orbital transmission...", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = currentPrompt,
                onValueChange = { currentPrompt = it },
                placeholder = { Text("Ask about rockets, orbits or financial models...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_input_field"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                )
            )

            IconButton(
                onClick = {
                    viewModel.askAssistant(currentPrompt)
                    currentPrompt = ""
                },
                enabled = currentPrompt.isNotBlank() && !isAiLoading,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                    .testTag("ai_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = Color.White
                )
            }
        }
    }
}

// ========================================================
// TAB 5: OPERATIONS CENTRAL (Investor, Visitor, Careers & Admin)
// ========================================================
@Composable
fun OperationsHubTab(
    viewModel: AstraViewModel,
    tours: List<FactoryTourBook>,
    applications: List<CareerApplication>,
    quotes: List<QuoteRequest>,
    favorites: List<FavoriteSpacecraft>,
    notifications: List<NotificationLog>
) {
    var subSection by remember { mutableStateOf(0) } // 0: Visitor, 1: Careers, 2: Research & ESG, 3: Admin Console

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Selector Row
        Row(
            modifier = Modifier
                .fillHorizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Visitor Centre", "Careers Platform", "ESG Research", "Admin Platform").forEachIndexed { index, label ->
                FilterChip(
                    selected = subSection == index,
                    onClick = { subSection = index },
                    label = { Text(label) }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (subSection) {
                0 -> VisitorCenterSection(viewModel)
                1 -> CareersSection(viewModel)
                2 -> ResearchEsgSection()
                3 -> AdminPlatformSection(viewModel, tours, applications, quotes, favorites, notifications)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisitorCenterSection(viewModel: AstraViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "FACTORY TOURS & LAUNCH VIEWING BOARD",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            var visitorName by remember { mutableStateOf("") }
            var visitorEmail by remember { mutableStateOf("") }
            var guestCount by remember { mutableStateOf("1") }
            var tourDate by remember { mutableStateOf("12 Sept 2026") }
            var tourType by remember { mutableStateOf("Factory") }

            OutlinedTextField(
                value = visitorName,
                onValueChange = { visitorName = it },
                label = { Text("Visitor Full Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = visitorEmail,
                onValueChange = { visitorEmail = it },
                label = { Text("Visitor Email") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = guestCount,
                    onValueChange = { guestCount = it },
                    label = { Text("Guest Count") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = tourDate,
                    onValueChange = { tourDate = it },
                    label = { Text("Target Date") },
                    modifier = Modifier.weight(1.5f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Select Mission Tour Package", style = MaterialTheme.typography.bodySmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Factory Tour", "Mission Control Pass", "Launch viewing Spot").forEach { type ->
                        FilterChip(
                            selected = tourType == type,
                            onClick = { tourType = type },
                            label = { Text(type) }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    viewModel.bookTour(visitorName, visitorEmail, tourDate, guestCount.toIntOrNull() ?: 1, tourType)
                    visitorName = ""
                    visitorEmail = ""
                },
                enabled = visitorName.isNotBlank() && visitorEmail.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Lock In Booking Reservation")
            }
        }
    }
}

@Composable
fun CareersSection(viewModel: AstraViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "ASTRA BRITANNIA CAREERS MANIFEST",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            // Dynamic Form
            var applicantName by remember { mutableStateOf("") }
            var email by remember { mutableStateOf("") }
            var targetJob by remember { mutableStateOf(viewModel.careerList.first()) }
            var coverLetter by remember { mutableStateOf("") }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Select Open Positions Manifest", style = MaterialTheme.typography.bodySmall)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    viewModel.careerList.forEach { job ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { targetJob = job }
                                .background(
                                    if (targetJob == job) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    else Color.Transparent,
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = targetJob == job, onClick = { targetJob = job })
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(job, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = applicantName,
                onValueChange = { applicantName = it },
                label = { Text("Applicant Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Applicant Email") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = coverLetter,
                onValueChange = { coverLetter = it },
                label = { Text("Brief Statement / Cover Letter") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    viewModel.applyToCareer(applicantName, email, targetJob, coverLetter)
                    applicantName = ""
                    email = ""
                    coverLetter = ""
                },
                enabled = applicantName.isNotBlank() && email.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit Application to Operations")
            }
        }
    }
}

@Composable
fun ResearchEsgSection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ADVANCED RESEARCH DIVISIONS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                ResearchProjectItem("1. Nuclear Thermal Propulsion", "78% Complete", "Harwell Lab")
                ResearchProjectItem("2. Carbon-Composite Matrix Structural Shell", "92% Complete", "Belfast Assembly")
                ResearchProjectItem("3. Autonomous Orbital Docking AI", "Operational Beta", "Glasgow Division")
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "LSE SHAREHOLDER DECK & ESG RATINGS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("LSE Symbol: ASTB plc", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("ESG Rating: AAA (Top Percentile)", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("DIVIDEND VALUE", style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                        Text("£3.40 / share", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    }
                }

                // Financial Graph Canvas drawing
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(Color(0xFF040E20))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val path = Path().apply {
                            moveTo(0f, h * 0.8f)
                            lineTo(w * 0.2f, h * 0.7f)
                            lineTo(w * 0.4f, h * 0.5f)
                            lineTo(w * 0.6f, h * 0.55f)
                            lineTo(w * 0.8f, h * 0.3f)
                            lineTo(w, h * 0.15f)
                        }
                        drawPath(path, Color.Green.copy(alpha = 0.4f), style = Stroke(width = 3f))
                    }
                    Text(
                        text = "ASTB YEAR-OVER-YEAR PERFORMANCE",
                        color = Color.Green.copy(alpha = 0.5f),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        modifier = Modifier.align(Alignment.BottomStart).padding(4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ResearchProjectItem(title: String, progress: String, location: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text("Hub: $location", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(progress, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AdminPlatformSection(
    viewModel: AstraViewModel,
    tours: List<FactoryTourBook>,
    applications: List<CareerApplication>,
    quotes: List<QuoteRequest>,
    favorites: List<FavoriteSpacecraft>,
    notifications: List<NotificationLog>
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "ASTRA BRITANNIA MISSION CONTROL PANEL",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            // Statistics indicators
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStatCard("Tours", tours.size.toString(), modifier = Modifier.weight(1f))
                AdminStatCard("Quotes", quotes.size.toString(), modifier = Modifier.weight(1f))
                AdminStatCard("Jobs", applications.size.toString(), modifier = Modifier.weight(1f))
                AdminStatCard("Favs", favorites.size.toString(), modifier = Modifier.weight(1f))
            }

            Divider(color = MaterialTheme.colorScheme.surfaceVariant)

            // Listing of recorded tours
            Text("Active Factory Tour Registry", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (tours.isEmpty()) {
                Text("No visitors registered. Direct scheduling pending.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    tours.forEach { tour ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(tour.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text("${tour.tourType} - ${tour.tourDate} (${tour.guestCount} guests)", style = MaterialTheme.typography.bodySmall, fontSize = 10.sp)
                            }
                            Text("RESERVED", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Listing of quotes
            Text("Active Space Payload Bids", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (quotes.isEmpty()) {
                Text("No quote proposals calculated.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quotes.forEach { quote ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(quote.companyName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text("${quote.serviceType} (${quote.orbitType}) - ${quote.payloadWeightKg} kg", style = MaterialTheme.typography.bodySmall, fontSize = 10.sp)
                            }
                            Text(quote.priceEstimate, color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontSize = 9.sp, maxLines = 1)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
    }
}

// Custom horizontal scrolling row for chip tabs helper
fun Modifier.fillHorizontalScroll(scrollState: ScrollState): Modifier = this.horizontalScroll(scrollState)

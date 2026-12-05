package com.botory.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.botory.launcher.graphics.GraphicsConfig
import com.botory.launcher.graphics.GraphicsScreen

// =====================================================
// BOTORY LAUNCHER
// Main application controller
// =====================================================

private val Background = Color(0xFF101114)
private val SurfaceDark = Color(0xFF1B1D22)
private val Accent = Color(0xFF83D66B)
private val Muted = Color(0xFF92969F)

// =====================================================
// NAVIGATION
// =====================================================

enum class LauncherRoute {
    HOME,
    VERSIONS,
    SETTINGS,
    GRAPHICS,
    JAVA,
    MEMORY,
    DIRECTORY,
    RENDERERS,
    ABOUT
}

// =====================================================
// APPLICATION STATE
// =====================================================

class LauncherState {
    var currentRoute by mutableStateOf(LauncherRoute.HOME)

    var selectedVersion by mutableStateOf("1.21.4")

    var graphicsConfig by mutableStateOf(GraphicsConfig())

    var allocatedMemory by mutableIntStateOf(2048)

    var javaRuntime by mutableStateOf("Not installed")

    var gameDirectory by mutableStateOf("Default")

    var isLaunching by mutableStateOf(false)
}

// =====================================================
// MAIN ACTIVITY
// =====================================================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BotoryTheme {
                BotoryApp()
            }
        }
    }
}

// =====================================================
// THEME
// =====================================================

@Composable
fun BotoryTheme(content: @Composable () -> Unit) {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            onPrimary = Color.Black,
            background = Background,
            surface = SurfaceDark,
            onBackground = Color.White,
            onSurface = Color.White,
            secondary = Accent
        ),
        content = content
    )
}

// =====================================================
// APPLICATION
// =====================================================

@Composable
fun BotoryApp() {

    val state = remember {
        LauncherState()
    }

    val nativeStatus = remember {
        runCatching {
            NativeBridge.getEngineStatus()
        }.getOrDefault("Native engine unavailable")
    }

    Scaffold(
        containerColor = Background,

        bottomBar = {

            if (state.currentRoute in listOf(
                    LauncherRoute.HOME,
                    LauncherRoute.VERSIONS,
                    LauncherRoute.SETTINGS
                )
            ) {

                NavigationBar(
                    containerColor = SurfaceDark
                ) {

                    NavigationItem(
                        route = LauncherRoute.HOME,
                        current = state.currentRoute,
                        icon = Icons.Default.Home,
                        label = "Home"
                    ) {
                        state.currentRoute = it
                    }

                    NavigationItem(
                        route = LauncherRoute.VERSIONS,
                        current = state.currentRoute,
                        icon = Icons.Default.Extension,
                        label = "Versions"
                    ) {
                        state.currentRoute = it
                    }

                    NavigationItem(
                        route = LauncherRoute.SETTINGS,
                        current = state.currentRoute,
                        icon = Icons.Default.Settings,
                        label = "Settings"
                    ) {
                        state.currentRoute = it
                    }
                }
            }
        }

    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when (state.currentRoute) {

                LauncherRoute.HOME -> {
                    HomeScreen(
                        state = state,
                        nativeStatus = nativeStatus,
                        navigate = {
                            state.currentRoute = it
                        }
                    )
                }

                LauncherRoute.VERSIONS -> {
                    VersionsScreen(
                        selectedVersion = state.selectedVersion,
                        onSelect = {
                            state.selectedVersion = it
                            state.currentRoute = LauncherRoute.HOME
                        }
                    )
                }

                LauncherRoute.SETTINGS -> {
                    SettingsScreen(
                        navigate = {
                            state.currentRoute = it
                        }
                    )
                }

                LauncherRoute.GRAPHICS -> {
                    GraphicsScreen(
                        config = state.graphicsConfig,
                        onConfigChange = {
                            state.graphicsConfig = it
                        },
                        onBack = {
                            state.currentRoute = LauncherRoute.SETTINGS
                        }
                    )
                }

                LauncherRoute.JAVA -> {
                    JavaScreen(
                        runtime = state.javaRuntime,
                        onBack = {
                            state.currentRoute = LauncherRoute.SETTINGS
                        }
                    )
                }

                LauncherRoute.MEMORY -> {
                    MemoryScreen(
                        memory = state.allocatedMemory,
                        onMemoryChange = {
                            state.allocatedMemory = it
                        },
                        onBack = {
                            state.currentRoute = LauncherRoute.SETTINGS
                        }
                    )
                }

                LauncherRoute.DIRECTORY -> {
                    DirectoryScreen(
                        directory = state.gameDirectory,
                        onBack = {
                            state.currentRoute = LauncherRoute.SETTINGS
                        }
                    )
                }

                LauncherRoute.RENDERERS -> {
                    RendererScreen(
                        selected = state.graphicsConfig.renderer,
                        onSelect = { renderer ->
                            state.graphicsConfig =
                                state.graphicsConfig.copy(
                                    renderer = renderer
                                )

                            state.currentRoute = LauncherRoute.GRAPHICS
                        },
                        onBack = {
                            state.currentRoute = LauncherRoute.GRAPHICS
                        }
                    )
                }

                LauncherRoute.ABOUT -> {
                    AboutScreen(
                        onBack = {
                            state.currentRoute = LauncherRoute.SETTINGS
                        }
                    )
                }
            }
        }
    }
}

// =====================================================
// NAVIGATION ITEM
// =====================================================

@Composable
private fun NavigationItem(
    route: LauncherRoute,
    current: LauncherRoute,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onNavigate: (LauncherRoute) -> Unit
) {

    NavigationBarItem(
        selected = current == route,
        onClick = {
            onNavigate(route)
        },
        icon = {
            Icon(icon, contentDescription = label)
        },
        label = {
            Text(label)
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Accent,
            selectedTextColor = Accent,
            indicatorColor = Accent.copy(alpha = 0.12f)
        )
    )
}

// =====================================================
// HOME
// =====================================================

@Composable
fun HomeScreen(
    state: LauncherState,
    nativeStatus: String,
    navigate: (LauncherRoute) -> Unit
) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(vertical = 24.dp)
    ) {

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column {

                    Text(
                        "BOTORY",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 3.sp
                    )

                    Text(
                        "MINECRAFT JAVA LAUNCHER",
                        fontSize = 10.sp,
                        color = Muted,
                        letterSpacing = 2.sp
                    )
                }

                Icon(
                    Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = Accent,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        item {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF252D25)
                )
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(22.dp)
                ) {

                    Icon(
                        Icons.Default.Landscape,
                        contentDescription = null,
                        tint = Accent.copy(alpha = 0.25f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(100.dp)
                    )

                    Column(
                        modifier = Modifier.align(Alignment.BottomStart)
                    ) {

                        Text(
                            "YOUR WORLD.",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black
                        )

                        Text(
                            "Your adventure starts here.",
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item {
            SectionLabel("GAME CONFIGURATION")
        }

        item {

            DashboardCard(
                icon = Icons.Default.Extension,
                title = "Minecraft version",
                description = state.selectedVersion,
                onClick = {
                    navigate(LauncherRoute.VERSIONS)
                }
            )
        }

        item {

            DashboardCard(
                icon = Icons.Default.Memory,
                title = "Memory allocation",
                description = "${state.allocatedMemory} MB RAM",
                onClick = {
                    navigate(LauncherRoute.MEMORY)
                }
            )
        }

        item {
            SectionLabel("ENGINE STATUS")
        }

        item {

            DashboardCard(
                icon = Icons.Default.DeveloperBoard,
                title = "Native engine",
                description = nativeStatus,
                onClick = {
                    navigate(LauncherRoute.ABOUT)
                }
            )
        }

        item {

            DashboardCard(
                icon = Icons.Default.Tune,
                title = "Graphics renderer",
                description = state.graphicsConfig.renderer,
                onClick = {
                    navigate(LauncherRoute.GRAPHICS)
                }
            )
        }

        item {

            Button(
                onClick = {
                    // Connected to the future Minecraft launch system.
                    // Do not start a game until the runtime and game files
                    // have been installed and validated.
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                enabled = false,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    disabledContainerColor = Accent.copy(alpha = 0.35f)
                ),
                shape = RoundedCornerShape(17.dp)
            ) {

                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    "PLAY",
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
            }

            Text(
                "Game installation and Java runtime required.",
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// =====================================================
// VERSIONS
// =====================================================

@Composable
fun VersionsScreen(
    selectedVersion: String,
    onSelect: (String) -> Unit
) {

    val versions = listOf(
        "1.21.11",
        "1.21.10",
        "1.21.4",
        "1.20.4",
        "1.19.4",
        "1.18.2",
        "1.16.5",
        "1.12.2",
        "1.8.9"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            "Versions",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Minecraft installations",
            color = Muted
        )

        Spacer(Modifier.height(20.dp))

        versions.forEach { version ->

            DashboardCard(
                icon = Icons.Default.Extension,
                title = version,
                description = if (version == selectedVersion) {
                    "Currently selected"
                } else {
                    "Select version"
                },
                onClick = {
                    onSelect(version)
                }
            )
        }
    }
}

// =====================================================
// SETTINGS HUB
// =====================================================

@Composable
fun SettingsScreen(
    navigate: (LauncherRoute) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            "Settings",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Configure BotoryLauncher",
            color = Muted
        )

        Spacer(Modifier.height(22.dp))

        SettingsEntry(
            "Graphics",
            "Renderers, resolution and quality",
            Icons.Default.Tune
        ) {
            navigate(LauncherRoute.GRAPHICS)
        }

        SettingsEntry(
            "Renderer manager",
            "Manage graphics backends",
            Icons.Default.Memory
        ) {
            navigate(LauncherRoute.RENDERERS)
        }

        SettingsEntry(
            "Java runtime",
            "Manage Java installations",
            Icons.Default.Terminal
        ) {
            navigate(LauncherRoute.JAVA)
        }

        SettingsEntry(
            "Memory allocation",
            "Configure Minecraft RAM",
            Icons.Default.Storage
        ) {
            navigate(LauncherRoute.MEMORY)
        }

        SettingsEntry(
            "Game directory",
            "Minecraft files and instances",
            Icons.Default.Folder
        ) {
            navigate(LauncherRoute.DIRECTORY)
        }

        SettingsEntry(
            "About Botory",
            "Version and license information",
            Icons.Default.Info
        ) {
            navigate(LauncherRoute.ABOUT)
        }
    }
}

// =====================================================
// JAVA RUNTIME
// =====================================================

@Composable
fun JavaScreen(
    runtime: String,
    onBack: () -> Unit
) {

    SubScreen("Java Runtime", onBack) {

        DashboardCard(
            Icons.Default.Terminal,
            "Current runtime",
            runtime,
            {}
        )

        DashboardCard(
            Icons.Default.Download,
            "Install Java 8 / 17 / 21",
            "Runtime manager coming next",
            {}
        )
    }
}

// =====================================================
// MEMORY
// =====================================================

@Composable
fun MemoryScreen(
    memory: Int,
    onMemoryChange: (Int) -> Unit,
    onBack: () -> Unit
) {

    SubScreen("Memory allocation", onBack) {

        Text(
            "$memory MB",
            color = Accent,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Slider(
            value = memory.toFloat(),
            onValueChange = {
                onMemoryChange(it.toInt())
            },
            valueRange = 512f..8192f,
            colors = SliderDefaults.colors(
                thumbColor = Accent,
                activeTrackColor = Accent
            )
        )

        Text(
            "Available memory depends on your device.",
            color = Muted,
            fontSize = 12.sp
        )
    }
}

// =====================================================
// DIRECTORY
// =====================================================

@Composable
fun DirectoryScreen(
    directory: String,
    onBack: () -> Unit
) {

    SubScreen("Game directory", onBack) {

        DashboardCard(
            Icons.Default.Folder,
            "Current directory",
            directory,
            {}
        )

        DashboardCard(
            Icons.Default.CreateNewFolder,
            "Choose directory",
            "Directory picker integration coming next",
            {}
        )
    }
}

// =====================================================
// RENDERER MANAGER
// =====================================================

@Composable
fun RendererScreen(
    selected: String,
    onSelect: (String) -> Unit,
    onBack: () -> Unit
) {

    val renderers = listOf(
        "GL4ES",
        "LTW",
        "Zink",
        "VirGL",
        "Default"
    )

    SubScreen("Renderer manager", onBack) {

        renderers.forEach { renderer ->

            DashboardCard(
                icon = Icons.Default.Memory,
                title = renderer,
                description = if (selected == renderer) {
                    "Selected"
                } else {
                    "Select renderer"
                },
                onClick = {
                    onSelect(renderer)
                }
            )
        }
    }
}

// =====================================================
// ABOUT
// =====================================================

@Composable
fun AboutScreen(onBack: () -> Unit) {

    SubScreen("About Botory", onBack) {

        Text(
            "BOTORY LAUNCHER",
            fontSize = 25.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )

        Text(
            "Minecraft Java Edition launcher for Android",
            color = Muted
        )

        Spacer(Modifier.height(15.dp))

        DashboardCard(
            Icons.Default.Code,
            "Native engine",
            "Kotlin + C + C++ + CMake",
            {}
        )

        DashboardCard(
            Icons.Default.Info,
            "Version",
            "1.0.0",
            {}
        )
    }
}

// =====================================================
// REUSABLE COMPONENTS
// =====================================================

@Composable
fun DashboardCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 11.dp)
            .clickable {
                onClick()
            },
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        ),
        shape = RoundedCornerShape(17.dp)
    ) {

        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = Accent,
                modifier = Modifier.size(25.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    title,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    description,
                    color = Muted,
                    fontSize = 12.sp
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Muted
            )
        }
    }
}

@Composable
fun SettingsEntry(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {

    DashboardCard(
        icon = icon,
        title = title,
        description = description,
        onClick = onClick
    )
}

@Composable
fun SectionLabel(title: String) {

    Text(
        title,
        color = Muted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp
    )
}

@Composable
fun SubScreen(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Text(
                title,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(20.dp))

        content()
    }
}

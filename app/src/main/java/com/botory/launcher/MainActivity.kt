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

private val Background = Color(0xFF101114)
private val SurfaceDark = Color(0xFF1B1D22)
private val Accent = Color(0xFF83D66B)
private val Muted = Color(0xFF92969F)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BotoryTheme {
                LauncherScreen()
            }
        }
    }
}

@Composable
fun BotoryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            onPrimary = Color.Black,
            background = Background,
            surface = SurfaceDark,
            onBackground = Color.White,
            onSurface = Color.White
        ),
        content = content
    )
}

@Composable
fun LauncherScreen() {
    var selectedTab by remember { mutableStateOf("Home") }
    var selectedVersion by remember { mutableStateOf("1.21.4") }
    var showVersions by remember { mutableStateOf(false) }

    val nativeStatus = remember {
        runCatching {
            NativeBridge.getEngineStatus()
        }.getOrDefault("Native engine unavailable")
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                contentColor = Color.White
            ) {
                val tabs = listOf(
                    "Home" to Icons.Default.Home,
                    "Versions" to Icons.Default.Extension,
                    "Settings" to Icons.Default.Settings
                )

                tabs.forEach { (name, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == name,
                        onClick = { selectedTab = name },
                        icon = {
                            Icon(icon, contentDescription = name)
                        },
                        label = { Text(name) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Accent,
                            selectedTextColor = Accent,
                            indicatorColor = Accent.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }
    ) { padding ->

        when (selectedTab) {
            "Home" -> HomeScreen(
                modifier = Modifier.padding(padding),
                version = selectedVersion,
                nativeStatus = nativeStatus,
                onVersionClick = { showVersions = true }
            )

            "Versions" -> VersionsScreen(
                modifier = Modifier.padding(padding),
                selectedVersion = selectedVersion,
                onSelect = {
                    selectedVersion = it
                    selectedTab = "Home"
                }
            )

            "Settings" -> SettingsScreen(
                modifier = Modifier.padding(padding)
            )
        }

        if (showVersions) {
            VersionDialog(
                selectedVersion = selectedVersion,
                onDismiss = { showVersions = false },
                onSelect = {
                    selectedVersion = it
                    showVersions = false
                }
            )
        }
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    version: String,
    nativeStatus: String,
    onVersionClick: () -> Unit
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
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
                        fontSize = 25.sp,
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

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(SurfaceDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Accent
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(
                        Color(0xFF252D25),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(22.dp)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    Text(
                        "YOUR WORLD.",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        "Your Minecraft adventure starts here.",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }

                Icon(
                    Icons.Default.Landscape,
                    contentDescription = null,
                    tint = Accent.copy(alpha = 0.25f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(95.dp)
                )
            }
        }

        item {
            Text(
                "GAME CONFIGURATION",
                color = Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onVersionClick() },
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceDark
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Extension,
                        contentDescription = null,
                        tint = Accent,
                        modifier = Modifier.size(28.dp)
                    )

                    Spacer(Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Minecraft version",
                            color = Muted,
                            fontSize = 12.sp
                        )

                        Text(
                            version,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = "Select version",
                        tint = Muted
                    )
                }
            }
        }

        item {
            Text(
                "NATIVE ENGINE",
                color = Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceDark
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(9.dp)
                                .background(Accent, CircleShape)
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            "C / C++ ENGINE",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        nativeStatus,
                        color = Muted,
                        fontSize = 12.sp
                    )

                    Text(
                        "Android native integration",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    // Minecraft launch implementation comes next.
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(17.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    contentColor = Color.Black
                )
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = null
                )

                Spacer(Modifier.width(9.dp))

                Text(
                    "PLAY",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
            }
        }

        item {
            Text(
                "BOTORY LAUNCHER  •  VERSION 1.0.0",
                color = Muted,
                fontSize = 10.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun VersionsScreen(
    modifier: Modifier = Modifier,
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
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            "Versions",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Select your Minecraft installation",
            color = Muted
        )

        Spacer(Modifier.height(20.dp))

        versions.forEach { version ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clickable { onSelect(version) },
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceDark
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Extension,
                        contentDescription = null,
                        tint = Accent
                    )

                    Spacer(Modifier.width(14.dp))

                    Text(
                        version,
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.SemiBold
                    )

                    if (version == selectedVersion) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = Accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            "Settings",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(22.dp))

        SettingItem(
            "Java runtime",
            "Manage installed Java versions"
        )

        SettingItem(
            "Memory allocation",
            "Configure Minecraft RAM"
        )

        SettingItem(
            "Graphics renderer",
            "Configure GL4ES and other renderers"
        )

        SettingItem(
            "Game directory",
            "Manage Minecraft files"
        )

        SettingItem(
            "About Botory",
            "Launcher information and licenses"
        )
    }
}

@Composable
fun SettingItem(
    title: String,
    description: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        ),
        shape = RoundedCornerShape(15.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                title,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(5.dp))

            Text(
                description,
                color = Muted,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun VersionDialog(
    selectedVersion: String,
    onDismiss: () -> Unit,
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

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text("Select version")
        },
        text = {
            Column {
                versions.forEach { version ->
                    TextButton(
                        onClick = { onSelect(version) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            version,
                            color = if (version == selectedVersion) {
                                Accent
                            } else {
                                Color.White
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

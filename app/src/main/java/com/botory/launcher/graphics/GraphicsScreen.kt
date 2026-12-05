package com.botory.launcher.graphics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
private val CardColor = Color(0xFF1B1D22)
private val Accent = Color(0xFF83D66B)
private val Secondary = Color(0xFF92969F)

@Composable
fun GraphicsScreen(
    config: GraphicsConfig,
    onConfigChange: (GraphicsConfig) -> Unit,
    onBack: () -> Unit
) {

    var rendererMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Spacer(Modifier.width(8.dp))

            Column {
                Text(
                    "Graphics",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Configure your Minecraft renderer",
                    color = Secondary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(25.dp))

        SectionTitle("RENDERER")

        Card(
            colors = CardDefaults.cardColors(
                containerColor = CardColor
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                Modifier.padding(18.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.Memory,
                        contentDescription = null,
                        tint = Accent,
                        modifier = Modifier.size(26.dp)
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(
                        Modifier.weight(1f)
                    ) {
                        Text(
                            "Graphics renderer",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            config.renderer,
                            color = Accent,
                            fontSize = 12.sp
                        )
                    }

                    IconButton(
                        onClick = {
                            rendererMenu = true
                        }
                    ) {
                        Icon(
                            Icons.Default.ExpandMore,
                            contentDescription = "Select renderer",
                            tint = Color.White
                        )
                    }
                }

                DropdownMenu(
                    expanded = rendererMenu,
                    onDismissRequest = {
                        rendererMenu = false
                    }
                ) {

                    GraphicsOptions.renderers.forEach { renderer ->

                        DropdownMenuItem(
                            text = {
                                Text(renderer)
                            },
                            onClick = {
                                onConfigChange(
                                    config.copy(renderer = renderer)
                                )

                                rendererMenu = false
                            },
                            leadingIcon = {
                                if (renderer == config.renderer) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Accent
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        SectionTitle("DISPLAY")

        SettingCard {

            Column {

                SettingHeader(
                    title = "Resolution scale",
                    subtitle = "Adjust Minecraft rendering resolution"
                )

                Text(
                    "${config.resolution}%",
                    color = Accent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Slider(
                    value = config.resolution.toFloat(),
                    onValueChange = {
                        onConfigChange(
                            config.copy(resolution = it.toInt())
                        )
                    },
                    valueRange = 25f..200f,
                    colors = SliderDefaults.colors(
                        thumbColor = Accent,
                        activeTrackColor = Accent
                    )
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("25%", color = Secondary, fontSize = 11.sp)
                    Text("200%", color = Secondary, fontSize = 11.sp)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        SettingCard {

            Column {

                SettingHeader(
                    title = "FPS limit",
                    subtitle = "Maximum game frame rate"
                )

                GraphicsOptions.fpsLimits.forEach { fps ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onConfigChange(
                                    config.copy(fpsLimit = fps)
                                )
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            "$fps FPS",
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )

                        RadioButton(
                            selected = config.fpsLimit == fps,
                            onClick = {
                                onConfigChange(
                                    config.copy(fpsLimit = fps)
                                )
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Accent
                            )
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        SectionTitle("QUALITY")

        SettingCard {

            GraphicsSwitch(
                title = "Fancy graphics",
                subtitle = "Enable enhanced graphics",
                checked = config.fancyGraphics
            ) {
                onConfigChange(
                    config.copy(fancyGraphics = it)
                )
            }

            Divider(color = Color.White.copy(alpha = 0.06f))

            GraphicsSwitch(
                title = "Smooth lighting",
                subtitle = "Enable smooth environmental lighting",
                checked = config.smoothLighting
            ) {
                onConfigChange(
                    config.copy(smoothLighting = it)
                )
            }

            Divider(color = Color.White.copy(alpha = 0.06f))

            GraphicsSwitch(
                title = "VBO",
                subtitle = "Use vertex buffer objects",
                checked = config.enableVbo
            ) {
                onConfigChange(
                    config.copy(enableVbo = it)
                )
            }

            Divider(color = Color.White.copy(alpha = 0.06f))

            GraphicsSwitch(
                title = "High quality textures",
                subtitle = "Prefer higher quality textures",
                checked = config.useHighQualityTextures
            ) {
                onConfigChange(
                    config.copy(useHighQualityTextures = it)
                )
            }
        }

        Spacer(Modifier.height(25.dp))

        SectionTitle("ADVANCED")

        SettingCard {

            GraphicsSwitch(
                title = "VSync",
                subtitle = "Synchronize rendering with display refresh",
                checked = config.forceVsync
            ) {
                onConfigChange(
                    config.copy(forceVsync = it)
                )
            }
        }

        Spacer(Modifier.height(25.dp))

        Button(
            onClick = {
                onConfigChange(GraphicsConfig())
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CardColor
            ),
            shape = RoundedCornerShape(15.dp)
        ) {

            Icon(
                Icons.Default.RestartAlt,
                contentDescription = null
            )

            Spacer(Modifier.width(8.dp))

            Text(
                "Reset graphics settings",
                color = Color.White
            )
        }

        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        color = Secondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
private fun SettingCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = CardColor
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
private fun SettingHeader(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier.padding(bottom = 12.dp)
    ) {
        Text(
            title,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Text(
            subtitle,
            color = Secondary,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun GraphicsSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                title,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                subtitle,
                color = Secondary,
                fontSize = 11.sp
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = Accent
            )
        )
    }
}

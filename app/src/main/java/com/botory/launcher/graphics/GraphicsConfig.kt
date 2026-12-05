package com.botory.launcher.graphics

data class GraphicsConfig(
    val renderer: String = "GL4ES",
    val resolution: Int = 100,
    val fpsLimit: Int = 60,
    val forceVsync: Boolean = true,
    val fancyGraphics: Boolean = false,
    val smoothLighting: Boolean = false,
    val enableVbo: Boolean = true,
    val useHighQualityTextures: Boolean = false
)

object GraphicsOptions {

    val renderers = listOf(
        "GL4ES",
        "LTW",
        "Zink",
        "VirGL",
        "Default"
    )

    val resolutions = listOf(
        25,
        50,
        75,
        100,
        125,
        150,
        200
    )

    val fpsLimits = listOf(
        30,
        45,
        60,
        90,
        120,
        144,
        240
    )
}

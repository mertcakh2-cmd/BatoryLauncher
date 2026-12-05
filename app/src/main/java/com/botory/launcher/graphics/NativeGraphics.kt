package com.botory.launcher.graphics

import android.content.Context
import com.botory.launcher.NativeBridge
import java.io.File

object NativeGraphics {

    fun getRendererDirectory(context: Context): File {
        return File(context.filesDir, "renderers")
    }

    fun select(
        context: Context,
        renderer: String
    ): Boolean {

        val directory = getRendererDirectory(context)

        if (!directory.exists()) {
            directory.mkdirs()
        }

        return NativeBridge.selectRenderer(
            renderer,
            directory.absolutePath
        )
    }

    fun getStatus(): String {
        return runCatching {
            NativeBridge.getRendererStatus()
        }.getOrDefault("Native graphics unavailable")
    }

    fun getSelected(): String {
        return runCatching {
            NativeBridge.getSelectedRenderer()
        }.getOrDefault("DEFAULT")
    }

    fun unload() {
        runCatching {
            NativeBridge.unloadRenderer()
        }
    }
}

package com.botory.launcher

object NativeBridge {

    init {
        System.loadLibrary("botory")
    }

    external fun getNativeVersion(): String

    external fun getEngineStatus(): String

    external fun initializeEngine(): Boolean

    external fun getArchitecture(): String
}

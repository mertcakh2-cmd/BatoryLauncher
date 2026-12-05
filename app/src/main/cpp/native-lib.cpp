#include <jni.h>
#include <string>

#include "graphics/renderer_manager.h"

extern "C" {

JNIEXPORT jstring JNICALL
Java_com_botory_launcher_NativeBridge_getNativeVersion(
    JNIEnv* env,
    jobject
) {
    return env->NewStringUTF("Botory Native Engine 2.0");
}

JNIEXPORT jstring JNICALL
Java_com_botory_launcher_NativeBridge_getEngineStatus(
    JNIEnv* env,
    jobject
) {
    return env->NewStringUTF(
        "Botory C/C++ engine initialized"
    );
}

JNIEXPORT jboolean JNICALL
Java_com_botory_launcher_NativeBridge_initializeEngine(
    JNIEnv*,
    jobject
) {
    return JNI_TRUE;
}

JNIEXPORT jstring JNICALL
Java_com_botory_launcher_NativeBridge_getArchitecture(
    JNIEnv* env,
    jobject
) {

#if defined(__aarch64__)
    return env->NewStringUTF("ARM64");
#elif defined(__x86_64__)
    return env->NewStringUTF("x86_64");
#else
    return env->NewStringUTF("Unknown");
#endif

}

JNIEXPORT jboolean JNICALL
Java_com_botory_launcher_NativeBridge_selectRenderer(
    JNIEnv* env,
    jobject,
    jstring renderer,
    jstring directory
) {

    const char* rendererChars =
        env->GetStringUTFChars(renderer, nullptr);

    const char* directoryChars =
        env->GetStringUTFChars(directory, nullptr);

    bool result = BotoryGraphics::initialize(
        rendererChars,
        directoryChars
    );

    env->ReleaseStringUTFChars(renderer, rendererChars);
    env->ReleaseStringUTFChars(directory, directoryChars);

    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jstring JNICALL
Java_com_botory_launcher_NativeBridge_getRendererStatus(
    JNIEnv* env,
    jobject
) {

    std::string status =
        BotoryGraphics::getStatus();

    return env->NewStringUTF(status.c_str());
}

JNIEXPORT jstring JNICALL
Java_com_botory_launcher_NativeBridge_getSelectedRenderer(
    JNIEnv* env,
    jobject
) {

    std::string renderer =
        BotoryGraphics::getSelectedRenderer();

    return env->NewStringUTF(renderer.c_str());
}

JNIEXPORT void JNICALL
Java_com_botory_launcher_NativeBridge_unloadRenderer(
    JNIEnv*,
    jobject
) {
    BotoryGraphics::shutdown();
}

}

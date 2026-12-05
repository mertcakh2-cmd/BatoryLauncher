#include <jni.h>
#include <string>

extern "C" {
    const char* botory_core_status();
    const char* botory_architecture();
    int botory_initialize();
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_botory_launcher_NativeBridge_getNativeVersion(
        JNIEnv* env,
        jobject) {

    return env->NewStringUTF("Botory Native Engine 1.0.0");
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_botory_launcher_NativeBridge_getEngineStatus(
        JNIEnv* env,
        jobject) {

    return env->NewStringUTF(botory_core_status());
}

extern "C"
JNIEXPORT jboolean JNICALL
Java_com_botory_launcher_NativeBridge_initializeEngine(
        JNIEnv* env,
        jobject) {

    return botory_initialize() == 0
        ? JNI_TRUE
        : JNI_FALSE;
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_botory_launcher_NativeBridge_getArchitecture(
        JNIEnv* env,
        jobject) {

    return env->NewStringUTF(botory_architecture());
}

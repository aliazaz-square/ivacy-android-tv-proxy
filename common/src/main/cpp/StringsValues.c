#include <jni.h>

JNIEXPORT jstring JNICALL
Java_com_purevpn_common_StringsValues_getMixpanelKeyRelease(JNIEnv *env, jobject instance) {
    return (*env)->NewStringUTF(env, "0f2e8ba3e39bda1226054ba0b84c7146");
}

JNIEXPORT jstring JNICALL
Java_com_purevpn_common_StringsValues_getMixpanelKeyDebug(JNIEnv *env, jobject instance) {
    return (*env)->NewStringUTF(env, "78deda697c3bbf5d01fcd3e0f36aa47d");
}

JNIEXPORT jstring JNICALL
Java_com_purevpn_common_StringsValues_getSalt(JNIEnv *env, jclass type) {
    return (*env)->NewStringUTF(env, "*PVPN123#");
}


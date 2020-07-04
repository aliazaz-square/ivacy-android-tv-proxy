#include <jni.h>


JNIEXPORT jstring JNICALL
Java_com_ivacy_StringsValues_getMixpanelKeyProduction(JNIEnv *env,
                                                      jobject instance) {

    return (*env)->NewStringUTF(env, "c576a9b2fd16baa82dbaf8d157e5ed91");

}

JNIEXPORT jstring JNICALL
Java_com_ivacy_StringsValues_getMixpanelKeyStaging(JNIEnv *env,
                                                   jobject instance) {

    return (*env)->NewStringUTF(env, "e0ff2625c37eb556911bf0ce8b9d244e");
    // return (*env)->NewStringUTF(env, "9bb618e2d9fcad66b66d1815671c43ee");

}

JNIEXPORT jstring JNICALL
Java_com_ivacy_StringsValues_getSignatureSalt(JNIEnv *env, jclass type) {

    // TODO
    return (*env)->NewStringUTF(env, "ivacy");
}

JNIEXPORT jstring JNICALL
Java_com_ivacy_StringsValues_getTokenSalt(JNIEnv *env, jclass type) {

    // TODO
    return (*env)->NewStringUTF(env, "9It_S0E7~9/+ajS");
}


JNIEXPORT jstring JNICALL
Java_com_ivacy_StringsValues_getVPNSDKSecret(JNIEnv *env,
                                             jobject instance) {


    return (*env)->NewStringUTF(env, "9f9ff40e2ef54956465205aee3fe4d2358134db6");

}
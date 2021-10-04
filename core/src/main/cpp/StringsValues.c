#include <jni.h>
#include <jni.h>


JNIEXPORT jstring

JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getMixpanelKeyProduction(JNIEnv *env, jobject thiz) {
    return (*env)->NewStringUTF(env, "c576a9b2fd16baa82dbaf8d157e5ed91");
}

JNIEXPORT jstring

JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getMixpanelKeyStaging(JNIEnv *env,
                                                   jobject instance) {

    return (*env)->NewStringUTF(env, "e0ff2625c37eb556911bf0ce8b9d244e");
    // return (*env)->NewStringUTF(env, "9bb618e2d9fcad66b66d1815671c43ee");

}

JNIEXPORT jstring

JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getSignatureSalt(JNIEnv *env, jobject thiz) {
    return (*env)->NewStringUTF(env, "!V<+$!&9@t#+$@|");
}

    JNIEXPORT jstring

JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getTokenSalt(JNIEnv *env, jobject thiz) {
    return (*env)->NewStringUTF(env, "9It_S0E7~9/+ajS");
}

JNIEXPORT jstring JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getVPNSDKSecret(JNIEnv *env,
                                             jobject instance) {


    return (*env)->NewStringUTF(env, "9f9ff40e2ef54956465205aee3fe4d2358134db6");

}

JNIEXPORT jstring

JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getIVCSecret(JNIEnv *env,
                                          jobject instance) {

    return (*env)->NewStringUTF(env, "3bb283bcbce94690297ce68c80f4ffdc7478c219160e8dd1b45d76d9ea25f39c");

}

JNIEXPORT jstring

JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getPESalt(JNIEnv *env,
                                       jobject instance) {

    return (*env)->NewStringUTF(env, "+PE$-IV@CY-2k19+");

}

JNIEXPORT jstring

JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getIVK(JNIEnv *env,
                                    jobject instance) {

    return (*env)->NewStringUTF(env, "C4CBEC35CABCFAC35DCFA53ABDCA56CA");

}

JNIEXPORT jstring

JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getHXK(JNIEnv *env,
                                    jobject instance) {

    return (*env)->NewStringUTF(env, "89AFBECE78DBCE8ACDFE67ABAC98ACA78ACE6DE7A3BA97ECADA6AE5CA56AEC3C");

}

JNIEXPORT jstring

JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getIVCClient(JNIEnv *env,
                                          jobject instance) {

    return (*env)->NewStringUTF(env, "ee768a67-76bb-490b-8771-1766e601aebc");

}

JNIEXPORT jstring

JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getIVCScope(JNIEnv *env,
                                         jobject instance) {

    return (*env)->NewStringUTF(env, "Ivacy");

}

JNIEXPORT jstring

JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getIVCGrant(JNIEnv *env,
                                         jobject instance) {

    return (*env)->NewStringUTF(env, "client_credentials");

}

JNIEXPORT jstring JNICALL
Java_com_ivacy_core_helper_StringValuesHelper_getSalt(JNIEnv *env, jobject thiz) {
    return (*env)->NewStringUTF(env, "*PVPN123#");

}
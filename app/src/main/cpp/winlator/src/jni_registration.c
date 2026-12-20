#include <jni.h>
#include <android/log.h>

#define LOG_TAG "WinlatorJNI"

// Methods annotated with @CriticalNative cannot rely on the dynamic JNI linker
// on Android 8-11. ART's generic JNI lookup aborts with
// "Check failed: m->IsNative()" the first time such a method is called, because
// the unresolved critical-native stub cannot recover the real method.
// Register them explicitly from JNI_OnLoad instead.

extern JNIEXPORT jint JNICALL Java_com_winlator_core_GPUHelper_vkGetApiVersion(void);

extern JNIEXPORT void JNICALL Java_com_winlator_xconnector_XConnectorEpoll_closeFd(jint fd);

extern JNIEXPORT jbyte JNICALL Java_com_winlator_xconnector_XInputStream_readByte(jlong nativePtr);
extern JNIEXPORT jshort JNICALL Java_com_winlator_xconnector_XInputStream_readShort(jlong nativePtr);
extern JNIEXPORT jint JNICALL Java_com_winlator_xconnector_XInputStream_readInt(jlong nativePtr);
extern JNIEXPORT jlong JNICALL Java_com_winlator_xconnector_XInputStream_readLong(jlong nativePtr);
extern JNIEXPORT void JNICALL Java_com_winlator_xconnector_XInputStream_skip(jlong nativePtr, jint length);
extern JNIEXPORT jint JNICALL Java_com_winlator_xconnector_XInputStream_available(jlong nativePtr);
extern JNIEXPORT jint JNICALL Java_com_winlator_xconnector_XInputStream_readMoreData(
    jlong nativePtr, jboolean canReceiveAncillaryMessages);
extern JNIEXPORT jint JNICALL Java_com_winlator_xconnector_XInputStream_getActivePosition(jlong nativePtr);
extern JNIEXPORT void JNICALL Java_com_winlator_xconnector_XInputStream_setActivePosition(
    jlong nativePtr, jint activePosition);
extern JNIEXPORT jint JNICALL Java_com_winlator_xconnector_XInputStream_getAncillaryFd(jlong nativePtr);
extern JNIEXPORT void JNICALL Java_com_winlator_xconnector_XInputStream_destroy(jlong nativePtr);

extern JNIEXPORT void JNICALL Java_com_winlator_xconnector_XOutputStream_setAncillaryFd(
    jlong nativePtr, jint ancillaryFd);
extern JNIEXPORT void JNICALL Java_com_winlator_xconnector_XOutputStream_writeByte(
    jlong nativePtr, jbyte value);
extern JNIEXPORT void JNICALL Java_com_winlator_xconnector_XOutputStream_writeShort(
    jlong nativePtr, jshort value);
extern JNIEXPORT void JNICALL Java_com_winlator_xconnector_XOutputStream_writeInt(
    jlong nativePtr, jint value);
extern JNIEXPORT void JNICALL Java_com_winlator_xconnector_XOutputStream_writeLong(
    jlong nativePtr, jlong value);
extern JNIEXPORT void JNICALL Java_com_winlator_xconnector_XOutputStream_writePad(
    jlong nativePtr, jint length);
extern JNIEXPORT jboolean JNICALL Java_com_winlator_xconnector_XOutputStream_sendData(jlong nativePtr);
extern JNIEXPORT void JNICALL Java_com_winlator_xconnector_XOutputStream_destroy(jlong nativePtr);
extern JNIEXPORT jint JNICALL Java_com_winlator_xconnector_XOutputStream_length(jlong nativePtr);

static const JNINativeMethod gpuHelperMethods[] = {
    {"vkGetApiVersion", "()I", (void*)Java_com_winlator_core_GPUHelper_vkGetApiVersion},
};

static const JNINativeMethod xConnectorEpollMethods[] = {
    {"closeFd", "(I)V", (void*)Java_com_winlator_xconnector_XConnectorEpoll_closeFd},
};

static const JNINativeMethod xInputStreamMethods[] = {
    {"readByte", "(J)B", (void*)Java_com_winlator_xconnector_XInputStream_readByte},
    {"readShort", "(J)S", (void*)Java_com_winlator_xconnector_XInputStream_readShort},
    {"readInt", "(J)I", (void*)Java_com_winlator_xconnector_XInputStream_readInt},
    {"readLong", "(J)J", (void*)Java_com_winlator_xconnector_XInputStream_readLong},
    {"skip", "(JI)V", (void*)Java_com_winlator_xconnector_XInputStream_skip},
    {"available", "(J)I", (void*)Java_com_winlator_xconnector_XInputStream_available},
    {"readMoreData", "(JZ)I", (void*)Java_com_winlator_xconnector_XInputStream_readMoreData},
    {"getActivePosition", "(J)I", (void*)Java_com_winlator_xconnector_XInputStream_getActivePosition},
    {"setActivePosition", "(JI)V", (void*)Java_com_winlator_xconnector_XInputStream_setActivePosition},
    {"getAncillaryFd", "(J)I", (void*)Java_com_winlator_xconnector_XInputStream_getAncillaryFd},
    {"destroy", "(J)V", (void*)Java_com_winlator_xconnector_XInputStream_destroy},
};

static const JNINativeMethod xOutputStreamMethods[] = {
    {"setAncillaryFd", "(JI)V", (void*)Java_com_winlator_xconnector_XOutputStream_setAncillaryFd},
    {"writeByte", "(JB)V", (void*)Java_com_winlator_xconnector_XOutputStream_writeByte},
    {"writeShort", "(JS)V", (void*)Java_com_winlator_xconnector_XOutputStream_writeShort},
    {"writeInt", "(JI)V", (void*)Java_com_winlator_xconnector_XOutputStream_writeInt},
    {"writeLong", "(JJ)V", (void*)Java_com_winlator_xconnector_XOutputStream_writeLong},
    {"writePad", "(JI)V", (void*)Java_com_winlator_xconnector_XOutputStream_writePad},
    {"sendData", "(J)Z", (void*)Java_com_winlator_xconnector_XOutputStream_sendData},
    {"destroy", "(J)V", (void*)Java_com_winlator_xconnector_XOutputStream_destroy},
    {"length", "(J)I", (void*)Java_com_winlator_xconnector_XOutputStream_length},
};

static int registerNativeMethods(JNIEnv* env, const char* className,
                                 const JNINativeMethod* methods, int methodCount) {
    jclass clazz = (*env)->FindClass(env, className);
    if (clazz == NULL) {
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "Failed to find class %s", className);
        return 0;
    }

    if ((*env)->RegisterNatives(env, clazz, methods, methodCount) != JNI_OK) {
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG,
                            "Failed to register native methods for %s", className);
        return 0;
    }

    return 1;
}

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void* reserved) {
    JNIEnv* env;
    if ((*vm)->GetEnv(vm, (void**)&env, JNI_VERSION_1_6) != JNI_OK) return JNI_ERR;

    if (!registerNativeMethods(env, "com/winlator/core/GPUHelper",
                               gpuHelperMethods,
                               (int)(sizeof(gpuHelperMethods) / sizeof(gpuHelperMethods[0])))) {
        return JNI_ERR;
    }

    if (!registerNativeMethods(env, "com/winlator/xconnector/XConnectorEpoll",
                               xConnectorEpollMethods,
                               (int)(sizeof(xConnectorEpollMethods) / sizeof(xConnectorEpollMethods[0])))) {
        return JNI_ERR;
    }

    if (!registerNativeMethods(env, "com/winlator/xconnector/XInputStream",
                               xInputStreamMethods,
                               (int)(sizeof(xInputStreamMethods) / sizeof(xInputStreamMethods[0])))) {
        return JNI_ERR;
    }

    if (!registerNativeMethods(env, "com/winlator/xconnector/XOutputStream",
                               xOutputStreamMethods,
                               (int)(sizeof(xOutputStreamMethods) / sizeof(xOutputStreamMethods[0])))) {
        return JNI_ERR;
    }

    return JNI_VERSION_1_6;
}

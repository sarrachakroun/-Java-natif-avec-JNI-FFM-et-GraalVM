#include <jni.h>
#include <stdlib.h>
#include "SigJNI.h"

// Déclarations des fonctions C du fichier sig.c
double hyp(double a, double b);
double avg(double *x, int n);
double var(double *x, int n);
void convolve(double *s, int ns, double *k, int nk, double *out);

// ----- JNI IMPLEMENTATION -----

JNIEXPORT jdouble JNICALL
Java_SigJNI_hyp(JNIEnv *env, jclass cls, jdouble a, jdouble b) {
    return hyp(a, b);
}

JNIEXPORT jdouble JNICALL
Java_SigJNI_avg(JNIEnv *env, jclass cls, jdoubleArray arr) {
    int n = (*env)->GetArrayLength(env, arr);

    jdouble *ptr = (*env)->GetDoubleArrayElements(env, arr, 0);

    double result = avg(ptr, n);

    (*env)->ReleaseDoubleArrayElements(env, arr, ptr, 0);

    return result;
}

JNIEXPORT jdouble JNICALL
Java_SigJNI_var(JNIEnv *env, jclass cls, jdoubleArray arr) {
    int n = (*env)->GetArrayLength(env, arr);

    jdouble *ptr = (*env)->GetDoubleArrayElements(env, arr, 0);

    double result = var(ptr, n);

    (*env)->ReleaseDoubleArrayElements(env, arr, ptr, 0);

    return result;
}

JNIEXPORT jdoubleArray JNICALL
Java_SigJNI_convolve(JNIEnv *env, jclass cls,
                     jdoubleArray s, jdoubleArray k) {

    int ns = (*env)->GetArrayLength(env, s);
    int nk = (*env)->GetArrayLength(env, k);

    jdouble *ps = (*env)->GetDoubleArrayElements(env, s, 0);
    jdouble *pk = (*env)->GetDoubleArrayElements(env, k, 0);

    // sortie Java
    jdoubleArray out = (*env)->NewDoubleArray(env, ns);

    // buffer C
    jdouble *po = malloc(sizeof(double) * ns);

    // exécuter la convolution C
    convolve(ps, ns, pk, nk, po);

    // recopier vers tableau Java
    (*env)->SetDoubleArrayRegion(env, out, 0, ns, po);

    free(po);

    (*env)->ReleaseDoubleArrayElements(env, s, ps, 0);
    (*env)->ReleaseDoubleArrayElements(env, k, pk, 0);

    return out;
}

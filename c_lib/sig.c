// c_lib/sig.c
#include <math.h>

// --- Statistiques ---
double avg(double *data, int n) {
    double s = 0;
    for(int i=0;i<n;i++) s += data[i];
    return s / n;
}

double var(double *data, int n) {
    double m = avg(data, n);
    double s = 0;
    for(int i=0;i<n;i++) {
        double d = data[i] - m;
        s += d * d;
    }
    return s / n;
}

double median(double *data, int n) {
    double tmp[n];
    for(int i=0;i<n;i++) tmp[i] = data[i];
    // Tri à bulles simple
    for(int i=0;i<n-1;i++)
        for(int j=i+1;j<n;j++)
            if(tmp[i]>tmp[j]){
                double t=tmp[i];
                tmp[i]=tmp[j];
                tmp[j]=t;
            }
    if(n%2==0) return (tmp[n/2-1]+tmp[n/2])/2;
    return tmp[n/2];
}

// --- Filtrage ---
void convolve(const double *signal, int n, const double *kernel, int k, double *out) {
    for(int i=0;i<n;i++){
        double s=0;
        for(int j=0;j<k;j++){
            int idx=i-j;
            if(idx>=0) s+=signal[idx]*kernel[j];
        }
        out[i]=s;
    }
}

void moving_avg(const double *data, int n, int window, double *out){
    for(int i=0;i<n;i++){
        double s=0;
        int cnt=0;
        for(int j=i-window+1;j<=i;j++){
            if(j>=0){ s+=data[j]; cnt++; }
        }
        out[i]=s/cnt;
    }
}

// --- Géométrie ---
double distance(double x1,double y1,double x2,double y2){
    return sqrt((x2-x1)*(x2-x1)+(y2-y1)*(y2-y1));
}

double angle(double x1,double y1,double x2,double y2){
    return atan2(y2-y1,x2-x1);
}

// --- Produit scalaire ---
double dot_product(const double *v1, const double *v2, int n){
    double s=0;
    for(int i=0;i<n;i++) s+=v1[i]*v2[i];
    return s;
}

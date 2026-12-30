// Only primitive values cross JNI. No heap pointers or retained Java references.
#include <jni.h>
#include "syght.h"
#define ENTRY(type, name) JNIEXPORT type JNICALL Java_app_syght_mirror_Blood_##name
#define HOST JNIEnv *env, jclass cls
ENTRY(jint, setting)(HOST,jint k,jint v){return syght_setting(k,v);}
ENTRY(jint, preset)(HOST,jint g,jint i){return syght_preset(g,i);}
ENTRY(jint, ring)(HOST,jint live,jint show){return syght_ring(live,show);}
ENTRY(jint, session)(HOST,jint live,jint e,jint m,jdouble t){return syght_session(live,e,m,t);}
ENTRY(jdouble, remaining)(HOST,jint m,jdouble t){return syght_remaining(m,t);}
ENTRY(jdouble, light)(HOST,jint l,jint p,jdouble t){return syght_light(l,p,t);}
ENTRY(jdouble, span)(HOST,jdouble m,jint s,jint d){return syght_span(m,s,d);}
ENTRY(jdouble, radius)(HOST,jdouble axis,jdouble m,jdouble s,jint d,jint l,jdouble pad){return syght_radius(axis,m,s,d,l,pad);}
ENTRY(jdouble, x)(HOST,jdouble w,jdouble r,jint i){return syght_x(w,r,i);}
ENTRY(jdouble, y)(HOST,jdouble h,jdouble r,jint i){return syght_y(h,r,i);}
ENTRY(jint, hit)(HOST,jdouble x,jdouble y,jdouble s,jdouble min){return syght_hit(x,y,s,min);}
ENTRY(jdouble, ink)(HOST,jdouble x,jdouble y,jdouble lim){return syght_ink(x,y,lim);}

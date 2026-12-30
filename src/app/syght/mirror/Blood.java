package app.syght.mirror;

final class Blood {
    static { System.loadLibrary("syght"); System.loadLibrary("mirror"); }
    static native int setting(int key,int value);
    static native int preset(int group,int slot);
    static native int ring(int active,int requested);
    static native int session(int active,int event,int minutes,double elapsed);
    static native double remaining(int minutes,double elapsed);
    static native double light(int level,int pulse,double elapsed);
    static native double span(double unit,int size,int distance);
    static native double radius(double axis,double unit,double diameter,int distance,int live,double inset);
    static native double x(double width,double rx,int slot);
    static native double y(double height,double ry,int slot);
    static native int hit(double dx,double dy,double diameter,double minimum);
    static native double ink(double axis,double other,double limit);
}

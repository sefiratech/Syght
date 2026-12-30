package app.syght.mirror;
public class BridgeTest {
    static void check(boolean ok) { if(!ok)throw new AssertionError(); }
    public static void main(String[] args){
        check(Blood.preset(2,7)==23 && Blood.preset(3,6)==-1);
        check(Blood.setting(2,0)==5);
        check(Blood.session(1,0,5,300000)==2);
        check(Blood.remaining(10,5)==599995);
        check(Blood.hit(0,0,40,22)==1);
        check(Blood.ink(60,0,46)==96);
        check(Blood.ring(1,0)==0);
        check(Math.abs(Blood.light(100,1,7000)-.54)<1e-6);
        int count=0;
        for(int w:new int[]{360,412,915,1024,1280})for(int h:new int[]{320,412,915,1280})
        for(int s:new int[]{50,100,150})for(int d:new int[]{50,88,100})for(int live:new int[]{0,1}){
            double m=Math.min(w,h),span=Blood.span(m,s,d);
            double rx=Blood.radius(w,m,span,d,live,4),ry=Blood.radius(h,m,span,d,live,4);
            for(int i=0;i<8;i++){
                double x=Blood.x(w,rx,i),y=Blood.y(h,ry,i);
                check(x>=span/2 && x+span/2<=w && y>=span/2 && y+span/2<=h);
                check(Math.hypot(x-w*.5,y-h*.5)>span);
                System.out.printf(java.util.Locale.ROOT,"%d %d %d %d %d %d %.10f %.10f %.10f%n",w,h,s,d,live,i,x,y,span);
                count++;
            }
        }
        System.err.println("PASS JNI and native Blood, "+count+" positions");
    }
}

package app.syght.mirror;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.io.InputStream;
import java.util.*;
import static java.lang.Math.*;

public final class MirrorActivity extends Activity {
    final int night=0xff110e18, gold=0xffe8c58f, ink=0xfff6eee5, dim=0xffb7adbf, paper=0xff211b2b;
    final int[] tones={0xffffcf86,0xfff5efdf,0xffc2a4ff,0xff85bfff,0xff72d5bc,0xffff7673};
    final String[] colors={"Antique gold","Moonstone","Lavender","Ice blue","Jade","Ember"};
    final String[] sets={"Celestial","Elements","Seals","Custom"};
    final String[] names="Sun,Crescent,Saturn,North star,All-seeing eye,Comet,Eclipse,Constellation,Fire,Water,Earth,Air,Spirit,Salt,Sulfur,Mercury,Gate,Dawn,Compass,Union,Roots,Mirror,Threshold,Orbit".split(",");
    final Bitmap[] icons=new Bitmap[24];
    final int[] durations={5,10,20,0};
    final Handler handler=new Handler(Looper.getMainLooper());
    final Runnable timeout=this::checkClock;
    SharedPreferences prefs;
    FrameLayout root;
    ScrollView scroll;
    Mirror field;
    boolean live,ring,pulse;
    int hue,brightness,dist,size,duration,set;
    long started;
    int dp(float n){return round(n*getResources().getDisplayMetrics().density);}
    int width(){return getResources().getConfiguration().screenWidthDp;}
    boolean wide(){return width()>=620 && width()>getResources().getConfiguration().screenHeightDp;}
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setDecorFitsSystemWindows(false);
        prefs=getSharedPreferences("mirror",MODE_PRIVATE);
        for(int i=0;i<24;i++){
            try(InputStream in=getAssets().open(i+".png")){icons[i]=BitmapFactory.decodeStream(in);}
            catch(Exception e){throw new IllegalStateException(e);}
        }
        root=new FrameLayout(this);
        root.setOnApplyWindowInsetsListener((v,in)->{
            Insets pad=live?Insets.NONE:in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            v.setPadding(pad.left,pad.top,pad.right,pad.bottom);
            return WindowInsets.CONSUMED;
        });
        setContentView(root);
        if(Build.VERSION.SDK_INT>=33) Back.register(this);
        setup(0);
    }
    static class Back{
        static void register(MirrorActivity a){a.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,a::back);}
    }
    void back(){if(live)end(false);else finish();}
    @Override public void onBackPressed(){back();}
    @Override public void onConfigurationChanged(Configuration c){
        super.onConfigurationChanged(c); if(!live)setup(scroll.getScrollY());else field.invalidate();
    }
    @Override protected void onResume(){super.onResume();if(live)checkClock();}
    @Override protected void onDestroy(){handler.removeCallbacks(timeout);super.onDestroy();}
    @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus && live)bars();}
    void bars(){
        root.setKeepScreenOn(live); root.setBackgroundColor(live?Color.BLACK:night);
        WindowInsetsController c=getWindow().getInsetsController();
        if(c!=null){
            c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            if(live)c.hide(WindowInsets.Type.systemBars());else c.show(WindowInsets.Type.systemBars());
        }
        root.requestApplyInsets();
    }
    int oldY;
    void checkClock(){
        handler.removeCallbacks(timeout);
        if(!live)return;
        long elapsed=SystemClock.elapsedRealtime()-started;
        if(Blood.session(1,0,duration,elapsed)==2){end(true);return;}
        long delay=(long)Blood.remaining(duration,elapsed);
        if(delay>0)handler.postDelayed(timeout,delay);
    }
    void begin(){
        if(live)return;
        oldY=scroll.getScrollY();live=Blood.session(0,1,duration,0)==1;started=SystemClock.elapsedRealtime();
        checkClock();
        root.removeAllViews();field=new Mirror();root.addView(field,-1,-1);
        field.setOnClickListener(v->end(false));bars();
    }
    void end(boolean done){
        if(!live)return;
        live=Blood.session(1,2,duration,0)==1;handler.removeCallbacks(timeout);setup(oldY);
        if(done)new AlertDialog.Builder(this).setTitle("Ritual complete").setMessage(duration+" minutes elapsed.").setPositiveButton("Return to setup",null).show();
    }
    LinearLayout box(boolean row){
        LinearLayout l=new LinearLayout(this);l.setOrientation(row?0:1);l.setGravity(Gravity.CENTER_VERTICAL);return l;
    }
    TextView text(String s,int sp,int color){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);return t;
    }
    GradientDrawable bg(int fill,int line,int rad){
        GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(rad));d.setStroke(dp(1),line);return d;
    }
    TextView button(String s,boolean on,Runnable action){
        TextView t=text(s,14,on?night:ink); t.setGravity(Gravity.CENTER);
        t.setBackground(bg(on?gold:paper,on?gold:0xff40354e,10));t.setMinHeight(dp(44));t.setPadding(dp(5),0,dp(5),0);
        t.setFocusable(true);t.setOnClickListener(v->action.run());return t;
    }
    void fill(LinearLayout l,View v,int h,int margin){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,h,1);p.setMargins(dp(margin),0,dp(margin),0);l.addView(v,p);
    }
    void gap(LinearLayout l,int h){l.addView(new Space(this),-1,dp(h));}
    void heading(LinearLayout l,String title){gap(l,14);l.addView(text(title,15,ink),-1,dp(32));}
    void refresh(){setup(scroll.getScrollY());}
    void write(){
        prefs.edit().putInt("set",set).putInt("hue",hue).putInt("brightness",brightness).putInt("size",size)
          .putInt("distance",dist).putBoolean("ring",ring).putBoolean("pulse",pulse).putInt("duration",duration).apply();
    }
    void slider(LinearLayout panel,String label,int start,int min,int max,int kind){
        LinearLayout row=box(true);fill(row,text(label,15,ink),dp(26),0);
        TextView val=text(start+"%",14,gold);row.addView(val);panel.addView(row);
        SeekBar bar=new SeekBar(this);bar.setContentDescription(label);bar.setMin(min);bar.setMax(max);bar.setProgress(start);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){write();}
            public void onProgressChanged(SeekBar b,int v,boolean user){
                if(!user)return;
                if(kind==0)brightness=v;else if(kind==1)dist=v;else size=v;
                val.setText(v+"%");field.invalidate();write();
            }
        });
        panel.addView(bar,-1,dp(38));gap(panel,5);
    }
    void toggle(LinearLayout panel,String label,boolean state,boolean isRing){
        Switch b=new Switch(this);b.setText(label);b.setTextColor(ink);b.setTextSize(15);b.setChecked(state);
        b.setOnCheckedChangeListener((v,on)->{if(isRing)ring=on;else pulse=on;write();});
        panel.addView(b,-1,dp(46));
    }
    String item(int slot){int n=Blood.preset(set,slot);return n<0?prefs.getString("p"+slot,""+slot):""+n;}
    void setup(int y){
        set=Blood.setting(0,prefs.getInt("set",0));hue=Blood.setting(1,prefs.getInt("hue",0));brightness=Blood.setting(2,prefs.getInt("brightness",55));
        size=Blood.setting(4,prefs.getInt("size",100));dist=Blood.setting(3,prefs.getInt("distance",88));duration=Blood.setting(5,prefs.getInt("duration",10));
        ring=prefs.getBoolean("ring",false);pulse=prefs.getBoolean("pulse",false);
        root.removeAllViews();bars();
        boolean side=wide();LinearLayout layout=box(side);root.addView(layout,-1,-1);
        scroll=new ScrollView(this);scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout page=box(false);scroll.addView(page,-1,-2);
        LinearLayout left=side?box(false):page;
        if(side){fill(layout,left,-1,0);layout.addView(scroll,dp(min(420,width()/2)),-1);}
        else layout.addView(scroll,-1,-1);
        LinearLayout top=box(true);top.setPadding(dp(18),0,dp(16),0);
        ImageView logo=new ImageView(this);logo.setImageResource(getResources().getIdentifier("iris","drawable",getPackageName()));
        top.addView(logo,dp(51),dp(51));
        TextView name=text("SYGHT",20,gold);name.setLetterSpacing(.19f);name.setTypeface(Typeface.SERIF);
        fill(top,name,-1,0);
        top.addView(button("Guide",false,()->new AlertDialog.Builder(this).setTitle("Syght · Blood engine 1.1")
           .setMessage("Choose a symbol set. Tap a symbol to replace it or draw your own. Your latest custom arrangement stays on this device.\n\nUse a comfortable brightness. Begin ritual hides the controls and sky. Rest your gaze in the center and blink naturally. Slow pulse varies symbol brightness over 14 seconds.\n\nTap anywhere or use Back to end. Stop if you feel uncomfortable. Choose ∞ for an untimed session.")
           .setPositiveButton("Close",null).show()),dp(70),dp(40));
        left.addView(top,-1,dp(60));field=new Mirror();
        if(side)left.addView(field,new LinearLayout.LayoutParams(-1,0,1));else left.addView(field,-1,dp(min(width(),550)));
        TextView hint=text("Tap a symbol to change it",14,dim);hint.setGravity(Gravity.CENTER);hint.setOnClickListener(v->edit(0));
        left.addView(hint,-1,dp(40));
        LinearLayout panel=box(false);panel.setPadding(dp(20),dp(15),dp(20),dp(25));page.addView(panel,-1,-2);
        LinearLayout row=box(true); TextView title=text("Ritual setup",26,ink);title.setTypeface(Typeface.SERIF);fill(row,title,dp(46),0);
        row.addView(button("Reset",false,()->new AlertDialog.Builder(this).setTitle("Restore defaults?").setMessage("This clears your custom symbols and settings.")
            .setNegativeButton("Cancel",null).setPositiveButton("Reset",(d,i)->{prefs.edit().clear().apply();setup(0);}).show()),dp(72),dp(42));panel.addView(row);
        heading(panel,"Symbol set");
        panel.addView(button(sets[set]+"    ▾",false,()->new AlertDialog.Builder(this).setTitle("Symbol set")
            .setSingleChoiceItems(Arrays.copyOf(sets,prefs.contains("p0")?4:3),set,(d,n)->{d.dismiss();set=n;write();refresh();}).show()),-1,dp(48));
        heading(panel,"Symbol color    ·    "+colors[hue]);LinearLayout palette=box(true);
        for(int i=0;i<6;i++){
            final int ix=i;FrameLayout cell=new FrameLayout(this);
            View v=new View(this);v.setBackground(bg(tones[i],tones[i],24));cell.addView(v,new FrameLayout.LayoutParams(dp(26),dp(26),Gravity.CENTER));
            if(hue==i){View outline=new View(this);outline.setBackground(bg(0,tones[i],24));cell.addView(outline,new FrameLayout.LayoutParams(dp(36),dp(36),Gravity.CENTER));}
            cell.setContentDescription(colors[i]);cell.setOnClickListener(k->{hue=ix;write();refresh();});fill(palette,cell,dp(46),0);
        }
        panel.addView(palette);gap(panel,14);
        slider(panel,"Brightness",brightness,5,100,0);slider(panel,"Distance from center",dist,50,100,1);slider(panel,"Symbol size",size,50,150,2);
        toggle(panel,"Keep ring during ritual",ring,true);toggle(panel,"Slow pulse",pulse,false);
        heading(panel,"Duration");LinearLayout times=box(true);
        for(int d:durations)fill(times,button(d==0?"∞":d+" min",duration==d,()->{duration=d;write();refresh();}),dp(46),2);
        panel.addView(times);gap(panel,22);TextView go=button("Begin ritual",true,this::begin);go.setTextSize(17);go.setTypeface(Typeface.DEFAULT_BOLD);
        panel.addView(go,-1,dp(54));TextView foot=text("Tap anywhere or use Back to end",13,dim);foot.setGravity(Gravity.CENTER);panel.addView(foot,-1,dp(42));
        scroll.post(()->scroll.scrollTo(0,y));
    }
    void glyph(Canvas c,Paint p,String value,float x,float y,float size,int alpha){
        p.setColor(tones[hue]);p.setAlpha(alpha);
        if(value.startsWith("D")){
            c.save();c.translate(x-size/2,y-size/2);c.scale(size/100,size/100);
            drawPaths(c,p,value.substring(1));c.restore();
        }else{
            p.setColorFilter(new PorterDuffColorFilter(tones[hue],PorterDuff.Mode.SRC_IN));
            c.drawBitmap(icons[Integer.parseInt(value)],null,new RectF(x-size/2,y-size/2,x+size/2,y+size/2),p);
            p.setColorFilter(null);
        }
    }
    void drawPaths(Canvas c,Paint p,String value){
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
        Path path=new Path();
        for(String line:value.split(";")){
            if(line.isEmpty())continue;
            String[] a=line.split(",");
            for(int i=0;i+1<a.length;i+=2){
                float x=Float.parseFloat(a[i]),y=Float.parseFloat(a[i+1]);
                if(i==0)path.moveTo(x,y);else path.lineTo(x,y);
            }
        }
        c.drawPath(path,p);
    }
    final class Mirror extends View{
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        final float[] xs=new float[8],ys=new float[8];
        final String[] items=new String[8];float span;
        Mirror(){super(MirrorActivity.this);for(int i=0;i<8;i++)items[i]=item(i);setContentDescription(live?"Tap to end ritual":"Tap a symbol to change it");}
        @Override protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight(),m=min(w,h),cx=w/2,cy=h/2;
            span=(float)Blood.span(m,size,dist);
            float rx=(float)Blood.radius(w,m,span,dist,live?1:0,dp(4));
            float ry=(float)Blood.radius(h,m,span,dist,live?1:0,dp(4));
            c.drawColor(Color.BLACK);
            if(!live){
                p.setStyle(Paint.Style.FILL);
                p.setShader(new RadialGradient(cx,cy,m*.74f,new int[]{0xff090812,0xff241831,0xff0d0a15},null,Shader.TileMode.CLAMP));
                c.drawRect(0,0,w,h,p);p.setShader(null);Random r=new Random(39);p.setColor(0xffffe5cb);
                for(int i=0;i<630;i++){p.setAlpha(r.nextInt(140)+15);c.drawCircle(r.nextFloat()*w,r.nextFloat()*h,m*(.00045f+r.nextFloat()*.0014f),p);}
            }
            float a=(float)Blood.light(brightness,live&&pulse?1:0,SystemClock.elapsedRealtime()-started);
            if(live&&pulse)postInvalidateDelayed(50);
            if(Blood.ring(live?1:0,ring?1:0)==1){
                float gap=span*.61f+m*.014f;
                p.setColor(Color.BLACK);p.setStyle(Paint.Style.FILL);
                c.drawOval(cx-rx+gap,cy-ry+gap,cx+rx-gap,cy+ry-gap,p);
                p.setColor(tones[hue]);p.setAlpha((int)(a*(live?92:172)));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(max(1,m*.0014f));
                for(float d:new float[]{-gap,-gap+m*.012f,gap-m*.012f,gap})
                    c.drawOval(cx-rx-d,cy-ry-d,cx+rx+d,cy+ry+d,p);
                for(int i=0;i<192;i++){
                    float sn=(float)sin(i*PI/96),cs=(float)cos(i*PI/96),t=(i%12==0?.021f:i%3==0?.012f:.005f)*m;
                    c.drawLine(cx+(rx+gap)*sn,cy+(ry+gap)*cs,cx+(rx+gap-t)*sn,cy+(ry+gap-t)*cs,p);
                    if(i%24==12){float x=cx+rx*sn,y=cy+ry*cs;p.setStyle(Paint.Style.FILL);c.drawCircle(x,y,m*.004f,p);p.setStyle(Paint.Style.STROKE);c.drawLine(x-t,y,x+t,y,p);c.drawLine(x,y-t,x,y+t,p);}
                }
            }
            for(int i=0;i<8;i++){
                float x=xs[i]=(float)Blood.x(w,rx,i),y=ys[i]=(float)Blood.y(h,ry,i);
                if(!live){
                    p.setStyle(Paint.Style.FILL);p.setColor(0xff100d18);c.drawCircle(x,y,span*.61f,p);
                    p.setColor(tones[hue]);p.setAlpha((int)(a*195));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(max(1,m*.0014f));c.drawCircle(x,y,span*.61f,p);c.drawCircle(x,y,span*.55f,p);
                }
                glyph(c,p,items[i],x,y,span,round(a*255));
            }
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            if(live)return super.onTouchEvent(e);
            if(e.getAction()==MotionEvent.ACTION_UP){
                for(int i=0;i<8;i++)if(Blood.hit(e.getX()-xs[i],e.getY()-ys[i],span,dp(22))==1){edit(i);break;}
            }
            return true;
        }
    }
    void choose(int slot,String value){
        Runnable save=()->{
            SharedPreferences.Editor ed=prefs.edit();
            for(int i=0;i<8;i++)ed.putString("p"+i,i==slot?value:item(i));
            ed.putInt("set",3).apply();refresh();
        };
        if(set!=3&&prefs.contains("p0"))new AlertDialog.Builder(this).setTitle("Replace saved layout?").setMessage("This saves the current eight symbols as your custom layout.").setPositiveButton("Save",(d,j)->save.run()).setNegativeButton("Cancel",null).show();
        else save.run();
    }
    void edit(int slot){
        ScrollView list=new ScrollView(this);LinearLayout grid=box(false);grid.setPadding(dp(14),dp(8),dp(14),dp(12));list.addView(grid,-1,-2);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Change symbol").setView(list).setNegativeButton("Close",null).create();
        grid.addView(button("Draw your own",true,()->{dialog.dismiss();drawOwn(slot);}),-1,dp(46));
        for(int g=0;g<3;g++){
            heading(grid,sets[g]);
            for(int j=0;j<2;j++){
                LinearLayout row=box(true);grid.addView(row);gap(grid,4);
                for(int k=0;k<4;k++){
                    int index=Blood.preset(g,j*4+k); ImageView im=new ImageView(this);im.setImageBitmap(icons[index]);im.setColorFilter(tones[hue]);
                    im.setPadding(dp(9),dp(9),dp(9),dp(9));im.setBackground(bg(paper,item(slot).equals(""+index)?gold:0xff453a50,8));
                    im.setContentDescription(names[index]);im.setOnClickListener(v->{dialog.dismiss();choose(slot,""+index);});fill(row,im,dp(56),2);
                }
            }
        }
        dialog.show();
    }
    final class Pad extends View{
        Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG);ArrayList<String> paths=new ArrayList<>();
        Pad(String prior){super(MirrorActivity.this);if(prior.startsWith("D"))Collections.addAll(paths,prior.substring(1).split(";"));}
        String value(){return String.join(";",paths);}
        @Override protected void onDraw(Canvas c){
            float unit=min(getWidth(),getHeight())/100f;c.translate((getWidth()-100*unit)/2,0);c.scale(unit,unit);
            brush.setStyle(Paint.Style.FILL);brush.setColor(Color.BLACK);c.drawCircle(50,50,50,brush);
            brush.setColor(tones[hue]);drawPaths(c,brush,value());
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            int act=e.getActionMasked();
            if(act==0||act==2){
                float m=min(getWidth(),getHeight()),x=(e.getX()-getWidth()/2f)*100/m,y=e.getY()*100/m-50;
                String pt=round(Blood.ink(x,y,46))+","+round(Blood.ink(y,x,46));
                if(act==0)paths.add(pt+","+pt);
                else if(!paths.isEmpty()){int i=paths.size()-1;String last=paths.get(i);if(!last.endsWith(","+pt))paths.set(i,last+","+pt);}
                invalidate();
            }
            return true;
        }
    }
    void drawOwn(int slot){
        LinearLayout panel=box(false);panel.setPadding(dp(14),dp(6),dp(14),dp(10));
        Pad pad=new Pad(item(slot));panel.addView(pad,-1,dp(min(295,max(100,min(width()-90,getResources().getConfiguration().screenHeightDp-205)))));
        LinearLayout actions=box(true);gap(panel,8);panel.addView(actions);
        fill(actions,button("Undo",false,()->{if(!pad.paths.isEmpty())pad.paths.remove(pad.paths.size()-1);pad.invalidate();}),dp(44),2);
        fill(actions,button("Clear",false,()->{pad.paths.clear();pad.invalidate();}),dp(44),2);
        new AlertDialog.Builder(this).setTitle("Draw a sigil").setView(panel).setNegativeButton("Cancel",null)
            .setPositiveButton("Use drawing",(d,i)->{if(!pad.paths.isEmpty())choose(slot,"D"+pad.value());}).show();
    }
}

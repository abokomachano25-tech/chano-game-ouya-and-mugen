package com.chano.gameouyamugen;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import android.view.KeyEvent;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.content.Context;
import android.view.WindowManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class GameActivity extends Activity {
  GameView game;
  LocalPadServer padServer;
  boolean statsSaved=false;
  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);
    padServer=new LocalPadServer(getIntent().getStringExtra("module"));padServer.start();
    game=new GameView(this,getIntent().getStringExtra("module"),getIntent().getBooleanExtra("twoPlayers",false),getIntent().getIntExtra("pad1",-1),getIntent().getIntExtra("pad2",-1),getIntent().getIntExtra("quality",1),getIntent().getBooleanExtra("muted",false),padServer);
    setContentView(game);
    String connection=padServer.isRunning()?("Sur ton iPhone, connecte-toi au même Wi-Fi que le téléviseur, ouvre Safari et saisis :\n\n"+padServer.getUrl()+"\n\nChoisis Joueur 1 ou Joueur 2 sur la page. Pour deux joueurs, tu peux utiliser deux téléphones."):"Le serveur de manette n'a pas pu démarrer. Vérifie que le port local 8765 est disponible.";
    showConnectionDialog(connection);
  }
  void showConnectionDialog(String connection){
    if(!padServer.isRunning()){
      new AlertDialog.Builder(this).setTitle("Manette virtuelle iPhone").setMessage(connection).setPositiveButton("OK",null).show();return;
    }
    try{
      String url=padServer.getUrl();
      com.google.zxing.common.BitMatrix matrix=new com.google.zxing.qrcode.QRCodeWriter().encode(url,com.google.zxing.BarcodeFormat.QR_CODE,420,420);
      Bitmap bitmap=Bitmap.createBitmap(420,420,Bitmap.Config.ARGB_8888);
      for(int y=0;y<420;y++)for(int x=0;x<420;x++)bitmap.setPixel(x,y,matrix.get(x,y)?0xff000000:0xffffffff);
      LinearLayout layout=new LinearLayout(this);layout.setOrientation(LinearLayout.VERTICAL);layout.setGravity(Gravity.CENTER);layout.setPadding(24,16,24,8);
      ImageView image=new ImageView(this);image.setImageBitmap(bitmap);image.setAdjustViewBounds(true);image.setMaxWidth(520);image.setMaxHeight(520);
      layout.addView(image,new LinearLayout.LayoutParams(520,520));
      TextView info=new TextView(this);info.setText("Scanne ce QR code avec l’iPhone, ou saisis l’adresse :\\n"+url+"\\n\\nL’iPhone et le téléviseur doivent être sur le même réseau Wi-Fi ou point d’accès.");
      info.setTextColor(0xffeeeeee);info.setTextSize(16);info.setGravity(Gravity.CENTER);info.setPadding(8,16,8,8);layout.addView(info);
      new AlertDialog.Builder(this).setTitle("Connecter l’iPhone — Safari").setView(layout).setPositiveButton("OK",null).show();
    }catch(Exception e){
      new AlertDialog.Builder(this).setTitle("Manette virtuelle iPhone").setMessage(connection).setPositiveButton("OK",null).show();
    }
  }
  @Override public boolean onKeyDown(int k,KeyEvent e) {
    if(k==KeyEvent.KEYCODE_BACK){finish();return true;}
    return game.key(k,e,true)||super.onKeyDown(k,e);
  }
  @Override public boolean onKeyUp(int k,KeyEvent e){return game.key(k,e,false)||super.onKeyUp(k,e);}
  @Override public boolean onGenericMotionEvent(MotionEvent e){return game.motion(e)||super.onGenericMotionEvent(e);}
  @Override protected void onDestroy(){
    if(game!=null&&!statsSaved){
      SharedPreferences p=getSharedPreferences("chano_"+game.module,MODE_PRIVATE);
      int best=p.getInt("bestScore",0);
      int earned=(int)Math.max(game.score1,game.score2);
      if(earned>best)p.edit().putInt("bestScore",earned).apply();
      if(game.module.equals("mugen")&&game.finished){
        SharedPreferences.Editor ed=p.edit().putInt("rounds",p.getInt("rounds",0)+1);
        if(game.h1<=0)ed.putInt("wins2",p.getInt("wins2",0)+1);
        else if(game.h2<=0)ed.putInt("wins1",p.getInt("wins1",0)+1);
        ed.apply();
      }
      statsSaved=true;
    }
    if(game!=null)game.releaseAudio();
    if(padServer!=null)padServer.stop();
    super.onDestroy();
  }

  static class GameView extends View {
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final String module;
    final boolean two;
    final int assigned1,assigned2,quality;
    final boolean muted;
    final LocalPadServer localPad;
    ToneGenerator tone;
    final Set<Integer> keys1=new HashSet<>(),keys2=new HashSet<>();
    final float[][] axes=new float[3][2];
    float x1=250,y1=370,x2=1030,y2=370;
    float h1=100,h2=100,score1=0,score2=0;
    float coinX=640,coinY=350,attack1=0,attack2=0,elapsed=0;
    boolean pause=false,finished=false,running=true,remoteStartWasDown=false;
    long last=System.nanoTime();
    GameView(Context c,String m,boolean t,int p1,int p2,int q,boolean silent,LocalPadServer server){
      super(c);module=m==null?"ouya":m;two=t;assigned1=p1;assigned2=p2;quality=Math.max(0,Math.min(2,q));muted=silent;localPad=server;
      p.setAntiAlias(quality>0);p.setSubpixelText(quality>=1);
      setFocusable(true);setFocusableInTouchMode(true);createAudio();
    }
    void createAudio(){if(!muted&&tone==null)try{tone=new ToneGenerator(AudioManager.STREAM_MUSIC,65);}catch(Exception ignored){tone=null;}}
    void beep(){if(tone!=null)tone.startTone(ToneGenerator.TONE_PROP_BEEP2,75);}
    void releaseAudio(){if(tone!=null){tone.release();tone=null;}}
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();running=true;createAudio();postInvalidateOnAnimation();}
    @Override protected void onDetachedFromWindow(){running=false;releaseAudio();super.onDetachedFromWindow();}
    ArrayList<Integer> padIds(){
      ArrayList<Integer> ids=new ArrayList<>();
      for(int id:InputDevice.getDeviceIds()){
        InputDevice d=InputDevice.getDevice(id);
        if(d!=null&&(d.getSources()&(InputDevice.SOURCE_GAMEPAD|InputDevice.SOURCE_JOYSTICK))!=0)ids.add(id);
      }
      Collections.sort(ids);return ids;
    }
    int playerForDevice(int id){
      if(assigned1==id)return 1;if(assigned2==id)return 2;
      ArrayList<Integer> ids=padIds();
      if(assigned1<0&&ids.size()>0&&ids.get(0)==id)return 1;
      if(assigned2<0){
        int index=assigned1>=0?0:1;
        if(ids.size()>index&&ids.get(index)==id)return 2;
      }
      if(assigned1<0&&assigned2>=0&&ids.size()>0&&ids.get(0)==id)return 1;
      return ids.indexOf(id)==0?1:2;
    }
    int playerForKey(int k,KeyEvent e){
      if(e.getDevice()!=null&&(e.getSource()&(InputDevice.SOURCE_GAMEPAD|InputDevice.SOURCE_JOYSTICK))!=0)return playerForDevice(e.getDeviceId());
      if(k==KeyEvent.KEYCODE_DPAD_LEFT||k==KeyEvent.KEYCODE_DPAD_RIGHT||k==KeyEvent.KEYCODE_DPAD_UP||k==KeyEvent.KEYCODE_DPAD_DOWN||
         (k>=KeyEvent.KEYCODE_NUMPAD_0&&k<=KeyEvent.KEYCODE_NUMPAD_9))return 2;
      return 1;
    }
    boolean key(int k,KeyEvent e,boolean pressed){
      if(pressed&&(k==KeyEvent.KEYCODE_MENU||k==KeyEvent.KEYCODE_BUTTON_START)){pause=!pause;invalidate();return true;}
      int player=playerForKey(k,e);
      Set<Integer> set=player==2?keys2:keys1;
      if(pressed)set.add(k);else set.remove(k);
      if(pressed&&finished&&(k==KeyEvent.KEYCODE_ENTER||k==KeyEvent.KEYCODE_BUTTON_A)){reset();return true;}
      return isControl(k);
    }
    boolean isControl(int k){
      return (k>=KeyEvent.KEYCODE_DPAD_UP&&k<=KeyEvent.KEYCODE_DPAD_RIGHT)||
        (k>=KeyEvent.KEYCODE_A&&k<=KeyEvent.KEYCODE_Z)||
        (k>=KeyEvent.KEYCODE_NUMPAD_0&&k<=KeyEvent.KEYCODE_NUMPAD_9)||
        (k>=KeyEvent.KEYCODE_BUTTON_A&&k<=KeyEvent.KEYCODE_BUTTON_MODE)||
        k==KeyEvent.KEYCODE_MENU||k==KeyEvent.KEYCODE_ENTER;
    }
    boolean motion(MotionEvent e){
      if((e.getSource()&InputDevice.SOURCE_JOYSTICK)==0)return false;
      int player=playerForDevice(e.getDeviceId());
      if(player<1||player>2)return false;
      int i=player;
      float x=e.getAxisValue(MotionEvent.AXIS_X),y=e.getAxisValue(MotionEvent.AXIS_Y);
      if(Math.abs(x)<.18f)x=e.getAxisValue(MotionEvent.AXIS_HAT_X);
      if(Math.abs(y)<.18f)y=e.getAxisValue(MotionEvent.AXIS_HAT_Y);
      axes[i][0]=Math.abs(x)<.18f?0:x;axes[i][1]=Math.abs(y)<.18f?0:y;
      invalidate();return true;
    }
    boolean down(int player,int... codes){
      Set<Integer>s=player==2?keys2:keys1;
      for(int k:codes)if(s.contains(k))return true;return false;
    }
    float moveX(int player){
      float a=axes[player][0];if(Math.abs(a)>.18f)return a;
      if(localPad!=null){float remote=(localPad.isPressed(player,"right")?1:0)-(localPad.isPressed(player,"left")?1:0);if(remote!=0)return remote;}
      if(player==1)return (down(1,KeyEvent.KEYCODE_D,KeyEvent.KEYCODE_DPAD_RIGHT)?1:0)-(down(1,KeyEvent.KEYCODE_A,KeyEvent.KEYCODE_DPAD_LEFT)?1:0);
      return (down(2,KeyEvent.KEYCODE_NUMPAD_6,KeyEvent.KEYCODE_DPAD_RIGHT)?1:0)-(down(2,KeyEvent.KEYCODE_NUMPAD_4,KeyEvent.KEYCODE_DPAD_LEFT)?1:0);
    }
    float moveY(int player){
      float a=axes[player][1];if(Math.abs(a)>.18f)return a;
      if(localPad!=null){float remote=(localPad.isPressed(player,"down")?1:0)-(localPad.isPressed(player,"up")?1:0);if(remote!=0)return remote;}
      if(player==1)return (down(1,KeyEvent.KEYCODE_S,KeyEvent.KEYCODE_DPAD_DOWN)?1:0)-(down(1,KeyEvent.KEYCODE_W,KeyEvent.KEYCODE_DPAD_UP)?1:0);
      return (down(2,KeyEvent.KEYCODE_NUMPAD_2,KeyEvent.KEYCODE_DPAD_DOWN)?1:0)-(down(2,KeyEvent.KEYCODE_NUMPAD_8,KeyEvent.KEYCODE_DPAD_UP)?1:0);
    }
    boolean quick(int player){
      boolean physical=player==1?down(1,KeyEvent.KEYCODE_BUTTON_X,KeyEvent.KEYCODE_BUTTON_A,KeyEvent.KEYCODE_J):down(2,KeyEvent.KEYCODE_BUTTON_X,KeyEvent.KEYCODE_BUTTON_A,KeyEvent.KEYCODE_NUMPAD_1);
      if(localPad==null)return physical;
      return physical||(module.equals("mugen")?(localPad.isPressed(player,"square")||localPad.isPressed(player,"cross")):localPad.isPressed(player,"a"));
    }
    boolean strong(int player){
      boolean physical=player==1?down(1,KeyEvent.KEYCODE_BUTTON_Y,KeyEvent.KEYCODE_BUTTON_X,KeyEvent.KEYCODE_K):down(2,KeyEvent.KEYCODE_BUTTON_Y,KeyEvent.KEYCODE_BUTTON_X,KeyEvent.KEYCODE_NUMPAD_3);
      if(localPad==null)return physical;
      return physical||(module.equals("mugen")?localPad.isPressed(player,"triangle"):localPad.isPressed(player,"x"));
    }
    boolean guard(int player){
      boolean physical=player==1?down(1,KeyEvent.KEYCODE_BUTTON_B,KeyEvent.KEYCODE_BUTTON_L1):down(2,KeyEvent.KEYCODE_BUTTON_B,KeyEvent.KEYCODE_NUMPAD_5);
      if(localPad==null)return physical;
      return physical||(module.equals("mugen")?localPad.isPressed(player,"circle"):localPad.isPressed(player,"b"));
    }
    void reset(){x1=250;y1=370;x2=1030;y2=370;h1=h2=100;score1=score2=0;attack1=attack2=0;elapsed=0;finished=false;pause=false;coinX=640;coinY=350;last=System.nanoTime();}
    float clamp(float v,float lo,float hi){return Math.max(lo,Math.min(hi,v));}
    @Override protected void onDraw(Canvas c){
      super.onDraw(c);c.save();c.scale(getWidth()/1280f,getHeight()/720f);
      long now=System.nanoTime();float dt=Math.min(.04f,(now-last)/1_000_000_000f);last=now;
      update(dt);
      background(c);if(module.equals("mugen"))drawFight(c);else drawArcade(c);hud(c);
      c.restore();if(running)postInvalidateDelayed(quality==0?33:(quality==1?20:16));
    }
    void update(float dt){
      elapsed+=dt;attack1=Math.max(0,attack1-dt);attack2=Math.max(0,attack2-dt);
      boolean remoteStart=localPad!=null&&localPad.isPressed(1,"start");
      if(remoteStart&&!remoteStartWasDown){if(finished)reset();else pause=!pause;}
      remoteStartWasDown=remoteStart;
      if(finished||pause)return;
      if(module.equals("mugen"))updateFight(dt);else updateArcade(dt);
    }
    void updateFight(float dt){
      float dx=moveX(1),dy=moveY(1),ex=moveX(2),ey=moveY(2);
      x1=clamp(x1+dx*320*dt,85,1195);y1=clamp(y1+dy*210*dt,310,545);
      if(two){x2=clamp(x2+ex*320*dt,85,1195);y2=clamp(y2+ey*210*dt,310,545);}
      else{
        float delta=x1-x2;x2=clamp(x2+Math.signum(delta)*125*dt,85,1195);
        y2=clamp(y2+Math.signum(y1-y2)*70*dt,310,545);
      }
      if(quick(1)&&attack1<=0&&Math.abs(x1-x2)<150){h2-=guard(2)?5:12;attack1=.42f;beep();}
      if(strong(1)&&attack1<=0&&Math.abs(x1-x2)<185){h2-=guard(2)?10:23;attack1=.72f;beep();}
      if(two&&quick(2)&&attack2<=0&&Math.abs(x1-x2)<150){h1-=guard(1)?5:12;attack2=.42f;beep();}
      if(two&&strong(2)&&attack2<=0&&Math.abs(x1-x2)<185){h1-=guard(1)?10:23;attack2=.72f;beep();}
      if(!two&&attack2<=0&&Math.abs(x1-x2)<135){h1-=guard(1)?1:5;attack2=.85f;}
      h1=Math.max(0,h1);h2=Math.max(0,h2);
      if(h1<=0||h2<=0){finished=true;beep();}
    }
    void updateArcade(float dt){
      x1=clamp(x1+moveX(1)*300*dt,55,1225);y1=clamp(y1+moveY(1)*300*dt,105,655);
      if(two){x2=clamp(x2+moveX(2)*300*dt,55,1225);y2=clamp(y2+moveY(2)*300*dt,105,655);}
      else{
        float vx=x1-x2,vy=y1-y2,d=(float)Math.hypot(vx,vy);
        if(d>1){x2=clamp(x2+vx/d*105*dt,55,1225);y2=clamp(y2+vy/d*105*dt,105,655);}
      }
      if(distance(x1,y1,coinX,coinY)<48){score1+=10;beep();newCoin();}
      if(two&&distance(x2,y2,coinX,coinY)<48){score2+=10;beep();newCoin();}
      if(!two&&distance(x2,y2,coinX,coinY)<48){score2+=5;beep();newCoin();}
      if(quick(1)&&distance(x1,y1,x2,y2)<105)score1+=dt*3;
      if(two&&quick(2)&&distance(x1,y1,x2,y2)<105)score2+=dt*3;
    }
    void newCoin(){coinX=120+(float)Math.random()*1040;coinY=150+(float)Math.random()*480;}
    float distance(float a,float b,float x,float y){return (float)Math.hypot(a-x,b-y);}
    void background(Canvas c){
      c.drawColor(0xff080d1d);p.setColor(0xff26365f);p.setStrokeWidth(1);
      for(int x=0;x<1280;x+=64)c.drawLine(x,0,x,720,p);
      for(int y=0;y<720;y+=64)c.drawLine(0,y,1280,y,p);
    }
    void drawArcade(Canvas c){
      p.setColor(0xff1c2c58);p.setStyle(Paint.Style.FILL);c.drawRoundRect(new RectF(45,90,1235,675),28,28,p);
      p.setColor(0xff4c67a8);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);c.drawRoundRect(new RectF(45,90,1235,675),28,28,p);p.setStyle(Paint.Style.FILL);
      p.setColor(0xffffd34e);p.setShadowLayer(24,0,0,0xffffc928);c.drawCircle(coinX,coinY,18,p);p.clearShadowLayer();
      orb(c,x1,y1,0xffff8a24);orb(c,x2,y2,0xff38c9ff);
      label(c,"ARENE NEON",520,75,30,Color.WHITE);
    }
    void orb(Canvas c,float x,float y,int color){
      p.setColor(color);p.setShadowLayer(22,0,0,color);c.drawCircle(x,y,29,p);p.clearShadowLayer();
      p.setColor(Color.WHITE);p.setStrokeWidth(4);c.drawCircle(x,y,11,p);
    }
    void drawFight(Canvas c){
      p.setColor(0xff202b48);c.drawRect(35,155,1245,630,p);
      p.setColor(0xff34486f);c.drawRect(35,550,1245,630,p);
      for(int i=0;i<9;i++){p.setColor(i%2==0?0xff29395d:0xff31446e);c.drawRect(55+i*140,260,95+i*140,550,p);}
      fighter(c,x1,y1,0xffff8a24,true);fighter(c,x2,y2,0xffb56bff,false);
      label(c,"CHANO COMBAT",500,125,32,Color.WHITE);
    }
    void fighter(Canvas c,float x,float y,int color,boolean facing){
      p.setColor(color);p.setShadowLayer(15,0,0,color);c.drawCircle(x,y-82,29,p);c.drawRoundRect(new RectF(x-31,y-49,x+31,y+30),17,17,p);p.clearShadowLayer();
      p.setColor(0xfff2d7b5);c.drawCircle(x+(facing?9:-9),y-87,4,p);
      p.setColor(color);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(15);
      c.drawLine(x-16,y+20,x-32,y+83,p);c.drawLine(x+16,y+20,x+32,y+83,p);
      c.drawLine(x+(facing?20:-20),y-35,x+(facing?67:-67),y-12,p);
      c.drawLine(x+(facing?-20:20),y-34,x+(facing?-48:48),y+3,p);
    }
    void label(Canvas c,String s,float x,float y,int size,int color){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));c.drawText(s,x,y,p);}
    void hud(Canvas c){
      p.setColor(0xee10182e);c.drawRoundRect(18,14,1262,82,16,16,p);
      p.setColor(0xff293550);c.drawRoundRect(105,34,545,58,8,8,p);c.drawRoundRect(735,34,1175,58,8,8,p);
      p.setColor(0xffff8a24);float v1=module.equals("mugen")?h1:100;c.drawRoundRect(105,34,105+440*Math.max(0,v1)/100f,58,8,8,p);
      p.setColor(0xff38c9ff);float v2=module.equals("mugen")?h2:100;c.drawRoundRect(735,34,735+440*Math.max(0,v2)/100f,58,8,8,p);
      label(c,"J1",42,56,23,Color.WHITE);label(c,two?"J2":"IA",670,56,23,Color.WHITE);
      if(module.equals("ouya"))label(c,"Score J1 : "+(int)score1+(two?"     J2 : "+(int)score2:""),450,700,22,Color.WHITE);
      if(pause||finished){
        p.setColor(0xee070b18);c.drawRoundRect(260,215,1020,500,22,22,p);
        label(c,pause?"PAUSE":(h1<=0?"VICTOIRE J2":"VICTOIRE J1"),480,315,42,Color.WHITE);
        label(c,pause?"START / MENU : reprendre":"ENTRÉE / A : recommencer",365,400,23,0xffffd18a);
        label(c,"RETOUR : quitter",505,445,20,0xffc8d1e6);
      }
    }
  }
}
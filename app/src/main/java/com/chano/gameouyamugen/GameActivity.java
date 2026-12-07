package com.chano.gameouyamugen;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.view.View;
import android.view.KeyEvent;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.content.Context;
import java.util.HashSet;
import java.util.Set;

public class GameActivity extends Activity {
  GameView game;
  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512);
    game = new GameView(this, getIntent().getStringExtra("module"), getIntent().getBooleanExtra("twoPlayers", false));
    setContentView(game);
  }
  @Override public boolean onKeyDown(int k, KeyEvent e) {
    if (k == KeyEvent.KEYCODE_BACK) { finish(); return true; }
    return game.key(k,e,true) || super.onKeyDown(k,e);
  }
  @Override public boolean onKeyUp(int k, KeyEvent e) { return game.key(k,e,false) || super.onKeyUp(k,e); }
  @Override public boolean onGenericMotionEvent(MotionEvent e) { return game.motion(e) || super.onGenericMotionEvent(e); }

  static class GameView extends View {
    final Paint p = new Paint(3);
    final String module;
    final boolean two;
    final Set<Integer> one = new HashSet<>(), twoKeys = new HashSet<>();
    final float[] axes = new float[4];
    float x1=260,y1=360,x2=1020,y2=360,h1=100,h2=100,score=0;
    boolean pause=false, finished=false;
    long last=System.nanoTime();
    GameView(Context c,String m,boolean t) { super(c); module=m==null?"ouya":m; two=t; setFocusable(true); }
    boolean key(int k,KeyEvent e,boolean pressed) {
      boolean pad=e.getDevice()!=null && (e.getSource()&(InputDevice.SOURCE_GAMEPAD|InputDevice.SOURCE_JOYSTICK))!=0;
      int slot=pad?padSlot(e.getDeviceId()):((k>=KeyEvent.KEYCODE_DPAD_UP&&k<=KeyEvent.KEYCODE_DPAD_RIGHT)||k>=KeyEvent.KEYCODE_NUMPAD_0?1:0);
      Set<Integer> s=slot==1?twoKeys:one;
      if(pressed)s.add(k);else s.remove(k);
      if(pressed&&k==KeyEvent.KEYCODE_MENU){pause=!pause;return true;}
      if(pressed&&k==KeyEvent.KEYCODE_ENTER&&finished){reset();return true;}
      return true;
    }
    int padSlot(int id) {
      int n=0;
      for(int v:InputDevice.getDeviceIds()) {
        InputDevice d=InputDevice.getDevice(v);
        if(d!=null&&(d.getSources()&(InputDevice.SOURCE_GAMEPAD|InputDevice.SOURCE_JOYSTICK))!=0) {
          if(v==id)return n; n++;
        }
      }
      return 0;
    }
    boolean motion(MotionEvent e) {
      if((e.getSource()&InputDevice.SOURCE_JOYSTICK)==0)return false;
      int slot=padSlot(e.getDeviceId()); if(slot>1)return false;
      axes[slot*2]=e.getAxisValue(MotionEvent.AXIS_X);
      axes[slot*2+1]=e.getAxisValue(MotionEvent.AXIS_Y); return true;
    }
    boolean down(int player,int k){return (player==1?one:twoKeys).contains(k);}
    float axis(int slot,int neg,int pos) {
      float a=axes[slot]; if(Math.abs(a)>.25f)return a;
      int pl=slot<2?1:2;
      return (down(pl,pos)?1:0)-(down(pl,neg)?1:0);
    }
    void reset(){x1=260;y1=360;x2=1020;y2=360;h1=h2=100;score=0;finished=false;pause=false;}
    float clamp(float v,float lo,float hi){return Math.max(lo,Math.min(hi,v));}
    @Override protected void onDraw(Canvas c) {
      super.onDraw(c); c.save(); c.scale(getWidth()/1280f,getHeight()/720f);
      long now=System.nanoTime(); float dt=Math.min(.04f,(now-last)/1e9f);last=now;
      if(!pause&&!finished)update(dt);
      c.drawColor(0xff080d1d);p.setColor(0xff26365f);p.setStrokeWidth(1);
      for(int x=0;x<1280;x+=64)c.drawLine(x,0,x,720,p);
      for(int y=0;y<720;y+=64)c.drawLine(0,y,1280,y,p);
      if(module.equals("mugen"))drawFight(c);else drawArcade(c);
      hud(c);c.restore();postInvalidateOnAnimation();
    }
    void update(float dt) {
      float dx=axis(0,KeyEvent.KEYCODE_A,KeyEvent.KEYCODE_D),dy=axis(1,KeyEvent.KEYCODE_W,KeyEvent.KEYCODE_S);
      float ex=axis(2,KeyEvent.KEYCODE_DPAD_LEFT,KeyEvent.KEYCODE_DPAD_RIGHT),ey=axis(3,KeyEvent.KEYCODE_DPAD_UP,KeyEvent.KEYCODE_DPAD_DOWN);
      if(module.equals("mugen")) {
        x1=clamp(x1+dx*300*dt,80,1200);x2=two?clamp(x2+ex*300*dt,80,1200):clamp(x2+(x1>x2?-1:1)*110*dt,80,1200);
        if(down(1,KeyEvent.KEYCODE_BUTTON_A)||down(1,KeyEvent.KEYCODE_K))if(Math.abs(x1-x2)<145)h2-=dt*90;
        if(down(1,KeyEvent.KEYCODE_BUTTON_X)||down(1,KeyEvent.KEYCODE_J))if(Math.abs(x1-x2)<175)h2-=dt*115;
        if(two&&down(2,KeyEvent.KEYCODE_BUTTON_A))if(Math.abs(x1-x2)<145)h1-=dt*90;
        if(!two&&Math.abs(x1-x2)<130)h1-=dt*8;
        if(h1<=0||h2<=0)finished=true;
      } else {
        x1=clamp(x1+dx*280*dt,50,1230);y1=clamp(y1+dy*280*dt,100,650);
        if(two){x2=clamp(x2+ex*280*dt,50,1230);y2=clamp(y2+ey*280*dt,100,650);}
        else {float vx=x1-x2,vy=y1-y2,d=(float)Math.hypot(vx,vy);if(d>1){x2+=vx/d*100*dt;y2+=vy/d*100*dt;}}
        if(down(1,KeyEvent.KEYCODE_BUTTON_A)||down(1,KeyEvent.KEYCODE_K))if(Math.hypot(x1-x2,y1-y2)<100)score+=dt*10;
        if(two&&down(2,KeyEvent.KEYCODE_BUTTON_A))if(Math.hypot(x1-x2,y1-y2)<100)score+=dt*10;
      }
    }
    void drawArcade(Canvas c) {
      p.setColor(0xff1c2c58);c.drawRoundRect(70,100,1210,650,30,30,p);
      orb(c,x1,y1,0xffff8a24);orb(c,x2,y2,0xff38c9ff);
      p.setColor(Color.WHITE);p.setTextSize(32);c.drawText("ARENE NEON",500,80,p);
    }
    void drawFight(Canvas c) {
      p.setColor(0xff253252);c.drawRect(45,170,1235,620,p);p.setColor(0xff455b85);c.drawRect(45,560,1235,620,p);
      fighter(c,x1,0xffff8a24);fighter(c,x2,0xffb56bff);
      p.setColor(Color.WHITE);p.setTextSize(32);c.drawText("CHANO COMBAT",490,120,p);
    }
    void orb(Canvas c,float x,float y,int color){p.setColor(color);p.setShadowLayer(18,0,0,color);c.drawCircle(x,y,28,p);p.clearShadowLayer();}
    void fighter(Canvas c,float x,int color){p.setColor(color);p.setShadowLayer(14,0,0,color);c.drawCircle(x,400,30,p);c.drawRoundRect(x-34,430,x+34,535,18,18,p);p.clearShadowLayer();p.setStrokeWidth(16);c.drawLine(x-18,525,x-34,590,p);c.drawLine(x+18,525,x+34,590,p);}
    void hud(Canvas c) {
      p.setColor(0xff121c34);c.drawRect(20,15,1260,78,p);
      p.setColor(0xffff8a24);c.drawRect(90,32,90+4.5f*Math.max(0,h1),55,p);
      p.setColor(0xff38c9ff);c.drawRect(810,32,810+4.5f*Math.max(0,h2),55,p);
      p.setColor(Color.WHITE);p.setTextSize(22);c.drawText("J1",35,55,p);c.drawText(two?"J2":"IA",750,55,p);
      if(module.equals("ouya"))c.drawText("Score : "+(int)score,550,690,p);
      if(pause||finished){p.setColor(0xee070b18);c.drawRect(280,220,1000,500,p);p.setColor(Color.WHITE);p.setTextSize(40);c.drawText(pause?"PAUSE":"FIN DE PARTIE",450,320,p);p.setTextSize(22);c.drawText("MENU : reprendre  •  ENTRÉE : recommencer",330,400,p);}
    }
  }
}
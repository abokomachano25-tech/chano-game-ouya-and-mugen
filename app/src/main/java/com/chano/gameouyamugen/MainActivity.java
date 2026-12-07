package com.chano.gameouyamugen;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.InputDevice;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
  LinearLayout root;
  String module="ouya";
  @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);home();}
  TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(12,12,12,12);return t;}
  void base(String title){ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(28,24,28,24);root.setBackgroundColor(0xff090d1d);sc.addView(root);setContentView(sc);TextView h=text(title,30,Color.WHITE);h.setGravity(Gravity.CENTER);root.addView(h);TextView sub=text("CHANO GAME OUYA AND MUGEN • Android TV",14,0xffaab5d0);sub.setGravity(Gravity.CENTER);root.addView(sub);}
  void note(String s){root.addView(text(s,16,0xffd0d8ec));}
  void button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(17);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff202b46));b.setOnClickListener(v->r.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,8,0,8);root.addView(b,lp);}
  void home(){base("CHANO GAME\nOUYA AND MUGEN");note("Deux modules indépendants. Les premiers jeux CHANO intégrés fonctionnent hors ligne.");button("OUVRIR CHANO OUYA",()->module("ouya"));button("OUVRIR CHANO MUGEN",()->module("mugen"));button("DÉTECTER LES MANETTES",()->new AlertDialog.Builder(this).setTitle("Manettes USB / Bluetooth").setMessage(pads()).setPositiveButton("OK",null).show());note("Moteurs CHANO originaux en développement. Pas encore d'émulation complète OUYA ou MUGEN.");}
  String pads(){int n=0;StringBuilder s=new StringBuilder();for(int id:InputDevice.getDeviceIds()){InputDevice d=InputDevice.getDevice(id);if(d!=null&&(d.getSources()&(InputDevice.SOURCE_GAMEPAD|InputDevice.SOURCE_JOYSTICK))!=0){n++;s.append(d.getName()).append("\n");}}return "Manettes détectées : "+n+"\n"+s.toString()+"\nJoueur 1 : première manette\nJoueur 2 : deuxième manette";}
  void module(String m){module=m;boolean o=m.equals("ouya");base(o?"CHANO OUYA":"CHANO MUGEN");note(o?"ARÈNE NÉON : jeu arcade CHANO, déplacement et esquive. Solo contre IA ou deux joueurs.":"CHANO COMBAT : jeu de combat CHANO, déplacements et attaques. Solo contre IA ou deux joueurs.");button("JOUER — 1 JOUEUR",()->play(false));button("JOUER — 2 JOUEURS",()->play(true));button("PARAMÈTRES GRAPHIQUES",()->graphics());button("PARAMÈTRES AUDIO",()->audio());button("COMMANDES",()->new AlertDialog.Builder(this).setTitle("Commandes").setMessage("Manette : stick ou croix directionnelle pour bouger. Bouton A pour action. Clavier joueur 1 : WASD + J/K. Joueur 2 : flèches + pavé numérique. Menu : pause. Retour : quitter.").setPositiveButton("OK",null).show());button("RETOUR",this::home);}
  void play(boolean two){Intent i=new Intent(this,GameActivity.class);i.putExtra("module",module);i.putExtra("twoPlayers",two);startActivity(i);}
  SharedPreferences prefs(){return getSharedPreferences("chano_"+module,MODE_PRIVATE);}
  void graphics(){String[] q={"Basse","Moyenne","Haute"};new AlertDialog.Builder(this).setTitle("Qualité graphique — "+module.toUpperCase()).setSingleChoiceItems(q,prefs().getInt("quality",1),(d,w)->{prefs().edit().putInt("quality",w).apply();d.dismiss();}).setNegativeButton("Fermer",null).show();}
  void audio(){boolean muted=prefs().getBoolean("muted",false);new AlertDialog.Builder(this).setTitle("Audio — "+module.toUpperCase()).setMessage(muted?"Son désactivé":"Son activé").setPositiveButton(muted?"Activer":"Désactiver",(d,w)->prefs().edit().putBoolean("muted",!muted).apply()).setNegativeButton("Fermer",null).show();}
}
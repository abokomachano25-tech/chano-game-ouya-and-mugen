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
import android.widget.EditText;
import android.net.Uri;
import android.content.ActivityNotFoundException;
import android.provider.OpenableColumns;
import org.json.JSONArray;
import org.json.JSONObject;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends Activity {
  LinearLayout root;
  String module="ouya";
  @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);home();}
  TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(12,12,12,12);return t;}
  void base(String title){ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(28,24,28,24);root.setBackgroundColor(0xff090d1d);sc.addView(root);setContentView(sc);TextView h=text(title,30,Color.WHITE);h.setGravity(Gravity.CENTER);root.addView(h);TextView sub=text("CHANO GAME OUYA AND MUGEN • Android TV",14,0xffaab5d0);sub.setGravity(Gravity.CENTER);root.addView(sub);}
  void note(String s){root.addView(text(s,16,0xffd0d8ec));}
  void button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(17);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff202b46));b.setOnClickListener(v->r.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,8,0,8);root.addView(b,lp);}
  void home(){base("CHANO GAME\nOUYA AND MUGEN");note("Deux modules indépendants. Les premiers jeux CHANO intégrés fonctionnent hors ligne.");button("OUVRIR CHANO OUYA",()->module("ouya"));button("OUVRIR CHANO MUGEN",()->module("mugen"));button("DÉTECTER LES MANETTES",this::showPads);note("Moteurs CHANO originaux en développement. Pas encore d'émulation complète OUYA ou MUGEN.");}
  ArrayList<InputDevice> gamepads(){
    ArrayList<InputDevice> list=new ArrayList<>();
    for(int id:InputDevice.getDeviceIds()){InputDevice d=InputDevice.getDevice(id);if(d!=null&&(d.getSources()&(InputDevice.SOURCE_GAMEPAD|InputDevice.SOURCE_JOYSTICK))!=0)list.add(d);}
    Collections.sort(list,(a,b)->Integer.compare(a.getId(),b.getId()));return list;
  }
  String pads(){
    ArrayList<InputDevice> list=gamepads();StringBuilder s=new StringBuilder();
    for(InputDevice d:list)s.append("• ").append(d.getName()).append(" (ID ").append(d.getId()).append(")\n");
    if(list.isEmpty())s.append("Aucune manette détectée.\nConnectez une manette USB ou Bluetooth.");
    return "Manettes détectées : "+list.size()+"\n"+s.toString();
  }
  void showPads(){new AlertDialog.Builder(this).setTitle("Manettes USB / Bluetooth").setMessage(pads()).setPositiveButton("OK",null).show();}
  SharedPreferences prefs(){return getSharedPreferences("chano_"+module,MODE_PRIVATE);}
  void module(String m){
    module=m;boolean o=m.equals("ouya");base(o?"CHANO OUYA":"CHANO MUGEN");
    note(o?"ARÈNE NÉON : jeu arcade CHANO, déplacement, collecte et esquive. Solo contre IA ou deux joueurs.":"CHANO COMBAT : jeu de combat CHANO, déplacements, attaques et défense. Solo contre IA ou deux joueurs.");
    button("JOUER — 1 JOUEUR",()->play(false));button("JOUER — 2 JOUEURS",()->play(true));
    button("CONFIGURER LES MANETTES",this::controllerConfig);
    button("BIBLIOTHÈQUE DE JEUX",this::library);\n    button("SAUVEGARDES ET STATISTIQUES",this::showStats);
    button("PARAMÈTRES GRAPHIQUES",this::graphics);button("PARAMÈTRES AUDIO",this::audio);
    button("COMMANDES",()->new AlertDialog.Builder(this).setTitle("Commandes").setMessage("Manette : stick ou croix pour bouger. A : action / coup rapide. X : coup puissant. B : défense. START ou MENU : pause.\nClavier : WASD + J/K pour le joueur 1 ; flèches + pavé numérique 1/3 pour le joueur 2.").setPositiveButton("OK",null).show());
    button("RETOUR À L'ACCUEIL",this::home);
  }
  void controllerConfig(){
    String[] options={"Attribuer une manette au joueur 1","Attribuer une manette au joueur 2","Effacer les attributions","Voir les attributions"};
    new AlertDialog.Builder(this).setTitle("Configuration des manettes").setItems(options,(d,w)->{
      if(w==0)choosePad(1);else if(w==1)choosePad(2);else if(w==2){prefs().edit().remove("pad1").remove("pad2").apply();controllerConfig();}
      else showAssignments();
    }).show();
  }
  void choosePad(int player){
    ArrayList<InputDevice> list=gamepads();
    if(list.isEmpty()){new AlertDialog.Builder(this).setMessage("Aucune manette détectée. Connectez une manette USB ou Bluetooth puis réessayez.").setPositiveButton("OK",null).show();return;}
    String[] names=new String[list.size()];for(int i=0;i<list.size();i++)names[i]=list.get(i).getName()+" — ID "+list.get(i).getId();
    new AlertDialog.Builder(this).setTitle("Choisir la manette du joueur "+player).setItems(names,(d,w)->{
      int id=list.get(w).getId();int other=prefs().getInt(player==1?"pad2":"pad1",-1);
      if(id==other){new AlertDialog.Builder(this).setMessage("Cette manette est déjà attribuée à l'autre joueur.").setPositiveButton("OK",null).show();return;}
      prefs().edit().putInt(player==1?"pad1":"pad2",id).apply();
      new AlertDialog.Builder(this).setMessage("Manette attribuée au joueur "+player+".").setPositiveButton("OK",null).show();
    }).show();
  }
  void showAssignments(){
    int a=prefs().getInt("pad1",-1),b=prefs().getInt("pad2",-1);
    new AlertDialog.Builder(this).setTitle("Attributions enregistrées").setMessage("Joueur 1 : "+deviceName(a)+"\nJoueur 2 : "+deviceName(b)+"\n\nLes attributions sont propres au module "+module.toUpperCase()+".").setPositiveButton("OK",null).show();
  }
  String deviceName(int id){if(id<0)return "Automatique";InputDevice d=InputDevice.getDevice(id);return d==null?"Manette non connectée (ID "+id+")":d.getName()+" (ID "+id+")";}
  void play(boolean two){
    Intent i=new Intent(this,GameActivity.class);i.putExtra("module",module);i.putExtra("twoPlayers",two);
    i.putExtra("pad1",prefs().getInt("pad1",-1));i.putExtra("pad2",prefs().getInt("pad2",-1));i.putExtra("quality",prefs().getInt("quality",1));i.putExtra("muted",prefs().getBoolean("muted",false));startActivity(i);
  }
  void showStats(){
    SharedPreferences p=prefs();String s="Parties terminées : "+p.getInt("rounds",0)+"\nVictoires joueur 1 : "+p.getInt("wins1",0)+"\nVictoires joueur 2 : "+p.getInt("wins2",0)+"\nMeilleur score arcade : "+p.getInt("bestScore",0);
    new AlertDialog.Builder(this).setTitle("Sauvegardes — "+module.toUpperCase()).setMessage(s+"\n\nCes statistiques sont conservées sur cet appareil.").setPositiveButton("OK",null).setNeutralButton("Réinitialiser",(d,w)->new AlertDialog.Builder(this).setMessage("Effacer les statistiques de ce module ?").setNegativeButton("Annuler",null).setPositiveButton("Effacer",(x,y)->p.edit().remove("rounds").remove("wins1").remove("wins2").remove("bestScore").apply()).show()).show();
  }
  void graphics(){String[] q={"Basse","Moyenne","Haute"};new AlertDialog.Builder(this).setTitle("Qualité graphique — "+module.toUpperCase()).setSingleChoiceItems(q,prefs().getInt("quality",1),(d,w)->{prefs().edit().putInt("quality",w).apply();d.dismiss();}).setNegativeButton("Fermer",null).show();}
  void audio(){boolean muted=prefs().getBoolean("muted",false);new AlertDialog.Builder(this).setTitle("Audio — "+module.toUpperCase()).setMessage(muted?"Son désactivé":"Son activé").setPositiveButton(muted?"Activer":"Désactiver",(d,w)->prefs().edit().putBoolean("muted",!muted).apply()).setNegativeButton("Fermer",null).show();}
}
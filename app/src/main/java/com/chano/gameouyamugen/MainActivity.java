package com.chano.gameouyamugen;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.ClipData;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Build;
import android.os.Environment;
import android.app.ActivityManager;
import android.os.StatFs;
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
import java.io.File;
import java.io.InputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.ArrayDeque;
import java.util.List;
import java.util.HashSet;
import android.provider.DocumentsContract;
import org.apache.commons.compress.archivers.sevenz.SevenZFile;
import org.apache.commons.compress.archivers.sevenz.SevenZArchiveEntry;
import com.github.junrar.Archive;
import com.github.junrar.rarfile.FileHeader;

public class MainActivity extends Activity {
  LinearLayout root;
  String module="ouya";
  static final int COPY_MUGEN_DESTINATION=735;
  String pendingMugenSource="";
  String pendingMugenName="";
  String pendingMugenExtractedPath="";
  @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);home();}
  TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(14,12,14,12);return t;}
  android.graphics.drawable.GradientDrawable panel(int top,int bottom,int stroke){
    android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{top,bottom});
    d.setCornerRadius(22f);d.setStroke(2,stroke);return d;
  }
  void base(String title){
    ScrollView sc=new ScrollView(this);sc.setFillViewport(true);
    root=new LinearLayout(this);root.setOrientation(1);root.setPadding(24,22,24,28);
    root.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{0xff080d20,0xff101a35,0xff080b18}));
    sc.addView(root);setContentView(sc);
    TextView brand=text("CHANO  ✦  GAME CENTER",25,0xfff7f8ff);brand.setGravity(Gravity.CENTER);brand.setTypeface(null,1);root.addView(brand);
    TextView sub=text("OUYA  •  MUGEN / IKEMEN GO  •  ANDROID TV",12,0xff67d9ff);sub.setGravity(Gravity.CENTER);root.addView(sub);
    TextView h=text(title,26,0xffffffff);h.setGravity(Gravity.CENTER);h.setTypeface(null,1);h.setPadding(14,22,14,16);h.setBackground(panel(0xff25205b,0xff111a39,0xff6c4bdb));
    LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.setMargins(0,18,0,12);root.addView(h,hp);
  }
  void note(String s){TextView t=text(s,15,0xffdce7ff);t.setBackground(panel(0xff182747,0xff111b31,0xff304d79));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,7,0,9);root.addView(t,p);}
  void button(String s,Runnable r){
    Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(16);b.setTypeface(null,1);b.setTextColor(0xfff7f8ff);
    b.setMinHeight(58);b.setPadding(18,12,18,12);b.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);b.setFocusable(true);b.setFocusableInTouchMode(true);
    b.setBackground(panel(0xff263d70,0xff182644,0xff536fc0));b.setElevation(3f);
    b.setOnFocusChangeListener((v,focused)->b.setBackground(panel(focused?0xff693fe0:0xff263d70,focused?0xff30206f:0xff182644,focused?0xff8ce8ff:0xff536fc0)));
    b.setOnClickListener(v->r.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,7,0,7);root.addView(b,lp);
  }
  void home(){
    base("ACCUEIL");
    note("UNE SEULE APPLICATION • DEUX UNIVERS DE JEU\nOUYA : applications Android compatibles. MUGEN : moteur IKEMEN GO intégré directement dans CHANO.");
    button("🎮   OUVRIR CHANO OUYA",()->module("ouya"));
    button("⚔️   OUVRIR CHANO MUGEN",()->module("mugen"));
    button("🎛️   DÉTECTER LES MANETTES",this::showPads);
    button("📺   COMPATIBILITÉ DE L’APPAREIL",this::deviceInfo);
    note("MODE HORS LIGNE • COMMANDES EN FRANÇAIS • MANETTES USB / BLUETOOTH");
  }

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
  void deviceInfo(){
    StringBuilder s=new StringBuilder();
    s.append("Appareil : ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append("\n");
    s.append("Version Android : ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
    s.append("Architecture : ");
    if(Build.SUPPORTED_ABIS!=null)for(int i=0;i<Build.SUPPORTED_ABIS.length;i++){if(i>0)s.append(", ");s.append(Build.SUPPORTED_ABIS[i]);}
    s.append("\nTélévision Android : ").append(getPackageManager().hasSystemFeature("android.software.leanback")?"Oui":"Non détectée");
    s.append("\nManette matérielle : ").append(getPackageManager().hasSystemFeature("android.hardware.gamepad")||getPackageManager().hasSystemFeature("android.hardware.joystick")?"Oui":"Non détectée");
    try{ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);s.append("\nRAM totale : ").append(mi.totalMem/(1024L*1024L)).append(" Mo");s.append("\nRAM disponible : ").append(mi.availMem/(1024L*1024L)).append(" Mo");}catch(Exception ignored){}
    try{StatFs fs=new StatFs(Environment.getDataDirectory().getPath());s.append("\nStockage libre : ").append((fs.getAvailableBytes()/(1024L*1024L*1024L))).append(" Go");}catch(Exception ignored){}
    try{s.append("\nVersion CHANO : ").append(getPackageManager().getPackageInfo(getPackageName(),0).versionName);}catch(Exception ignored){}
    s.append("\n\nCes informations aident à évaluer la compatibilité. Elles ne garantissent pas que tous les jeux OUYA ou MUGEN fonctionneront.");
    new AlertDialog.Builder(this).setTitle("Compatibilité de l’appareil").setMessage(s.toString()).setPositiveButton("OK",null).show();
  }
  SharedPreferences prefs(){return getSharedPreferences("chano_"+module,MODE_PRIVATE);}
  void module(String m){
    module=m;boolean o=m.equals("ouya");base(o?"CHANO OUYA":"CHANO MUGEN");
    note(o?"Gestionnaire de jeux Android/OUYA : installe et lance les applications compatibles. Le prototype arcade CHANO reste disponible.":"Moteur IKEMEN GO natif intégré à CHANO : lance les jeux compatibles avec les ressources MUGEN, sans installer une deuxième application.");
    if(o){
      button("JOUER — 1 JOUEUR",()->play(false));
      button("JOUER — 2 JOUEURS",()->play(true));
    }else{
      note("VRAI MOTEUR DE COMBAT IKEMEN GO INTÉGRÉ. Les jeux MUGEN compatibles doivent être importés dans la bibliothèque puis transférés vers un dossier accessible au moteur. Les joueurs et les commandes se règlent dans le jeu chargé.");
      button("⚔️  LANCER IKEMEN GO — COMBATTRE",this::ikemenMenu);
      button("DÉMONSTRATION CHANO (ARCADE)",()->play(false));
    }
    if(o)button("CONFIGURER LES MANETTES",this::controllerConfig);
    else button("MANETTES ET COMMANDES IKEMEN",this::mugenControls);
    button("COMPATIBILITÉ DE L’APPAREIL",this::deviceInfo);
    button("BIBLIOTHÈQUE DE JEUX",this::library);
    if(o)button("JEUX ANDROID / OUYA INSTALLÉS",this::installedAndroidGames);
    button("SAUVEGARDES ET STATISTIQUES",this::showStats);
    button("EXPORTER / RESTAURER CE MODULE",this::backupMenu);
    button("PARAMÈTRES GRAPHIQUES",this::graphics);button("PARAMÈTRES AUDIO",this::audio);
    button("COMMANDES",()->new AlertDialog.Builder(this).setTitle("Commandes").setMessage(module.equals("mugen")?"Manette : direction pour bouger. Carré : coup rapide. Triangle : coup puissant. Rond : défense. START : pause.\nSafari iPhone : croix directionnelle, Carré, Triangle, Rond, Croix, L1/R1, L2/R2, SELECT et START.\nClavier : WASD + J/K pour J1 ; flèches + pavé numérique pour J2.":"Manette : stick ou croix pour bouger. A : action. X : action secondaire. START ou MENU : pause.\nClavier : WASD pour J1 ; flèches pour J2.").setPositiveButton("OK",null).show());
    button("RETOUR À L'ACCUEIL",this::home);
  }
  void installedAndroidGames(){
    Intent query=new Intent(Intent.ACTION_MAIN);query.addCategory(Intent.CATEGORY_LAUNCHER);
    List<android.content.pm.ResolveInfo> matches=getPackageManager().queryIntentActivities(query,0);
    ArrayList<android.content.pm.ResolveInfo> apps=new ArrayList<>();HashSet<String> seen=new HashSet<>();
    for(android.content.pm.ResolveInfo info:matches){
      String pkg=info.activityInfo==null?"":info.activityInfo.packageName;
      if(pkg.isEmpty()||pkg.equals(getPackageName())||!seen.add(pkg))continue;
      apps.add(info);
    }
    Collections.sort(apps,(a,b)->String.valueOf(a.loadLabel(getPackageManager())).compareToIgnoreCase(String.valueOf(b.loadLabel(getPackageManager()))));
    if(apps.isEmpty()){new AlertDialog.Builder(this).setTitle("Jeux installés").setMessage("Aucune autre application avec une icône de lancement n’a été détectée. Installe d’abord un APK compatible depuis la bibliothèque.").setPositiveButton("OK",null).show();return;}
    String[] labels=new String[apps.size()];
    for(int i=0;i<apps.size();i++)labels[i]=String.valueOf(apps.get(i).loadLabel(getPackageManager()))+"\n"+apps.get(i).activityInfo.packageName;
    new AlertDialog.Builder(this).setTitle("Applications / jeux installés").setItems(labels,(d,w)->{
      String pkg=apps.get(w).activityInfo.packageName;Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);
      if(launch!=null){try{startActivity(launch);}catch(Exception e){new AlertDialog.Builder(this).setMessage("Impossible de lancer cette application sur cet appareil.").setPositiveButton("OK",null).show();}}
      else new AlertDialog.Builder(this).setMessage("Aucun écran de lancement trouvé pour cette application.").setPositiveButton("OK",null).show();
    }).setNegativeButton("Fermer",null).show();
  }
  void ikemenMenu(){
    if(Build.VERSION.SDK_INT<33){new AlertDialog.Builder(this).setTitle("Compatibilité IKEMEN GO").setMessage("Le moteur intégré demande Android 13 ou une version plus récente. CHANO OUYA reste disponible sur cet appareil.").setPositiveButton("OK",null).show();return;}
    boolean arm64=false;for(String abi:Build.SUPPORTED_ABIS)if("arm64-v8a".equals(abi))arm64=true;
    if(!arm64){new AlertDialog.Builder(this).setTitle("Appareil non compatible").setMessage("Le moteur IKEMEN GO intégré nécessite un processeur ARM64 (arm64-v8a).").setPositiveButton("OK",null).show();return;}
    prepareIkemenRemotePad(new Intent(this,org.libsdl.app.SDLActivity.class));
  }
  void prepareIkemenRemotePad(Intent launch){
    String ip=LocalPadServer.findIp();
    String address=ip.isEmpty()?"Adresse IP introuvable":"http://"+ip+":8766";
    String message="Le moteur CHANO IKEMEN GO possède maintenant sa propre page de manette Safari.\\n\\n1. Connecte l’iPhone et le téléviseur au même Wi-Fi ou point d’accès.\\n2. Ouvre cette adresse dans Safari :\\n"+address+"\\n3. Garde Safari ouvert et lance le moteur.\\n\\nP1 : flèches + A/S/D/Z/Q/W/E/R.\\nP2 : I/K/J/L + U/O/P/M + 1/2/3/4/5/6.\\n\\nLa page et le récepteur tournent dans IKEMEN GO : ils restent disponibles pendant le combat.";
    new AlertDialog.Builder(this).setTitle("Manette iPhone pour IKEMEN GO").setMessage(message)
      .setNegativeButton("Annuler",null)
      .setPositiveButton("LANCER LE MOTEUR INTÉGRÉ",(d,w)->{try{startActivity(launch);}catch(Exception e){new AlertDialog.Builder(this).setTitle("Démarrage impossible").setMessage("Le moteur intégré n’a pas pu démarrer. Vérifie Android 13+, ARM64 et la compatibilité graphique du téléviseur.").setPositiveButton("OK",null).show();}})
      .show();
  }
  void mugenControls(){
    String message="MANETTES USB / BLUETOOTH\\nConnecte une ou deux manettes avant de lancer IKEMEN GO. Le moteur reçoit les entrées physiques via SDL.\\n\\nCONFIGURATION DANS IKEMEN\\nOuvre les options du moteur puis la configuration des commandes (Input Config) pour attribuer les directions et les boutons aux joueurs 1 et 2. Les attributions de la mini-démo CHANO ne remplacent pas les réglages du moteur.\\n\\nMANETTE IPHONE / SAFARI\\nLa manette tactile CHANO utilise le réseau local. L’iPhone et la TV doivent être connectés au même Wi-Fi ou point d’accès. Garde Safari ouvert pendant le jeu.";
    new AlertDialog.Builder(this).setTitle("Commandes du moteur MUGEN").setMessage(message).setPositiveButton("OK",null).show();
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
  void backupMenu(){
    String[] choices={"Exporter la sauvegarde de ce module","Restaurer une sauvegarde"};
    new AlertDialog.Builder(this).setTitle("Sauvegarde — "+module.toUpperCase()).setItems(choices,(d,w)->{
      Intent i=new Intent(w==0?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT);
      i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");
      i.putExtra(Intent.EXTRA_TITLE,"chano-"+module+"-backup.json");
      if(w==0)startActivityForResult(i,EXPORT_BACKUP);else startActivityForResult(i,IMPORT_BACKUP);
    }).show();
  }
  void writeBackup(Uri uri){
    try{
      JSONObject backup=new JSONObject();backup.put("format","CHANO_BACKUP_V1");backup.put("module",module);
      JSONObject values=new JSONObject();
      for(java.util.Map.Entry<String,?> e:prefs().getAll().entrySet())values.put(e.getKey(),e.getValue());
      backup.put("preferences",values);
      try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
        if(out==null)throw new java.io.IOException("Destination inaccessible.");
        out.write(backup.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));
      }
      new AlertDialog.Builder(this).setTitle("Sauvegarde exportée").setMessage("La sauvegarde de "+module.toUpperCase()+" a été enregistrée. Conserve ce fichier dans un endroit sûr.").setPositiveButton("OK",null).show();
    }catch(Exception e){
      new AlertDialog.Builder(this).setTitle("Export impossible").setMessage(e.getMessage()==null?"Erreur d’écriture.":e.getMessage()).setPositiveButton("OK",null).show();
    }
  }
  void readBackup(Uri uri){
    try(InputStream in=getContentResolver().openInputStream(uri)){
      if(in==null)throw new java.io.IOException("Fichier inaccessible.");
      java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();byte[] buffer=new byte[8192];int n;int total=0;
      while((n=in.read(buffer))!=-1){total+=n;if(total>5*1024*1024)throw new java.io.IOException("Fichier de sauvegarde trop volumineux.");bytes.write(buffer,0,n);}
      JSONObject backup=new JSONObject(new String(bytes.toByteArray(),java.nio.charset.StandardCharsets.UTF_8));
      if(!"CHANO_BACKUP_V1".equals(backup.optString("format")))throw new java.io.IOException("Format de sauvegarde non reconnu.");
      if(!module.equals(backup.optString("module")))throw new java.io.IOException("Cette sauvegarde appartient au module "+backup.optString("module").toUpperCase()+". Ouvre ce module pour la restaurer.");
      JSONObject values=backup.getJSONObject("preferences");
      new AlertDialog.Builder(this).setTitle("Confirmer la restauration")
        .setMessage("Cette opération remplacera les données et réglages actuels de "+module.toUpperCase()+". Continuer ?")
        .setNegativeButton("Annuler",null).setPositiveButton("Restaurer",(d,w)->applyBackup(values)).show();
    }catch(Exception e){
      new AlertDialog.Builder(this).setTitle("Restauration impossible").setMessage(e.getMessage()==null?"Fichier invalide ou illisible.":e.getMessage()).setPositiveButton("OK",null).show();
    }
  }

  void applyBackup(JSONObject values){
    try{
      SharedPreferences.Editor editor=prefs().edit().clear();java.util.Iterator<String> keys=values.keys();
      while(keys.hasNext()){
        String key=keys.next();Object value=values.get(key);
        if(value instanceof Boolean)editor.putBoolean(key,(Boolean)value);
        else if(value instanceof Integer)editor.putInt(key,(Integer)value);
        else if(value instanceof Long)editor.putLong(key,(Long)value);
        else if(value instanceof Number)editor.putLong(key,((Number)value).longValue());
        else if(value instanceof String)editor.putString(key,(String)value);
      }
      editor.apply();
      new AlertDialog.Builder(this).setTitle("Sauvegarde restaurée").setMessage("Les données et réglages de "+module.toUpperCase()+" ont été restaurés.").setPositiveButton("OK",(d,w)->module(module)).show();
    }catch(Exception e){new AlertDialog.Builder(this).setMessage("Impossible d’appliquer cette sauvegarde.").setPositiveButton("OK",null).show();}
  }

  void showStats(){
    SharedPreferences p=prefs();String s="Parties terminées : "+p.getInt("rounds",0)+"\nVictoires joueur 1 : "+p.getInt("wins1",0)+"\nVictoires joueur 2 : "+p.getInt("wins2",0)+"\nMeilleur score arcade : "+p.getInt("bestScore",0);
    new AlertDialog.Builder(this).setTitle("Sauvegardes — "+module.toUpperCase()).setMessage(s+"\n\nCes statistiques sont conservées sur cet appareil.").setPositiveButton("OK",null).setNeutralButton("Réinitialiser",(d,w)->new AlertDialog.Builder(this).setMessage("Effacer les statistiques de ce module ?").setNegativeButton("Annuler",null).setPositiveButton("Effacer",(x,y)->p.edit().remove("rounds").remove("wins1").remove("wins2").remove("bestScore").apply()).show()).show();
  }
  void graphics(){String[] q={"Basse","Moyenne","Haute"};new AlertDialog.Builder(this).setTitle("Qualité graphique — "+module.toUpperCase()).setSingleChoiceItems(q,prefs().getInt("quality",1),(d,w)->{prefs().edit().putInt("quality",w).apply();d.dismiss();}).setNegativeButton("Fermer",null).show();}
  void audio(){boolean muted=prefs().getBoolean("muted",false);new AlertDialog.Builder(this).setTitle("Audio — "+module.toUpperCase()).setMessage(muted?"Son désactivé":"Son activé").setPositiveButton(muted?"Activer":"Désactiver",(d,w)->prefs().edit().putBoolean("muted",!muted).apply()).setNegativeButton("Fermer",null).show();}

  void showFormats(){
    String message=module.equals("ouya")
      ?"APK : applications Android/OUYA. XAPK, APKS, OBB et données : nécessitent un traitement adapté. La compatibilité dépend d'Android, de l'architecture et de la signature."
      :"MUGEN PC : dossiers, ZIP, 7Z et RAR (extraction intégrée), personnages, stages et ressources. Pour RAR, saisis le mot de passe si nécessaire. Les archives extraites sont copiées vers un dossier partagé puis ouvertes depuis IKEMEN GO. APK Android : installés séparément avec confirmation. Les EXE Windows ne se lancent pas directement sur Android. Les archives multi-volumes peuvent nécessiter toutes leurs parties.";
    new AlertDialog.Builder(this).setTitle("Formats — "+module.toUpperCase()).setMessage(message+"\n\nImporter un fichier ne garantit pas son exécution.").setPositiveButton("OK",null).show();
  }
  static final int PICK_GAME_FILE=731;
  static final int PICK_GAME_FOLDER=732;
  static final int EXPORT_BACKUP=733;
  static final int IMPORT_BACKUP=734;
  void library(){
    base("BIBLIOTHÈQUE — "+module.toUpperCase());
    note(module.equals("mugen")?"Comme PPSSPP : importe tes jeux MUGEN, transfère leur dossier vers un emplacement partagé, puis lance IKEMEN GO pour charger le jeu. Les fichiers PC ne sont pas installés comme des APK.":"Importe les APK Android, installe-les avec l’autorisation Android, puis lance les jeux depuis la bibliothèque.");
    button("FORMATS ET COMPATIBILITÉ",this::showFormats);
    button("IMPORTER UN OU PLUSIEURS FICHIERS",this::pickGameFile);
    if(module.equals("mugen")){button("IMPORTER UN DOSSIER MUGEN",this::pickGameFolder);button("COPIER UN DOSSIER VERS IKEMEN GO ET JOUER",this::chooseMugenFolderToCopy);}
    button("RECHERCHER DANS LA BIBLIOTHÈQUE",this::searchLibrary);
    button("AJOUTER UNE FICHE DE JEU",()->addGame(null,null));
    JSONArray a=libraryData();
    if(a.length()==0)note("Votre bibliothèque est vide. Importez un fichier légalement obtenu ou ajoutez une fiche.");
    for(int i=0;i<a.length();i++){
      JSONObject o=a.optJSONObject(i);if(o==null)continue;
      final String id=o.optString("id");
      String title=o.optString("title","Jeu sans titre");
      String kind=o.optString("kind","Jeu");
      String file=o.optString("fileName","");
      button(title+"  •  "+kind+(file.isEmpty()?"":"\nFichier : "+file),()->gameDetails(id));
    }
    button("RETOUR AU MODULE",()->module(module));
  }
  JSONArray libraryData(){try{return new JSONArray(prefs().getString("library","[]"));}catch(Exception e){return new JSONArray();}}
  void saveLibrary(JSONArray a){prefs().edit().putString("library",a.toString()).apply();}
  void pickGameFile(){
    Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
    try{startActivityForResult(i,PICK_GAME_FILE);}catch(ActivityNotFoundException e){new AlertDialog.Builder(this).setMessage("Sélecteur de fichiers indisponible.").setPositiveButton("OK",null).show();}
  }
  @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
    super.onActivityResult(requestCode,resultCode,data);
    if(resultCode==RESULT_OK&&data!=null&&requestCode==PICK_GAME_FILE){
      ClipData clips=data.getClipData();
      if(clips!=null){
        for(int n=0;n<clips.getItemCount();n++){Uri u=clips.getItemAt(n).getUri();keepReadPermission(u);addImportedFile(u);}
      }else if(data.getData()!=null){Uri u=data.getData();keepReadPermission(u);addImportedFile(u);}
      library();
    }else if(resultCode==RESULT_OK&&data!=null&&requestCode==PICK_GAME_FOLDER&&data.getData()!=null){
      Uri tree=data.getData();try{getContentResolver().takePersistableUriPermission(tree,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);}catch(Exception ignored){}
      addFolderEntry(tree);library();
    }else if(resultCode==RESULT_OK&&data!=null&&data.getData()!=null&&requestCode==COPY_MUGEN_DESTINATION){
      Uri destination=data.getData();try{getContentResolver().takePersistableUriPermission(destination,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);}catch(Exception ignored){}
      if(!pendingMugenExtractedPath.isEmpty()){copyExtractedMugenToSharedStorage(new File(pendingMugenExtractedPath),pendingMugenName,destination);pendingMugenExtractedPath="";pendingMugenName="";}
      else if(!pendingMugenSource.isEmpty()){copyMugenFolderToSharedStorage(Uri.parse(pendingMugenSource),pendingMugenName,destination);pendingMugenSource="";pendingMugenName="";}
    }else if(resultCode==RESULT_OK&&data!=null&&data.getData()!=null&&requestCode==EXPORT_BACKUP){
      writeBackup(data.getData());
    }else if(resultCode==RESULT_OK&&data!=null&&data.getData()!=null&&requestCode==IMPORT_BACKUP){
      readBackup(data.getData());
    }
  }
  void keepReadPermission(Uri uri){try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}}
  void addImportedFile(Uri uri){
    String file=displayFileName(uri);String ext=file.contains(".")?file.substring(file.lastIndexOf(".")+1).toLowerCase():"";
    String kind;
    if(module.equals("ouya"))kind=ext.equals("apk")?"APK Android / OUYA":(ext.equals("xapk")||ext.equals("apks")?"Paquet Android (traitement requis)":(ext.equals("obb")?"Données OBB":"Fichier à vérifier"));
    else kind=(ext.equals("zip")||ext.equals("7z")||ext.equals("rar"))?"Archive MUGEN (extraction requise)":(ext.equals("apk")?"APK Android":"Ressource MUGEN / fichier à vérifier");
    JSONArray a=libraryData();JSONObject o=new JSONObject();
    try{o.put("id",java.util.UUID.randomUUID().toString());o.put("title",file);o.put("kind",kind);o.put("uri",uri.toString());o.put("fileName",file);a.put(o);saveLibrary(a);}catch(Exception ignored){}
  }
  void chooseMugenFolderToCopy(){
    JSONArray a=libraryData();ArrayList<JSONObject> folders=new ArrayList<>();ArrayList<String> labels=new ArrayList<>();
    for(int i=0;i<a.length();i++){JSONObject item=a.optJSONObject(i);if(item==null)continue;
      if(("Dossier de contenu MUGEN".equals(item.optString("kind"))&&!item.optString("uri").isEmpty())||!item.optString("extractedPath").isEmpty()){
        folders.add(item);labels.add(item.optString("title","Jeu MUGEN")+(item.optString("extractedPath").isEmpty()?"":" (ZIP extrait)"));
      }
    }
    if(folders.isEmpty()){new AlertDialog.Builder(this).setTitle("Aucun dossier MUGEN").setMessage("Importe d’abord un dossier MUGEN dans la bibliothèque.").setPositiveButton("OK",null).show();return;}
    new AlertDialog.Builder(this).setTitle("Choisir le dossier à copier").setItems(labels.toArray(new String[0]),(d,w)->{
      JSONObject chosen=folders.get(w);pendingMugenSource=chosen.optString("uri");pendingMugenExtractedPath=chosen.optString("extractedPath");pendingMugenName=chosen.optString("title","CHANO_MUGEN");
      Intent picker=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);picker.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
      try{startActivityForResult(picker,COPY_MUGEN_DESTINATION);}catch(Exception e){pendingMugenSource="";pendingMugenName="";new AlertDialog.Builder(this).setMessage("Le sélecteur de dossiers Android est indisponible.").setPositiveButton("OK",null).show();}
    }).setNegativeButton("Annuler",null).show();
  }
  void copyMugenFolderToSharedStorage(Uri sourceTree,String folderName,Uri destinationTree){
    new Thread(()->{
      String result="";long[] counts={0,0};
      try{
        String sourceId=DocumentsContract.getTreeDocumentId(sourceTree);
        String destinationId=DocumentsContract.getTreeDocumentId(destinationTree);
        Uri destinationRoot=DocumentsContract.buildDocumentUriUsingTree(destinationTree,destinationId);
        Uri newFolder=DocumentsContract.createDocument(getContentResolver(),destinationRoot,DocumentsContract.Document.MIME_TYPE_DIR,"CHANO_MUGEN_"+safeName(folderName));
        if(newFolder==null)throw new java.io.IOException("Impossible de créer le dossier de destination.");
        String newFolderId=DocumentsContract.getDocumentId(newFolder);
        copyMugenTreeLevel(sourceTree,sourceId,destinationTree,newFolderId,0,counts);
        result="Copie terminée : "+counts[0]+" élément(s), "+(counts[1]/(1024*1024))+" Mo.\n\nLance ensuite le moteur IKEMEN GO intégré depuis CHANO MUGEN et sélectionne le dossier CHANO_MUGEN dans son sélecteur de contenu.";
      }catch(Exception e){result="Copie interrompue : "+(e.getMessage()==null?"erreur d’accès":e.getMessage())+"\nLes éléments déjà copiés peuvent rester dans le dossier de destination.";}
      final String message=result;
      runOnUiThread(()->new AlertDialog.Builder(this).setTitle("Transfert vers IKEMEN GO").setMessage(message).setPositiveButton("OK",null).show());
    }).start();
  }

  void copyExtractedMugenToSharedStorage(File sourceRoot,String folderName,Uri destinationTree){
    new Thread(()->{
      String result="";long[] counts={0,0};
      try{
        if(!sourceRoot.isDirectory())throw new java.io.IOException("Le dossier extrait est introuvable.");
        String destinationId=DocumentsContract.getTreeDocumentId(destinationTree);
        Uri destinationRoot=DocumentsContract.buildDocumentUriUsingTree(destinationTree,destinationId);
        Uri newFolder=DocumentsContract.createDocument(getContentResolver(),destinationRoot,DocumentsContract.Document.MIME_TYPE_DIR,"CHANO_MUGEN_"+safeName(folderName));
        if(newFolder==null)throw new java.io.IOException("Impossible de créer le dossier de destination.");
        copyLocalMugenLevel(sourceRoot,destinationTree,DocumentsContract.getDocumentId(newFolder),0,counts);
        result="Copie terminée : "+counts[0]+" élément(s), "+(counts[1]/(1024*1024))+" Mo.";
      }catch(Exception e){result="Copie interrompue : "+(e.getMessage()==null?"erreur d’accès":e.getMessage());}
      final String message=result;
      runOnUiThread(()->new AlertDialog.Builder(this).setTitle("Transfert vers IKEMEN GO").setMessage(message+"\\n\\nDans le moteur intégré, sélectionne le dossier CHANO_MUGEN créé dans l’emplacement partagé.").setNegativeButton("Fermer",null).setPositiveButton("LANCER IKEMEN GO",(d,w)->{Intent launch=new Intent(this,org.libsdl.app.SDLActivity.class);if(launch!=null)prepareIkemenRemotePad(launch);else ikemenMenu();}).show());
    }).start();
  }
  void copyLocalMugenLevel(File source,Uri destinationTree,String destinationParentId,int depth,long[] counts)throws Exception{
    if(depth>16)throw new java.io.IOException("Profondeur maximale de 16 dossiers atteinte.");
    File[] children=source.listFiles();if(children==null)throw new java.io.IOException("Impossible de lire : "+source.getName());
    for(File child:children){
      if(++counts[0]>5000)throw new java.io.IOException("Limite de 5 000 éléments atteinte.");
      Uri parent=DocumentsContract.buildDocumentUriUsingTree(destinationTree,destinationParentId);
      if(child.isDirectory()){
        Uri dir=DocumentsContract.createDocument(getContentResolver(),parent,DocumentsContract.Document.MIME_TYPE_DIR,child.getName());
        if(dir==null)throw new java.io.IOException("Création impossible : "+child.getName());
        copyLocalMugenLevel(child,destinationTree,DocumentsContract.getDocumentId(dir),depth+1,counts);
      }else{
        Uri file=DocumentsContract.createDocument(getContentResolver(),parent,"application/octet-stream",child.getName());
        if(file==null)throw new java.io.IOException("Création impossible : "+child.getName());
        try(InputStream in=new java.io.FileInputStream(child);OutputStream out=getContentResolver().openOutputStream(file,"w")){
          if(out==null)throw new java.io.IOException("Écriture impossible : "+child.getName());
          byte[] buffer=new byte[32768];int n;
          while((n=in.read(buffer))!=-1){counts[1]+=n;if(counts[1]>536870912L)throw new java.io.IOException("Limite de 512 Mo copiés atteinte.");out.write(buffer,0,n);}
        }
      }
    }
  }
  void copyMugenTreeLevel(Uri sourceTree,String sourceParentId,Uri destinationTree,String destinationParentId,int depth,long[] counts)throws Exception{
    if(depth>16)throw new java.io.IOException("Profondeur maximale de 16 dossiers atteinte.");
    Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(sourceTree,sourceParentId);
    try(android.database.Cursor cursor=getContentResolver().query(children,new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE},null,null,null)){
      if(cursor==null)throw new java.io.IOException("Impossible de lire le dossier source.");
      while(cursor.moveToNext()){
        if(++counts[0]>5000)throw new java.io.IOException("Limite de 5 000 éléments atteinte.");
        String childId=cursor.getString(0);String name=cursor.getString(1);String mime=cursor.getString(2);
        if(name==null||name.trim().isEmpty())name="ressource";
        Uri destinationParent=DocumentsContract.buildDocumentUriUsingTree(destinationTree,destinationParentId);
        Uri sourceDocument=DocumentsContract.buildDocumentUriUsingTree(sourceTree,childId);
        if(DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)){
          Uri newDir=DocumentsContract.createDocument(getContentResolver(),destinationParent,DocumentsContract.Document.MIME_TYPE_DIR,name);
          if(newDir==null)throw new java.io.IOException("Création impossible : "+name);
          copyMugenTreeLevel(sourceTree,childId,destinationTree,DocumentsContract.getDocumentId(newDir),depth+1,counts);
        }else{
          String safeMime=(mime==null||mime.isEmpty()||DocumentsContract.Document.MIME_TYPE_DIR.equals(mime))?"application/octet-stream":mime;
          Uri newFile=DocumentsContract.createDocument(getContentResolver(),destinationParent,safeMime,name);
          if(newFile==null)throw new java.io.IOException("Création impossible : "+name);
          try(InputStream in=getContentResolver().openInputStream(sourceDocument);OutputStream out=getContentResolver().openOutputStream(newFile,"w")){
            if(in==null||out==null)throw new java.io.IOException("Lecture ou écriture impossible : "+name);
            byte[] buffer=new byte[32768];int n;
            while((n=in.read(buffer))!=-1){counts[1]+=n;if(counts[1]>536870912L)throw new java.io.IOException("Limite de 512 Mo copiés atteinte.");out.write(buffer,0,n);}
          }
        }
      }
    }
  }
  void pickGameFolder(){
    Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
    try{startActivityForResult(i,PICK_GAME_FOLDER);}catch(Exception e){new AlertDialog.Builder(this).setMessage("Sélecteur de dossiers indisponible sur cet appareil.").setPositiveButton("OK",null).show();}
  }
  void addFolderEntry(Uri tree){
    JSONArray a=libraryData();JSONObject o=new JSONObject();
    try{o.put("id",java.util.UUID.randomUUID().toString());o.put("title","Dossier MUGEN");o.put("kind","Dossier de contenu MUGEN");o.put("uri",tree.toString());o.put("fileName","Dossier sélectionné");a.put(o);saveLibrary(a);}catch(Exception ignored){}
  }

  void extractZip(Uri source,String displayName,String itemId){
    final String targetModule=module;
    final SharedPreferences targetPrefs=getSharedPreferences("chano_"+targetModule,MODE_PRIVATE);
    final File destination=new File(getFilesDir(),"imports/"+targetModule+"/"+safeName(displayName)+"_"+itemId.substring(0,8));
    new Thread(()->{
      boolean ok=false;String message="";
      try{
        if(destination.exists())deleteTree(destination);
        if(!destination.mkdirs()&&!destination.isDirectory())throw new java.io.IOException("Impossible de créer le dossier.");
        long total=0;int entries=0;byte[] buffer=new byte[16384];
        InputStream raw=getContentResolver().openInputStream(source);
        if(raw==null)throw new java.io.IOException("Fichier source inaccessible.");
        try(ZipInputStream zip=new ZipInputStream(raw)){
          ZipEntry entry;
          while((entry=zip.getNextEntry())!=null){
            if(++entries>10000)throw new java.io.IOException("Limite de 10 000 éléments atteinte.");
            File out=new File(destination,entry.getName());
            String rootPath=destination.getCanonicalPath()+File.separator;
            if(!out.getCanonicalPath().startsWith(rootPath))throw new java.io.IOException("Chemin interdit détecté.");
            if(entry.isDirectory()){
              if(!out.isDirectory()&&!out.mkdirs())throw new java.io.IOException("Création de dossier impossible.");
            }else{
              File parent=out.getParentFile();if(parent!=null&&!parent.isDirectory()&&!parent.mkdirs())throw new java.io.IOException("Création de dossier impossible.");
              try(FileOutputStream stream=new FileOutputStream(out)){
                int n;while((n=zip.read(buffer))!=-1){total+=n;if(total>536870912L)throw new java.io.IOException("Limite de 512 Mo décompressés atteinte.");stream.write(buffer,0,n);}
              }
            }
            zip.closeEntry();
          }
        }
        ok=true;message="Extraction terminée : "+entries+" élément(s), "+(total/(1024*1024))+" Mo.";
      }catch(Exception e){
        deleteTree(destination);
        message="Extraction interrompue : "+(e.getMessage()==null?"erreur de lecture":e.getMessage());
      }
      final boolean success=ok;final String result=message;final String path=destination.getAbsolutePath();
      runOnUiThread(()->{
        if(success){
          JSONArray data;try{data=new JSONArray(targetPrefs.getString("library","[]"));}catch(Exception e){data=new JSONArray();}
          for(int i=0;i<data.length();i++){JSONObject item=data.optJSONObject(i);if(item!=null&&itemId.equals(item.optString("id"))){try{item.put("extractedPath",path);item.put("kind","Archive ZIP extraite");}catch(Exception ignored){}break;}}
          targetPrefs.edit().putString("library",data.toString()).apply();
        }
        new AlertDialog.Builder(this).setTitle("Importation ZIP").setMessage(result).setPositiveButton("OK",(d,w)->{if(targetModule.equals(module))library();}).show();
      });
    }).start();
  }

  File copyArchiveToCache(Uri source,String suffix)throws Exception{
    File folder=new File(getCacheDir(),"archive-imports");if(!folder.exists()&&!folder.mkdirs())throw new java.io.IOException("Dossier temporaire indisponible.");
    File archiveFile=File.createTempFile("chano_",suffix,folder);
    try(InputStream in=getContentResolver().openInputStream(source);FileOutputStream out=new FileOutputStream(archiveFile)){
      if(in==null)throw new java.io.IOException("Fichier source inaccessible.");
      byte[] buffer=new byte[32768];int n;long total=0;
      while((n=in.read(buffer))!=-1){total+=n;if(total>536870912L)throw new java.io.IOException("L’archive dépasse la limite de 512 Mo.");out.write(buffer,0,n);}
    }catch(Exception e){archiveFile.delete();throw e;}
    return archiveFile;
  }
  File archiveOutput(File destination,String entryName)throws Exception{
    if(entryName==null||entryName.trim().isEmpty())return null;
    String normalized=entryName.replace('\\','/');
    File out=new File(destination,normalized);
    String root=destination.getCanonicalPath()+File.separator;
    String path=out.getCanonicalPath();
    if(!path.startsWith(root))throw new java.io.IOException("Chemin interdit détecté dans l’archive.");
    int depth=normalized.split("/").length;
    if(depth>16)throw new java.io.IOException("Profondeur maximale de 16 dossiers atteinte.");
    return out;
  }
  void copyArchiveEntry(InputStream in,File out,long[] totals)throws Exception{
    File parent=out.getParentFile();if(parent!=null&&!parent.isDirectory()&&!parent.mkdirs())throw new java.io.IOException("Création de dossier impossible.");
    try(FileOutputStream stream=new FileOutputStream(out)){
      byte[] buffer=new byte[16384];int n;
      while((n=in.read(buffer))!=-1){totals[1]+=n;if(totals[1]>536870912L)throw new java.io.IOException("Limite de 512 Mo décompressés atteinte.");stream.write(buffer,0,n);}
    }
  }
  void extractSevenZ(Uri source,String displayName,String itemId){extractExternalArchive(source,displayName,itemId,"7z");}
  void extractRar(Uri source,String displayName,String itemId){
    EditText password=new EditText(this);
    password.setSingleLine(true);
    password.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
    password.setHint("Mot de passe (laisser vide si aucun)");
    new AlertDialog.Builder(this).setTitle("Extraction RAR").setMessage("Si l’archive est protégée, saisis son mot de passe. Sinon, laisse le champ vide.")
      .setView(password).setNegativeButton("Annuler",null)
      .setPositiveButton("Extraire",(d,w)->extractExternalArchive(source,displayName,itemId,"rar",password.getText().toString()))
      .show();
  }
  void extractExternalArchive(Uri source,String displayName,String itemId,String format){extractExternalArchive(source,displayName,itemId,format,"");}
  void extractExternalArchive(Uri source,String displayName,String itemId,String format,String password){
    final String targetModule=module;
    final SharedPreferences targetPrefs=getSharedPreferences("chano_"+targetModule,MODE_PRIVATE);
    final File destination=new File(getFilesDir(),"imports/"+targetModule+"/"+safeName(displayName)+"_"+itemId.substring(0,8));
    new Thread(()->{
      boolean ok=false;String message="";File archiveFile=null;long[] totals={0,0};
      try{
        if(destination.exists())deleteTree(destination);
        if(!destination.mkdirs()&&!destination.isDirectory())throw new java.io.IOException("Impossible de créer le dossier d’extraction.");
        archiveFile=copyArchiveToCache(source,format.equals("7z")?".7z":".rar");
        if(format.equals("7z")){
          try(SevenZFile sevenZ=new SevenZFile(archiveFile)){
            SevenZArchiveEntry entry;
            byte[] buffer=new byte[16384];
            while((entry=sevenZ.getNextEntry())!=null){
              if(++totals[0]>10000)throw new java.io.IOException("Limite de 10 000 éléments atteinte.");
              File out=archiveOutput(destination,entry.getName());if(out==null)continue;
              if(entry.isDirectory()){if(!out.isDirectory()&&!out.mkdirs())throw new java.io.IOException("Création de dossier impossible.");}
              else{
                File parent=out.getParentFile();if(parent!=null&&!parent.isDirectory()&&!parent.mkdirs())throw new java.io.IOException("Création de dossier impossible.");
                try(FileOutputStream stream=new FileOutputStream(out)){
                  int n;while((n=sevenZ.read(buffer))!=-1){totals[1]+=n;if(totals[1]>536870912L)throw new java.io.IOException("Limite de 512 Mo décompressés atteinte.");stream.write(buffer,0,n);}
                }
              }
            }
          }
        }else{
          try(Archive rar=new Archive(archiveFile,password==null||password.isEmpty()?null:password)){
            if(rar.isEncrypted()&&(password==null||password.isEmpty()))throw new java.io.IOException("Cette archive est protégée par mot de passe. Relance l’extraction et saisis le mot de passe.");
            if(rar.hasBrokenHeaders())throw new java.io.IOException("Les en-têtes RAR sont endommagés ou incomplets.");
            FileHeader header;
            while((header=rar.nextFileHeader())!=null){
              if(++totals[0]>10000)throw new java.io.IOException("Limite de 10 000 éléments atteinte.");
              if(header.isEncrypted()&&(password==null||password.isEmpty()))throw new java.io.IOException("Un fichier de cette archive est chiffré. Relance l’extraction et saisis le mot de passe.");
              String entryName=header.getFileName();
              File out=archiveOutput(destination,entryName);if(out==null)continue;
              if(header.isDirectory()){if(!out.isDirectory()&&!out.mkdirs())throw new java.io.IOException("Création de dossier impossible : "+entryName);}
              else{
                try(InputStream entry=rar.getInputStream(header)){
                  if(entry==null)throw new java.io.IOException("Impossible de lire l'entrée RAR : "+entryName);
                  copyArchiveEntry(entry,out,totals);
                }
              }
            }
            if(totals[0]==0)throw new java.io.IOException("Aucun fichier exploitable trouvé. Vérifie que l'archive n'est pas multi-volume ou endommagée.");
          }
        }
        ok=true;message="Extraction "+format.toUpperCase()+" terminée : "+totals[0]+" élément(s), "+(totals[1]/(1024*1024))+" Mo.";
      }catch(Exception e){
        deleteTree(destination);
        message="Extraction "+format.toUpperCase()+" interrompue : "+(e.getMessage()==null?"archive illisible ou format non pris en charge":e.getMessage());
      }finally{if(archiveFile!=null)archiveFile.delete();}
      final boolean success=ok;final String result=message;final String path=destination.getAbsolutePath();
      runOnUiThread(()->{
        if(success){
          JSONArray data;try{data=new JSONArray(targetPrefs.getString("library","[]"));}catch(Exception e){data=new JSONArray();}
          for(int i=0;i<data.length();i++){JSONObject item=data.optJSONObject(i);if(item!=null&&itemId.equals(item.optString("id"))){try{item.put("extractedPath",path);item.put("kind","Archive "+format.toUpperCase()+" extraite");}catch(Exception ignored){}break;}}
          targetPrefs.edit().putString("library",data.toString()).apply();
        }
        new AlertDialog.Builder(this).setTitle("Importation "+format.toUpperCase()).setMessage(result).setPositiveButton("OK",(d,w)->{if(targetModule.equals(module))library();}).show();
      });
    }).start();
  }

  String safeName(String name){String clean=(name==null?"archive":name).replaceAll("[^a-zA-Z0-9._-]","_");return clean.length()>70?clean.substring(0,70):clean;}
  void deleteTree(File file){if(file.isDirectory()){File[] children=file.listFiles();if(children!=null)for(File child:children)deleteTree(child);}file.delete();}


  void scanMugenFolder(Uri tree){
    new Thread(()->{
      int added=0,visited=0;JSONArray data=libraryData();
      try{
        ArrayDeque<String[]> queue=new ArrayDeque<>();
        queue.add(new String[]{DocumentsContract.getTreeDocumentId(tree),"0"});
        java.util.HashSet<String> seen=new java.util.HashSet<>();
        while(!queue.isEmpty()&&visited<3000){
          String[] node=queue.removeFirst();String parent=node[0];int depth=Integer.parseInt(node[1]);
          if(depth>12||!seen.add(parent))continue;
          Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,parent);
          try(android.database.Cursor cur=getContentResolver().query(children,new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE},null,null,null)){
            if(cur==null)continue;
            while(cur.moveToNext()&&visited<3000){
              visited++;String id=cur.getString(0);String name=cur.getString(1);String mime=cur.getString(2);
              if(DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)){queue.add(new String[]{id,String.valueOf(depth+1)});continue;}
              Uri fileUri=DocumentsContract.buildDocumentUriUsingTree(tree,id);boolean exists=false;
              for(int i=0;i<data.length();i++){JSONObject old=data.optJSONObject(i);if(old!=null&&fileUri.toString().equals(old.optString("uri"))){exists=true;break;}}
              if(!exists){JSONObject entry=new JSONObject();String lower=name==null?"":name.toLowerCase();
                try{
                  entry.put("id",java.util.UUID.randomUUID().toString());entry.put("title",name==null?"Ressource MUGEN":name);
                  entry.put("kind",lower.endsWith(".def")?"Configuration MUGEN":lower.endsWith(".sff")?"Sprites MUGEN":lower.endsWith(".air")?"Animations MUGEN":lower.endsWith(".snd")?"Audio MUGEN":lower.endsWith(".cns")||lower.endsWith(".st")?"Scripts MUGEN":"Ressource MUGEN");
                  entry.put("uri",fileUri.toString());entry.put("fileName",name==null?"":name);data.put(entry);added++;
                }catch(Exception ignored){}
              }
            }
          }catch(Exception ignored){}
        }
        saveLibrary(data);
      }catch(Exception ignored){}
      final int count=added,total=visited;
      runOnUiThread(()->new AlertDialog.Builder(this).setTitle("Analyse du dossier").setMessage(count+" fichier(s) ajouté(s).\\\n"+total+" élément(s) parcouru(s)."+(total>=3000?"\\\nLimite de sécurité atteinte.":"")).setPositiveButton("Afficher",(d,w)->library()).setNegativeButton("Fermer",null).show());
    }).start();
  }

  void searchLibrary(){
    EditText q=new EditText(this);q.setSingleLine(true);q.setHint("Nom, format ou catégorie");
    new AlertDialog.Builder(this).setTitle("Rechercher un jeu").setView(q).setNegativeButton("Annuler",null).setPositiveButton("Rechercher",(d,w)->{
      String term=q.getText().toString().trim().toLowerCase();JSONArray a=libraryData();StringBuilder out=new StringBuilder();
      for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o==null)continue;String hay=(o.optString("title")+" "+o.optString("kind")+" "+o.optString("fileName")).toLowerCase();if(hay.contains(term))out.append("• ").append(o.optString("title")).append(" — ").append(o.optString("kind")).append("\n");}
      new AlertDialog.Builder(this).setTitle("Résultats").setMessage(out.length()==0?"Aucun résultat.":out.toString()).setPositiveButton("OK",null).show();
    }).show();
  }
  String displayFileName(Uri uri){
    String name="Fichier sélectionné";
    try(android.database.Cursor cur=getContentResolver().query(uri,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){
      if(cur!=null&&cur.moveToFirst()){int ix=cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(ix>=0)name=cur.getString(ix);}
    }catch(Exception ignored){}return name;
  }
  void addGame(String uri,String fileName){
    EditText input=new EditText(this);input.setSingleLine(true);input.setHint("Nom du jeu");if(fileName!=null)input.setText(fileName);
    new AlertDialog.Builder(this).setTitle("Ajouter à la bibliothèque")
      .setMessage(uri==null?"Créer une fiche sans fichier associé.":"Fichier : "+fileName).setView(input)
      .setNegativeButton("Annuler",null).setPositiveButton("Continuer",(d,w)->{
        String title=input.getText().toString().trim();if(title.isEmpty())title=fileName==null?"Jeu sans titre":fileName;
        final String finalTitle=title;
        String[] kinds=module.equals("ouya")?new String[]{"Jeu Android / OUYA","Application compatible","Autre fichier"}:new String[]{"Collection MUGEN","Archive de contenu","Autre fichier"};
        new AlertDialog.Builder(this).setTitle("Catégorie").setItems(kinds,(x,k)->{
          JSONArray a=libraryData();JSONObject o=new JSONObject();
          try{o.put("id",java.util.UUID.randomUUID().toString());o.put("title",finalTitle);o.put("kind",kinds[k]);o.put("uri",uri==null?"":uri);o.put("fileName",fileName==null?"":fileName);a.put(o);saveLibrary(a);}catch(Exception ignored){}
          library();
        }).show();
      }).show();
  }
  int countDefinitionFiles(File folder){return countDefinitionFiles(folder,0);}
  int countDefinitionFiles(File folder,int depth){
    if(folder==null||!folder.isDirectory()||depth>12)return 0;
    File[] files=folder.listFiles();if(files==null)return 0;
    int count=0;
    for(File file:files){
      if(file.isFile()&&file.getName().toLowerCase().endsWith(".def"))count++;
      else if(file.isDirectory())count+=countDefinitionFiles(file,depth+1);
    }
    return count;
  }
  File findMugenRoot(File folder,int depth){
    if(folder==null||!folder.isDirectory()||depth>4)return null;
    File data=new File(folder,"data"),chars=new File(folder,"chars"),stages=new File(folder,"stages");
    if(new File(data,"system.def").isFile()&&new File(data,"select.def").isFile()&&chars.isDirectory()&&stages.isDirectory())return folder;
    File[] children=folder.listFiles();if(children==null)return null;
    for(File child:children)if(child.isDirectory()){File found=findMugenRoot(child,depth+1);if(found!=null)return found;}
    return null;
  }
  void analyzeExtractedMugen(String id){
    JSONArray entries=libraryData();File extracted=null;String title="Jeu MUGEN";
    for(int i=0;i<entries.length();i++){
      JSONObject item=entries.optJSONObject(i);
      if(item!=null&&id.equals(item.optString("id"))){extracted=new File(item.optString("extractedPath",""));title=item.optString("title",title);break;}
    }
    if(extracted==null||!extracted.isDirectory()){
      new AlertDialog.Builder(this).setTitle("Analyse MUGEN").setMessage("Le dossier extrait est introuvable. Réimporte l’archive puis recommence.").setPositiveButton("OK",null).show();return;
    }
    File rootFolder=findMugenRoot(extracted,0);
    if(rootFolder==null){
      new AlertDialog.Builder(this).setTitle("Structure MUGEN non reconnue")
        .setMessage("Aucun dossier de jeu complet n’a été détecté. Il faut au minimum data/system.def, data/select.def, ainsi que les dossiers chars et stages. Vérifie que l’archive contient bien un jeu MUGEN/IKEMEN complet et non seulement des personnages isolés.")
        .setPositiveButton("OK",null).show();return;
    }
    int characters=countDefinitionFiles(new File(rootFolder,"chars"));
    int stages=countDefinitionFiles(new File(rootFolder,"stages"));
    boolean hasSelect=new File(new File(rootFolder,"data"),"select.def").isFile();
    final String gameTitle=title;
    String message="Jeu : "+gameTitle+"\nDossier détecté : "+rootFolder.getName()+"\nselect.def : "+(hasSelect?"présent":"absent")+"\nPersonnages (.def) : "+characters+"\nStages (.def) : "+stages+"\n\nStructure de base reconnue. La compatibilité des scripts, personnages et stages doit encore être vérifiée par IKEMEN GO.";
    new AlertDialog.Builder(this).setTitle("Analyse MUGEN réussie").setMessage(message)
      .setNegativeButton("Fermer",null)
      .setPositiveButton("COPIER VERS IKEMEN GO",(d,w)->{
        pendingMugenExtractedPath=rootFolder.getAbsolutePath();pendingMugenName=gameTitle;
        Intent picker=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        picker.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try{startActivityForResult(picker,COPY_MUGEN_DESTINATION);}
        catch(Exception e){pendingMugenExtractedPath="";pendingMugenName="";new AlertDialog.Builder(this).setMessage("Le sélecteur de dossiers Android est indisponible.").setPositiveButton("OK",null).show();}
      }).show();
  }

  void gameDetails(String id){
    JSONArray a=libraryData();int index=-1;JSONObject item=null;
    for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&id.equals(o.optString("id"))){index=i;item=o;break;}}
    if(item==null)return;
    final int selected=index;final JSONObject selectedItem=item;String uri=item.optString("uri","");
    String info="Catégorie : "+item.optString("kind")+"\nFichier : "+(item.optString("fileName").isEmpty()?"Aucun":"Associé");
    if(!item.optString("extractedPath").isEmpty())info+="\nDossier extrait : "+item.optString("extractedPath");
    info+="\n\nLe jeu est enregistré dans la bibliothèque. Son exécution dépend d'un moteur compatible.";
    AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle(item.optString("title")).setMessage(info).setPositiveButton("Fermer",null)
      .setNeutralButton("Supprimer",(d,w)->{JSONArray n=new JSONArray();for(int i=0;i<a.length();i++)if(i!=selected)n.put(a.opt(i));saveLibrary(n);library();});
    if(!uri.isEmpty()){
      String lower=item.optString("fileName","").toLowerCase();
      if(module.equals("mugen")&&!item.optString("extractedPath").isEmpty())b.setNegativeButton("Analyser le jeu MUGEN",(d,w)->analyzeExtractedMugen(id));
      else if(item.optString("kind").equals("Dossier de contenu MUGEN"))b.setNegativeButton("Analyser dossier",(d,w)->scanMugenFolder(Uri.parse(uri)));
      else if(lower.endsWith(".zip"))b.setNegativeButton("Extraire ZIP",(d,w)->extractZip(Uri.parse(uri),selectedItem.optString("fileName","archive.zip"),id));
      else if(lower.endsWith(".7z"))b.setNegativeButton("Extraire 7Z",(d,w)->extractSevenZ(Uri.parse(uri),selectedItem.optString("fileName","archive.7z"),id));
      else if(lower.endsWith(".rar"))b.setNegativeButton("Extraire RAR",(d,w)->extractRar(Uri.parse(uri),selectedItem.optString("fileName","archive.rar"),id));
      else if(lower.endsWith(".apk"))b.setNegativeButton("Installer l'APK",(d,w)->{
        try{Intent install=new Intent(Intent.ACTION_VIEW);install.setDataAndType(Uri.parse(uri),"application/vnd.android.package-archive");install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(install);}
        catch(Exception e){new AlertDialog.Builder(this).setMessage("Impossible d'ouvrir l'installateur Android. Vérifiez la compatibilité du fichier et les autorisations d'installation de cette application.").setPositiveButton("OK",null).show();}
      });
      else b.setNegativeButton("Ouvrir le fichier",(d,w)->{try{Intent v=new Intent(Intent.ACTION_VIEW,Uri.parse(uri));v.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(v);}catch(Exception e){new AlertDialog.Builder(this).setMessage("Aucune application ne peut ouvrir ce fichier.").setPositiveButton("OK",null).show();}});
    }
    b.show();
  }
}

package com.chano.gameouyamugen;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class LocalPadServer {
  private static final int PORT=8765;
  private static final String PAGE=
    "<!doctype html><html lang='fr'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no'>" +
    "<title>CHANO Gamepad</title><style>" +
    "*{box-sizing:border-box;touch-action:none}body{margin:0;background:#090d1d;color:#fff;font-family:Arial,sans-serif;text-align:center;user-select:none}" +
    "header{padding:14px;background:#141f3b}h1{font-size:22px;margin:4px}p{color:#b9c7e5;font-size:13px;margin:8px}" +
    ".players{display:flex;gap:10px;justify-content:center;padding:12px}.players button{padding:12px 24px;background:#26395f;color:white;border:0;border-radius:12px;font-weight:bold}" +
    ".players .sel{background:#f08a28;color:#111}.pad{display:flex;justify-content:space-around;align-items:center;gap:12px;padding:12px;max-width:620px;margin:auto}" +
    ".cross{display:grid;grid-template-columns:64px 64px 64px;grid-template-rows:64px 64px 64px;gap:5px}.btn{border:0;border-radius:16px;background:#26395f;color:white;font-size:22px;font-weight:bold;box-shadow:0 4px 0 #111a30}" +
    ".cross [data-b=up]{grid-area:1/2}.cross [data-b=left]{grid-area:2/1}.cross [data-b=right]{grid-area:2/3}.cross [data-b=down]{grid-area:3/2}" +
    ".actions{display:grid;grid-template-columns:68px 68px;grid-template-rows:68px 68px;gap:10px}.actions .btn{border-radius:50%;background:#b84b58}.actions [data-b=triangle],.actions [data-b=square]{background:#397db4}" +
    ".shoulders{display:flex;justify-content:space-around;gap:8px;max-width:620px;margin:8px auto}.shoulders .btn{padding:13px 18px;font-size:15px}.system{display:flex;justify-content:center;gap:12px;margin:8px}.system .btn{padding:12px 22px;font-size:14px}" +
    ".btn.on{background:#f4a340;color:#111;transform:translateY(3px)}footer{padding:10px;color:#93a5c8;font-size:12px}" +
    "</style></head><body><header><h1>CHANO GAMEPAD</h1><p>Manette virtuelle • Connexion locale au téléviseur</p></header>" +
    "<div class='players'><button id='p1' class='sel'>JOUEUR 1</button><button id='p2'>JOUEUR 2</button></div>" +
    "<main class='pad'><div class='cross'><button class='btn' data-b='up'>▲</button><button class='btn' data-b='left'>◀</button><button class='btn' data-b='right'>▶</button><button class='btn' data-b='down'>▼</button></div>" +
    "<div class='actions'><button class='btn' data-b='triangle'>△</button><button class='btn' data-b='circle'>○</button><button class='btn' data-b='square'>□</button><button class='btn' data-b='cross'>×</button></div></main>" +
    "<div class='shoulders'><button class='btn' data-b='l1'>L1</button><button class='btn' data-b='l2'>L2</button><button class='btn' data-b='r2'>R2</button><button class='btn' data-b='r1'>R1</button></div>" +
    "<div class='system'><button class='btn' data-b='select'>SELECT</button><button class='btn' data-b='start'>START</button></div>" +
    "<footer>Manette CHANO MUGEN. Si IKEMEN GO est ouvert, les touches sont transmises au moteur sur le réseau local. Gardez Safari ouvert.</footer>" +
    "<script>let player=1;function send(b,v){fetch('/input?p='+player+'&b='+b+'&v='+v,{cache:'no-store'}).catch(()=>{});fetch('http://'+location.hostname+':8766/pad?p='+player+'&b='+encodeURIComponent(b)+'&v='+v,{mode:'no-cors',cache:'no-store'}).catch(()=>{})}" +
    "function release(){document.querySelectorAll('.btn').forEach(e=>{if(e.classList.contains('on')){send(e.dataset.b,0);e.classList.remove('on')}})}" +
    "document.getElementById('p1').onclick=()=>choose(1);document.getElementById('p2').onclick=()=>choose(2);" +
    "function choose(n){release();player=n;document.getElementById('p1').classList.toggle('sel',n===1);document.getElementById('p2').classList.toggle('sel',n===2)}" +
    "document.querySelectorAll('.btn').forEach(e=>{e.addEventListener('pointerdown',v=>{v.preventDefault();e.classList.add('on');send(e.dataset.b,1)});" +
    "['pointerup','pointercancel','pointerleave'].forEach(t=>e.addEventListener(t,v=>{v.preventDefault();if(e.classList.contains('on')){e.classList.remove('on');send(e.dataset.b,0)}}))});" +
    "window.addEventListener('blur',release);document.addEventListener('visibilitychange',()=>{if(document.hidden)release()});</script></body></html>";

  private final String page;
  private final ConcurrentHashMap<Integer,Set<String>> pressed=new ConcurrentHashMap<>();
  public LocalPadServer(String module){
    boolean mugen="mugen".equals(module);
    page=mugen?PAGE:PAGE.replace("data-b='triangle'>△","data-b='y'>Y").replace("data-b='circle'>○","data-b='b'>B").replace("data-b='square'>□","data-b='x'>X").replace("data-b='cross'>×","data-b='a'>A").replace("Commandes PlayStation pour CHANO MUGEN. Carré : coup rapide • Triangle : coup puissant • Rond : défense • Croix : action.","Commandes style OUYA pour CHANO OUYA. A : action • X : action secondaire • B : défense.");
  }
  private volatile boolean running=false;
  private ServerSocket server;
  private Thread worker;
  private volatile String ip="";

  public synchronized void start(){
    if(running)return;
    try{
      server=new ServerSocket(PORT);
      server.setSoTimeout(1000);
      ip=findIp();
      running=true;
      worker=new Thread(()->{
        while(running){
          try{
            Socket socket=server.accept();
            Thread client=new Thread(()->handle(socket),"ChanoPadClient");
            client.setDaemon(true);client.start();
          }catch(java.net.SocketTimeoutException ignored){}
          catch(Exception e){if(running)running=false;}
        }
      },"ChanoPadServer");
      worker.setDaemon(true);worker.start();
    }catch(Exception e){running=false;ip="";}
  }
  public synchronized void stop(){
    running=false;
    try{if(server!=null)server.close();}catch(Exception ignored){}
    pressed.clear();
  }
  public boolean isRunning(){return running;}
  public String getUrl(){return ip.isEmpty()?"Adresse IP introuvable":("http://"+ip+":"+PORT);}
  public boolean isPressed(int player,String button){
    Set<String>s=pressed.get(player);return s!=null&&s.contains(button);
  }
  private void handle(Socket socket){
    try(Socket s=socket){
      s.setSoTimeout(3000);
      BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream(),StandardCharsets.UTF_8));
      String line=in.readLine();if(line==null)return;
      String[] parts=line.split(" ");String path=parts.length>1?parts[1]:"/";
      String body="";
      if(path.startsWith("/input?")){update(path.substring(path.indexOf('?')+1));body="OK";respond(s,200,"text/plain; charset=utf-8",body);}
      else if(path.startsWith("/release?")){int player=parseInt(param(path,"p"),1);pressed.remove(player);respond(s,200,"text/plain; charset=utf-8","OK");}
      else if(path.equals("/health")){respond(s,200,"text/plain; charset=utf-8","OK");}
      else respond(s,200,"text/html; charset=utf-8",page);
    }catch(Exception ignored){}
  }
  private void update(String query){
    int player=parseInt(param("?"+query,"p"),1);if(player<1||player>2)return;
    String button=param("?"+query,"b");if(button==null)return;
    Set<String>s=pressed.computeIfAbsent(player,k->ConcurrentHashMap.newKeySet());
    if("1".equals(param("?"+query,"v")))s.add(button);else s.remove(button);
  }
  private String param(String path,String key){
    try{
      String q=path.substring(path.indexOf('?')+1);
      for(String pair:q.split("&")){String[] kv=pair.split("=",2);if(kv.length>0&&URLDecoder.decode(kv[0],"UTF-8").equals(key))return kv.length>1?URLDecoder.decode(kv[1],"UTF-8"):"";}
    }catch(Exception ignored){}return null;
  }
  private int parseInt(String s,int fallback){try{return Integer.parseInt(s);}catch(Exception e){return fallback;}}
  private void respond(Socket s,int status,String type,String body)throws Exception{
    byte[] data=body.getBytes(StandardCharsets.UTF_8);
    OutputStream out=s.getOutputStream();
    String head="HTTP/1.1 "+status+" OK\r\nContent-Type: "+type+"\r\nContent-Length: "+data.length+"\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n";
    out.write(head.getBytes(StandardCharsets.UTF_8));out.write(data);out.flush();
  }
  public static String findIp(){
    try{
      for(NetworkInterface ni:Collections.list(NetworkInterface.getNetworkInterfaces())){
        if(!ni.isUp()||ni.isLoopback())continue;
        for(InetAddress a:Collections.list(ni.getInetAddresses())){
          if(a instanceof Inet4Address&&!a.isLoopbackAddress()&&!a.isLinkLocalAddress())return a.getHostAddress();
        }
      }
    }catch(Exception ignored){}return "";
  }
}
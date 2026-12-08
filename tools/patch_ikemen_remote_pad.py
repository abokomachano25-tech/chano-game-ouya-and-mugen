#!/usr/bin/env python3
"""Patch the upstream IKEMEN Android wrapper with a small LAN-to-SDL key bridge."""
from pathlib import Path
import sys

root = Path(sys.argv[1])
activity = root / "app/src/main/java/org/libsdl/app/SDLActivity.java"
text = activity.read_text(encoding="utf-8")

field = "    private ControllerOverlay mControllerOverlay;\n"
if "private RemotePadServer mRemotePadServer;" not in text:
    if field not in text:
        raise SystemExit("SDLActivity field anchor not found")
    text = text.replace(field, field + "    private RemotePadServer mRemotePadServer;\n", 1)

layout = "        setContentView(rootLayout);\n"
if "mRemotePadServer = new RemotePadServer();" not in text:
    if layout not in text:
        raise SystemExit("SDLActivity layout anchor not found")
    text = text.replace(layout, layout + "        mRemotePadServer = new RemotePadServer();\n        mRemotePadServer.start();\n", 1)

destroy = "    protected void onDestroy() {\n        Log.v(TAG, \"onDestroy()\");\n"
if "mRemotePadServer.stop();" not in text:
    if destroy not in text:
        raise SystemExit("SDLActivity onDestroy anchor not found")
    text = text.replace(destroy, destroy + "        if (mRemotePadServer != null) mRemotePadServer.stop();\n", 1)

activity.write_text(text, encoding="utf-8")

server = root / "app/src/main/java/org/libsdl/app/RemotePadServer.java"
server.write_text(r'''package org.libsdl.app;

import android.view.KeyEvent;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Receives button states from CHANO Safari pad and forwards them into SDL. */
final class RemotePadServer {
    private static final int PORT = 8766;
    private static final String PAGE =
        "<!doctype html><html lang='fr'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no'><title>CHANO IKEMEN</title>" +
        "<style>*{box-sizing:border-box;touch-action:none}body{margin:0;background:#090d1d;color:white;font-family:Arial;text-align:center;user-select:none}header{padding:12px;background:#141f3b}h2{margin:4px}.players{display:flex;justify-content:center;gap:10px;padding:12px}.players button,.btn{border:0;border-radius:14px;background:#26395f;color:white;font-weight:bold;padding:14px;font-size:19px}.players .sel{background:#f08a28;color:#111}.pad{display:flex;justify-content:space-around;align-items:center;gap:12px;padding:10px}.cross{display:grid;grid-template-columns:64px 64px 64px;grid-template-rows:64px 64px 64px;gap:5px}.cross [data-b=up]{grid-area:1/2}.cross [data-b=left]{grid-area:2/1}.cross [data-b=right]{grid-area:2/3}.cross [data-b=down]{grid-area:3/2}.actions{display:grid;grid-template-columns:58px 58px 58px;grid-template-rows:58px 58px 58px;gap:5px}.actions [data-b=triangle]{grid-area:1/2}.actions [data-b=square]{grid-area:2/1}.actions [data-b=circle]{grid-area:2/3}.actions [data-b=cross]{grid-area:3/2}.actions .btn{border-radius:50%;background:#b84b58;font-size:25px;padding:4px}.shoulders,.system{display:flex;justify-content:center;gap:8px;margin:10px}.shoulders .btn,.system .btn{font-size:14px}.on{background:#f4a340!important;color:#111}footer{font-size:12px;color:#aab5d0;padding:10px}</style></head><body>" +
        "<header><h2>CHANO IKEMEN GO</h2><div>Manette tactile style PlayStation • Réseau local</div></header>" +
        "<div class='players'><button id='p1' class='sel'>JOUEUR 1</button><button id='p2'>JOUEUR 2</button></div>" +
        "<main class='pad'><div class='cross'><button class='btn' data-b='up'>▲</button><button class='btn' data-b='left'>◀</button><button class='btn' data-b='right'>▶</button><button class='btn' data-b='down'>▼</button></div>" +
        "<div class='actions'><button class='btn' data-b='triangle'>△</button><button class='btn' data-b='circle'>○</button><button class='btn' data-b='square'>□</button><button class='btn' data-b='cross'>×</button></div></main>" +
        "<div class='shoulders'><button class='btn' data-b='l1'>L1</button><button class='btn' data-b='l2'>L2</button><button class='btn' data-b='r2'>R2</button><button class='btn' data-b='r1'>R1</button></div>" +
        "<div class='system'><button class='btn' data-b='select'>SELECT</button><button class='btn' data-b='start'>START</button></div>" +
        "<footer>Disposition PlayStation : △ en haut, □ à gauche, ○ à droite, × en bas. Choisis P1 ou P2 et garde Safari ouvert.</footer>" +
        "<script>let p=1;function send(b,v){fetch('/pad?p='+p+'&b='+encodeURIComponent(b)+'&v='+v,{cache:'no-store'}).catch(()=>{})}function release(){document.querySelectorAll('.btn.on').forEach(e=>{send(e.dataset.b,0);e.classList.remove('on')});fetch('/release?p='+p).catch(()=>{})}function choose(n){release();p=n;document.getElementById('p1').classList.toggle('sel',n===1);document.getElementById('p2').classList.toggle('sel',n===2)}document.getElementById('p1').onclick=()=>choose(1);document.getElementById('p2').onclick=()=>choose(2);document.querySelectorAll('.btn').forEach(e=>{e.addEventListener('pointerdown',v=>{v.preventDefault();e.classList.add('on');send(e.dataset.b,1)});['pointerup','pointercancel','pointerleave'].forEach(t=>e.addEventListener(t,v=>{v.preventDefault();if(e.classList.contains('on')){e.classList.remove('on');send(e.dataset.b,0)}}))});window.addEventListener('blur',release);document.addEventListener('visibilitychange',()=>{if(document.hidden)release()});</script></body></html>";
    private final Map<Integer, Set<Integer>> held = new HashMap<>();
    private volatile boolean running;
    private ServerSocket server;
    private Thread worker;

    synchronized void start() {
        if (running) return;
        try {
            server = new ServerSocket(PORT);
            server.setSoTimeout(1000);
            running = true;
            worker = new Thread(() -> {
                while (running) {
                    try {
                        Socket socket = server.accept();
                        Thread client = new Thread(() -> handle(socket), "IkemenRemotePadClient");
                        client.setDaemon(true);
                        client.start();
                    } catch (java.net.SocketTimeoutException ignored) {
                    } catch (Exception e) {
                        if (running) android.util.Log.e("IkemenRemotePad", "Serveur arrêté", e);
                    }
                }
            }, "IkemenRemotePadServer");
            worker.setDaemon(true);
            worker.start();
        } catch (Exception e) {
            running = false;
            android.util.Log.e("IkemenRemotePad", "Impossible d’ouvrir le port " + PORT, e);
        }
    }

    synchronized void stop() {
        running = false;
        releaseAll();
        try { if (server != null) server.close(); } catch (Exception ignored) {}
    }

    private void handle(Socket socket) {
        try (Socket s = socket) {
            s.setSoTimeout(2500);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            String request = in.readLine();
            if (request == null) return;
            String[] parts = request.split(" ");
            String path = parts.length > 1 ? parts[1] : "/";
            if (path.startsWith("/pad?")) {
                String query = path.substring(path.indexOf('?') + 1);
                int player = parse(param(query, "p"), 1);
                String button = param(query, "b");
                boolean pressed = "1".equals(param(query, "v"));
                int key = keyFor(player, button);
                if (key != 0) setKey(player, key, pressed);
                respond(s, 200, "OK");
            } else if (path.startsWith("/release?")) {
                int player = parse(param(path.substring(path.indexOf('?') + 1), "p"), 1);
                releasePlayer(player);
                respond(s, 200, "OK");
            } else if (path.equals("/health")) {
                respond(s, 200, "IKEMEN PAD READY");
            } else {
                respondHtml(s, PAGE);
            }
        } catch (Exception ignored) {}
    }

    private int keyFor(int player, String button) {
        if (button == null) return 0;
        if (player == 1) {
            switch (button) {
                case "up": return KeyEvent.KEYCODE_DPAD_UP;
                case "down": return KeyEvent.KEYCODE_DPAD_DOWN;
                case "left": return KeyEvent.KEYCODE_DPAD_LEFT;
                case "right": return KeyEvent.KEYCODE_DPAD_RIGHT;
                case "square": return KeyEvent.KEYCODE_A;
                case "triangle": return KeyEvent.KEYCODE_S;
                case "circle": return KeyEvent.KEYCODE_D;
                case "cross": return KeyEvent.KEYCODE_Z;
                case "l1": return KeyEvent.KEYCODE_Q;
                case "r1": return KeyEvent.KEYCODE_W;
                case "l2": return KeyEvent.KEYCODE_E;
                case "r2": return KeyEvent.KEYCODE_R;
                case "select": return KeyEvent.KEYCODE_ESCAPE;
                case "start": return KeyEvent.KEYCODE_ENTER;
                default: return 0;
            }
        }
        switch (button) {
            case "up": return KeyEvent.KEYCODE_I;
            case "down": return KeyEvent.KEYCODE_K;
            case "left": return KeyEvent.KEYCODE_J;
            case "right": return KeyEvent.KEYCODE_L;
            case "square": return KeyEvent.KEYCODE_U;
            case "triangle": return KeyEvent.KEYCODE_O;
            case "circle": return KeyEvent.KEYCODE_P;
            case "cross": return KeyEvent.KEYCODE_M;
            case "l1": return KeyEvent.KEYCODE_1;
            case "r1": return KeyEvent.KEYCODE_2;
            case "l2": return KeyEvent.KEYCODE_3;
            case "r2": return KeyEvent.KEYCODE_4;
            case "select": return KeyEvent.KEYCODE_5;
            case "start": return KeyEvent.KEYCODE_6;
            default: return 0;
        }
    }

    private synchronized void setKey(int player, int key, boolean down) {
        if (player < 1 || player > 2) return;
        Set<Integer> keys = held.computeIfAbsent(player, k -> new HashSet<>());
        if (down) {
            if (keys.add(key)) SDLActivity.onNativeKeyDown(key);
        } else if (keys.remove(key)) {
            SDLActivity.onNativeKeyUp(key);
        }
    }

    private synchronized void releasePlayer(int player) {
        Set<Integer> keys = held.remove(player);
        if (keys != null) for (Integer key : keys) SDLActivity.onNativeKeyUp(key);
    }

    private synchronized void releaseAll() {
        for (Integer player : new HashSet<>(held.keySet())) releasePlayer(player);
    }

    private String param(String query, String name) {
        try {
            for (String pair : query.split("&")) {
                String[] kv = pair.split("=", 2);
                if (kv.length > 0 && URLDecoder.decode(kv[0], "UTF-8").equals(name))
                    return kv.length > 1 ? URLDecoder.decode(kv[1], "UTF-8") : "";
            }
        } catch (Exception ignored) {}
        return null;
    }

    private int parse(String value, int fallback) {
        try { return Integer.parseInt(value); } catch (Exception e) { return fallback; }
    }

    private void respondHtml(Socket socket, String body) throws Exception {
        byte[] data = body.getBytes(StandardCharsets.UTF_8);
        OutputStream out = socket.getOutputStream();
        String headers = "HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\n"
                + "Cache-Control: no-store\r\nContent-Length: " + data.length
                + "\r\nConnection: close\r\n\r\n";
        out.write(headers.getBytes(StandardCharsets.UTF_8));
        out.write(data);
        out.flush();
    }

    private void respond(Socket socket, String body) throws Exception {
        byte[] data = body.getBytes(StandardCharsets.UTF_8);
        OutputStream out = socket.getOutputStream();
        String headers = "HTTP/1.1 200 OK\r\nContent-Type: text/plain; charset=utf-8\r\n"
                + "Access-Control-Allow-Origin: *\r\nCache-Control: no-store\r\n"
                + "Content-Length: " + data.length + "\r\nConnection: close\r\n\r\n";
        out.write(headers.getBytes(StandardCharsets.UTF_8));
        out.write(data);
        out.flush();
    }
}
'''.replace("respond(s, 200, \"OK\");", "respond(s, \"OK\");").replace("respond(s, 200, \"IKEMEN PAD READY\");", "respond(s, \"IKEMEN PAD READY\");").replace("respond(s, 200, \"CHANO IKEMEN remote pad\");", "respond(s, \"CHANO IKEMEN remote pad\");"), encoding="utf-8")

# Add the same INTERNET permission if an upstream manifest ever drops it.
manifest = root / "app/src/main/AndroidManifest.xml"
m = manifest.read_text(encoding="utf-8")
if 'android.permission.INTERNET' not in m:
    m = m.replace("<application ", '<uses-permission android:name="android.permission.INTERNET" />\n\n    <application ', 1)
    manifest.write_text(m, encoding="utf-8")
# Give the customized build its own package identity so it can coexist with the upstream-signed app.
gradle_file = root / "app/build.gradle"
g = gradle_file.read_text(encoding="utf-8")
g = g.replace('applicationId "org.ikemen_engine.ikemen_go"', 'applicationId "org.chano.ikemen_go"')
gradle_file.write_text(g, encoding="utf-8")

strings_file = root / "app/src/main/res/values/strings.xml"
if strings_file.exists():
    st = strings_file.read_text(encoding="utf-8")
    st = st.replace("I.K.E.M.E.N-Go", "CHANO IKEMEN GO")
    translations = {
        "Select Game Folder": "Sélectionner le dossier de jeu",
        "First Run": "Premier démarrage",
        "Extracting game assets… Please wait.": "Extraction des fichiers du jeu… Patiente.",
        "Extraction Error": "Erreur d’extraction",
        "Exit": "Quitter",
        "Updating Files": "Mise à jour des fichiers",
        "Please wait while engine files are synchronized…": "Patiente pendant la synchronisation des fichiers du moteur…",
        "Update Error": "Erreur de mise à jour",
    }
    for source, target in translations.items():
        st = st.replace(source, target)
    strings_file.write_text(st, encoding="utf-8")

activity = root / "app/src/main/java/org/libsdl/app/SDLActivity.java"
a = activity.read_text(encoding="utf-8")
a = a.replace("An error occurred while trying to start the application. Please try again and/or reinstall.", "Une erreur est survenue au démarrage. Réessaie ou réinstalle l’application.")
a = a.replace('"SDL Error"', '"Erreur SDL"')
a = a.replace('"Exit"', '"Quitter"')
activity.write_text(a, encoding="utf-8")

print("Patched IKEMEN Android wrapper with LAN controller receiver on port 8766.")

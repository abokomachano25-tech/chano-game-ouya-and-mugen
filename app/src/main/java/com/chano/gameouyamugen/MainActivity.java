package com.chano.gameouyamugen;

import android.app.Activity;
import android.os.Bundle;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private LinearLayout root;
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        showHome();
    }
    private int connectedPads() {
        int count = 0;
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice d = InputDevice.getDevice(id);
            if (d != null && (d.getSources() & (InputDevice.SOURCE_GAMEPAD | InputDevice.SOURCE_JOYSTICK)) != 0) count++;
        }
        return count;
    }
    private void base(String title) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 28, 36, 24);
        root.setBackgroundColor(0xFF101827);
        setContentView(root);
        TextView heading = new TextView(this);
        heading.setText(title); heading.setTextColor(0xFFFFFFFF); heading.setTextSize(30);
        root.addView(heading);
        status = new TextView(this);
        status.setTextColor(0xFFB9D5F5); status.setTextSize(17); status.setPadding(0, 16, 0, 18);
        root.addView(status); refreshStatus();
    }
    private void addButton(String label, Runnable action) {
        Button b = new Button(this); b.setText(label); b.setTextSize(19);
        b.setOnClickListener(v -> action.run()); root.addView(b);
    }
    private void refreshStatus() {
        int n = connectedPads();
        status.setText("Manettes détectées : " + n + " | Joueur 1 : " + (n > 0 ? "connecté" : "en attente") + " | Joueur 2 : " + (n > 1 ? "connecté" : "en attente"));
    }
    private void showHome() {
        base("CHANO GAME OUYA AND MUGEN");
        TextView intro = new TextView(this);
        intro.setText("Choisissez un module. Chaque espace aura ses propres jeux, commandes, réglages et sauvegardes.");
        intro.setTextColor(0xFFFFFFFF); intro.setTextSize(18); root.addView(intro);
        addButton("OUVRIR CHANO OUYA", () -> showModule("CHANO OUYA"));
        addButton("OUVRIR CHANO MUGEN", () -> showModule("CHANO MUGEN"));
        addButton("ACTUALISER LES MANETTES", this::refreshStatus);
    }
    private void showModule(String module) {
        base(module);
        TextView note = new TextView(this);
        note.setText("Module de préparation : le moteur de jeu doit encore être intégré et validé. Aucun jeu n'est fourni dans cette version.");
        note.setTextColor(0xFFFFFFFF); note.setTextSize(18); root.addView(note);
        addButton("Bibliothèque de jeux", () -> message("La bibliothèque sera ajoutée avec l'intégration du moteur."));
        addButton("Paramètres graphiques et audio", () -> message("Les réglages propres à ce module sont prévus."));
        addButton("Sauvegardes", () -> message("La gestion des sauvegardes sera reliée au moteur intégré."));
        addButton("Commandes et deux joueurs", () -> message("Manettes Android détectées : " + connectedPads() + ". Le jeu doit prendre en charge deux joueurs pour utiliser deux manettes."));
        addButton("Retour à l'accueil", this::showHome);
    }
    private void message(String text) {
        new android.app.AlertDialog.Builder(this).setMessage(text).setPositiveButton("OK", null).show();
    }
    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (event.getDevice() != null && (event.getSource() & (InputDevice.SOURCE_GAMEPAD | InputDevice.SOURCE_JOYSTICK)) != 0) {
            refreshStatus(); return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}

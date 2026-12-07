# État du projet

## Première base
- Application Android native avec écran d'accueil en français.
- Entrées distinctes CHANO OUYA et CHANO MUGEN.
- Détection initiale des périphériques de type manette exposés par Android.
- Affichage indicatif Joueur 1 / Joueur 2 selon le nombre de manettes détectées.
- Workflow GitHub Actions pour compiler et publier l'APK de débogage.

## À développer et valider
- Identifier, sélectionner et intégrer un moteur OUYA légalement redistribuable et compatible avec les appareils cibles.
- Identifier un moteur/port MUGEN compatible Android et ses conditions de licence.
- Implémenter bibliothèques, chargement des jeux, sauvegardes réelles et réglages graphiques/audio.
- Ajouter la configuration détaillée des manettes, le vrai multijoueur local et les contrôles virtuels Safari/iPhone par Wi-Fi.
- Tester sur plusieurs modèles Android TV et architectures CPU.

La détection de deux manettes ne garantit pas que le moteur ou le jeu gère deux joueurs. Cette version est une coquille technique de départ, pas encore un émulateur fonctionnel.

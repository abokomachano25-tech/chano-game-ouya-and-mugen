# CHANO GAME OUYA AND MUGEN

Deux modules Android TV independants : CHANO OUYA (arcade CHANO) et CHANO MUGEN (combat CHANO). Les moteurs integres sont des jeux originaux hors ligne, pas des emulateurs OUYA/MUGEN complets. Aucun BIOS, ROM ou jeu commercial n'est fourni. Les commandes USB/Bluetooth et le mode deux joueurs necessitent des tests sur les telecommandes et manettes reelles. La compilation APK est geree par GitHub Actions.

## Bibliothèques
Chaque module possède sa propre bibliothèque locale. Il est possible d'ajouter une fiche ou de sélectionner un fichier avec le sélecteur Android. L'application peut ouvrir un fichier avec une application compatible, mais ne lance pas encore directement les jeux importés : les moteurs OUYA/MUGEN restent à intégrer. Utilisez uniquement des fichiers que vous avez le droit d'utiliser.


## Fonctions de bibliothèque et commandes
- Import de plusieurs fichiers en une sélection et enregistrement d'un dossier MUGEN.
- Les APK Android peuvent être transmis à l'installateur système ; Android affiche ses propres confirmations et contrôles.
- La manette Safari de CHANO MUGEN affiche les commandes PlayStation : Carré, Triangle, Rond, Croix, L1/R1, L2/R2, SELECT et START.
- Les archives et dossiers sont référencés dans la bibliothèque ; leur extraction ou exécution n'est pas encore assurée.

## Moteur MUGEN compatible
IKEMEN GO est étudié comme moteur cible car il prend en charge des ressources MUGEN et possède une voie de compilation Android. Sa documentation actuelle demande Android 13 (API 33), arm64 et un GPU compatible OpenGL ES 3.2 ou Vulkan. L'intégration dans CHANO nécessite encore de construire et d'intégrer ses bibliothèques natives, ses ressources et son enveloppe Android. Voir [le dépôt IKEMEN GO](https://github.com/ikemen-engine/Ikemen-GO) et [ses instructions de compilation Android](https://github.com/ikemen-engine/Ikemen-GO/blob/develop/BUILDING.md).

L'application CHANO n'est pas encore un émulateur OUYA complet ni un moteur MUGEN complet. La compatibilité doit être testée sur les téléviseurs cibles avant toute annonce de prise en charge.

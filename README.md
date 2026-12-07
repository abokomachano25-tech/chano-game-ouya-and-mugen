# CHANO GAME OUYA AND MUGEN

Deux modules Android TV indépendants : CHANO OUYA (gestionnaire/lanceur des applications Android compatibles avec l'écosystème OUYA) et CHANO MUGEN (intégration du moteur IKEMEN GO officiel, compatible avec des ressources MUGEN). Aucun BIOS, ROM ou jeu commercial n'est fourni. Les commandes USB/Bluetooth et le mode deux joueurs necessitent des tests sur les telecommandes et manettes reelles. La compilation APK est geree par GitHub Actions.

## Bibliothèques
Chaque module possède sa propre bibliothèque locale. Il est possible d'ajouter une fiche ou de sélectionner un fichier avec le sélecteur Android. L'application peut ouvrir un fichier avec une application compatible, mais ne lance pas encore directement les jeux importés : les moteurs OUYA/MUGEN restent à intégrer. Utilisez uniquement des fichiers que vous avez le droit d'utiliser.


## Fonctions de bibliothèque et commandes
- Import de plusieurs fichiers en une sélection et enregistrement d'un dossier MUGEN.
- Les APK Android peuvent être transmis à l'installateur système ; Android affiche ses propres confirmations et contrôles.
- La manette Safari de CHANO MUGEN affiche les commandes PlayStation : Carré, Triangle, Rond, Croix, L1/R1, L2/R2, SELECT et START.
- Les archives ZIP peuvent être extraites dans l'espace privé de l'application (limites de sécurité : 10 000 entrées et 512 Mo décompressés).
- Les dossiers MUGEN peuvent être sélectionnés et parcourus pour indexer leurs ressources ; cela ne les exécute pas.
- Les formats 7Z et RAR sont reconnus comme types de fichiers, mais leur extraction n'est pas encore intégrée.

## Intégration IKEMEN GO
- Le workflow Android télécharge l'archive officielle IKEMEN GO v1.0.0, vérifie son SHA-256, puis embarque l'APK Android officiel dans les assets de CHANO.
- Dans CHANO MUGEN, le bouton « Installer / lancer le moteur MUGEN » installe le compagnon IKEMEN GO après confirmation Android, puis le relance depuis le menu lors des ouvertures suivantes.
- Le moteur est une application Android séparée pour conserver son environnement natif SDL et ses bibliothèques. Le paquet CHANO contient son installateur, mais Android demande une confirmation d'installation distincte.
- Le moteur officiel exige Android 13+, ARM64 et un GPU OpenGL ES 3.2 ou Vulkan. Les téléviseurs plus anciens peuvent ne pas être compatibles.
- Les manettes prises en charge par IKEMEN/SDL doivent être testées sur le téléviseur. La manette Safari CHANO n'est pas encore reliée aux commandes du moteur IKEMEN.
- CHANO peut maintenant copier récursivement un dossier MUGEN vers un emplacement partagé choisi par l'utilisateur. Dans IKEMEN, il faut ensuite choisir ce dossier dans son propre sélecteur. La copie ne modifie pas directement les données privées d'IKEMEN et le résultat dépend du fournisseur de stockage Android utilisé par le téléviseur.

## Moteur MUGEN compatible
IKEMEN GO est étudié comme moteur cible car il prend en charge des ressources MUGEN et possède une voie de compilation Android. Sa documentation actuelle demande Android 13 (API 33), arm64 et un GPU compatible OpenGL ES 3.2 ou Vulkan. L'intégration dans CHANO nécessite encore de construire et d'intégrer ses bibliothèques natives, ses ressources et son enveloppe Android. Voir [le dépôt IKEMEN GO](https://github.com/ikemen-engine/Ikemen-GO) et [ses instructions de compilation Android](https://github.com/ikemen-engine/Ikemen-GO/blob/develop/BUILDING.md).

L'application CHANO n'est pas encore un émulateur OUYA complet ni un moteur MUGEN complet. La compatibilité doit être testée sur les téléviseurs cibles avant toute annonce de prise en charge.


## Sauvegardes et connexion iPhone
- Chaque module peut exporter ses données, sa bibliothèque et ses réglages dans un fichier JSON indépendant.
- La restauration vérifie le format et le module concerné, puis demande une confirmation avant de remplacer les données existantes.
- Pendant une partie, CHANO affiche un QR code contenant l'adresse locale de la manette Safari. Scanne-le avec l'iPhone ou saisis l'adresse affichée.
- La génération du QR code utilise ZXing Core. L'accès à la manette reste limité au réseau local du téléviseur ; ne pas exposer le port 8765 à Internet.


## Intégration OUYA — limites réelles
- Le module OUYA peut installer des APK Android importés via l'installateur système et afficher les applications installées qui possèdent une icône de lancement.
- Le bouton « Jeux Android / OUYA installés » permet de lancer une application compatible.
- CHANO ne recrée pas l'ancien système OUYA, ses services en ligne, ses licences, ni ses fonctions propriétaires. Un jeu ancien peut refuser de démarrer sur une version Android récente.
- Les jeux et données doivent provenir de sources que l'utilisateur est autorisé à utiliser.

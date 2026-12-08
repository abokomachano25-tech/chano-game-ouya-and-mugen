# État du projet CHANO — 7 décembre 2026

## Réalisé
- Écran de diagnostic de compatibilité : modèle de l'appareil, version Android/API, architectures CPU, présence des fonctions Android TV/manette, mémoire disponible, stockage libre et version CHANO.
- Bibliothèque locale séparée pour CHANO OUYA et CHANO MUGEN : ajout de fiches, import via le sélecteur Android, catégories, ouverture du fichier avec une application compatible et suppression des entrées.
- Aide intégrée sur les familles de formats : APK et données Android/OUYA ; archives ZIP/7Z/RAR et dossiers de contenu MUGEN ; autres fichiers peuvent être référencés, selon les limites du moteur.
- Les références de fichiers sont conservées dans les préférences propres à chaque module.
- Application Android TV en français avec deux modules séparés.
- Prototype arcade CHANO OUYA : arène, IA simple, bonus à collecter et mode deux joueurs.
- Prototype de combat CHANO MUGEN : combattants, coups rapides/puissants, défense, IA simple et mode deux joueurs.
- Détection des manettes USB/Bluetooth et attribution manuelle P1/P2 par module.
- Réglages de qualité graphique et son appliqués aux prototypes.
- Statistiques locales : parties de combat terminées, victoires et meilleur score arcade.
- Serveur HTTP local sur le téléviseur, page de manette tactile accessible dans Safari sur iPhone via le même réseau Wi-Fi.
- La page Safari permet de sélectionner Joueur 1 ou Joueur 2, avec commandes directionnelles et boutons d'action.
- Pour MUGEN, la manette Safari propose maintenant les symboles PlayStation (Carré, Triangle, Rond, Croix), L1/R1, L2/R2, SELECT et START ; Carré déclenche le coup rapide, Triangle le coup puissant, Rond la défense et START la pause.
- La bibliothèque permet de sélectionner plusieurs fichiers à la fois et d'enregistrer un dossier MUGEN via le sélecteur Android.
- Les archives ZIP, 7Z et RAR peuvent être extraites dans l'espace privé de l'application. Les chemins d'extraction sont contrôlés ; limites : 10 000 entrées, profondeur 16 niveaux et 512 Mo décompressés.
- Les dossiers MUGEN peuvent être analysés récursivement (profondeur maximale 12, jusqu'à 3 000 éléments) pour indexer les ressources via leurs URI Android.
- Les archives ZIP peuvent être extraites dans l'espace privé de l'application avec protection contre les chemins malveillants et limites de sécurité (10 000 entrées, 512 Mo décompressés).
- Pour un fichier APK, la fiche propose d'ouvrir l'installateur Android système : l'installation reste explicitement confirmée par l'utilisateur et soumise aux contrôles Android.

## Utiliser la manette iPhone
1. Connecter l'iPhone et le téléviseur au même réseau Wi-Fi ou au même point d'accès.
2. Lancer une partie dans CHANO OUYA ou CHANO MUGEN.
3. Lire l'adresse locale affichée par le téléviseur.
4. Saisir cette adresse dans Safari sur l'iPhone.
5. Choisir Joueur 1 ou Joueur 2 et utiliser les commandes tactiles.
6. Pour deux joueurs avec deux téléphones, sélectionner un joueur différent sur chaque téléphone.

Le serveur écoute sur le port local 8765 pendant la partie. Il est destiné à un réseau local de confiance ; ne pas exposer ce port à Internet ni configurer de redirection de port sur le routeur.

## Préparation de l'intégration native IKEMEN GO
- Conserver le prototype CHANO MUGEN comme mode de démonstration indépendant.
- Construire IKEMEN GO Android et ses bibliothèques natives pour arm64 dans un module dédié.
- Intégrer l'enveloppe Android, les assets amont et un adaptateur pour les manettes physiques et Safari.
- Valider Android 13+, GPU OpenGL ES 3.2 ou Vulkan, chargement de ressources utilisateur, sauvegardes et stabilité avant d'activer le lancement.
- Aucun binaire natif IKEMEN ni asset du moteur n'est encore intégré au dépôt.

## Étude du moteur MUGEN réel
- IKEMEN GO est un moteur libre qui prend en charge des ressources MUGEN et publie désormais une version Android. La documentation actuelle indique Android 13 (API 33) et processeur arm64 comme minimum, ainsi qu'un GPU compatible OpenGL ES 3.2 ou Vulkan.
- Le projet Android officiel d'IKEMEN GO nécessite le moteur compilé, ses bibliothèques natives `.so`, les ressources du moteur et une application Android enveloppe. Ce n'est donc pas une simple dépendance Java à ajouter à ce projet.
- Prochaine étape technique : produire et valider les bibliothèques natives Android, intégrer l'enveloppe et les ressources dans un module séparé, puis vérifier les licences et les performances sur les téléviseurs cibles. Tant que ce travail n'est pas achevé, CHANO MUGEN reste un prototype de combat CHANO et ne doit pas être présenté comme un moteur MUGEN complet.

## Limites et étapes restantes
- Les jeux intégrés sont des prototypes CHANO originaux, pas des émulateurs complets de la console OUYA ni le moteur officiel MUGEN.
- La bibliothèque accepte la sélection de nombreux types de fichiers, mais cela ne garantit pas leur exécution. Les APK, archives, dossiers et fichiers PC nécessitent chacun un traitement adapté ; les EXE Windows ne s'exécutent pas directement sur Android.
- Les ressources indexées dans les dossiers MUGEN ne sont pas encore chargées par un moteur MUGEN.
- La bibliothèque sait enregistrer les fichiers sélectionnés, mais elle ne lance pas encore directement les jeux importés. L'exécution OUYA/MUGEN nécessite l'intégration d'un moteur compatible.
- Les fichiers importés doivent provenir de sources légales ; aucun jeu commercial ni BIOS n'est fourni.
- Les tests réels de Safari, des manettes USB/Bluetooth et du mode deux joueurs restent à effectuer sur les appareils cibles.
- Le diagnostic matériel ne vérifie pas encore la prise en charge graphique OpenGL/Vulkan ; cette vérification sera nécessaire avant d'intégrer un moteur natif.
- La stabilité du serveur local doit être vérifiée sur plusieurs modèles Android TV et points d'accès.
- Les sauvegardes concernent actuellement les statistiques, pas des états de jeu complets.
- Les bibliothèques importables, les profils avancés et les sauvegardes de progression restent à développer.

Ne pas annoncer une compatibilité complète avant les essais sur les appareils réels.


## Améliorations ajoutées après la première compilation
- Export JSON et restauration confirmée des préférences, bibliothèques et statistiques de chaque module, avec fichiers de sauvegarde séparés.
- Connexion de la manette Safari par QR code affiché sur le téléviseur, en plus de la saisie manuelle de l'adresse.
- Extraction ZIP isolée par élément de bibliothèque ; une extraction interrompue supprime son dossier partiel afin d'éviter de conserver un contenu incomplet.
- Les modifications de sauvegarde et d'extraction doivent encore être validées sur téléviseur Android et les fichiers réels de l'utilisateur.


## Intégration des moteurs réels — nouvelle étape
- CHANO MUGEN embarque désormais, au moment de la compilation, l'APK Android officiel IKEMEN GO v1.0.0 dans ses assets. Le workflow vérifie le SHA-256 officiel de l'archive téléchargée.
- Dans le menu MUGEN, « Installer / lancer le moteur MUGEN (IKEMEN GO) » lance le compagnon s'il est déjà installé ; sinon, il copie l'APK embarqué dans le cache privé et ouvre l'installateur Android avec confirmation explicite.
- Le compagnon IKEMEN GO utilise le package officiel `org.ikemen_engine.ikemen_go`. Il reste une application distincte pour conserver ses bibliothèques natives SDL et son stockage.
- Configuration minimale indiquée par l'amont : Android 13/API 33, ARM64, GPU OpenGL ES 3.2 ou Vulkan. Les appareils ne remplissant pas ces conditions ne sont pas garantis compatibles.
- CHANO OUYA présente les applications Android installées et lançables, afin d'ouvrir les jeux OUYA/Android compatibles après installation. Cela ne constitue pas une émulation de la console OUYA ni de ses services propriétaires.
- À faire ensuite : passerelle sécurisée pour importer les dossiers MUGEN vers l'espace de contenu IKEMEN, relier les sauvegardes, tester deux manettes physiques et vérifier le fonctionnement sur plusieurs téléviseurs.
- La manette Safari CHANO possède maintenant une passerelle vers l'entrée du moteur IKEMEN ; le fonctionnement réel et la correspondance des touches restent à tester. Le multijoueur dépend aussi des périphériques pris en charge par IKEMEN/SDL.


## Passerelle de contenu MUGEN — ajout du 7 décembre 2026
- Dans la bibliothèque CHANO MUGEN, l'action « Copier un dossier vers le stockage partagé IKEMEN » permet de choisir un dossier MUGEN déjà importé, puis un emplacement de destination Android.
- Le contenu est copié récursivement en conservant les sous-dossiers. Garde-fous : profondeur maximale 16, 5 000 éléments et 512 Mo copiés.
- Après la copie, ouvre IKEMEN GO et choisis le dossier CHANO_MUGEN créé dans son sélecteur de dossier. Cette étape est nécessaire : CHANO ne peut pas écrire directement dans le stockage privé d'une autre application.
- La conversion d'URI en chemin local dépend du fournisseur de documents Android du téléviseur. Cette passerelle est compilable, mais son fonctionnement doit être vérifié sur l'appareil cible et avec un vrai pack MUGEN.


## Manette Safari reliée au moteur IKEMEN — ajout du 7 décembre 2026
- Le script `tools/patch_ikemen_remote_pad.py` adapte le wrapper Android IKEMEN GO : il ajoute un serveur HTTP local sur le port 8766, une page tactile française P1/P2 et transmet les appuis/relâchements à SDL via les callbacks clavier natifs.
- La compilation récupère l'APK Android officiel vérifié par SHA-256, réutilise ses bibliothèques natives et ses ressources, puis reconstruit le wrapper avec le paquet distinct `org.chano.ikemen_go`. Ce paquet distinct évite un conflit de signature avec l'application IKEMEN officielle déjà installée.
- CHANO affiche l'adresse locale à ouvrir dans Safari avant de lancer le moteur. La page de manette est servie par IKEMEN lui-même, afin de ne pas dépendre du processus CHANO resté en arrière-plan.
- Correspondance actuelle : P1 flèches + A/S/D/Z/Q/W/E/R ; P2 I/K/J/L + U/O/P/M + 1/2/3/4/5/6. Les touches doivent correspondre à la configuration clavier active dans IKEMEN ; un test réel sur téléviseur est requis.
- Le serveur est accessible sur le réseau local sans authentification. Utilise uniquement un Wi-Fi ou point d'accès de confiance et ne redirige pas le port 8766 vers Internet.
- La compilation CI n°104 a réussi avec le wrapper IKEMEN modifié. Le support de la manette distante n'est pas considéré comme validé avant les essais sur appareil.


## Extraction ZIP, 7Z et RAR — ajout du 8 décembre 2026
- La bibliothèque CHANO MUGEN propose une action d'extraction dédiée selon l'extension du fichier : ZIP, 7Z ou RAR.
- 7Z utilise Apache Commons Compress avec XZ ; RAR utilise Junrar. Les archives sont d'abord copiées dans le cache pour permettre l'accès aléatoire requis par le lecteur 7Z/RAR.
- Les contenus extraits sont rangés dans un dossier privé propre à chaque élément de bibliothèque et leur chemin est enregistré pour pouvoir les transférer ensuite vers le stockage partagé IKEMEN.
- Protections : archive source maximale de 512 Mo, sortie décompressée maximale de 512 Mo, 10 000 entrées, profondeur maximale de 16 niveaux et vérification des chemins canoniques contre les sorties du dossier.
- Les archives chiffrées/protégées par mot de passe et certaines variantes RAR ne sont pas garanties.
- La compilation GitHub Actions n°104 (commit `ab8dd1437bbaa408afbf26aab7cfef3c778e0b99`) a réussi et a produit l'artefact `chano-game-ouya-mugen-debug-apk` (environ 61,2 Mo).
- Les essais réels restent nécessaires : installation sur Android TV, extraction d'archives ZIP/7Z/RAR légales de test, copie des dossiers vers stockage partagé, ouverture dans IKEMEN GO, manettes physiques et deux joueurs.


## Intégration IKEMEN directement dans CHANO — 8 décembre 2026
- Objectif appliqué : une seule application à installer, CHANO GAME OUYA AND MUGEN.
- Le bouton du module MUGEN ouvre directement l’activité SDL intégrée à CHANO ; il ne recherche plus le paquet Android compagnon et ne lance plus l’installateur de paquet.
- La CI vérifie que l’APK final contient `lib/arm64-v8a/libmain.so` et les assets du moteur, et qu’il ne contient pas un APK compagnon `ikemen-go.apk`.
- Pré-requis du moteur : Android 13 ou plus récent, ABI ARM64 et GPU compatible OpenGL ES 3.2 ou Vulkan. Le module OUYA reste disponible indépendamment sur les appareils qui ne répondent pas à ces pré-requis.
- La CI doit encore réussir et le démarrage, le chargement d’un jeu, les manettes USB/Bluetooth et le mode deux joueurs doivent être testés sur le téléviseur cible. Une compilation réussie ne remplace pas ces essais.

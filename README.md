# CHANO GAME OUYA AND MUGEN

Application Android TV en français avec deux bibliothèques séparées :

- **CHANO OUYA** : importe des APK Android, demande à Android de les installer, puis permet de lancer les applications compatibles installées. Ce n'est pas un émulateur complet de la console OUYA.
- **CHANO MUGEN** : importe des dossiers et archives de jeux MUGEN, extrait les archives prises en charge, vérifie la structure des jeux et prépare les dossiers pour le moteur IKEMEN GO. IKEMEN GO est intégré directement à l’APK CHANO : aucune deuxième application à installer. Le lancement du véritable moteur est séparé de la mini-démo arcade CHANO.

Aucun jeu commercial, BIOS ou ROM commerciale n'est fourni. Le contenu de démonstration IKEMEN est intégré avec ses avis de licence : certains éléments du screenpack et les personnages Kung Fu Man relèvent des conditions non commerciales d'Elecbyte. Ne redistribue pas l'application dans un contexte commercial sans remplacer ces éléments par des ressources autorisées pour cet usage. Utilise uniquement des fichiers que tu es autorisé à utiliser.

## Formats et importation

- **ZIP** : extraction intégrée.
- **7Z** : extraction intégrée via Apache Commons Compress et XZ.
- **RAR** : extraction intégrée via Junrar.
- **Dossiers MUGEN** : sélection et analyse des ressources.
- **APK Android** : ouverture de l'installateur Android avec confirmation obligatoire du système.
- **EXE Windows** : ne s'exécute pas directement sur Android.

Les archives sont extraites dans l'espace privé de CHANO. Pour les ouvrir dans IKEMEN GO, choisissez dans CHANO l'action de copie vers un emplacement partagé, puis lancez le moteur intégré depuis CHANO MUGEN et sélectionnez ce dossier dans son sélecteur de fichiers. CHANO ne peut pas écrire directement dans les données privées d'une autre application.

### Limites des archives

- Limite de taille de l'archive importée : 512 Mo.
- Limite de taille totale décompressée : 512 Mo.
- Limite de 10 000 entrées et profondeur maximale de 16 niveaux.
- Les chemins d'extraction sont vérifiés pour bloquer les chemins qui sortiraient du dossier de destination.
- RAR : Junrar 8.1.1 prend en charge les formats RAR récents jusqu’à RAR 7. L’application demande un mot de passe si l’archive est protégée. Les archives multi-volumes doivent être importées avec toutes leurs parties ; une partie manquante empêche l’extraction.
- Une archive importée n'est pas un jeu Android installé : le contenu doit être compatible avec IKEMEN GO. Après extraction, CHANO peut rechercher la structure `data/system.def`, `chars` et `stages`, puis compter les fichiers `.def` de personnages et de stages. Cette vérification confirme la structure de base, pas la compatibilité complète du jeu.

## IKEMEN GO et manettes

Le workflow GitHub Actions récupère la version Android officielle IKEMEN GO v1.0.0 et vérifie le SHA-256 de l'archive amont. Il intègre directement dans le module Android CHANO les sources Java SDL, les ressources, les assets et les bibliothèques natives ARM64 du moteur. Il ajoute aussi le screenpack officiel de démonstration, ses personnages d'exemple, ses stages, ainsi que les fichiers de licence et d'attribution. Le manifeste d'extraction est régénéré afin que ces ressources soient copiées dans les données du moteur au premier lancement.

Le moteur est lancé dans une activité interne de CHANO MUGEN. Il n'y a pas d'APK compagnon, pas de paquet IKEMEN séparé et pas de confirmation d'installation supplémentaire.

La manette tactile Safari est servie par le moteur IKEMEN intégré sur le port local 8766. Sa disposition reprend les boutons PlayStation : △ en haut, □ à gauche, ○ à droite et × en bas. P1 et P2 disposent de commandes séparées. Les manettes USB/Bluetooth sont transmises à IKEMEN/SDL selon leur compatibilité ; les attributions des boutons se règlent dans les options du moteur (Input Config). La configuration des manettes de la mini-démo CHANO est indépendante. **Le fonctionnement doit encore être testé sur les téléviseurs et manettes réels.**

La version IKEMEN GO utilisée indique les prérequis Android 13+, ARM64 et GPU OpenGL ES 3.2 ou Vulkan. Les appareils plus anciens ou différents ne sont pas garantis compatibles.

## Sauvegardes et confidentialité réseau

Chaque module possède ses propres préférences, bibliothèque et sauvegardes JSON. Les manettes Safari fonctionnent sur le réseau local. Ne redirigez pas les ports 8765 ou 8766 vers Internet et utilisez un réseau Wi-Fi ou point d'accès de confiance.

## Compilation et téléchargement

La compilation Android est automatisée avec GitHub Actions. La CI vérifie que l'APK CHANO final contient le moteur natif ARM64 et ses assets, et qu'aucun APK compagnon n'est embarqué. Le dernier artefact est publié dans la page Actions :

[GitHub Actions — compilations Android](https://github.com/abokomachano25-tech/chano-game-ouya-and-mugen/actions)

La compilation réussie confirme que le projet se construit ; elle ne remplace pas les tests d'installation, de lancement, d'extraction et de manettes sur un appareil Android TV réel.

## Limites connues

- CHANO OUYA n'émule pas le matériel ni les services propriétaires de la console OUYA.
- CHANO MUGEN s'appuie sur IKEMEN GO ; tous les jeux MUGEN PC ne sont pas nécessairement compatibles.
- Après copie du dossier MUGEN, l'utilisateur doit encore le sélectionner dans le sélecteur de contenu du moteur intégré.
- Les sauvegardes de configuration et de bibliothèque ne sont pas des sauvegardes universelles de progression des jeux.
- La compatibilité de chaque téléviseur, GPU, archive et manette doit être vérifiée en conditions réelles.

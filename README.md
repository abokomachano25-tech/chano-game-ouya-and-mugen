# CHANO GAME OUYA AND MUGEN

Application Android TV en français avec deux bibliothèques séparées :

- **CHANO OUYA** : importe des APK Android, demande à Android de les installer, puis permet de lancer les applications compatibles installées. Ce n'est pas un émulateur complet de la console OUYA.
- **CHANO MUGEN** : importe des dossiers et archives de jeux MUGEN, extrait les archives prises en charge et prépare les dossiers pour le moteur IKEMEN GO. IKEMEN GO est un compagnon Android séparé.

Aucun jeu commercial, BIOS, ROM ou contenu protégé n'est fourni. Utilisez uniquement les fichiers que vous êtes autorisé à utiliser.

## Formats et importation

- **ZIP** : extraction intégrée.
- **7Z** : extraction intégrée via Apache Commons Compress et XZ.
- **RAR** : extraction intégrée via Junrar.
- **Dossiers MUGEN** : sélection et analyse des ressources.
- **APK Android** : ouverture de l'installateur Android avec confirmation obligatoire du système.
- **EXE Windows** : ne s'exécute pas directement sur Android.

Les archives sont extraites dans l'espace privé de CHANO. Pour les ouvrir dans IKEMEN GO, choisissez dans CHANO l'action de copie vers un emplacement partagé, puis sélectionnez ce dossier depuis le sélecteur de fichiers d'IKEMEN GO. CHANO ne peut pas écrire directement dans les données privées d'une autre application.

### Limites des archives

- Limite de taille de l'archive importée : 512 Mo.
- Limite de taille totale décompressée : 512 Mo.
- Limite de 10 000 entrées et profondeur maximale de 16 niveaux.
- Les chemins d'extraction sont vérifiés pour bloquer les chemins qui sortiraient du dossier de destination.
- Les archives chiffrées/protégées par mot de passe ne sont pas garanties ; certaines variantes RAR peuvent être incompatibles.
- Une archive importée n'est pas un jeu Android installé : le contenu doit être compatible avec IKEMEN GO.

## IKEMEN GO et manettes

Le workflow GitHub Actions récupère la version Android officielle IKEMEN GO v1.0.0, vérifie le SHA-256 de l'archive amont, reconstruit le wrapper CHANO et intègre son APK compagnon dans les assets de CHANO.

Le compagnon IKEMEN GO est une application distincte, avec le paquet `org.chano.ikemen_go`, afin de conserver son environnement SDL et ses bibliothèques natives. Android demande une confirmation lors de l'installation.

La manette tactile Safari est servie par le moteur CHANO IKEMEN sur le port local 8766. P1 et P2 disposent de commandes séparées. Les manettes USB/Bluetooth sont gérées par IKEMEN/SDL selon leur compatibilité. **Le fonctionnement doit encore être testé sur les téléviseurs et manettes réels.**

La version IKEMEN GO utilisée indique les prérequis Android 13+, ARM64 et GPU OpenGL ES 3.2 ou Vulkan. Les appareils plus anciens ou différents ne sont pas garantis compatibles.

## Sauvegardes et confidentialité réseau

Chaque module possède ses propres préférences, bibliothèque et sauvegardes JSON. Les manettes Safari fonctionnent sur le réseau local. Ne redirigez pas les ports 8765 ou 8766 vers Internet et utilisez un réseau Wi-Fi ou point d'accès de confiance.

## Compilation et téléchargement

La compilation Android est automatisée avec GitHub Actions. Le dernier APK debug validé est publié dans les artefacts de la compilation correspondante :

[GitHub Actions — compilation n°104](https://github.com/abokomachano25-tech/chano-game-ouya-and-mugen/actions/runs/48023303971)

La compilation réussie confirme que le projet se construit ; elle ne remplace pas les tests d'installation, de lancement, d'extraction et de manettes sur un appareil Android TV réel.

## Limites connues

- CHANO OUYA n'émule pas le matériel ni les services propriétaires de la console OUYA.
- CHANO MUGEN s'appuie sur IKEMEN GO ; tous les jeux MUGEN PC ne sont pas nécessairement compatibles.
- Après copie du dossier MUGEN, l'utilisateur doit encore le sélectionner dans IKEMEN GO.
- Les sauvegardes de configuration et de bibliothèque ne sont pas des sauvegardes universelles de progression des jeux.
- La compatibilité de chaque téléviseur, GPU, archive et manette doit être vérifiée en conditions réelles.

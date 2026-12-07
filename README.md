# CHANO GAME OUYA AND MUGEN

Application Android TV en français regroupant deux modules indépendants : **CHANO OUYA** et **CHANO MUGEN**.

> **État du projet : prototype initial.** Ce dépôt prépare l'application, son interface et son architecture. Il ne contient pas encore les moteurs OUYA/MUGEN ni les jeux ou ressources propriétaires. L'émulation OUYA et l'exécution de MUGEN sur Android doivent être validées séparément avant toute promesse de compatibilité.

## Objectifs
- Deux espaces séparés : bibliothèque, paramètres, commandes et sauvegardes propres à chaque module.
- Mode local à deux joueurs lorsque le moteur et le jeu le prennent en charge.
- Manettes USB et Bluetooth reconnues par Android, avec attribution Joueur 1 / Joueur 2.
- Manettes virtuelles accessibles depuis Safari sur iPhone via le réseau Wi-Fi local (fonction à développer).
- Réglages graphiques et audio indépendants.
- Interface, messages et documentation en français.

## Architecture prévue
- `app/` : application Android TV et interface.
- `modules/ouya/` : adaptateur du moteur OUYA à sélectionner et intégrer après validation technique et juridique.
- `modules/mugen/` : adaptateur MUGEN/compatible à sélectionner et intégrer après validation.
- `docs/` : compatibilité, contrôleurs, réseau local et tests.

## Construire
Le workflow GitHub Actions **Compilation Android** construit l'APK de débogage à chaque push sur `main`. L'APK est publié comme artefact du workflow si la compilation réussit.

## Limites importantes
Un lanceur d'application n'est pas un émulateur. Les performances, la compatibilité des jeux, les sauvegardes et le multijoueur dépendent du moteur réellement intégré, du matériel Android et du jeu. Aucun jeu commercial ou BIOS n'est fourni.
# État du projet CHANO — 7 décembre 2026

## Réalisé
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

## Utiliser la manette iPhone
1. Connecter l'iPhone et le téléviseur au même réseau Wi-Fi ou au même point d'accès.
2. Lancer une partie dans CHANO OUYA ou CHANO MUGEN.
3. Lire l'adresse locale affichée par le téléviseur.
4. Saisir cette adresse dans Safari sur l'iPhone.
5. Choisir Joueur 1 ou Joueur 2 et utiliser les commandes tactiles.
6. Pour deux joueurs avec deux téléphones, sélectionner un joueur différent sur chaque téléphone.

Le serveur écoute sur le port local 8765 pendant la partie. Il est destiné à un réseau local de confiance ; ne pas exposer ce port à Internet ni configurer de redirection de port sur le routeur.

## Limites et étapes restantes
- Les jeux intégrés sont des prototypes CHANO originaux, pas des émulateurs complets de la console OUYA ni le moteur officiel MUGEN.
- La bibliothèque accepte la sélection de nombreux types de fichiers, mais cela ne garantit pas leur exécution. Les APK, archives, dossiers et fichiers PC nécessitent chacun un traitement adapté ; les EXE Windows ne s'exécutent pas directement sur Android.
- La bibliothèque sait enregistrer les fichiers sélectionnés, mais elle ne lance pas encore directement les jeux importés. L'exécution OUYA/MUGEN nécessite l'intégration d'un moteur compatible.
- Les fichiers importés doivent provenir de sources légales ; aucun jeu commercial ni BIOS n'est fourni.
- Les tests réels de Safari, des manettes USB/Bluetooth et du mode deux joueurs restent à effectuer sur les appareils cibles.
- La stabilité du serveur local doit être vérifiée sur plusieurs modèles Android TV et points d'accès.
- Les sauvegardes concernent actuellement les statistiques, pas des états de jeu complets.
- Les bibliothèques importables, les profils avancés et les sauvegardes de progression restent à développer.

Ne pas annoncer une compatibilité complète avant les essais sur les appareils réels.

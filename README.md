# Airplane Shooter

Moteur de shoot'em up en 2D, en Java avec LibGDX. Les niveaux, les ennemis et les bonus se configurent dans Tiled, sans modifier le code.

Dépôt Git : https://github.com/ewissam888-maker/AirplaneShooter

## Lancer le jeu

Il faut Java 17 ou plus, et Internet au premier lancement. Gradle n'a pas besoin d'être installé.

| Système | Commande |
|---|---|
| Windows | `run.bat` (ou double-clic) |
| Mac / Linux | `sh run.sh` |

Pour compiler sans lancer : `gradlew.bat build` (Windows) ou `sh gradlew build` (Mac / Linux).

## Jouer

- **Flèches** : déplacer l'avion
- **Espace** : tirer, un tir par appui (5 projectiles maximum à l'écran, 10 avec le bonus double tir)
- **Entrée** ou **clic** : lancer la partie, passer au niveau suivant, revenir au menu

On perd quand la vie tombe à 0. Un ennemi qui s'échappe revient par la droite, plus vite. Après un choc, le joueur est invincible pendant 1 seconde. Le meilleur score est gardé dans `record.json`.

| Cible | Points | Dégâts au contact |
|---|---|---|
| Ennemi | 10 | 20 (l'ennemi est détruit) |
| Boss | 200 | 40 (le boss reste) |

Sous la moitié de sa vie, le boss tire plus vite.

La vie et la vitesse du joueur se règlent dans `assets/config.json` (`PlayerHp`, `PlayerSpeed`).

## Créer un niveau dans Tiled

1. Créer une carte de 15 tuiles de haut, avec des tuiles de 40 x 40 pixels (15 x 40 = 600, la hauteur de la fenêtre).
2. Ajouter un calque d'objets `enemies` (obligatoire), et si besoin un calque d'objets `bonuses`. Ces deux calques ne doivent contenir que des rectangles.
3. Dessiner un rectangle par ennemi ou par bonus, avec x supérieur à 960 pour qu'il arrive par la droite.
4. Enregistrer la carte dans `assets/maps/` sous le nom `Level1.tmx`, `Level2.tmx`, etc. Les niveaux sont détectés automatiquement ; la numérotation ne doit pas avoir de trou.

La taille d'un ennemi est celle de son rectangle. Les calques de tuiles ne sont pas affichés.

Respecter le type indiqué pour chaque propriété : un `hp` en float ou un `Shot` en int fait planter le jeu au chargement du niveau, comme un nom de mouvement, de tir ou de bonus inconnu.

### Propriétés d'un ennemi

| Propriété | Type | Rôle | Par défaut |
|---|---|---|---|
| `Strategy` | string | `straight`, `sine` ou `charge` | `straight` |
| `speed` | float | Vitesse, en pixels par seconde | 200 |
| `hp` | int | Points de vie | 10 |
| `shoots` | bool | L'ennemi tire (un boss tire toujours) | false |
| `Skin` | string | Image dans `assets/images/` | `enemy.png` |
| `boss` | bool | L'ennemi est un boss | false |
| `BossStrategy` | string | Mouvement du boss : `vertically` (`Strategy` est ignoré pour un boss) | `vertically` |
| `damage` | int | Dégâts de chaque projectile de l'ennemi (pas les dégâts au contact) | 10 |
| `Shot` | string | Type de tir : `single`, `double` ou `sun` (éventail) | `sun` pour un boss, sinon `single` |

### Propriétés d'un bonus

| Propriété | Type | Rôle | Par défaut |
|---|---|---|---|
| `Bonus` | string | `health`, `doubleShot` ou `doubleDamage` | `health` |
| `value` | float | Vie rendue (`health`), ou durée en secondes | 20 points de vie, ou 5 secondes |
| `speed` | float | Vitesse | 150 |
| `Skin` | string | Image dans `assets/images/` | selon le bonus |

### Propriétés d'une carte

Toutes sont facultatives.

| Propriété | Type | Rôle | Par défaut |
|---|---|---|---|
| `name` | string | Nom affiché en haut de l'écran | `Niveau N` |
| `transitionTitle` | string | Titre quand le niveau est réussi | `Niveau N terminé` |
| `gameOverTitle` | string | Titre en cas de défaite | `Défaite - Niveau N échoué` |
| `requireKeyPress` | bool | Attendre Entrée ou un clic ; sinon, continuer après 2 secondes | true |
| `displayedStats` | string | Statistiques affichées, séparées par des virgules : `score`, `hpLost`, `enemiesMissed`, `enemiesDestroyed` | les quatre |
| `theme` | string | Nom du fichier de décor, **avec son extension**, pris dans `assets/images/backgrounds/` (ex. `desert.png`) | celui de `GameSettings.tmx` |
| `animated` | bool | Fait défiler le décor | celui de `GameSettings.tmx` |

`assets/maps/GameSettings.tmx` définit le décor du menu (toujours animé) et les valeurs par défaut de `theme` et `animated`.

## Étendre le moteur

- **Nouveau mouvement** : créer une classe qui implémente `MovementStrategy` (`move` et `copy`), puis l'enregistrer dans le bloc `static` de `LevelLoader` (`register`, ou `registerBoss` pour un boss).
- **Nouveau tir** : créer une classe qui implémente `ShootStrategy` (`shoot` et `copy`), puis l'enregistrer dans `LevelLoader`.
- **Nouveau bonus** : créer une classe qui implémente `BonusEffect` (`apply`, `copy`, `defaultValue`, `defaultSkin`), puis l'enregistrer dans `LevelLoader`.
- **Nouveau type d'ennemi** : créer une sous-classe de `Enemy`, comme `Boss`, et adapter la création des ennemis dans `LevelLoader.load`.

## Organisation du code

| Package | Rôle |
|---|---|
| `com.main` | Lance la fenêtre |
| `com.controller` | Clavier, souris et enchaînement des écrans |
| `com.model` | Règles du jeu et score |
| `com.model.objects` | Joueur, ennemis, boss, tirs, bonus, explosions |
| `com.model.movement` | Mouvements des ennemis |
| `com.model.shoot` | Types de tirs |
| `com.model.bonuses` | Effets des bonus |
| `com.model.loader` | Lecture du JSON, des cartes et du record |
| `com.view` | Affichage |
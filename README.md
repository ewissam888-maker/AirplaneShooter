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
- **Espace** : tirer (5 tirs maximum à l'écran)
- **Entrée** ou **clic** : passer au niveau suivant

On perd quand la vie tombe à 0. Un ennemi qui s'échappe revient par la droite, plus vite. Le meilleur score est gardé dans `record.json`.

| Niveau | Contenu |
|---|---|
| 1 | Des vagues d'ennemis qui bougent |
| 2 | Des vagues d'ennemis qui bougent et qui tirent |
| 3 | Un boss géant, qui tire plus vite sous la moitié de sa vie |

## Créer un niveau dans Tiled

1. Créer une carte de 15 tuiles de haut, avec des tuiles de 40 x 40 pixels (15 x 40 = 600, la hauteur de la fenêtre).
2. Ajouter un calque d'objets `enemies`, et si besoin un calque d'objets `bonuses`.
3. Dessiner un rectangle par ennemi ou par bonus, avec x supérieur à 960 pour qu'il arrive par la droite.
4. Enregistrer la carte dans `assets/maps/`, puis l'ajouter dans `levels`, dans `assets/config.json`.

La taille d'un ennemi est celle de son rectangle.

### Propriétés d'un ennemi

| Propriété | Type | Rôle | Par défaut |
|---|---|---|---|
| `Strategy` | string | `straight`, `sine` ou `charge` | `straight` |
| `speed` | float | Vitesse, en pixels par seconde | 200 |
| `hp` | int | Points de vie (un tir en retire 10) | 10 |
| `shoots` | bool | L'ennemi tire | false |
| `Skin` | string | Image dans `assets/images/` | `enemy.png` |
| `boss` | bool | L'ennemi est un boss | false |
| `BossStrategy` | string | Mouvement du boss : `vertically` | `vertically` |

### Propriétés d'un bonus

| Propriété | Type | Rôle | Par défaut |
|---|---|---|---|
| `Bonus` | string | `health`, `doubleShot` ou `doubleDamage` | `health` |
| `value` | float | Vie rendue, ou durée en secondes | 20, ou 5 secondes |
| `speed` | float | Vitesse | 150 |
| `Skin` | string | Image dans `assets/images/` | selon le bonus |

### Décor

Dans `assets/maps/GameSettings.tmx`, la propriété `theme` vaut `space`, `ocean`, `desert` ou `volcan`, et `animated` fait défiler le décor.

## Étendre le moteur

- **Nouveau mouvement** : créer une classe qui implémente `MovementStrategy`, puis l'enregistrer dans `LevelLoader`.
- **Nouveau bonus** : créer une classe qui implémente `BonusEffect`, puis l'enregistrer dans `LevelLoader`.
- **Nouveau type d'ennemi** : créer une sous-classe de `Enemy`, comme `Boss`.

## Organisation du code

| Package | Rôle |
|---|---|
| `com.main` | Lance la fenêtre |
| `com.controller` | Clavier, souris et enchaînement des écrans |
| `com.model` | Règles du jeu et score |
| `com.model.objects` | Joueur, ennemis, boss, tirs, bonus, explosions |
| `com.model.movement` | Mouvements des ennemis |
| `com.model.bonuses` | Effets des bonus |
| `com.model.loader` | Lecture du JSON, des cartes et du record |
| `com.view` | Affichage |

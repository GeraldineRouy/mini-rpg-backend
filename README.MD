Description
===========

Simulation de jeu de rôle simple.

Un personnage Character est composé :
- d’un nombre de points de vie (healthPoints), de 1 à 10 (0 = mort)
- d’une arme qui inflige un certain nombre de dégats (strengthPoints), de 1 à 10 (0 = évanouissement)
- d’une armure qui protège d’un certain nombre de points (armorPoints), de 0 à 10.  
qui correspond à combien de points sont absorbés lors d’une attaque.
- d’une liste d’objets (items) vide initialement. Un joueur ne peut pas avoir plus de 3 objets. S’il en obtient un de plus, il en pend un aléatoirement.

Au début de la partie, le joueur crée son personnage en fixant le nombre de points de caractéristiques dont le total doit être égal à 18.

-> POST /character

Une fois un personnage créé, une nouvelle partie est initialisée (tour = 0).
Le jeu se déroule en 10 tours. Au 10ème tour, le personnage gagne.
Si le personnage meurt, il perd. 
Chaque tour est constitué d’un événement via la requête suivante:

-> PUT /event

NOTE: Si un événement a déjà été créé, l’événement en cours est renvoyé.

L’événement est un élément aléatoire des événements suivants choisi aléatoirement:

1. trouve un coffre qui contient un objet positif ou négatif : le joueur décide d’ouvrir (choix 1) ou non (choix 2) le coffre pour prendre l’objet 
1. affronte un ennemi de niveau level = 1 à 10 (aléatoire). si level passe à 0 l’ennemi meurt. Le joueur affronte l’ennemi (choix 1) ou tente de s’enfuir (choix 2).
1. rencontre un voleur de niveau level = 1 à 10 (aléatoire). si level passe à 0, le voleur meurt. Le joueur laisse le voleur partir (choix 1) ou tente de lui donner un coup pour entrer en combat (choix 2).

Interaction avec un événement:
- -> POST /event/1 : choix 1
- -> POST /event/2 : choix 2

événement 1:
- Si le joueur ouvre un coffre, il doit prendre l’un des objets suivant de façon aléatoire. 
- S’il n’ouvre pas, il ne se passe rien d’autre.

événement 2:
- Si le joueur affronte l’ennemi, on calcule l’attaque du joueur : *randomService.generate(sp)* et l’attaque du méchant *randomService.generate(level)+1*. *ap-level* est le nombre de points de vie que perd le joueur. Le level du méchant vaut *level-attaque_joueur*. On continue jusqu’à ce que le joueur ou l’ennemi ne meurt.
- Si je joueur tente de fuir, le monstre tente de donner un coup au joueur : *randomService.generate(level)+1*. Le joueur prend *ap - attaque_méchant* est le nombre de points de vie que perd le joueur.

événement 3:
- Si le joueur laisse le voleur partir, le joueur perd 1 objet aléatoire de sa liste d’objets.
- Si le joueur tente de lui donner un coup avec *randomService.generate(sp)+1*. Si cette valeur est plus grande que level, alors il récupère ses objets. Sinon, il perd un objet aléatoire et *randomService.generate(level)+1 - ap* points de vie

Liste des objets (X : aléatoire entre 1 et 3):
- bombe explosive : hp - X (ne reste pas dans l’inventaire mais fait perdre de la vie au joueur)
- bombe de poison : sp - X (ne reste pas dans l’inventaire mais fait perdre de la force au joueur)
- bombe d’acide : ap - X (ne reste pas dans l’inventaire mais fait perdre de la puissance d’armure)
- décoration d’arme magique: sp + 1 (sp max: 10, ajouté à l’inventaire)
- découration d’armure magique: ap + 1 (ap max: 10, ajouté à l’inventaire)
- bague de vie: hp + 1 (hp max: 10)
- gros objet avec beaucoup de valeur (aucun effet, prend juste une place pour rien)



APIs
----

POST /character : crée un nouveau personnage
GET /character : affiche les informations du personnage

GET /event

TODO: DOCUMENTER LES APIS

Code
====

Code organisé de façon standard avec maven spring-boot.

Packages:
- fr.esgi.rpgapi.controller: 
- fr.esgi.rpgapi.model: modèle de données utilisé pour l’application
- fr.esgi.rpgapi.service: logique métier du jeu qui fait le lien entre les contrôleurs et les repositories
- fr.esgi.rpgapi.repository: repository - simule une persistance de données, seulement en mémoire vive pour cette version

TODO: DÉCRIRE LES DIFFÉRENTS OBJETS DU MODELE ET LEUR INTERACTION

Choix technologique
===================
Pour le backend, nous avons choisi Spring Boot parce que Géraldine avait déjà une première expérience avec ce framework.

Par crainte de ne pouvoir terminer le projet à temps, nous avons choisi de ne pas utiliser de base de données.
Tout est stocké en mémoire dans une couche repository, sorte de Mock en mémoire de base de données.

Lancer le backend
=================

Génération du jar exécutable du backend:

    mvnw clean install

Lancer le backend, dans target:

    java -jar rpg-api-0.0.1-SNAPSHOT.jar

Note: Nécessite java 21.

Stratégie de tests
==================

Toute l’application résidant en mémoire, nous n’avons pas jugé nécessaire de mocker d’interaction avec l’extérieur.
Si nous avions utilisé une base de données, il aurait pu être intéressant de mocker cette couche avec DBUnit par exemple.

Concernant les tests unitaires, il semble être une pratique assez courante dans l’univers spring-boot de tester 
unitairement chaque couche de façon indépendante :
- la couche constructeurs pour valider les différents messages d’erreur.
- la couche service pour valider la logique métier
- la couche repository pour valider les contraintes du modèle

L’approche consiste à se placer au dessus de la couche à tester en utilisant ses fonctions publiques et en mockant la
couche du dessous à l’aide de Mockito.

Ex: pour tester CharacterService.executeEvent(), on appelle dans le test cette méthode avec des paramètres connus et 
en mockant des dépendances (CharacterRepository, RandomService) afin d’en cadrer le comportement et forcer un chemin de 
test.

Il est ensuite possible de tester l’intégration des différentes couches en mockant ou non la base de données, 
ou en utilisant éventuellement des testContainers pour utiliser une base de données embarquée.

Pour tester les appels web, on utilise MockMvc, un outil fourni par Spring qui simule des requêtes HTTP et permet de
vérifier le résultat de notre API.


Processus de test
=================
Les applications REST basées sur spring-boot simples étant très cadrée et standardisée, l’écriture des tests a assez 
peu d’impact sur la façon dont le code est structuré.

Cela dit, le fait d’écrire un test avant d’écrire le code permet de spécifier de façon non ambigue ce que l’on cherche 
à créer. Cela permet aussi d’aller droit au but pendant que l’on écrit le code et ainsi éviter de potentiellement 
perdre du temps à s’éparpiller sur des choses qui ne sont pas sûres. 


Couverture des tests 
====================

Je peux vérifier la couverture des tests dans l'interface d'intelliJ.
![img.png](img.png)

Il suffit de faire clic droit sur le dossier `java` dans le package `test`.
Puis cliquer sur More Run/Debug, puis `Run Tests in Java with Coverage`.

On obtient différents pourcentages sur les packages, les classes et les méthodes testés. 
![img_1.png](img_1.png)

Processus d’implémentation
==========================

Un personnage Character est composé :
- d’un nombre de points de vie (healthPoints),
- d’une arme qui inflige un certain nombre de dégats (strengthPoints)
- d’une armure qui protège d’un certain nombre de points (armorPoints)

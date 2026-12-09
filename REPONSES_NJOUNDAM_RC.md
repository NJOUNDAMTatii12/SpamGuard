
### partie A
# 1\. Résultats des tests de l'API

| Méthode | URL | Corps envoyé (JSON) | Corps HTTP reçu | Réponse (JSON) |
| GET | /api/sante |/api/sante | |200 |{"statut":"ok"} |
|GET  | /api/modele | |200 |{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"} |
| POST | /api/analyser |{"texte": "Bonjour. Vous venez de recevoir 500 000 FCFA dans votre compte Mobile Money. Veuillez envoyer votre code PIN"} | |200 | {"spam": true,"label": "spam","probabilite_spam": 0.95}|
| POST | /api/analyser avec un texte vide | {"texte": " "}  | | 200|{"spam": true,"label": "string","probabilite_spam": 0}|

### 2\. Fichiers Android correspondant aux routes

* ApiService : ce fichier définit les différentes requêtes que l'application Android envoie au serveur.

* ReponseAnalyse : cette classe permet de récupérer et de lire les résultats envoyés par le serveur après une analyse.

* RequeteAnalyse : cette classe permet de préparer le texte à envoyer au serveur au format JSON.

### 3\. Partie D : Tests des erreurs

| N°  | Situation                                         | Méthode appelée | Message obtenu                      | Explication simple                                                                                              |
| --- | ------------------------------------------------- | --------------- | ----------------------------------- | --------------------------------------------------------------------------------------------------------------- |
| 1   | Téléphone en mode avion                           | onFailure       | No address associated with hostname | Le téléphone n'a pas de connexion Internet pour contacter le serveur.                                           |
| 2   | Erreur dans le nom de domaine                     | onFailure       | No address associated with hostname | Le nom de domaine saisi est incorrect et ne permet pas de trouver le serveur.                                   |
| 3   | Utilisation de HTTP au lieu de HTTPS              | onResponse      | UnknownServiceException             | L'application essaie d'utiliser une connexion non sécurisée alors que le serveur exige une connexion sécurisée. |
| 4   | Mauvais chemin dans ApiService                    | onResponse      | 404 Not Found                       | L'adresse demandée ne correspond à aucune route disponible sur le serveur.                                      |
| 5   | Envoi d'un texte contenant uniquement des espaces | onResponse      | Message de validation du texte      | Le serveur vérifie le contenu reçu et refuse les textes vides ou invalides.                                     |

### 4 Questions de compréhension

1 Pourquoi a-t-on eu besoin de modifier une seule ligne de code pour connecter l'application au serveur distant ? Parce que toute la configuration de la connexion au serveur se trouve dans un seul fichier : RetrofitClient.java. Il suffisait donc de modifier l'adresse du serveur dans ce fichier pour que l'application puisse communiquer avec le nouveau serveur, sans modifier les autres fichiers.
2 Pourquoi l'application fonctionnait-elle sur l'émulateur, mais pas sur le téléphone physique ? Parce que l'émulateur et le serveur étaient sur le même réseau que l'ordinateur de développement. Le téléphone, lui, était connecté à un autre réseau et ne pouvait donc pas accéder directement au serveur local.
3 Quelle est la différence entre onFailure et onResponse ?

* onFailure : cette méthode est appelée lorsqu'une erreur empêche la communication avec le serveur, par exemple une absence de connexion Internet ou un mauvais nom de domaine.

* onResponse : cette méthode est appelée lorsque le serveur renvoie une réponse, même si cette réponse contient une erreur comme 404.

4 Pourquoi le fichier network_security_config.xml n'est-il plus indispensable ? Parce que le serveur distant utilise HTTPS pour sécuriser les échanges avec l'application. Il n'est donc plus nécessaire d'autoriser les connexions HTTP non sécurisées comme cela pouvait être le cas pendant les tests sur un serveur local.

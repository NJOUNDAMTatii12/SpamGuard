# SpamGuard
 une application qui indique si un SMS est une arnaque



## Résultats obtenus (jeu de test)

| Modèle | Exactitude | Précision spam | Rappel spam | F1 spam |
|---|---:|---:|---:|---:|
| Naive Bayes | 98,74 % | 99,27 % | 91,28 % | 95,10 % |
| Régression logistique | 98,30 % | 93,90 % | 93,30 % | 93,60 % |

Le modèle retenu est **Naive Bayes**, car son score F1 spam est le plus élevé : 95,10 % contre 93,60 % pour la régression logistique.

>>> Modèle retenu : Naive Bayes
{
  "algorithme": "Naive Bayes",
  "exactitude": 0.9874,
  "precision_spam": 0.9927,
  "rappel_spam": 0.9128,
  "f
  "nb_entrainement": 4459,
  "nb_test": 1115,
  "date_entrainement": "2026-12-01 13:41"
}

P(spam) Message
100.0% WINNER!! You have won a 1000 cash prize. Call 09061701461 now to claim.
  0.0% Hey, are we still meeting at the library at 5pm?
 79.0% URGENT: your account is blocked. Send your PIN to unlock it.
  0.1% Can you buy some bread on your way home please

## Réponses aux questions de cours

### 1. Modèle qui répond toujours « ham »

Dans ce dataset, environ 86,6 % des messages sont normaux (`ham`) et 13,4 % sont des spams. Un modèle qui dirait toujours « ham » aurait donc une exactitude proche de 86,6 %. Cela paraît élevé, mais ce modèle ne détecterait aucun spam.

L'exactitude peut donc être trompeuse lorsque les deux classes ne sont pas bien équilibrées. Pour juger réellement un modèle anti-arnaque, il faut aussi regarder la précision, le rappel et le score F1 pour la classe spam.

### 2. Faux positif ou faux négatif

Pour une application anti-arnaque, le faux négatif est généralement plus dangereux : une arnaque est alors classée comme un message normal et peut atteindre l'utilisateur.

La métrique à surveiller en priorité est donc le rappel spam. Elle indique combien de vrais spams ont été détectés. Il faut aussi surveiller la précision, sinon trop de messages normaux risqueraient d'être bloqués à tort. Le score F1 permet de trouver un bon équilibre entre les deux.

### 3. Fermeture complète de l'application

Quand on ferme complètement SpamGuard puis qu'on rouvre l'application, l'historique est vide. Pour l'instant, les analyses sont gardées seulement en mémoire dans le `MutableLiveData` du repository. Quand Android ferme complètement le processus de l'application, ces données temporaires sont effacées.

Pour garder l'historique après une fermeture, il faudrait enregistrer les analyses sur le téléphone. Comme dans le TP « Carnet de Personnes », on peut utiliser Room avec SQLite. Il faudrait créer une table pour les analyses, un DAO pour les ajouter, les lire et les supprimer, puis connecter ces données au repository. `SharedPreferences` pourrait servir pour très peu d'informations, mais Room est plus adapté à un historique.

## Captures de l'application

### Analyse d'une arnaque en anglais

![Analyse d'une arnaque](captures/spam.jpg)

Nous avons testé un message contenant des mots comme « prize », « reward » et « claim ». L'application l'a classé comme une arnaque avec une confiance de 100 %. Cela correspond au but du modèle, puisque ces termes apparaissent souvent dans les vrais exemples de spams du dataset.

### Analyse d'un message normal

![Analyse d'un message normal](captures/fiable.jpg)

Ce message parle simplement d'un rendez-vous à la bibliothèque. Il a été reconnu comme un message fiable avec une confiance de 100 %. Aucun mot ou motif typique d'arnaque n'a été trouvé.

### Historique des analyses

![Historique des analyses](captures/historique.jpg)

Cette capture montre l'historique des analyses réalisées avec l'application. On retrouve le texte, le verdict, l'heure et le pourcentage de confiance. Pour le moment, cette liste disparaît si l'application est fermée complètement.

### Informations sur le modèle

![Écran À propos du modèle](captures/modele.jpg)

Cet écran présente le modèle choisi, ses résultats sur le jeu de test et les nombres de messages utilisés pour l'entraînement. Le modèle retenu est Naive Bayes, entraîné sur 4 459 messages et testé sur 1 115 messages.

## Test complémentaire : SMS d'arnaque en français

![Test d'une arnaque en français](captures/spam_français.jpg)

Nous avons aussi essayé un SMS d'arnaque écrit en français. Le message annonçait un gain de 500 000 FCFA et a été classé comme une arnaque probable avec une confiance de 99 %. Le résultat est donc satisfaisant pour cet exemple.

Cela ne veut pas dire que tous les SMS français seront toujours bien détectés. Notre modèle a surtout appris sur le SMS Spam Collection, qui contient principalement des SMS en anglais. Il existe donc une limite linguistique. Pour améliorer l'application, il faudrait ajouter des exemples français ou entraîner un modèle sur plusieurs langues. Ce test montre quand même que certains mots comme « félicitations », « gain », « prix » et le montant important peuvent aider le modèle à reconnaître une arnaque.

## Données
Almeida, T. & Hidalgo, J. (2011). SMS Spam Collection [Dataset]. UCI Machine Learning
Repository.
https://doi.org/10.24432/C5CC84 - licence CC BY 4.0

## Auteurs
- Njimongba Fochivé Mama Abdourahim ITT3IR (étudiant A)
- Njoundam Noubissi Tatiana Claidane ITT3RC (étudiant B)
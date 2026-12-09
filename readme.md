# SpamGuard: Détection de SMS frauduleux

TP Application Mobile Sup'Ptic

Détection de SMS spam : un modèle scikit-learn entraîné sur le jeu
UCI SMS Spam Collection, exposé par FastAPI (`/api/analyser`).

## 1. Jeu de données

| Élément | Valeur |
|---|---|
| Fichier | `ml/data/SMSSpamCollection` |
| Messages chargés | 5 574 |
| ham (normaux) | 4 827 - 86,6 % |
| spam | 747 - 13,4 % |


- entraînement : 4 459 messages
- test : 1 115 messages (966 ham, 149 spam)


## 2. Chiffres obtenus sur le jeu de test (1 115 messages)

| Métrique | Naive Bayes | Régression logistique |
|---|---|---|
| Exactitude (accuracy) | **0,987** | 0,983 |
| Précision (spam) | **0,993** | 0,939 |
| Rappel (spam) | 0,913 | **0,933** |
| F1-score (spam) | **0,951** | 0,936 |
| F1 macro | **0,972** | 0,963 |


## 5. Essai sur des messages jamais vus

| P(spam) | Message |
|---|---|
| 100,0 % | WINNER!! You have won a 1000 cash prize. Call 09061701461 now to claim. |
| 79,0 % | URGENT: your account is blocked. Send your PIN to unlock it. |
| 0,1 % | Can you buy some bread on your way home please |
| 0,0 % | Hey, are we still meeting at the library at 5pm? |


## Données 
Almeida, T. & Hidalgo, J. (2011). SMS Spam Collection [Dataset]. UCI Machine Learning 
Repository. 
https://doi.org/10.24432/C5CC84 - licence CC BY 4.0 
 
## Auteurs : Hinmaka Nyeyambe - IR (étudiant A) - Bachirou Oumarou - RC (étudiant B) 




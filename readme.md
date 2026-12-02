# SpamGuard: Détection de SMS frauduleux

TP Application Mobile — Sup'Ptic

Détection de SMS spam : un modèle scikit-learn entraîné sur le jeu
UCI SMS Spam Collection, exposé par FastAPI (`/api/analyser`).

## 1. Jeu de données

| Élément | Valeur |
|---|---|
| Fichier | `ml/data/SMSSpamCollection` |
| Messages chargés | 5 574 |
| ham (normaux) | 4 827 — 86,6 % |
| spam | 747 — 13,4 % |

Découpage **80 / 20 stratifié** (`random_state=42`) :

- entraînement : 4 459 messages
- test : 1 115 messages (966 ham, 149 spam)

## 2. Modèles comparés

Les deux candidats partagent le même pipeline TF-IDF
(`lowercase=True`, `ngram_range=(1, 2)`, `min_df=2`) ; seul le classifieur change :

- **Naive Bayes** multinomial (`alpha=0.1`)
- **Régression logistique** (`max_iter=1000`, `class_weight="balanced"`)

## 3. Chiffres obtenus sur le jeu de test (1 115 messages)

| Métrique | Naive Bayes | Régression logistique |
|---|---|---|
| Exactitude (accuracy) | **0,987** | 0,983 |
| Précision (spam) | **0,993** | 0,939 |
| Rappel (spam) | 0,913 | **0,933** |
| F1-score (spam) | **0,951** | 0,936 |
| F1 macro | **0,972** | 0,963 |

Détail par classe :

| Modèle | Classe | Précision | Rappel | F1 | Support |
|---|---|---|---|---|---|
| Naive Bayes | ham | 0,987 | 0,999 | 0,993 | 966 |
| Naive Bayes | spam | **0,993** | 0,913 | **0,951** | 149 |
| Régression logistique | ham | 0,990 | 0,991 | 0,990 | 966 |
| Régression logistique | spam | 0,939 | **0,933** | 0,936 | 149 |

Matrices de confusion (lignes = réalité, colonnes = prédiction, ordre [ham, spam]) :

| Modèle | Classe réelle | Prédit ham | Prédit spam |
|---|---|---|---|
| Naive Bayes | ham | 965 | 1 |
| Naive Bayes | spam | 13 | 136 |
| Régression logistique | ham | 957 | 9 |
| Régression logistique | spam | 10 | 139 |

Lecture : 14 erreurs pour Naive Bayes (1 ham classé spam, 13 spams manqués)
contre 19 pour la régression logistique (9 faux positifs, 10 spams manqués).
Naive Bayes est plus précis mais rate plus de spams ; la régression logistique
est plus équilibrée sur le rappel.

## 4. Modèle retenu

**Naive Bayes** — meilleur F1 sur la classe spam (0,951 contre 0,936).
Il est sauvegardé dans `ml/modele/spam_model.joblib`, les métriques dans
`ml/modele/metrics.json` :

```json
{
  "algorithme": "Naive Bayes",
  "exactitude": 0.9874,
  "precision_spam": 0.9927,
  "rappel_spam": 0.9128,
  "f1_spam": 0.951,
  "nb_entrainement": 4459,
  "nb_test": 1115,
  "date_entrainement": "2026-12-02 13:49"
}
```

## 5. Essai sur des messages jamais vus

| P(spam) | Message |
|---|---|
| 100,0 % | WINNER!! You have won a 1000 cash prize. Call 09061701461 now to claim. |
| 79,0 % | URGENT: your account is blocked. Send your PIN to unlock it. |
| 0,1 % | Can you buy some bread on your way home please |
| 0,0 % | Hey, are we still meeting at the library at 5pm? |

## 6. Lancer et tester l'API

```powershell
.\.venv\Scripts\python.exe -m uvicorn api.main:app --reload
```

Documentation interactive : http://localhost:8000/docs

Routes disponibles :

| Route | Méthode | Rôle |
|---|---|---|
| `/api/sante` | GET | Vérifier que l'API répond |
| `/api/modele` | GET | Métriques du modèle retenu |
| `/api/analyser` | POST | Analyser un texte |

Le corps envoyé à `/api/analyser` doit être du **JSON valide**, avec le texte
sur une seule ligne :

```json
{"texte": "Congratulations! You won a free iPhone. Click here to claim"}
```

Un retour à la ligne brut dans la chaîne rend le JSON invalide (erreur 422) :

```json
{"texte": "Congratulations! You
won a free iPhone"}
```

Pour un vrai saut de ligne dans le message, l'échapper : `{"texte": "ligne 1\nligne 2"}`.

Réponse attendue :

```json
{"spam": true, "label": "spam", "probabilite_spam": 0.9906}
```

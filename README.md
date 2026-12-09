# SpamGuard

Détection de SMS frauduleux : modèle scikit-learn + API FastAPI + app Android (TP Sup'Ptic, Licence 3).

## 1. Entraîner le modèle

```bash
python -m venv .venv && source .venv/bin/activate  # Windows : .venv\Scripts\activate
pip install -r requirements.txt
python ml/train.py
```

## 2. Lancer l'API

```bash
cd api
uvicorn main:app --reload --host 0.0.0.0 --port 8000
# Documentation Swagger : http://localhost:8000/docs
```

## 3. Lancer l'app

Ouvrir `android/` dans Android Studio, démarrer un émulateur, Run.

## Résultats obtenus (jeu de test)

| Modèle | Exactitude | Précision spam | Rappel spam | F1 spam |
|---|---|---|---|---|
| Naive Bayes *(retenu)* | 0.987 | 0.993 | 0.913 | 0.951 |
| Régression logistique | 0.983 | 0.939 | 0.933 | 0.936 |

## Captures

| Analyse (arnaque) | Analyse (fiable) | Historique | Modèle |
|---|---|---|---|
| ![](captures/spam.png) | ![](captures/fiable.png) | ![](captures/historique.png) | ![](captures/modele.png) |

## Données

Almeida, T. & Hidalgo, J. (2011). *SMS Spam Collection* [Dataset]. UCI Machine Learning Repository.  
https://doi.org/10.24432/C5CC84 — licence CC BY 4.0.

## Auteurs

- Nguegni (Étudiant A)
- Tangatai Veronique (Étudiant B)

## Partie Finale — Questions de compréhension (Tangatai Veronique)

1. **Pour passer de l'API locale à l'API hébergée, une seule ligne Java a changé. Pourquoi le reste du code (modèles, ViewModel, écrans) n'a-t-il pas eu besoin d'être modifié ?**  
   Grâce à la séparation des couches (**MVVM** + **Repository** + **Retrofit**) : l'URL du serveur est centralisée dans `RetrofitClient`, tandis que les routes (`/api/analyser`, `/api/modele`, `/api/sante`) et les contrats JSON restent identiques. Les modèles Gson, le Repository, le ViewModel et les Activity n'ont donc aucune dépendance directe à l'adresse du serveur.

2. **Pourquoi l'adresse `10.0.2.2` fonctionnait-elle dans l'émulateur, mais pas sur un vrai téléphone ?**  
   `10.0.2.2` est un alias réseau propre à l'émulateur Android qui redirige vers le `localhost` (`127.0.0.1`) de la machine hôte. Un vrai téléphone en Wi-Fi ou en 4G ne possède pas cette passerelle virtuelle et ne peut donc pas atteindre le PC via cette adresse.

3. **Quelle est la différence entre un appel qui arrive dans `onFailure` et une réponse 404 ou 422 qui arrive dans `onResponse` ?**  
   `onFailure` est appelé quand la communication échoue avant d'obtenir une réponse HTTP (pas d'Internet, erreur DNS, timeout, HTTP en clair bloqué). `onResponse` est appelé dès que le serveur répond en HTTP, y compris pour un code d'erreur client `404` ou `422` (`response.isSuccessful()` vaut alors `false`).

4. **Pourquoi n'avez-vous plus besoin du fichier `network_security_config.xml` ?**  
   Le serveur hébergé utilise **HTTPS** (`https://spamguard.sikapal.org/`), qui est chiffré et autorisé par défaut sur Android. Le fichier `network_security_config.xml` ne servait qu'à autoriser exceptionnellement le **HTTP en clair** (`cleartextTrafficPermitted="true"`) vers `10.0.2.2` en local.

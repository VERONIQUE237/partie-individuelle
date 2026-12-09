# Réponses aux questions de cours — SpamGuard

## Étape 1 — Évaluation du modèle ML

### 1. Exactitude d'un modèle naïf qui répond toujours `ham` et limite de l'exactitude seule
- Sur les 5 574 messages du dataset (`SMSSpamCollection`), **86,6 %** sont des messages légitimes (`ham`) et **13,4 %** sont des spams (`spam`) — dans le jeu de test (1 115 messages), cela correspond à 966 `ham` et 149 `spam` (soit `966 / 1115 = 86,6 %`).
- Un « modèle » trivial qui répondrait toujours `ham` obtiendrait donc une exactitude d'environ **86,6 %**, sans jamais détecter une seule arnaque (`rappel_spam = 0 %`).
- **Pourquoi l'exactitude est trompeuse** : lorsque les classes sont déséquilibrées, l'exactitude est dominée par la classe majoritaire (`ham`) et masque complètement l'incapacité du modèle à détecter la classe minoritaire (`spam`), qui est pourtant l'objectif principal de l'application.

### 2. Faux positif vs Faux négatif pour un filtre anti-arnaque & métrique prioritaire
- **Faux positif (FP)** : un message légitime (`ham`) est classé comme `spam` (l'utilisateur reçoit une alerte inutile ou risque d'ignorer un vrai SMS important ; Naive Bayes : 1 FP, Régression logistique : 9 FP).
- **Faux négatif (FN)** : une vraie arnaque (`spam`) est classée comme `ham` (le message passe le filtre sans avertissement et l'utilisateur risque de se faire escroquer ; Naive Bayes : 13 FN, Régression logistique : 10 FN).
- Dans un contexte de sécurité anti-arnaque, le **faux négatif** est généralement l'erreur la plus grave car elle expose directement l'utilisateur à une fraude financière ou au vol d'informations (ex. code PIN / Mobile Money).
- **Métrique à surveiller en priorité** : le **rappel sur la classe `spam`** (*recall*), car il mesure la proportion de vrais spams effectivement attrapés (`VP / (VP + FN)`), tout en gardant un œil sur la **précision `spam`** via le **score F1** pour éviter de bloquer trop de messages légitimes. *(Note : ici, Naive Bayes obtient un meilleur F1 de 0,951 grâce à une précision de 0,993, tandis que la Régression logistique obtient un meilleur rappel de 0,933 contre 0,913.)*

---

## Étape 4 — Test d'un SMS d'arnaque en français
- **Constat** : le modèle (`Naive Bayes` entraîné sur `SMSSpamCollection`, un dataset 100 % en anglais) **détecte mal les arnaques rédigées uniquement en français**.
- **Tests observés sur le modèle déployé** :
  - Un SMS d'arnaque purement en français comme *« Vous avez reçu un transfert par erreur sur votre compte, merci de renvoyer la somme au 690123456. »* obtient seulement **9,5 %** de probabilité de spam (`label: "ham"`, **faux négatif**), et *« Bravo ! Votre numéro a été tiré au sort pour recevoir un colis gratuit, cliquez sur ce lien pour confirmer votre adresse. »* obtient **40,8 %** (`label: "ham"`, **faux négatif**).
  - En revanche, un SMS en français qui emprunte des mots anglais présents dans le dataset (*« URGENT »*, *« Mobile »*, *« PIN »*), comme *« URGENT : Votre compte Mobile Money est bloqué. Envoyez votre code PIN au 690000000 pour le débloquer. »*, est classé `spam` (**94,1 %**) uniquement grâce à ces quelques mots communs.
- **Explication et piste d'amélioration** : le vectoriseur `TfidfVectorizer` apprend un vocabulaire issu uniquement de SMS anglais ; les mots français absents du vocabulaire d'entraînement sont ignorés lors de la prédiction. Pour rendre l'application fiable en français, il faudrait constituer ou traduire un jeu d'entraînement bilingue (français + anglais) incluant des arnaques locales (Mobile Money, faux gains, colis).

---

## Étape 5 — Persistance de l'historique
- **Ce que devient l'historique après fermeture complète de l'application** : lorsque l'application est fermée complètement (processus arrêté) puis rouverte, l'historique est **entièrement effacé** (l'écran affiche « Aucune analyse »).
- **Pourquoi** : dans `AnalyseRepository`, l'historique est stocké uniquement en **mémoire vive (RAM)** dans un `MutableLiveData<List<Analyse>>` initialisé avec `new ArrayList<>()`. Dès que le processus Android est détruit, le singleton `AnalyseRepository` et sa liste en mémoire disparaissent.
- **Comment le conserver** : il faut utiliser une **persistance locale** sur le stockage du téléphone, par exemple une base de données locale **SQLite avec Room** (comme dans le TP « Carnet de Personnes », avec une `@Entity` `AnalyseEntity`, un `@Dao` et une `RoomDatabase`) ou un stockage local sérialisé (ex. fichier JSON / `SharedPreferences` / DataStore), afin de recharger les analyses au démarrage de l'application.

---

## Partie Finale — Partie A : Explorer l'API hébergée (`https://spamguard.sikapal.org`)

| Méthode | URL | Corps envoyé (JSON) | Code HTTP reçu | Réponse (JSON) |
|---|---|---|---|---|
| `GET` | `/api/sante` | *(aucun)* | `200` | `{"statut":"ok"}` |
| `GET` | `/api/modele` | *(aucun)* | `200` | `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"}` |
| `POST` | `/api/analyser` | `{"texte":"WINNER!! As a valued network customer you have been selected to receive a 900 prize reward! To claim call 09061701461. Claim code KL341."}` | `200` | `{"spam":true,"label":"spam","probabilite_spam":1.0}` |
| `POST` | `/api/analyser` *(texte vide)* | `{"texte":" "}` | `422` | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |

- **Interface Java qui décrit les appels Retrofit** : `ApiService` (`network/ApiService.java`)
- **Classe Java qui correspond à la réponse de `/api/analyser`** : `ReponseAnalyse` (`model/ReponseAnalyse.java`)
- **Indice Partie B (oubli du `/` à la fin de `BASE_URL`)** : Retrofit lève une `IllegalArgumentException: baseUrl must end in /: https://spamguard.sikapal.org` dès la construction du client.

---

## Partie Finale — Partie D : Comprendre les erreurs réseau

| # | Situation provoquée | Méthode appelée (`onResponse` ou `onFailure`) | Message ou exception obtenue | Explication en une phrase |
|---|---|---|---|---|
| 1 | Téléphone en mode avion | `onFailure` | `UnknownHostException : Unable to resolve host "spamguard.sikapal.org": No address associated with hostname` | Sans réseau actif, le téléphone ne peut pas résoudre le nom de domaine ni joindre le serveur. |
| 2 | Faute de frappe dans le nom de domaine | `onFailure` | `UnknownHostException : Unable to resolve host "...": No address associated with hostname` | Le nom de domaine erroné n'existe pas dans le DNS et aucune adresse IP ne peut être trouvée. |
| 3 | URL en `http://` au lieu de `https://` | `onFailure` | `UnknownServiceException : CLEARTEXT communication to spamguard.sikapal.org not permitted by network security policy` | Android bloque le trafic HTTP non chiffré depuis Android 9 (API 28) dès lors que `network_security_config.xml` est supprimé. |
| 4 | Chemin erroné dans `ApiService` (`api/sant`) | `onResponse` | `Erreur 404` *(HTTP `404 Not Found`)* | Le serveur est bien joignable et répond en HTTP, mais la route `/api/sant` n'existe pas dans FastAPI. |
| 5 | Analyse d'un texte composé uniquement d'espaces sans vérification côté app | `onResponse` | `Le texte doit contenir entre 1 et 1000 caractères.` *(HTTP `422`)* | La requête atteint bien le serveur, qui applique la contrainte `StringConstraints(strip_whitespace=True, min_length=1)` et rejette le texte vide. |

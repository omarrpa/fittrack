# FitTrack — Suivi entraînements & nutrition

Créé par : Omar Pérez — généré le 2026-07-12 15:31 UTC — v1.1 le 2026-12-01 22:45 UTC (synchronisation Obsidian)

Application web progressive (PWA) 100 % hors-ligne : une fois installée sur le téléphone, elle fonctionne sans réseau (salle de sport, extérieur). Aucune donnée n'est envoyée : tout est stocké localement sur le téléphone (`localStorage`).

## Fonctionnalités

- **Séance** : séances types (Push/Pull/Legs...) composées d'exercices ; chaque exercice a des séries (poids × répétitions). ~30 exercices par défaut classés par partie du corps + création d'exercices personnalisés. À chaque série validée, un **timer de repos** se lance (défaut 2 min, paramétrable dans Réglages) avec bip + vibration. Pré-remplissage automatique avec les charges de la dernière séance.
- **Progrès** : par exercice, courbes **volume** (Σ poids × reps) et **poids max** dans le temps, double axe, légende cliquable (masquer/afficher), filtres de période 1M/3M/6M/1A/Tout, records.
- **Poids** : suivi du poids de corps avec courbe.
- **Nutrition** : bibliothèque d'aliments par défaut (œuf, thon, sardines, pâtes, couscous, avoine, lait, bœuf, poulet, riz, saumon, etc. — valeurs pour 100 g, table triable), **plats types** composés de portions d'aliments avec calcul automatique kcal/protéines/glucides/lipides, **journal quotidien** avec barres de progression vs objectif, **calculateur calorique** (Mifflin-St Jeor : sexe, âge, taille, poids, activité) avec déficit pour perte de poids.
- **Obsidian (v1.1)** : chaque séance terminée, pesée ou ajout au journal met à jour la note quotidienne `Diario/AAAA-MM-JJ.md` du vault via l'API GitHub (frontmatter `entreno`, `volumen`, `series`, `peso`, `kcal` + section `## Entreno` entre marqueurs). File d'attente hors-ligne, renvoi au retour du réseau. Même format que `fittrack_a_obsidian.py` (Termux), donc pas de conflit git.
- **Réglages** : durée du timer, son, vibration, export/import JSON (sauvegarde), réinitialisation.

## Installation sur Android

### APK (recommandé, v1.2)
Télécharger le dernier `fittrack-*.apk` dans **Releases** du dépôt `omarrpa/fittrack` et l'installer. L'APK contient la même app web (dossier racine, copié dans `android/app/src/main/assets/www` à la compilation) ; un push sur `main` recompile et publie automatiquement. Les données d'une installation précédente se transfèrent par Exporter / Importer (JSON).

### Site web (PWA)
https://omarrpa.github.io/fittrack/

L'installation PWA nécessite une URL HTTPS (limite navigateur, pas de l'app). Deux options gratuites, 3 minutes :

### Option A — Netlify Drop (le plus simple)
1. Sur PC, aller sur https://app.netlify.com/drop
2. Glisser-déposer le **dossier** `fittrack` (contenu du zip décompressé).
3. Netlify donne une URL `https://xxxx.netlify.app`.
4. Sur le téléphone, ouvrir cette URL dans **Chrome** → menu ⋮ → **« Installer l'application »** (ou « Ajouter à l'écran d'accueil »).
5. L'icône apparaît comme une app native. Après le premier chargement, elle fonctionne **entièrement hors-ligne** (service worker).

### Option B — GitHub Pages
1. Créer un dépôt, pousser les 5 fichiers (`index.html`, `manifest.json`, `sw.js`, `icon-192.png`, `icon-512.png`).
2. Settings → Pages → Deploy from branch → `main` / root.
3. Ouvrir l'URL `https://<user>.github.io/<repo>/` sur le téléphone et installer comme ci-dessus.

### Test rapide sans hébergement
Ouvrir `index.html` directement dans Chrome (PC ou téléphone) : tout fonctionne (données conservées), seule l'installation en icône + le cache hors-ligne nécessitent le HTTPS.

## Sauvegarde des données

Les données vivent dans le navigateur du téléphone. Réglages → **Exporter les données (JSON)** régulièrement ; réimportable sur un autre appareil.

## Modèle de données (localStorage `fittrack_v1`)

```mermaid
erDiagram
    EXERCISE ||--o{ TEMPLATE_ITEM : compose
    TEMPLATE ||--o{ TEMPLATE_ITEM : contient
    SESSION ||--o{ ENTRY : contient
    EXERCISE ||--o{ ENTRY : reference
    ENTRY ||--o{ SET : "series (poids, reps, done)"
    FOOD ||--o{ MEAL_ITEM : "portion (g)"
    MEAL ||--o{ MEAL_ITEM : contient
    JOURNAL_DAY ||--o{ JOURNAL_ITEM : contient
    JOURNAL_ITEM }o--|| FOOD : "kind=food (qty g)"
    JOURNAL_ITEM }o--|| MEAL : "kind=meal (qty portions)"
    WEIGHT_LOG }|..|| SETTINGS : "objectif kcal/prot"
```

Volume par séance et par exercice : $V = \sum_{s \in \text{séries validées}} p_s \times n_s$ ; objectif calorique : $MB = 10m + 6{,}25t - 5a + s$ (Mifflin-St Jeor, $s = +5$ homme / $-161$ femme), $DEJ = MB \times k_{activité}$, cible $= DEJ - 500$ kcal (perte modérée, ~0,5 kg/sem).

## Fichiers

| Fichier | Rôle |
|---|---|
| `index.html` | Application complète (HTML + CSS + JS, autonome). Bloc couleurs paramétrable en tête du CSS (`:root`). |
| `manifest.json` | Manifeste PWA (nom, icônes, mode standalone) |
| `sw.js` | Service worker : cache hors-ligne |
| `icon-192.png` / `icon-512.png` | Icônes d'application |

## Synchronisation Obsidian (v1.1)

```mermaid
flowchart LR
    A[Séance terminée / pesée / journal] --> Q[File d'attente locale]
    Q -->|en ligne| G[API GitHub contents]
    G --> N["Diario/AAAA-MM-JJ.md<br/>frontmatter + ## Entreno"]
    N -->|git pull Termux / Obsidian Git PC| O[Obsidian]
```

1. GitHub > Settings > Developer settings > Fine-grained tokens : dépôt `omisbrain-vault`, permission **Contents : Read and write**.
2. FitTrack > Réglages > Obsidian : coller le token, **Tester**, puis **Renvoyer tout l'historique** une fois.
3. Le token est stocké à part (`localStorage fittrack_obsidian`) et n'apparaît pas dans l'export JSON.

Le service worker passe en `fittrack-v2` et ignore les requêtes vers d'autres domaines (API GitHub jamais mise en cache).

## Séances types : objectifs et fichiers (v1.3)

Chaque exercice d'une séance type peut porter `reps` (fourchette), `rest` (repos en s, remplace le réglage global) et `note` ; ils s'affichent pendant la séance (« Objectif : 4 × 6-8 · repos 2:30 »). Séance d'entraînement > **Importer des séances types** accepte :

```json
{"format":"fittrack-templates","version":1,"templates":[
  {"name":"A1 · Haut force","exercises":[
    {"name":"Développé couché","part":"Pectoraux","sets":4,"reps":"6-8","rest":150,"note":"RIR 1-2"}]}]}
```

Les exercices sont reconnus par leur nom (accents et majuscules ignorés) ; un exercice inconnu est ajouté à la bibliothèque avec `part`. Une séance type du même nom est remplacée. Une sauvegarde complète est aussi acceptée (seules ses séances types sont importées). Programme fourni : `programas/upper-lower-AB.json`.

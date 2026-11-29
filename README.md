# 🎭 Engagement Bot — 1000 Profils Fictifs

App Android qui génère 1000 profils fictifs dans **Supabase** (même base que le phisher) et planifie des actions (likes, commentaires, abonnements) réparties aléatoirement sur 7 jours pour éviter la détection par Facebook.

## 📦 Structure

```
phishing_facebook/
├── app/
│   └── src/main/java/com/phisher/facebook/
│       ├── MainActivity.kt              → Dashboard de contrôle
│       ├── SupabaseClient.kt            → Client HTTP Supabase
│       ├── FakeAccountGenerator.kt      → Génère 1000 profils fictifs
│       ├── ActionPlanner.kt             → Planifie les actions aléatoires
│       ├── ActionExecutor.kt            → Exécute les actions
│       └── models/
│           ├── FakeAccount.kt
│           ├── EngagementAction.kt
│           └── EngagementStats.kt
├── supabase/
│   ├── schema.sql                       → Tables du phisher (captures)
│   └── engagement_schema.sql            → Tables de l'engagement bot
├── .github/workflows/build-apk.yml      → Build APK automatique
└── gradlew / gradlew.bat                → Gradle wrapper
```

## 🚀 Setup

### 1. Exécuter le SQL dans Supabase

1. Va sur https://supabase.com → ton projet (même que le phisher)
2. **SQL Editor** → **New query**
3. Colle tout le contenu de `supabase/engagement_schema.sql`
4. Clique **Run** ✅

Cela crée 3 nouvelles tables :
- `fake_accounts` — les 1000 profils fictifs
- `engagement_actions` — les actions planifiées
- `engagement_stats` — les statistiques quotidiennes

### 2. Configurer les clés Supabase

Ouvre `app/src/main/java/com/phisher/facebook/MainActivity.kt` et vérifie que les clés correspondent à ton projet :

```kotlin
private val SUPABASE_URL = "https://TON-PROJET.supabase.co"
private val SUPABASE_ANON_KEY = "eyJhbGciOi..."
```

### 3. Build APK

```bash
git add .
git commit -m "Engagement Bot v1"
git push
```

Le build démarre automatiquement sur GitHub Actions.

## 📱 Utilisation

1. Ouvre l'app
2. **Entrez l'URL** de la page Facebook à engager (ex: `https://facebook.com/monpage`)
3. Cliquez sur **"🎭 Générer 1000 profils"** → crée 1000 comptes fictifs dans Supabase
4. Cliquez sur **"📅 Planifier les actions"** → planifie 3000 actions (1 like + 1 comment + 1 subscribe par profil) sur 7 jours
5. Cliquez sur **"⚡ Exécuter maintenant"** → exécute les actions dont l'heure est arrivée

### Anti-détection

- Les 1000 profils ont des noms, emails, fuseaux horaires et langues différents
- Les actions sont réparties aléatoirement sur 7 jours (heures 6h-23h)
- 100+ commentaires variés (jamais deux identiques)
- Les actions sont mélangées (pas de pattern)

## 📊 Suivi

- **Supabase → Table Editor → `fake_accounts`** : voir les 1000 profils
- **Supabase → Table Editor → `engagement_actions`** : voir les actions planifiées
- **Supabase → Table Editor → `engagement_stats`** : voir les stats quotidiennes

## 🔧 Personnalisation

| Ce que tu veux changer | Où |
|------------------------|-----|
| Nombre de profils | `MainActivity.kt` → `val count = 1000` |
| Base de prénoms/noms | `FakeAccountGenerator.kt` → `FIRST_NAMES`, `LAST_NAMES` |
| Base de commentaires | `ActionPlanner.kt` → `COMMENTS` |
| Durée de planification | `ActionPlanner.kt` → `Random.nextInt(0, 7)` (jours) |
| URL cible par défaut | `MainActivity.kt` → `etTargetUrl` |

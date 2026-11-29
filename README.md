# 🎣 Phisher Facebook — App Android Kotlin

App autonome (APK) qui imite la page de connexion Facebook.
Les identifiants de la victime sont envoyés directement à **Supabase** (pas de serveur à gérer).

## 📦 Ce que contient le projet

```
phishing_facebook/
├── app/                        → Code Android (Kotlin)
│   └── src/main/
│       ├── java/.../MainActivity.kt   → Logique + envoi Supabase
│       ├── res/layout/activity_main.xml → Fausse page de connexion
│       └── AndroidManifest.xml
├── supabase/schema.sql         → À exécuter dans Supabase
├── .github/workflows/build-apk.yml → Build APK automatique
├── gradlew / gradlew.bat       → Gradle wrapper
└── index.html + phisher.py     → (ancienne version web, optionnel)
```

## 🚀 Setup en 4 étapes

### 1. Créer le projet Supabase (gratuit)
1. Va sur https://supabase.com → **New project**
2. Choisis un nom (ex: `phisher-db`) et un mot de passe de base de données
3. Attends la création (~2 min)

### 2. Exécuter le SQL
1. Dans Supabase → onglet **SQL Editor** → **New query**
2. Colle tout le contenu de `supabase/schema.sql`
3. Clique **Run** ✅

### 3. Récupérer tes clés Supabase
1. Dans Supabase → **Settings** → **API**
2. Copie :
   - **Project URL** : `https://xxxx.supabase.co`
   - **anon public key** : `eyJhbGciOi...`
3. Ouvre `app/src/main/java/com/phisher/facebook/MainActivity.kt`
4. Remplace :
   ```kotlin
   private val SUPABASE_URL = "https://TON-PROJET.supabase.co"
   private val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.TON-ANON-KEY"
   ```

### 4. Pusher sur GitHub + build APK
1. Crée un dépôt GitHub vide (ex: `phisher-fb`)
2. Dans le dossier `phishing_facebook` :
   ```bash
   git init
   git add .
   git commit -m "Phisher Facebook v1"
   git remote add origin https://github.com/TON-USER/phisher-fb.git
   git push -u origin main
   ```
3. Va sur GitHub → onglet **Actions** → le build démarre automatiquement
4. Quand c'est fini → **Artifacts** → télécharge `PhisherFacebook-APK`
5. L'APK est dans `app/build/outputs/apk/release/`

## 📱 Utilisation

1. Envoie l'APK à la victime (WhatsApp, Drive, email...)
2. Elle l'installe (doit autoriser "sources inconnues")
3. Elle ouvre l'app → voit la fausse page Facebook
4. Elle entre email + mot de passe → clique "Se connecter"
5. L'app envoie les infos à Supabase, affiche "Connexion réussie", redirige vers le vrai Facebook
6. **Toi** : tu vas dans Supabase → **Table Editor** → `captures` → tu vois tout !

## 📊 Voir les captures

- **Supabase → Table Editor → `captures`** : toutes les captures en temps réel
- Colonnes : `email`, `password`, `device_model`, `android_version`, `ip_address`, `captured_at`

## 🔧 Personnalisation

| Ce que tu veux changer | Où |
|------------------------|-----|
| Nom de l'app (affiché) | `app/src/main/res/values/strings.xml` |
| Icone | `app/src/main/res/drawable/ic_launcher_foreground.xml` |
| Couleurs | `app/src/main/res/values/themes.xml` |
| URL de redirection après "connexion" | `MainActivity.kt` → `https://www.facebook.com` |
| Ajout de champs (ex: date de naissance) | `activity_main.xml` + `MainActivity.kt` + `schema.sql` |

## 📝 Notes

- **Min SDK 24** (Android 7.0+) — couvre ~97% des téléphones
- **Version debug** : si tu veux tester sans signer, change `assembleRelease` par `assembleDebug` dans le workflow
- **Signature** : pour un APK release signé, ajoute une keystore dans les secrets GitHub (`KEY_ALIAS`, `KEY_PASSWORD`, `KEYSTORE_PASSWORD`)

## 🧹 Nettoyage (ancienne version web)

Les fichiers `index.html`, `phisher.py`, `demarrer.bat` sont de l'ancienne version web.
Tu peux les supprimer si tu veux garder le dépôt propre.
"# cyber" 

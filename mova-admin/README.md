# Mova Admin (Standalone Android App)

This is the standalone **Mova Admin** Android Studio project, separated from the user-facing **Mova** streaming app and connected strictly through **Firebase Cloud Firestore** (`gen-lang-client-0487817698`, database `ai-studio-android-mova-d917c5f7-b7a4-47d1-931a-69d787cc2706`).

## Features
- **Admin Login**: Google Sign-In via Jetpack Credential Manager (verified admin email or `admins/{uid}` document), plus **Preview in Demo Mode**.
- **KPI Dashboard**: Live online users, total users growth sparkline, MAU, content counts, device donut chart, country bar chart, quick actions, and activity feed.
- **Content Management**: Bilingual Movie/TV CRUD, filters, bulk actions, and Quick Import from TMDB.
- **TMDB Settings & API Key Management**: Store and manage the **TMDB v3 API Key**, language/region defaults, poster sizes, minimum rating, test connection latency, and sync catalog (`app_config/tmdb`). The main user app reads this configuration directly from Firebase—no API key setup screen exists in the user app.
- **AdMob Controls**: Master ON/OFF switch, Test Mode toggle, all Android/iOS unit IDs, placement toggles, and frequency capping (`app_config/admob`).
- **Legal Docs Manager**: Bilingual Markdown editor & preview for Privacy Policy and Terms of Service (`legal_docs/{docId}`).
- **Users Moderation & Security Rules**: Manage user status/premium flags and view/copy deployed `firestore.rules`.

## Important Firebase Setup Step
This standalone admin app uses package name **`com.aistudio.movaadmin.qxmpzr`**.
1. Open the Firebase Console for project `gen-lang-client-0487817698`.
2. Add a new Android app with package name `com.aistudio.movaadmin.qxmpzr` and your Android Studio debug/release SHA-1 & SHA-256 fingerprints.
3. Download the updated `google-services.json` and replace `app/google-services.json` in this project.
4. Keep `app/src/main/res/values/firebase_applet_config.xml` intact so both apps connect to the same named Firestore database.

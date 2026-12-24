package com.example.data.firebase

data class CountryStat(
    val countryName: String,
    val countryNameAr: String,
    val countryCode: String,
    val flag: String,
    val userCount: Int
)

object AdminDemoData {
    val demoUsers: List<AdminUserRecord> = listOf(
        AdminUserRecord("u1", "u1", "Omar Al-Qahtani", "omar.q@mova.stream", "Saudi Arabia", "SA", "android_phone", "1.2.4", true, "active"),
        AdminUserRecord("u2", "u2", "Sara Mansour", "sara.m@mova.stream", "Egypt", "EG", "android_phone", "1.2.4", false, "active"),
        AdminUserRecord("u3", "u3", "Liam O'Connor", "liam.oc@mova.stream", "United States", "US", "ios", "1.2.3", true, "active"),
        AdminUserRecord("u4", "u4", "Noor Al-Ali", "noor.ali@mova.stream", "UAE", "AE", "android_tablet", "1.2.4", true, "active"),
        AdminUserRecord("u5", "u5", "Kenji Tanaka", "kenji.t@mova.stream", "Japan", "JP", "web", "1.2.2", false, "active"),
        AdminUserRecord("u6", "u6", "Youssef Karim", "youssef.k@mova.stream", "Iraq", "IQ", "android_phone", "1.2.4", false, "active"),
        AdminUserRecord("u7", "u7", "Elena Vance", "elena.v@mova.stream", "United Kingdom", "GB", "ios", "1.2.4", true, "active"),
        AdminUserRecord("u8", "u8", "Tariq Hassan", "tariq.h@mova.stream", "Jordan", "JO", "android_phone", "1.2.1", false, "banned")
    )

    val demoCountryStats: List<CountryStat> = listOf(
        CountryStat("Saudi Arabia", "السعودية", "SA", "🇸🇦", 4820),
        CountryStat("Iraq", "العراق", "IQ", "🇮🇶", 3490),
        CountryStat("Egypt", "مصر", "EG", "🇪🇬", 2910),
        CountryStat("United States", "أمريكا", "US", "🇺🇸", 2180),
        CountryStat("UAE", "الإمارات", "AE", "🇦🇪", 1740),
        CountryStat("United Kingdom", "بريطانيا", "GB", "🇬🇧", 980),
        CountryStat("Jordan", "الأردن", "JO", "🇯🇴", 650)
    )

    val demoContents: List<AdminContentRecord> = listOf(
        AdminContentRecord(
            id = "movie_9001",
            tmdbId = 9001,
            type = "movie",
            title = "Crimson Protocol",
            titleAr = "بروتوكول القرمزي",
            overview = "A rogue intelligence operative uncovers a buried signal inside the city's neural grid.",
            overviewAr = "يكتشف عميل استخبارات منشق إشارة سرية مخفية داخل شبكة المدينة.",
            releaseYear = 2026,
            rating = 9.4,
            genres = listOf("Sci-Fi", "Thriller", "Action"),
            country = "US",
            trailerUrl = "https://www.youtube.com/watch?v=d9MyW72ELq0",
            isFeatured = true,
            status = "published",
            seasonCount = 0
        ),
        AdminContentRecord(
            id = "tv_9003",
            tmdbId = 9003,
            type = "tv",
            title = "Blood Moon Ronin",
            titleAr = "ظلال الساموراي: قمر الدم",
            overview = "An exiled ronin defends ancient Kyoto beneath a crimson blood moon.",
            overviewAr = "ينهض رونين منفي لحماية كيوتو القديمة تحت القمر القرمزي.",
            releaseYear = 2026,
            rating = 9.6,
            genres = listOf("Animation", "Action", "Fantasy"),
            country = "JP",
            trailerUrl = "https://www.youtube.com/watch?v=Way9Dexny3w",
            isFeatured = true,
            status = "published",
            seasonCount = 2
        ),
        AdminContentRecord(
            id = "movie_9002",
            tmdbId = 9002,
            type = "movie",
            title = "Dunes of Eclipse",
            titleAr = "رمال الكسوف",
            overview = "A lone wanderer crosses an obsidian desert toward a monolithic spire.",
            overviewAr = "رحّال وحيد يعبر صحراء قاحلة تحت كسوف شمسي قرمزي.",
            releaseYear = 2026,
            rating = 9.1,
            genres = listOf("Adventure", "Sci-Fi"),
            country = "US",
            isFeatured = false,
            status = "published",
            seasonCount = 0
        ),
        AdminContentRecord(
            id = "tv_9008",
            tmdbId = 9008,
            type = "tv",
            title = "Seoul Signal",
            titleAr = "إشارة سيئول",
            overview = "A midnight anchor intercepts a broadcast predicting crimes before they unfold.",
            overviewAr = "مذيعة أخبار تكتشف بثاً يتنبأ بالجرائم قبل وقوعها في سيئول.",
            releaseYear = 2026,
            rating = 9.2,
            genres = listOf("Thriller", "Crime", "Drama"),
            country = "KR",
            isFeatured = false,
            status = "draft",
            seasonCount = 1
        )
    )

    val demoLogs: List<ActivityLogRecord> = listOf(
        ActivityLogRecord("l1", "Published Movie", "content", "hashim.neama.996zx@gmail.com", "Crimson Protocol (4K Featured)"),
        ActivityLogRecord("l2", "Updated AdMob", "admob", "hashim.neama.996zx@gmail.com", "Enabled Home Banner placement"),
        ActivityLogRecord("l3", "TMDB Sync", "tmdb", "System", "Synced 120 trending titles (ar-SA / en-US)"),
        ActivityLogRecord("l4", "Legal Updated", "legal", "hashim.neama.996zx@gmail.com", "Privacy Policy updated to v1.2")
    )

    val defaultPrivacyPolicy = LegalDocRecord(
        id = "privacy_policy",
        titleEn = "Privacy Policy",
        titleAr = "سياسة الخصوصية",
        contentEn = "# Mova Privacy Policy\n\nWe respect your privacy and protect your account data using encrypted Firebase Cloud Firestore.\n\n## Data We Collect\n- Basic profile info via Google Sign-In\n- Saved lists, ratings, and preferences\n- Anonymous ad personalization tokens (when ads are enabled)",
        contentAr = "# سياسة الخصوصية لموفا\n\nنحترم خصوصيتك ونحمي بيانات حسابك عبر قواعد Firebase Cloud Firestore المشفّرة.\n\n## البيانات التي نجمعها\n- معلومات الحساب الأساسية عبر تسجيل الدخول بحساب Google\n- قائمتك المحفوظة وتقييماتك وتفضيلاتك\n- معرّفات الإعلانات عند تفعيلها للمستخدمين غير المشتركين",
        version = "v1.2",
        isPublished = true,
        updatedBy = "hashim.neama.996zx@gmail.com"
    )

    val defaultTerms = LegalDocRecord(
        id = "terms_of_service",
        titleEn = "Terms of Service",
        titleAr = "شروط الاستخدام",
        contentEn = "# Terms of Service\n\nBy using Mova, you agree to stream responsibly and respect copyright notices.\n\n## Subscriptions\nPremium memberships remove all AdMob banners and unlock 4K offline downloads.",
        contentAr = "# شروط الاستخدام\n\nباستخدامك لتطبيق موفا فإنك توافق على احترام حقوق الملكية الفكرية وشروط البث.\n\n## الاشتراكات\nتزيل عضوية بريميوم جميع إعلانات AdMob وتفتح التنزيلات بجودة 4K.",
        version = "v1.0",
        isPublished = true,
        updatedBy = "hashim.neama.996zx@gmail.com"
    )

    val firestoreRulesText: String = """
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} { allow read, write: if false; }
    function isSignedIn() { return request.auth != null; }
    function isAdmin() {
      return isSignedIn() && (
        (request.auth.token.email == 'hashim.neama.996zx@gmail.com' && request.auth.token.email_verified == true) ||
        exists(/databases/$(database)/documents/admins/$(request.auth.uid))
      );
    }
    match /contents/{contentId} {
      allow get, list: if isSignedIn() && (resource.data.status == 'published' || isAdmin());
      allow create, update, delete: if isAdmin();
    }
    match /app_config/{docId} {
      allow get: if isSignedIn();
      allow create, update: if isAdmin();
    }
    match /legal_docs/{docId} {
      allow get, list: if isSignedIn() && (resource.data.isPublished == true || isAdmin());
      allow create, update: if isAdmin();
    }
    match /users/{userId} {
      allow get: if isSignedIn() && (request.auth.uid == userId || isAdmin());
      allow list: if isAdmin();
      allow update: if isAdmin();
    }
  }
}
    """.trimIndent()
}

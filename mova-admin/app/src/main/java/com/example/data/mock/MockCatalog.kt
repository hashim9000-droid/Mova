package com.example.data.mock

import com.example.R
import com.example.data.model.CastMember
import com.example.data.model.Episode
import com.example.data.model.GenreOption
import com.example.data.model.MediaDetails
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.NotificationItem
import com.example.data.model.PersonDetails
import com.example.data.model.ReviewComment
import com.example.data.model.SeasonSummary
import com.example.data.model.VideoTrailer
import com.example.i18n.AppLanguage

object MockCatalog {

    val genres: List<GenreOption> = listOf(
        GenreOption(28, "Action", "أكشن"),
        GenreOption(12, "Adventure", "مغامرة"),
        GenreOption(16, "Animation", "رسوم متحركة"),
        GenreOption(35, "Comedy", "كوميديا"),
        GenreOption(80, "Crime", "جريمة"),
        GenreOption(18, "Drama", "دراما"),
        GenreOption(14, "Fantasy", "خيال"),
        GenreOption(27, "Horror", "رعب"),
        GenreOption(9648, "Mystery", "غموض"),
        GenreOption(10749, "Romance", "رومانسي"),
        GenreOption(878, "Sci-Fi", "خيال علمي"),
        GenreOption(53, "Thriller", "إثارة")
    )

    val regions: List<Pair<String, Pair<String, String>>> = listOf(
        "ALL" to ("All Regions" to "كل الدول"),
        "US" to ("United States" to "أمريكا"),
        "KR" to ("South Korea" to "كوريا الجنوبية"),
        "JP" to ("Japan" to "اليابان"),
        "GB" to ("United Kingdom" to "بريطانيا"),
        "FR" to ("France" to "فرنسا"),
        "ES" to ("Spain" to "إسبانيا"),
        "EG" to ("Egypt" to "مصر")
    )

    val years: List<Int> = listOf(2026, 2025, 2024, 2023, 2022, 2021, 2020)

    fun allItems(language: AppLanguage): List<MediaItem> {
        val ar = language == AppLanguage.AR
        return listOf(
            MediaItem(
                id = 9001,
                mediaType = MediaType.MOVIE,
                title = if (ar) "بروتوكول القرمزي" else "Crimson Protocol",
                originalTitle = "Crimson Protocol",
                overview = if (ar) {
                    "في مدينة مستقبلية غارقة تحت المطر في عام 2049، يكتشف عميل استخبارات منشق إشارة سرية مخفية داخل شبكة المدينة تهدد بكشف أسرار النظام الحاكم."
                } else {
                    "In a rain-drenched metropolis of 2049, a rogue intelligence operative uncovers a buried signal inside the city's neural grid that threatens to expose the ruling syndicate."
                },
                rating = 9.4,
                voteCount = 14820,
                releaseDate = "2026-10-18",
                year = 2026,
                region = "US",
                genres = if (ar) listOf("خيال علمي", "إثارة", "أكشن") else listOf("Sci-Fi", "Thriller", "Action"),
                genreIds = listOf(878, 53, 28),
                localPosterRes = R.drawable.img_poster_cyber_1798111300543,
                localBackdropRes = R.drawable.img_hero_crimson_1798111301535,
                runtimeMinutes = 138,
                sizeLabel = "1.8 GB"
            ),
            MediaItem(
                id = 9002,
                mediaType = MediaType.MOVIE,
                title = if (ar) "رمال الكسوف" else "Dunes of Eclipse",
                originalTitle = "Dunes of Eclipse",
                overview = if (ar) {
                    "رحّال وحيد يعبر صحراء قاحلة تحت كسوف شمسي قرمزي للوصول إلى المسلة الغامضة التي تحمل آخر أمل للبشرية."
                } else {
                    "A lone wanderer crosses an endless obsidian desert beneath a crimson solar eclipse, chasing a monolithic spire that holds humanity's final beacon."
                },
                rating = 9.1,
                voteCount = 9640,
                releaseDate = "2026-08-02",
                year = 2026,
                region = "US",
                genres = if (ar) listOf("مغامرة", "خيال علمي", "دراما") else listOf("Adventure", "Sci-Fi", "Drama"),
                genreIds = listOf(12, 878, 18),
                localPosterRes = R.drawable.img_poster_desert_1798111300979,
                localBackdropRes = R.drawable.img_poster_desert_1798111300979,
                runtimeMinutes = 152,
                sizeLabel = "2.1 GB"
            ),
            MediaItem(
                id = 9003,
                mediaType = MediaType.TV,
                title = if (ar) "ظلال الساموراي: قمر الدم" else "Blood Moon Ronin",
                originalTitle = "Blood Moon Ronin",
                overview = if (ar) {
                    "عندما يظهر القمر القرمزي فوق كيوتو القديمة، ينهض رونين منفي لحماية المدينة من أرواح الظل الغامضة."
                } else {
                    "When the crimson blood moon rises over ancient Kyoto, an exiled ronin awakens from hiding to defend the capital from phantom clans."
                },
                rating = 9.6,
                voteCount = 22310,
                releaseDate = "2026-09-11",
                year = 2026,
                region = "JP",
                genres = if (ar) listOf("رسوم متحركة", "أكشن", "خيال") else listOf("Animation", "Action", "Fantasy"),
                genreIds = listOf(16, 28, 14),
                localPosterRes = R.drawable.img_poster_anime_1798111302689,
                localBackdropRes = R.drawable.img_poster_anime_1798111302689,
                runtimeMinutes = 24,
                sizeLabel = "640 MB",
                isAnime = true
            ),
            MediaItem(
                id = 9004,
                mediaType = MediaType.TV,
                title = if (ar) "زقاق منتصف الليل" else "Midnight Alley",
                originalTitle = "Midnight Alley",
                overview = if (ar) {
                    "محقق سابق يحقق في سلسلة اختفاءات غامضة في أحياء نيون سيئول، حيث لا شيء يبدو كما هو في الظلام."
                } else {
                    "A disgraced detective tracks a string of impossible disappearances through neon-lit alleys where memory itself can be forged."
                },
                rating = 8.9,
                voteCount = 7410,
                releaseDate = "2026-05-20",
                year = 2026,
                region = "KR",
                genres = if (ar) listOf("جريمة", "غموض", "دراما") else listOf("Crime", "Mystery", "Drama"),
                genreIds = listOf(80, 9648, 18),
                localPosterRes = R.drawable.img_poster_cyber_1798111300543,
                localBackdropRes = R.drawable.img_hero_crimson_1798111301535,
                runtimeMinutes = 56,
                sizeLabel = "890 MB",
                isKDrama = true
            ),
            MediaItem(
                id = 9005,
                mediaType = MediaType.TV,
                title = if (ar) "السراب الأخير" else "The Last Mirage",
                originalTitle = "The Last Mirage",
                overview = if (ar) {
                    "مسلسل درامي مشوق يتتبع فريقاً من علماء الآثار في الصحراء الكبرى أثناء بحثهم عن مدينة مفقودة مدفونة تحت الكثبان."
                } else {
                    "A gripping drama following rival archaeologists across the Sahara as they race to unearth a vanished citadel buried beneath shifting crimson dunes."
                },
                rating = 8.7,
                voteCount = 5280,
                releaseDate = "2025-11-14",
                year = 2025,
                region = "EG",
                genres = if (ar) listOf("دراما", "غموض", "مغامرة") else listOf("Drama", "Mystery", "Adventure"),
                genreIds = listOf(18, 9648, 12),
                localPosterRes = R.drawable.img_poster_desert_1798111300979,
                localBackdropRes = R.drawable.img_poster_desert_1798111300979,
                runtimeMinutes = 48,
                sizeLabel = "720 MB"
            ),
            MediaItem(
                id = 9006,
                mediaType = MediaType.MOVIE,
                title = if (ar) "شفرة السكون" else "Silent Cipher",
                originalTitle = "Silent Cipher",
                overview = if (ar) {
                    "في لندن الممطرة، تجد مبرمجة عبقرية نفسها مطاردة من ثلاث وكالات بعد فك شفرة إشارة قديمة."
                } else {
                    "In rain-swept London, a brilliant cryptographer becomes the target of three agencies after cracking an impossible broadcast from nowhere."
                },
                rating = 8.5,
                voteCount = 6100,
                releaseDate = "2025-07-09",
                year = 2025,
                region = "GB",
                genres = if (ar) listOf("إثارة", "غموض") else listOf("Thriller", "Mystery"),
                genreIds = listOf(53, 9648),
                localPosterRes = R.drawable.img_poster_cyber_1798111300543,
                localBackdropRes = R.drawable.img_hero_crimson_1798111301535,
                runtimeMinutes = 116,
                sizeLabel = "1.2 GB"
            ),
            MediaItem(
                id = 9007,
                mediaType = MediaType.TV,
                title = if (ar) "قصر الكرز القرمزي" else "Crimson Blossom",
                originalTitle = "Crimson Blossom",
                overview = if (ar) {
                    "حكاية أنمي رومانسية وخيالية عن شابين يجمعهما مصير غامض تحت بتلات الكرز المتساقطة في عالم الأرواح."
                } else {
                    "A sweeping fantasy anime following two swordsmiths bound by fate beneath drifting embers and crimson blossoms in a fractured empire."
                },
                rating = 9.0,
                voteCount = 11300,
                releaseDate = "2025-04-04",
                year = 2025,
                region = "JP",
                genres = if (ar) listOf("رسوم متحركة", "رومانسي", "خيال") else listOf("Animation", "Romance", "Fantasy"),
                genreIds = listOf(16, 10749, 14),
                localPosterRes = R.drawable.img_poster_anime_1798111302689,
                localBackdropRes = R.drawable.img_poster_anime_1798111302689,
                runtimeMinutes = 25,
                sizeLabel = "580 MB",
                isAnime = true
            ),
            MediaItem(
                id = 9008,
                mediaType = MediaType.TV,
                title = if (ar) "إشارة سيئول" else "Seoul Signal",
                originalTitle = "Seoul Signal",
                overview = if (ar) {
                    "دراما كورية سريعة الإيقاع عن مذيعة أخبار تكتشف بثاً إذاعياً يتنبأ بالجرائم قبل وقوعها في شوارع سيئول."
                } else {
                    "A razor-sharp K-drama thriller about a midnight anchor who intercepts a rogue frequency broadcasting crimes hours before they unfold."
                },
                rating = 9.2,
                voteCount = 15740,
                releaseDate = "2026-02-18",
                year = 2026,
                region = "KR",
                genres = if (ar) listOf("إثارة", "جريمة", "دراما") else listOf("Thriller", "Crime", "Drama"),
                genreIds = listOf(53, 80, 18),
                localPosterRes = R.drawable.img_poster_cyber_1798111300543,
                localBackdropRes = R.drawable.img_hero_crimson_1798111301535,
                runtimeMinutes = 62,
                sizeLabel = "950 MB",
                isKDrama = true
            ),
            MediaItem(
                id = 9009,
                mediaType = MediaType.MOVIE,
                title = if (ar) "أفق النار" else "Ember Horizon",
                originalTitle = "Ember Horizon",
                overview = if (ar) {
                    "مغامرة ملحمية في الصحراء القاحلة حيث تقود قائدة قافلة مجموعتها عبر عاصفة شمسية لا ترحم."
                } else {
                    "An exhilarating desert odyssey as a navigator guides her convoy across an uncharted wasteland during a relentless solar flare."
                },
                rating = 8.4,
                voteCount = 4390,
                releaseDate = "2024-12-01",
                year = 2024,
                region = "ES",
                genres = if (ar) listOf("أكشن", "مغامرة") else listOf("Action", "Adventure"),
                genreIds = listOf(28, 12),
                localPosterRes = R.drawable.img_poster_desert_1798111300979,
                localBackdropRes = R.drawable.img_poster_desert_1798111300979,
                runtimeMinutes = 124,
                sizeLabel = "1.5 GB"
            ),
            MediaItem(
                id = 9010,
                mediaType = MediaType.MOVIE,
                title = if (ar) "سيف الأبدية" else "Blade of Eternity",
                originalTitle = "Blade of Eternity",
                overview = if (ar) {
                    "فيلم أنمي سينمائي مذهل يتتبع آخر حراس القلعة القديمة في ليلة الكسوف الأحمر."
                } else {
                    "A visually breathtaking animated epic chronicling the final stand of an ancient castle's guardian beneath a scarlet eclipse."
                },
                rating = 9.3,
                voteCount = 19450,
                releaseDate = "2026-06-22",
                year = 2026,
                region = "JP",
                genres = if (ar) listOf("رسوم متحركة", "أكشن", "دراما") else listOf("Animation", "Action", "Drama"),
                genreIds = listOf(16, 28, 18),
                localPosterRes = R.drawable.img_poster_anime_1798111302689,
                localBackdropRes = R.drawable.img_poster_anime_1798111302689,
                runtimeMinutes = 112,
                sizeLabel = "1.3 GB",
                isAnime = true
            ),
            MediaItem(
                id = 9011,
                mediaType = MediaType.TV,
                title = if (ar) "مدينة المرايا" else "Mirror Syndicate",
                originalTitle = "Mirror Syndicate",
                overview = if (ar) {
                    "عائلة باريسية ثرية تخفي شبكة نفوذ غامضة تنهار عند عودة الابن المفقود بعد عشر سنوات."
                } else {
                    "A powerful Parisian dynasty watches its empire fracture when the estranged heir returns carrying proof of a decade-old conspiracy."
                },
                rating = 8.6,
                voteCount = 4820,
                releaseDate = "2024-09-30",
                year = 2024,
                region = "FR",
                genres = if (ar) listOf("دراما", "جريمة") else listOf("Drama", "Crime"),
                genreIds = listOf(18, 80),
                localPosterRes = R.drawable.img_poster_cyber_1798111300543,
                localBackdropRes = R.drawable.img_hero_crimson_1798111301535,
                runtimeMinutes = 52,
                sizeLabel = "810 MB"
            ),
            MediaItem(
                id = 9012,
                mediaType = MediaType.MOVIE,
                title = if (ar) "ليالي الكوميديا السوداء" else "After Hours Club",
                originalTitle = "After Hours Club",
                overview = if (ar) {
                    "ثلاثة أصدقاء يحاولون إنقاذ مسرحهم الصغير في ليلة واحدة مليئة بالمواقف الكوميدية والمفاجآت غير المتوقعة."
                } else {
                    "Three inseparable friends have one chaotic night to save their neighborhood cinema from closing, sparking hilarious misadventures across the city."
                },
                rating = 8.1,
                voteCount = 3920,
                releaseDate = "2023-10-12",
                year = 2023,
                region = "US",
                genres = if (ar) listOf("كوميديا", "دراما") else listOf("Comedy", "Drama"),
                genreIds = listOf(35, 18),
                localPosterRes = R.drawable.img_poster_desert_1798111300979,
                localBackdropRes = R.drawable.img_hero_crimson_1798111301535,
                runtimeMinutes = 104,
                sizeLabel = "980 MB"
            )
        )
    }

    fun castList(language: AppLanguage): List<CastMember> {
        val ar = language == AppLanguage.AR
        return listOf(
            CastMember(501, if (ar) "إيلينا فانس" else "Elena Vance", if (ar) "مايا كول" else "Maya Cole", if (ar) "بطولة" else "Lead"),
            CastMember(502, if (ar) "كينجي ساتو" else "Kenji Sato", if (ar) "رين أكيرا" else "Ren Akira", if (ar) "بطولة" else "Lead"),
            CastMember(503, if (ar) "طارق المنصور" else "Tarek Mansour", if (ar) "القائد زيد" else "Commander Zaid", if (ar) "دور رئيسي" else "Supporting"),
            CastMember(504, if (ar) "جيسون ريد" else "Jason Reed", if (ar) "فيكتور" else "Victor Knox", if (ar) "دور رئيسي" else "Supporting"),
            CastMember(505, if (ar) "هانا كيم" else "Hana Kim", if (ar) "سورا مين" else "Sora Min", if (ar) "إخراج" else "Director")
        )
    }

    fun buildDetails(item: MediaItem, language: AppLanguage): MediaDetails {
        val ar = language == AppLanguage.AR
        val all = allItems(language)
        val cast = castList(language)
        val videos = listOf(
            VideoTrailer(
                id = "t1_${item.id}",
                name = if (ar) "الإعلان الرسمي" else "Official Trailer",
                site = "YouTube",
                youtubeKey = "d9MyW72ELq0",
                type = "Trailer",
                localThumbRes = item.localBackdropRes ?: R.drawable.img_hero_crimson_1798111301535
            ),
            VideoTrailer(
                id = "t2_${item.id}",
                name = if (ar) "العرض التشويقي الأول" else "Teaser Preview",
                site = "YouTube",
                youtubeKey = "Way9Dexny3w",
                type = "Teaser",
                localThumbRes = item.localPosterRes ?: R.drawable.img_poster_cyber_1798111300543
            )
        )
        val reviews = listOf(
            ReviewComment(
                id = "r1_${item.id}",
                author = if (ar) "نورا الحربي" else "Nora Al-Harbi",
                content = if (ar) "إخراج بصري مذهل وإيقاع سريع يجذبك من اللحظة الأولى!" else "Stunning cinematography and relentless pacing from the opening frame!",
                timestampLabel = if (ar) "منذ يومين" else "2 days ago",
                likes = 148,
                rating = 5
            ),
            ReviewComment(
                id = "r2_${item.id}",
                author = if (ar) "ليام أوكونور" else "Liam O'Connor",
                content = if (ar) "الموسيقى التصويرية وأداء الأبطال يرفعان العمل لمستوى سينمائي عالمي." else "The sound design and lead performances elevate this into an instant classic.",
                timestampLabel = if (ar) "منذ 4 أيام" else "4 days ago",
                likes = 89,
                rating = 5
            ),
            ReviewComment(
                id = "r3_${item.id}",
                author = if (ar) "يوسف كريم" else "Youssef Karim",
                content = if (ar) "نهاية غير متوقعة تستحق المشاهدة مرة ثانية." else "Did not see that twist coming. Definitely rewatching this weekend.",
                timestampLabel = if (ar) "منذ أسبوع" else "1 week ago",
                likes = 54,
                rating = 4
            )
        )
        val seasons = if (item.mediaType == MediaType.TV) {
            listOf(
                SeasonSummary(1, if (ar) "الموسم 1" else "Season 1", 6),
                SeasonSummary(2, if (ar) "الموسم 2" else "Season 2", 4)
            )
        } else emptyList()

        val episodesBySeason = if (item.mediaType == MediaType.TV) {
            mapOf(
                1 to (1..6).map { ep ->
                    Episode(
                        id = item.id * 100 + ep,
                        seasonNumber = 1,
                        episodeNumber = ep,
                        title = if (ar) "الحلقة $ep: بداية الظلال" else "Episode $ep: Echoes in Red",
                        overview = if (ar) "تنكشف خيوط جديدة تقود الأبطال نحو مواجهة غير متوقعة في قلب المدينة." else "A cryptic clue pulls the team deeper into the heart of the crimson conspiracy.",
                        runtimeMinutes = item.runtimeMinutes,
                        localStillRes = item.localBackdropRes ?: R.drawable.img_hero_crimson_1798111301535,
                        airDate = "${item.year}"
                    )
                },
                2 to (1..4).map { ep ->
                    Episode(
                        id = item.id * 200 + ep,
                        seasonNumber = 2,
                        episodeNumber = ep,
                        title = if (ar) "الحلقة $ep: عودة العاصفة" else "Episode $ep: Aftershock",
                        overview = if (ar) "بعد التحالف الأخير، يواجه الفريق تهديداً أكبر مما توقعوه." else "In the aftermath of the betrayal, new alliances rise beneath a darkening sky.",
                        runtimeMinutes = item.runtimeMinutes + 3,
                        localStillRes = item.localPosterRes ?: R.drawable.img_poster_anime_1798111302689,
                        airDate = "${item.year}"
                    )
                }
            )
        } else emptyMap()

        return MediaDetails(
            item = item,
            cast = cast,
            videos = videos,
            similar = all.filter { it.id != item.id }.take(6),
            reviews = reviews,
            seasons = seasons,
            episodesBySeason = episodesBySeason,
            ageRating = if (item.isAnime) "13+" else "16+",
            tagline = if (ar) "كل سر له ثمن." else "Every shadow hides a signal."
        )
    }

    fun personDetails(cast: CastMember, language: AppLanguage): PersonDetails {
        val ar = language == AppLanguage.AR
        return PersonDetails(
            id = cast.id,
            name = cast.name,
            biography = if (ar) {
                "${cast.name} فنان عالمي اشتهر بأدائه المؤثر في أفلام الخيال العلمي والدراما والإثارة. حاز على عدة جوائز نقدية لأدواره الجريئة وحضوره السينمائي القوي."
            } else {
                "${cast.name} is an acclaimed performer known for captivating roles across sci-fi, neo-noir thrillers, and prestige drama. Celebrated for magnetic screen presence and intense character work."
            },
            knownFor = if (ar) "التمثيل والإنتاج" else "Acting & Producing",
            birthday = "1991-06-14",
            placeOfBirth = if (ar) "لندن، المملكة المتحدة" else "London, United Kingdom",
            profileUrl = cast.profileUrl,
            localRes = cast.localRes,
            filmography = allItems(language).shuffled().take(6)
        )
    }

    fun notifications(language: AppLanguage): List<NotificationItem> {
        val ar = language == AppLanguage.AR
        val items = allItems(language)
        return listOf(
            NotificationItem(
                id = "n1",
                title = items[0].title,
                subtitle = if (ar) "تمت إضافة الفيلم الآن بجودة 4K HDR" else "Now streaming in 4K Ultra HD & HDR",
                dateLabel = if (ar) "اليوم" else "Today",
                isNewRelease = true,
                isUnread = true,
                mediaId = items[0].id,
                mediaType = items[0].mediaType,
                localPosterRes = items[0].localPosterRes
            ),
            NotificationItem(
                id = "n2",
                title = items[2].title,
                subtitle = if (ar) "الموسم 2 - حلقة جديدة متوفرة الآن" else "Season 2 - New episode available now",
                dateLabel = if (ar) "أمس" else "Yesterday",
                isNewRelease = true,
                isUnread = true,
                mediaId = items[2].id,
                mediaType = items[2].mediaType,
                localPosterRes = items[2].localPosterRes
            ),
            NotificationItem(
                id = "n3",
                title = items[7].title,
                subtitle = if (ar) "يتصدر قائمة الأكثر مشاهدة هذا الأسبوع" else "Trending #1 in K-Drama this week",
                dateLabel = if (ar) "منذ يومين" else "2 days ago",
                isNewRelease = false,
                isUnread = false,
                mediaId = items[7].id,
                mediaType = items[7].mediaType,
                localPosterRes = items[7].localPosterRes
            )
        )
    }

    fun topSearches(language: AppLanguage): List<String> = if (language == AppLanguage.AR) {
        listOf("بروتوكول القرمزي", "قمر الدم", "رمال الكسوف", "إشارة سيئول", "خيال علمي", "أنمي")
    } else {
        listOf("Crimson Protocol", "Blood Moon", "Dunes of Eclipse", "Seoul Signal", "Sci-Fi", "Anime")
    }

    fun faqs(language: AppLanguage): List<Pair<String, String>> = if (language == AppLanguage.AR) {
        listOf(
            "كيف يعمل مفتاح TMDB API؟" to "يمكنك لصق مفتاح TMDB v3 المجاني من قسم الإعدادات لتحميل بيانات الأفلام والمسلسلات المباشرة مع الترجمة العربية.",
            "هل يمكنني المشاهدة بدون إنترنت؟" to "نعم، اضغط على زر تنزيل في صفحة تفاصيل أي فيلم أو حلقة لحفظه في قسم التنزيلات.",
            "كيف أغيّر اللغة واتجاه التطبيق؟" to "اذهب إلى حسابي > اللغة للتبديل بين العربية (RTL) والإنجليزية (LTR) في أي وقت.",
            "كيف ألغي اشتراك بريميوم؟" to "يمكنك إدارة أو إلغاء خطتك في أي وقت من صفحة حسابي دون أي رسوم إضافية."
        )
    } else {
        listOf(
            "How does the TMDB API key work?" to "Paste your free TMDB v3 API key in Profile > Settings to fetch live movies, series, trailers, cast, and localized Arabic/English synopses.",
            "Can I watch movies offline?" to "Yes! Tap Download on any movie or episode page to save it locally inside the Download tab.",
            "How do I switch between English and Arabic?" to "Go to Profile > Language to choose Auto (device), English (LTR), or Arabic (RTL) at any time.",
            "How do I cancel my Premium plan?" to "You can manage or cancel your subscription from your Profile screen anytime with zero fees."
        )
    }

    fun shareContacts(language: AppLanguage): List<Pair<String, String>> = if (language == AppLanguage.AR) {
        listOf(
            "واتساب" to "WhatsApp",
            "إنستغرام" to "Instagram",
            "تيليجرام" to "Telegram",
            "إكس" to "X",
            "رسائل" to "Messages"
        )
    } else {
        listOf(
            "WhatsApp" to "WhatsApp",
            "Instagram" to "Instagram",
            "Telegram" to "Telegram",
            "X" to "X",
            "Messages" to "Messages"
        )
    }
}

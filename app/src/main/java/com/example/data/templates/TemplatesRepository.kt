package com.example.data.templates

import com.example.data.model.AppType
import com.example.data.model.GuideArticle
import com.example.data.model.ProjectConfig
import com.example.data.model.ScreenOrientation
import com.example.data.model.TemplateItem
import com.example.data.model.WebSourceMode
import com.example.data.templates.TemplateContentFactory.arcadeGameHtml
import com.example.data.templates.TemplateContentFactory.buildInteractiveHtml
import com.example.data.templates.TemplateContentFactory.sharedTemplateCss
import com.example.data.templates.TemplateContentFactory.sharedTemplateJs

object TemplatesRepository {

    private fun makeTemplate(
        id: String,
        name: String,
        category: String,
        description: String,
        appType: AppType,
        pkgSuffix: String,
        primaryHex: String,
        accentHex: String,
        tags: List<String>,
        tabs: List<String>,
        cards: List<Triple<String, String, String>>,
        actionLabel: String,
        widgetHtml: String = "",
        overrideHtml: String? = null
    ): TemplateItem = TemplateItem(
        id = id,
        name = name,
        category = category,
        description = description,
        appType = appType,
        defaultPackageSuffix = pkgSuffix,
        accentColorHex = primaryHex,
        secondaryColorHex = accentHex,
        tags = tags,
        htmlContent = overrideHtml ?: buildInteractiveHtml(
            title = name,
            subtitle = description,
            primaryHex = primaryHex,
            accentHex = accentHex,
            navTabs = tabs,
            cards = cards,
            interactiveActionLabel = actionLabel,
            widgetHtml = widgetHtml
        ),
        cssContent = sharedTemplateCss(),
        jsContent = sharedTemplateJs()
    )

    val allTemplates: List<TemplateItem> = listOf(
        makeTemplate(
            id = "tpl_stream_video",
            name = "StreamTube Video Hub",
            category = "Media & Video",
            description = "Video feed with channels, watch queue, and HD player shell",
            appType = AppType.WEB_APP_TO_APK,
            pkgSuffix = "streamtube",
            primaryHex = "#EF4444",
            accentHex = "#8B5CF6",
            tags = listOf("YouTube UI", "Video", "Fullscreen"),
            tabs = listOf("Trending", "Subscriptions", "Tech", "Playlists"),
            cards = listOf(
                Triple("Android 15 WebView Deep Dive", "TechCraft Channel • 42K views • 14:20", "HD VIDEO"),
                Triple("Build Responsive PWAs Fast", "DevPulse • 19K views • 09:45", "TUTORIAL"),
                Triple("UI Motion & Spring Physics", "DesignLab • 31K views • 11:12", "DESIGN")
            ),
            actionLabel = "Watch Now"
        ),
        makeTemplate(
            id = "tpl_short_reels",
            name = "ShortReels Vertical Feed",
            category = "Social & Video",
            description = "Swipeable short-form creator clips with likes and sound tags",
            appType = AppType.WEB_APP_TO_APK,
            pkgSuffix = "shortreels",
            primaryHex = "#EC4899",
            accentHex = "#3B82F6",
            tags = listOf("TikTok UI", "Reels", "Social"),
            tabs = listOf("For You", "Following", "Trending"),
            cards = listOf(
                Triple("@marco_codes • 60s Compose Tip", "12.4K likes • Original Synth Beat", "REEL #1"),
                Triple("@elena_ui • Dark Neon Gradients", "9.8K likes • Lo-Fi Studio Mix", "REEL #2"),
                Triple("@dev_ken • Fast Gradle Caching", "7.1K likes • Ambient Focus", "REEL #3")
            ),
            actionLabel = "Play Reel"
        ),
        makeTemplate(
            id = "tpl_nova_shop",
            name = "NovaShop Store",
            category = "Shopping",
            description = "Modern mobile retail storefront with flash deals & cart drawer",
            appType = AppType.BUSINESS_APP,
            pkgSuffix = "novashop",
            primaryHex = "#8B5CF6",
            accentHex = "#06B6D4",
            tags = listOf("Shop App", "Cart", "Retail"),
            tabs = listOf("Featured", "Electronics", "Apparel", "Cart (2)"),
            cards = listOf(
                Triple("Wireless ANC Studio Headphones", "$89.00 • Free Express Delivery", "TOP RATED"),
                Triple("Mechanical Tactile Mini Keyboard", "$64.50 • RGB Backlit Compact", "NEW ARRIVAL"),
                Triple("Minimalist MagSafe Desk Dock", "$29.00 • Brushed Aluminum", "FLASH DEAL")
            ),
            actionLabel = "Add to Cart"
        ),
        makeTemplate(
            id = "tpl_pulse_news",
            name = "PulseDaily News",
            category = "News & Media",
            description = "Clean editorial news reader with breaking alerts & offline cache",
            appType = AppType.WEBVIEW_APP,
            pkgSuffix = "pulsedaily",
            primaryHex = "#2563EB",
            accentHex = "#0EA5E9",
            tags = listOf("News App", "Offline", "Reader"),
            tabs = listOf("Headlines", "Tech", "Science", "Bookmarks"),
            cards = listOf(
                Triple("Next-Gen Mobile Web Standards Arrive", "Global Tech Desk • 4 min read", "BREAKING"),
                Triple("Clean Energy Microgrids Expand Across Cities", "Science Weekly • 6 min read", "FEATURE"),
                Triple("Open Source Tooling Powers Indie Devs", "Developer Beat • 5 min read", "ANALYSIS")
            ),
            actionLabel = "Read Story"
        ),
        makeTemplate(
            id = "tpl_wave_radio",
            name = "WaveFM Live Radio",
            category = "Music & Audio",
            description = "24/7 live radio stations with now-playing deck & sleep timer",
            appType = AppType.MUSIC_APP,
            pkgSuffix = "wavefm",
            primaryHex = "#7C3AED",
            accentHex = "#22D3EE",
            tags = listOf("Radio App", "Audio", "Background"),
            tabs = listOf("Live Stations", "Chill", "Electronic", "Favorites"),
            cards = listOf(
                Triple("WaveFM 104.3 • Neon Synthwave", "Live Stream • 192 kbps AAC", "ON AIR"),
                Triple("FocusFlow Lo-Fi Study Radio", "Continuous Instrumental Mix", "24/7 LIVE"),
                Triple("Acoustic Sunset Sessions", "Indie Folk & Unplugged", "HD AUDIO")
            ),
            actionLabel = "Tune In"
        ),
        makeTemplate(
            id = "tpl_nex_chat",
            name = "NexChat Messenger UI",
            category = "Social & Chat",
            description = "Real-time team & community chat interface with status badges",
            appType = AppType.WEB_APP_TO_APK,
            pkgSuffix = "nexchat",
            primaryHex = "#6366F1",
            accentHex = "#10B981",
            tags = listOf("Chat UI", "Messaging", "Community"),
            tabs = listOf("Chats", "Channels", "Contacts"),
            cards = listOf(
                Triple("MRVN Builders Community", "Marvin: New WebView build template pushed!", "3 UNREAD"),
                Triple("Design & UI Review Room", "Sara: Updated purple-blue gradient tokens.", "ACTIVE"),
                Triple("Release Ops Alerts", "Bot: Keystore fingerprint verified.", "PINNED")
            ),
            actionLabel = "Open Thread"
        ),
        makeTemplate(
            id = "tpl_auramart_ecom",
            name = "AuraMart E-Commerce",
            category = "Shopping",
            description = "Multi-vendor marketplace with wishlist, promos, and order tracking",
            appType = AppType.BUSINESS_APP,
            pkgSuffix = "auramart",
            primaryHex = "#9333EA",
            accentHex = "#F59E0B",
            tags = listOf("E-Commerce", "Marketplace", "AdMob"),
            tabs = listOf("Discover", "Categories", "Deals", "Orders"),
            cards = listOf(
                Triple("Smart Home LED Ambient Strip", "$34.00 • 4.9 Stars (320 reviews)", "BESTSELLER"),
                Triple("Ergonomic Travel Laptop Backpack", "$58.00 • Water Resistant", "20% OFF"),
                Triple("USB-C 100W GaN Fast Charger", "$42.00 • Dual Port Compact", "VERIFIED")
            ),
            actionLabel = "Buy Now"
        ),
        makeTemplate(
            id = "tpl_devfolio",
            name = "DevFolio Pro Portfolio",
            category = "Portfolio",
            description = "Personal developer & designer showcase with projects & contact",
            appType = AppType.HTML_TO_APK,
            pkgSuffix = "devfolio",
            primaryHex = "#8B5CF6",
            accentHex = "#38BDF8",
            tags = listOf("Portfolio", "HTML", "Resume"),
            tabs = listOf("Projects", "Skills", "Experience", "Contact"),
            cards = listOf(
                Triple("MRVN APK Builder Engine", "Kotlin, Jetpack Compose, WebView & Zip Signer", "FLAGSHIP"),
                Triple("CloudMetrics Analytics Dashboard", "Responsive Web App + REST Charts", "WEB APP"),
                Triple("PulseKit Design System", "Accessible M3 Components & Motion", "OPEN SOURCE")
            ),
            actionLabel = "Inspect"
        ),
        makeTemplate(
            id = "tpl_educampus",
            name = "EduCampus School App",
            category = "Education",
            description = "Student portal for class schedules, assignments, and campus alerts",
            appType = AppType.EBOOK_APP,
            pkgSuffix = "educampus",
            primaryHex = "#2563EB",
            accentHex = "#10B981",
            tags = listOf("School App", "LMS", "Student"),
            tabs = listOf("Classes", "Assignments", "Grades", "Notice"),
            cards = listOf(
                Triple("CS-204 Mobile Architecture", "Room 302 • Mon/Wed 10:00 AM", "IN PROGRESS"),
                Triple("Midterm Lab Submission", "Due Friday 5:00 PM • Upload PDF", "UPCOMING"),
                Triple("Campus Innovation Hackathon", "Registration open until next week", "ANNOUNCEMENT")
            ),
            actionLabel = "Open Course"
        ),
        makeTemplate(
            id = "tpl_grace_church",
            name = "GraceConnect Church Hub",
            category = "Community",
            description = "Fellowship hub with weekly sermons, devotionals, and event RSVP",
            appType = AppType.BUSINESS_APP,
            pkgSuffix = "graceconnect",
            primaryHex = "#7C3AED",
            accentHex = "#F59E0B",
            tags = listOf("Church App", "Events", "Audio"),
            tabs = listOf("Sermons", "Devotionals", "Events", "Give"),
            cards = listOf(
                Triple("Sunday Message: Walking in Purpose", "Pastor Daniel • 38 min Audio & Notes", "NEW SERMON"),
                Triple("Daily Morning Reflection", "3-minute reading with prayer prompt", "TODAY"),
                Triple("Youth Fellowship Night", "Saturday 6:30 PM • Main Auditorium", "RSVP OPEN")
            ),
            actionLabel = "Listen / Read"
        ),
        makeTemplate(
            id = "tpl_metrobiz",
            name = "MetroBiz Corporate",
            category = "Business",
            description = "Agency & service company app with booking & client portal",
            appType = AppType.BUSINESS_APP,
            pkgSuffix = "metrobiz",
            primaryHex = "#1D4ED8",
            accentHex = "#7C3AED",
            tags = listOf("Business App", "Booking", "Services"),
            tabs = listOf("Services", "Pricing", "Team", "Book"),
            cards = listOf(
                Triple("Mobile App Modernization", "End-to-end Android & Web integration", "CONSULTING"),
                Triple("Brand & UI Transformation", "Design systems built for high conversion", "DESIGN"),
                Triple("24/7 Managed Cloud Support", "SLA-backed uptime & monitoring", "ENTERPRISE")
            ),
            actionLabel = "Request Quote"
        ),
        makeTemplate(
            id = "tpl_pixelquest",
            name = "PixelQuest Arcade",
            category = "Games",
            description = "Playable HTML5 Canvas neon runner mini-game ready for APK export",
            appType = AppType.GAME_WEB_APP,
            pkgSuffix = "pixelquest",
            primaryHex = "#A855F7",
            accentHex = "#06B6D4",
            tags = listOf("Game Web App", "Canvas", "Fullscreen"),
            tabs = listOf("Play"),
            cards = emptyList(),
            actionLabel = "Play",
            overrideHtml = arcadeGameHtml()
        ),
        makeTemplate(
            id = "tpl_pageturner",
            name = "PageTurner Ebook Reader",
            category = "Education",
            description = "Digital book & novel reader with chapter index & reading progress",
            appType = AppType.EBOOK_APP,
            pkgSuffix = "pageturner",
            primaryHex = "#6D28D9",
            accentHex = "#14B8A6",
            tags = listOf("Ebook App", "Offline", "Reading"),
            tabs = listOf("Library", "Chapters", "Bookmarks"),
            cards = listOf(
                Triple("Chapter 1: Foundations of Android Packaging", "12 pages • 78% read", "CHAPTER 1"),
                Triple("Chapter 2: Designing High-Speed WebViews", "18 pages • Offline ready", "CHAPTER 2"),
                Triple("Chapter 3: Publishing Clean Apps", "15 pages • Checklist included", "CHAPTER 3")
            ),
            actionLabel = "Read Chapter"
        ),
        makeTemplate(
            id = "tpl_beatbox",
            name = "BeatBox Music Studio",
            category = "Music & Audio",
            description = "Indie music streaming player with curated playlists & albums",
            appType = AppType.MUSIC_APP,
            pkgSuffix = "beatbox",
            primaryHex = "#9333EA",
            accentHex = "#3B82F6",
            tags = listOf("Music App", "Playlist", "Player"),
            tabs = listOf("For You", "Albums", "Queue"),
            cards = listOf(
                Triple("Midnight Skyline EP", "5 Tracks • Synth Chill • 19:40", "PLAYLIST"),
                Triple("Deep Code Focus", "12 Tracks • Ambient Electronic", "CURATED"),
                Triple("Morning Drive Beats", "9 Tracks • Upbeat Indie", "TRENDING")
            ),
            actionLabel = "Play Mix"
        ),
        makeTemplate(
            id = "tpl_bistromenu",
            name = "BistroMenu Order",
            category = "Food & Local",
            description = "Digital restaurant menu, table reservation & takeaway order app",
            appType = AppType.BUSINESS_APP,
            pkgSuffix = "bistromenu",
            primaryHex = "#EA580C",
            accentHex = "#8B5CF6",
            tags = listOf("Restaurant", "Menu", "Orders"),
            tabs = listOf("Popular", "Mains", "Drinks", "Order"),
            cards = listOf(
                Triple("Artisan Truffle Smash Burger", "$14.50 • Brioche bun & house sauce", "CHEF PICK"),
                Triple("Roasted Garlic Herb Pasta", "$13.00 • Fresh basil & parmesan", "POPULAR"),
                Triple("Iced Yuzu Berry Fizz", "$5.50 • Sparkling citrus refresher", "DRINK")
            ),
            actionLabel = "Order Item"
        ),
        makeTemplate(
            id = "tpl_fitpulse",
            name = "FitPulse Workout Log",
            category = "Health & Fitness",
            description = "Daily workout routines, timer splits, and habit streak tracker",
            appType = AppType.WEB_APP_TO_APK,
            pkgSuffix = "fitpulse",
            primaryHex = "#10B981",
            accentHex = "#3B82F6",
            tags = listOf("Fitness", "Tracker", "Offline"),
            tabs = listOf("Workouts", "Timer", "Progress"),
            cards = listOf(
                Triple("Upper Body Strength Split", "45 mins • 6 exercises • Intermediate", "TODAY"),
                Triple("HIIT Core Conditioning", "20 mins • Bodyweight only", "QUICK"),
                Triple("Mobility & Recovery Flow", "15 mins • Guided stretch", "RECOVERY")
            ),
            actionLabel = "Start Set"
        ),
        makeTemplate(
            id = "tpl_fintrack",
            name = "FinTrack Budget Wallet",
            category = "Finance",
            description = "Personal expense breakdown, savings goals, and monthly summary",
            appType = AppType.HTML_TO_APK,
            pkgSuffix = "fintrack",
            primaryHex = "#0EA5E9",
            accentHex = "#8B5CF6",
            tags = listOf("Budget", "Finance", "Offline"),
            tabs = listOf("Overview", "Expenses", "Goals"),
            cards = listOf(
                Triple("Monthly Budget Remaining", "$1,420.00 of $2,400.00 planned", "ON TRACK"),
                Triple("Emergency Reserve Goal", "$4,800 saved • 80% complete", "GOAL"),
                Triple("Recurring Subscriptions", "4 active services • $44/mo total", "AUDIT")
            ),
            actionLabel = "View Details"
        ),
        makeTemplate(
            id = "tpl_medcare",
            name = "MedCare Clinic Portal",
            category = "Health & Fitness",
            description = "Clinic directory, doctor schedules, and appointment request app",
            appType = AppType.BUSINESS_APP,
            pkgSuffix = "medcare",
            primaryHex = "#06B6D4",
            accentHex = "#2563EB",
            tags = listOf("Clinic", "Booking", "Healthcare"),
            tabs = listOf("Doctors", "Appointments", "Lab Info"),
            cards = listOf(
                Triple("Dr. Hannah Reyes • Family Medicine", "Available Today • 1:00 PM - 5:00 PM", "OPEN SLOT"),
                Triple("Dr. Miguel Santos • Pediatrics", "Tomorrow • 9:00 AM - 3:00 PM", "VERIFIED"),
                Triple("Annual Wellness Screening", "Walk-in or scheduled lab checkup", "PACKAGE")
            ),
            actionLabel = "Book Visit"
        ),
        makeTemplate(
            id = "tpl_podcastsphere",
            name = "PodCastSphere Studio",
            category = "Music & Audio",
            description = "Podcast episodes directory with show notes and speed controls",
            appType = AppType.MUSIC_APP,
            pkgSuffix = "podcastsphere",
            primaryHex = "#8B5CF6",
            accentHex = "#EC4899",
            tags = listOf("Podcast", "Audio", "Shows"),
            tabs = listOf("Episodes", "Shows", "Downloads"),
            cards = listOf(
                Triple("Ep 48: Shipping Mobile Apps Solo", "36 min • Indie Dev Stories", "NEW EPISODE"),
                Triple("Ep 47: Designing Accessible UI", "29 min • Design Craft Weekly", "POPULAR"),
                Triple("Ep 46: Optimizing WebView Performance", "41 min • Engineering Deep Dive", "FEATURED")
            ),
            actionLabel = "Listen"
        ),
        makeTemplate(
            id = "tpl_travelvista",
            name = "TravelVista City Guide",
            category = "Travel",
            description = "Curated destination itineraries, local spots, and offline maps",
            appType = AppType.WEBVIEW_APP,
            pkgSuffix = "travelvista",
            primaryHex = "#3B82F6",
            accentHex = "#10B981",
            tags = listOf("Travel", "Guide", "Location"),
            tabs = listOf("Explore", "Itineraries", "Saved"),
            cards = listOf(
                Triple("3-Day Coastal Heritage Trail", "8 scenic stops • Offline guide ready", "ITINERARY"),
                Triple("Old Town Artisan Coffee Walk", "5 cafes • Walking distance", "LOCAL PICK"),
                Triple("Sunset Bay Overlook", "Best golden hour viewpoint", "MUST VISIT")
            ),
            actionLabel = "Explore Spot"
        ),
        makeTemplate(
            id = "tpl_quicknote",
            name = "QuickNote Offline Pad",
            category = "Productivity",
            description = "Fast local-storage scratchpad and markdown checklist HTML app",
            appType = AppType.HTML_TO_APK,
            pkgSuffix = "quicknote",
            primaryHex = "#6366F1",
            accentHex = "#22D3EE",
            tags = listOf("Notes", "HTML", "DOM Storage"),
            tabs = listOf("All Notes", "Checklists", "Pinned"),
            cards = listOf(
                Triple("APK Release Checklist", "Verify icon, package ID, keystore & AdMob ID", "PINNED"),
                Triple("UI Color Tokens Draft", "Primary #8B5CF6 • Electric Blue #3B82F6", "NOTE"),
                Triple("Sprint Roadmap Ideas", "Add custom splash transitions & ZIP import", "TODO")
            ),
            actionLabel = "Open Note"
        ),
        makeTemplate(
            id = "tpl_blank_starter",
            name = "Blank Canvas Starter",
            category = "Starter",
            description = "Clean minimal Android project ready for custom HTML, CSS, JS, and Java",
            appType = AppType.BLANK_APP,
            pkgSuffix = "blankstarter",
            primaryHex = "#8B5CF6",
            accentHex = "#3B82F6",
            tags = listOf("Blank App", "Clean", "Starter"),
            tabs = listOf("Home", "Info"),
            cards = listOf(
                Triple("Clean Android Shell", "Editable MainActivity.java, Manifest & XML", "READY"),
                Triple("Custom Web Assets", "Edit index.html, styles.css & app.js directly", "EDITABLE")
            ),
            actionLabel = "Test Action"
        )
    )

    fun buildSampleProjects(): List<ProjectConfig> {
        val now = System.currentTimeMillis()
        return listOf(
            ProjectConfig(
                appName = "StreamTube Hub",
                packageName = "com.mrvn.streamtube",
                versionName = "1.2.0",
                versionCode = 12,
                appType = AppType.WEB_APP_TO_APK,
                webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                websiteUrl = "https://example.com",
                primaryColorHex = "#EF4444",
                themeColorHex = "#8B5CF6",
                statusBarColorHex = "#1A0B18",
                fullscreenEnabled = true,
                adMobEnabled = true,
                templateId = "tpl_stream_video",
                assetFileCount = 3,
                createdAt = now - 86400000L * 10,
                updatedAt = now - 3600000L * 2
            ),
            ProjectConfig(
                appName = "NovaShop Store",
                packageName = "com.mrvn.novashop",
                versionName = "2.0.1",
                versionCode = 21,
                appType = AppType.BUSINESS_APP,
                webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                primaryColorHex = "#8B5CF6",
                themeColorHex = "#06B6D4",
                adMobEnabled = true,
                iapEnabled = true,
                templateId = "tpl_nova_shop",
                assetFileCount = 3,
                createdAt = now - 86400000L * 9,
                updatedAt = now - 3600000L * 5
            ),
            ProjectConfig(
                appName = "PulseDaily News",
                packageName = "com.mrvn.pulsedaily",
                versionName = "1.4.0",
                versionCode = 14,
                appType = AppType.WEBVIEW_APP,
                webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                primaryColorHex = "#2563EB",
                themeColorHex = "#0EA5E9",
                offlineCacheEnabled = true,
                pullToRefreshEnabled = true,
                templateId = "tpl_pulse_news",
                assetFileCount = 3,
                createdAt = now - 86400000L * 8,
                updatedAt = now - 3600000L * 8
            ),
            ProjectConfig(
                appName = "WaveFM Radio",
                packageName = "com.mrvn.wavefm",
                versionName = "1.1.0",
                versionCode = 11,
                appType = AppType.MUSIC_APP,
                webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                primaryColorHex = "#7C3AED",
                themeColorHex = "#22D3EE",
                permNotifications = true,
                templateId = "tpl_wave_radio",
                assetFileCount = 3,
                createdAt = now - 86400000L * 7,
                updatedAt = now - 3600000L * 12
            ),
            ProjectConfig(
                appName = "PixelQuest Arcade",
                packageName = "com.mrvn.pixelquest",
                versionName = "1.0.5",
                versionCode = 5,
                appType = AppType.GAME_WEB_APP,
                webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                primaryColorHex = "#A855F7",
                themeColorHex = "#06B6D4",
                fullscreenEnabled = true,
                orientation = ScreenOrientation.LANDSCAPE,
                templateId = "tpl_pixelquest",
                assetFileCount = 3,
                createdAt = now - 86400000L * 6,
                updatedAt = now - 3600000L * 18
            ),
            ProjectConfig(
                appName = "EduCampus Portal",
                packageName = "com.mrvn.educampus",
                versionName = "1.3.2",
                versionCode = 13,
                appType = AppType.EBOOK_APP,
                webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                primaryColorHex = "#2563EB",
                themeColorHex = "#10B981",
                fileUploadEnabled = true,
                downloadManagerEnabled = true,
                templateId = "tpl_educampus",
                assetFileCount = 3,
                createdAt = now - 86400000L * 5,
                updatedAt = now - 86400000L * 1
            ),
            ProjectConfig(
                appName = "GraceConnect Hub",
                packageName = "com.mrvn.graceconnect",
                versionName = "1.0.8",
                versionCode = 8,
                appType = AppType.BUSINESS_APP,
                webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                primaryColorHex = "#7C3AED",
                themeColorHex = "#F59E0B",
                templateId = "tpl_grace_church",
                assetFileCount = 3,
                createdAt = now - 86400000L * 4,
                updatedAt = now - 86400000L * 2
            ),
            ProjectConfig(
                appName = "ShortReels Feed",
                packageName = "com.mrvn.shortreels",
                versionName = "1.5.0",
                versionCode = 15,
                appType = AppType.WEB_APP_TO_APK,
                webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                primaryColorHex = "#EC4899",
                themeColorHex = "#3B82F6",
                permCamera = true,
                permMicrophone = true,
                templateId = "tpl_short_reels",
                assetFileCount = 3,
                createdAt = now - 86400000L * 3,
                updatedAt = now - 86400000L * 2
            ),
            ProjectConfig(
                appName = "DevFolio Pro",
                packageName = "com.mrvn.devfolio",
                versionName = "1.0.2",
                versionCode = 2,
                appType = AppType.HTML_TO_APK,
                webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                primaryColorHex = "#8B5CF6",
                themeColorHex = "#38BDF8",
                templateId = "tpl_devfolio",
                assetFileCount = 3,
                createdAt = now - 86400000L * 2,
                updatedAt = now - 86400000L * 1
            ),
            ProjectConfig(
                appName = "AuraMart Market",
                packageName = "com.mrvn.auramart",
                versionName = "2.1.0",
                versionCode = 21,
                appType = AppType.BUSINESS_APP,
                webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                primaryColorHex = "#9333EA",
                themeColorHex = "#F59E0B",
                adMobEnabled = true,
                templateId = "tpl_auramart_ecom",
                assetFileCount = 3,
                createdAt = now - 86400000L * 2,
                updatedAt = now - 3600000L * 20
            ),
            ProjectConfig(
                appName = "PageTurner Reader",
                packageName = "com.mrvn.pageturner",
                versionName = "1.1.4",
                versionCode = 11,
                appType = AppType.EBOOK_APP,
                webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                primaryColorHex = "#6D28D9",
                themeColorHex = "#14B8A6",
                templateId = "tpl_pageturner",
                assetFileCount = 3,
                createdAt = now - 86400000L * 1,
                updatedAt = now - 3600000L * 10
            ),
            ProjectConfig(
                appName = "NexChat Community",
                packageName = "com.mrvn.nexchat",
                versionName = "1.0.9",
                versionCode = 9,
                appType = AppType.WEB_APP_TO_APK,
                webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                primaryColorHex = "#6366F1",
                themeColorHex = "#10B981",
                permNotifications = true,
                templateId = "tpl_nex_chat",
                assetFileCount = 3,
                createdAt = now - 3600000L * 14,
                updatedAt = now - 3600000L * 4
            )
        )
    }

    val guideArticles: List<GuideArticle> = listOf(
        GuideArticle(
            id = "art_webview",
            title = "Converting Responsive Websites into Fast Android APKs",
            category = "WebView Engine",
            readMinutes = 3,
            summary = "Configure JavaScript, DOM Storage, Offline Cache, and custom User Agents for app-like speed.",
            body = "Modern WebView apps feel native when DOM Storage, offline cache fallback, and Pull-to-Refresh are properly configured. Enable External Links in Browser so third-party checkout or social links open cleanly outside your app shell, while Deep Links route custom URL schemes directly into MainActivity."
        ),
        GuideArticle(
            id = "art_htmlzip",
            title = "Packaging Offline HTML5, CSS & ZIP Bundles",
            category = "HTML / ZIP Builder",
            readMinutes = 4,
            summary = "How MRVN auto-extracts your ZIP bundle into /assets and wires relative scripts safely.",
            body = "Export your static web app or HTML5 game as a .zip with index.html at the root. MRVN APK Builder Pro extracts all stylesheets, scripts, and media into the Android assets directory with path-traversal protection and lets you preview or tweak every file inside the Code Editor before packaging."
        ),
        GuideArticle(
            id = "art_signing",
            title = "Debug vs Release Keystores & SHA-256 Fingerprints",
            category = "Build & Signing",
            readMinutes = 4,
            summary = "Understand why consistent RSA-2048 signing keys matter for updates and API integrations.",
            body = "Every Android release requires a consistent signing certificate. MRVN automatically provisions 2048-bit RSA debug and release keypairs, computes SHA-256 and SHA-1 fingerprints, and generates MANIFEST.MF, MRVN.SF, and MRVN.RSA signature blocks during the Signing phase."
        ),
        GuideArticle(
            id = "art_admob",
            title = "AdMob Banner, Interstitial & Rewarded Placement Tips",
            category = "Monetization",
            readMinutes = 3,
            summary = "Keep ads policy-compliant while maximizing revenue with clean layout anchoring.",
            body = "Anchor Banner ads below your SwipeRefreshLayout so content never overlaps touch controls. Always test with Google's official sample Ad Unit IDs before swapping in your production AdMob IDs, and ensure your app content follows AdSense & Google Play family/content guidelines."
        ),
        GuideArticle(
            id = "art_permissions",
            title = "Least-Privilege Permissions in AndroidManifest.xml",
            category = "Play Policy",
            readMinutes = 3,
            summary = "Only enable Camera, Location, Microphone, or Notifications when your WebView actually needs them.",
            body = "Google Play reviews unused permissions strictly. Use the Permissions Manager checkboxes to include only what your project requires—for example, Internet and Notifications for a news app, or Camera and Microphone for a media uploader."
        ),
        GuideArticle(
            id = "art_studio_export",
            title = "Exporting Full Android Studio Projects from MRVN",
            category = "Pro Workflow",
            readMinutes = 2,
            summary = "Take any template or WebView build directly into Android Studio via the Studio Project ZIP.",
            body = "Every build in MRVN APK Builder Pro generates both a signed/unsigned APK archive and a complete Android Studio project ZIP containing settings.gradle, build.gradle, MainActivity.java, AndroidManifest.xml, XML layouts, and your extracted assets."
        )
    )
}

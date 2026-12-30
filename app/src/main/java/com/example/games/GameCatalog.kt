package com.example.games

import com.example.data.AchievementBadge
import com.example.data.GameCategory
import com.example.data.GameEngineType
import com.example.data.PlayZoneGame
import com.example.data.SchoolLesson

object GameCatalog {

    val allGames: List<PlayZoneGame> = listOf(
        // --- 0. ARCADE & UNLIMITED (आर्केड र अनलिमिटेड खेलहरू) ---
        PlayZoneGame(
            id = "arcade_fruit_snake",
            titleNe = "फलफूल सर्प खेल (Snake)",
            titleEn = "Classic Fruit Snake",
            subtitleNe = "फलफूल खाँदै सर्प ठूलो बनाऔँ • अनलिमिटेड!",
            emoji = "🐍",
            category = GameCategory.ARCADE,
            engineType = GameEngineType.SNAKE,
            voiceIntroNe = "फलफूल सर्प खेल सुरु भयो! स्वाइप वा बटन थिचेर फलफूल खानुहोस्।",
            isUnlimited = true
        ),
        PlayZoneGame(
            id = "arcade_abc_snake",
            titleNe = "ABC अक्षर सर्प",
            titleEn = "ABC Letter Snake",
            subtitleNe = "A, B, C... खाँदै अङ्ग्रेजी सिकौँ!",
            emoji = "🟩",
            category = GameCategory.ARCADE,
            engineType = GameEngineType.SNAKE,
            voiceIntroNe = "ए बि सी अक्षर सर्प खेल! सही क्रममा अक्षर खाँदै अघि बढ्नुहोस्।",
            isUnlimited = true
        ),
        PlayZoneGame(
            id = "arcade_number_snake",
            titleNe = "संख्या सर्प खेल (१–१००)",
            titleEn = "Number Snake 1–100",
            subtitleNe = "गन्ती खाँदै स्कोर बढाऔँ!",
            emoji = "🐛",
            category = GameCategory.ARCADE,
            engineType = GameEngineType.SNAKE,
            voiceIntroNe = "संख्या सर्प खेल! गन्ती खाएर लामो सर्प बनाउनुहोस्।",
            isUnlimited = true
        ),
        PlayZoneGame(
            id = "arcade_balloon_pop",
            titleNe = "बेलुन फुटाउने खेल",
            titleEn = "Balloon Pop Arcade",
            subtitleNe = "सही अक्षर/संख्या भएको बेलुन फुटालौँ!",
            emoji = "🎈",
            category = GameCategory.ARCADE,
            engineType = GameEngineType.BALLOON_POP,
            voiceIntroNe = "बेलुन फुटाउने खेल! छिट्टै मिल्ने बेलुन थिच्नुहोस्।",
            isUnlimited = true
        ),
        PlayZoneGame(
            id = "arcade_color_balloon",
            titleNe = "रङ्गीन बेलुन दौड",
            titleEn = "Color Balloon Tap",
            subtitleNe = "जति सक्दो छिटो सही रङ ट्याप गरौँ!",
            emoji = "🫧",
            category = GameCategory.ARCADE,
            engineType = GameEngineType.BALLOON_POP,
            voiceIntroNe = "रङ्गीन बेलुन दौड! भनिएको रङको बेलुन फुटाल्नुहोस्।",
            isUnlimited = true
        ),
        PlayZoneGame(
            id = "arcade_tic_tac_toe",
            titleNe = "काँटा-गोलो (Tic-Tac-Toe)",
            titleEn = "Tic-Tac-Toe Buddy",
            subtitleNe = "स्मार्ट साथीसँग अनलिमिटेड म्याच!",
            emoji = "⭕",
            category = GameCategory.ARCADE,
            engineType = GameEngineType.TIC_TAC_TOE,
            voiceIntroNe = "काँटा गोलो खेल! एउटै लाइनमा तीनवटा चिन्ह मिलाउनुहोस्।",
            isUnlimited = true
        ),
        PlayZoneGame(
            id = "arcade_catch_fruits",
            titleNe = "फलफूल समात्ने खेल",
            titleEn = "Fruit Catcher",
            subtitleNe = "टोकरी चलाएर फलफूल समातौँ!",
            emoji = "🧺",
            category = GameCategory.ARCADE,
            engineType = GameEngineType.CATCH_GAME,
            voiceIntroNe = "फलफूल समात्ने खेल! टोकरी सार्दै मिठा फलफूल समात्नुहोस्।",
            isUnlimited = true
        ),
        PlayZoneGame(
            id = "arcade_catch_stars",
            titleNe = "स्टार वर्षा (Star Catch)",
            titleEn = "Star Rain Catcher",
            subtitleNe = "आकाशबाट झरेका स्टार समातौँ!",
            emoji = "🌠",
            category = GameCategory.ARCADE,
            engineType = GameEngineType.CATCH_GAME,
            voiceIntroNe = "स्टार वर्षा खेल! चम्किला स्टारहरू समातेर अंक बढाउनुहोस्।",
            isUnlimited = true
        ),
        PlayZoneGame(
            id = "arcade_endless_math",
            titleNe = "अनलिमिटेड गणित दौड",
            titleEn = "Endless Math Streak",
            subtitleNe = "नसकिने हिसाब चुनौती (३ मुटु)!",
            emoji = "♾️",
            category = GameCategory.ARCADE,
            engineType = GameEngineType.ENDLESS_QUIZ,
            voiceIntroNe = "अनलिमिटेड गणित दौड! लगातार सही उत्तर दिएर रेकर्ड बनाउनुहोस्।",
            isUnlimited = true
        ),
        PlayZoneGame(
            id = "arcade_music_piano",
            titleNe = "रङ्गीन पियानो खेल",
            titleEn = "Rainbow Piano Memory",
            subtitleNe = "सङ्गीतको धुन सुनेर दोहोर्याऔँ!",
            emoji = "🎹",
            category = GameCategory.ARCADE,
            engineType = GameEngineType.MUSIC_PIANO,
            voiceIntroNe = "रङ्गीन पियानो खेल! चम्किएको बटन क्रममा थिचेर धुन बनाउनुहोस्।",
            isUnlimited = true
        ),
        PlayZoneGame(
            id = "arcade_ludo_nepal",
            titleNe = "नेपाल लुडो खेल (Ludo)",
            titleEn = "Classic Nepal Ludo",
            subtitleNe = "बोट वा २ खेलाडीसँग रमाइलो लुडो!",
            emoji = "🎲",
            category = GameCategory.ARCADE,
            engineType = GameEngineType.LUDO,
            voiceIntroNe = "नेपाल लुडो खेलमा स्वागत छ! पासा घुमाउनुहोस् र सबै गोटी घर पुर्‍याउनुहोस्।",
            isUnlimited = true
        ),

        // --- 1. NEPALI LEARNING (नेपाली सिकाइ) ---
        PlayZoneGame(
            id = "nepali_swar_vyanjan",
            titleNe = "नेपाली स्वर र व्यञ्जन",
            titleEn = "Nepali Swar & Vyanjan",
            subtitleNe = "अ आ इ र क ख ग चिनौँ",
            emoji = "अआ",
            category = GameCategory.NEPALI,
            engineType = GameEngineType.QUIZ,
            voiceIntroNe = "नेपाली स्वर र व्यञ्जन खेलमा स्वागत छ! सही अक्षर छान्नुहोस्।"
        ),
        PlayZoneGame(
            id = "nepali_akshar_chinne",
            titleNe = "अक्षर चिन्ने खेल",
            titleEn = "Letter Recognition",
            subtitleNe = "सही नेपाली अक्षर छानौँ",
            emoji = "कख",
            category = GameCategory.NEPALI,
            engineType = GameEngineType.QUIZ,
            voiceIntroNe = "अक्षर चिन्ने खेल सुरु भयो! ध्यान दिएर सही अक्षर छान्नुहोस्।"
        ),
        PlayZoneGame(
            id = "nepali_shabda_milaune",
            titleNe = "शब्द मिलाउने खेल",
            titleEn = "Nepali Word Builder",
            subtitleNe = "अक्षर जोडेर शब्द बनाऔँ",
            emoji = "📝",
            category = GameCategory.NEPALI,
            engineType = GameEngineType.SPELLING_BUILDER,
            voiceIntroNe = "शब्द मिलाउने खेल! अक्षर थिचेर सही नेपाली शब्द बनाउनुहोस्।"
        ),
        PlayZoneGame(
            id = "nepali_chitra_akshar",
            titleNe = "चित्रसँग अक्षर मिलाउने",
            titleEn = "Picture & Letter Match",
            subtitleNe = "चित्र र सुरुको अक्षर जोडौँ",
            emoji = "🖼️",
            category = GameCategory.NEPALI,
            engineType = GameEngineType.MATCH_PAIRS,
            voiceIntroNe = "चित्रसँग अक्षर मिलाउने खेल! प्रत्येक चित्रलाई मिल्ने अक्षरसँग जोड्नुहोस्।"
        ),
        PlayZoneGame(
            id = "nepali_endless_quiz",
            titleNe = "अनलिमिटेड नेपाली क्विज",
            titleEn = "Endless Nepali Challenge",
            subtitleNe = "लगातार नेपाली प्रश्न खेलौँ!",
            emoji = "🇳🇵",
            category = GameCategory.NEPALI,
            engineType = GameEngineType.ENDLESS_QUIZ,
            voiceIntroNe = "अनलिमिटेड नेपाली क्विज सुरु भयो! धेरै भन्दा धेरै सही उत्तर दिनुहोस्।",
            isUnlimited = true
        ),

        // --- 2. ENGLISH LEARNING (अङ्ग्रेजी सिकाइ) ---
        PlayZoneGame(
            id = "english_abc",
            titleNe = "ABC वर्णमाला खेल",
            titleEn = "ABC Alphabet Game",
            subtitleNe = "A देखि Z सम्म सिकौँ",
            emoji = "🔤",
            category = GameCategory.ENGLISH,
            engineType = GameEngineType.QUIZ,
            voiceIntroNe = "ए बि सी वर्णमाला खेल! सही अङ्ग्रेजी अक्षर छान्नुहोस्।"
        ),
        PlayZoneGame(
            id = "english_capital_small",
            titleNe = "ठूलो र सानो अक्षर",
            titleEn = "Capital & Small Letters",
            subtitleNe = "A-a, B-b जोडी मिलाऔँ",
            emoji = "Aa",
            category = GameCategory.ENGLISH,
            engineType = GameEngineType.MATCH_PAIRS,
            voiceIntroNe = "ठूलो र सानो अक्षर मिलाउने खेल! मिल्ने जोडी छान्नुहोस्।"
        ),
        PlayZoneGame(
            id = "english_word_matching",
            titleNe = "अङ्ग्रेजी शब्द मिलान",
            titleEn = "Word Matching",
            subtitleNe = "चित्र र अङ्ग्रेजी शब्द जोडौँ",
            emoji = "📖",
            category = GameCategory.ENGLISH,
            engineType = GameEngineType.MATCH_PAIRS,
            voiceIntroNe = "अङ्ग्रेजी शब्द मिलान खेल! चित्रसँग सही अङ्ग्रेजी शब्द जोड्नुहोस्।"
        ),
        PlayZoneGame(
            id = "english_spelling",
            titleNe = "हिज्जे खेल (Spelling)",
            titleEn = "Spelling Games",
            subtitleNe = "अक्षर जोडेर Spelling बनाऔँ",
            emoji = "✏️",
            category = GameCategory.ENGLISH,
            engineType = GameEngineType.SPELLING_BUILDER,
            voiceIntroNe = "हिज्जे खेल! सही क्रममा अक्षर थिचेर शब्द पूरा गर्नुहोस्।"
        ),
        PlayZoneGame(
            id = "english_endless_quiz",
            titleNe = "अनलिमिटेड ABC दौड",
            titleEn = "Endless English Streak",
            subtitleNe = "नसकिने अङ्ग्रेजी चुनौती!",
            emoji = "🚀",
            category = GameCategory.ENGLISH,
            engineType = GameEngineType.ENDLESS_QUIZ,
            voiceIntroNe = "अनलिमिटेड अङ्ग्रेजी दौड! लगातार सही उत्तर दिएर स्टार जित्नुहोस्।",
            isUnlimited = true
        ),

        // --- 3. MATHEMATICS (गणित खेल) ---
        PlayZoneGame(
            id = "math_counting",
            titleNe = "गन्ती खेल १–१००",
            titleEn = "Number Counting 1–100",
            subtitleNe = "संख्या गनौँ र चिनौँ",
            emoji = "🔢",
            category = GameCategory.MATH,
            engineType = GameEngineType.QUIZ,
            voiceIntroNe = "गन्ती खेल सुरु भयो! संख्या गनेर सही उत्तर छान्नुहोस्।"
        ),
        PlayZoneGame(
            id = "math_add_sub",
            titleNe = "जोड र घटाउ",
            titleEn = "Addition & Subtraction",
            subtitleNe = "+ र − सजिलै सिकौँ",
            emoji = "➕",
            category = GameCategory.MATH,
            engineType = GameEngineType.QUIZ,
            voiceIntroNe = "जोड र घटाउ खेल! हिसाब गरेर सही उत्तर छान्नुहोस्।"
        ),
        PlayZoneGame(
            id = "math_multiplication",
            titleNe = "गुणन खेल (Times Table)",
            titleEn = "Multiplication",
            subtitleNe = "दुना र गुणन अभ्यास",
            emoji = "✖️",
            category = GameCategory.MATH,
            engineType = GameEngineType.QUIZ,
            voiceIntroNe = "गुणन खेल! सही गुणनफल छान्नुहोस्।"
        ),
        PlayZoneGame(
            id = "math_shapes_patterns",
            titleNe = "आकार र ढाँचा",
            titleEn = "Shapes & Patterns",
            subtitleNe = "क्रम र आकार पत्ता लगाऔँ",
            emoji = "🔺",
            category = GameCategory.MATH,
            engineType = GameEngineType.QUIZ,
            voiceIntroNe = "आकार र ढाँचा खेल! खाली ठाउँमा आउने आकार छान्नुहोस्।"
        ),
        PlayZoneGame(
            id = "math_number_puzzle",
            titleNe = "संख्या पजल",
            titleEn = "Number Puzzle",
            subtitleNe = "संख्याहरू क्रममा मिलाऔँ",
            emoji = "🧩",
            category = GameCategory.MATH,
            engineType = GameEngineType.PICTURE_PUZZLE,
            voiceIntroNe = "संख्या पजल! दुईवटा बक्स थिचेर सानादेखि ठूला संख्या क्रममा मिलाउनुहोस्।"
        ),

        // --- 4. FUN LEARNING (रमाइलो सिकाइ) ---
        PlayZoneGame(
            id = "fun_animals",
            titleNe = "जनावर चिनौँ",
            titleEn = "Animal Identification",
            subtitleNe = "जनावर र तिनको आवाज",
            emoji = "🐘",
            category = GameCategory.FUN,
            engineType = GameEngineType.QUIZ,
            voiceIntroNe = "जनावर चिनौँ खेल! चित्र र प्रश्न हेरेर सही जनावर छान्नुहोस्।"
        ),
        PlayZoneGame(
            id = "fun_fruits_veggies",
            titleNe = "फलफूल र तरकारी",
            titleEn = "Fruits & Vegetables",
            subtitleNe = "स्वस्थ खाना चिनौँ",
            emoji = "🍎",
            category = GameCategory.FUN,
            engineType = GameEngineType.QUIZ,
            voiceIntroNe = "फलफूल र तरकारी खेल! सही फलफूल वा तरकारी छान्नुहोस्।"
        ),
        PlayZoneGame(
            id = "fun_colors_shapes",
            titleNe = "रङ र आकार चिनौँ",
            titleEn = "Colors & Shapes",
            subtitleNe = "रङ्गीचङ्गी संसार सिकौँ",
            emoji = "🎨",
            category = GameCategory.FUN,
            engineType = GameEngineType.QUIZ,
            voiceIntroNe = "रङ र आकार चिनौँ खेल! सही रङ वा आकार छान्नुहोस्।"
        ),
        PlayZoneGame(
            id = "fun_memory_cards",
            titleNe = "स्मरण कार्ड मिलान",
            titleEn = "Memory Card Matching",
            subtitleNe = "मिल्ने जोडी कार्ड खोजौँ",
            emoji = "🃏",
            category = GameCategory.FUN,
            engineType = GameEngineType.MEMORY_MATCH,
            voiceIntroNe = "स्मरण कार्ड मिलान खेल! कार्ड पल्टाएर मिल्ने जोडी पत्ता लगाउनुहोस्।"
        ),
        PlayZoneGame(
            id = "fun_picture_puzzle",
            titleNe = "चित्र पजल खेल",
            titleEn = "Picture Puzzle",
            subtitleNe = "टुक्रा मिलाएर चित्र बनाऔँ",
            emoji = "🖼️",
            category = GameCategory.FUN,
            engineType = GameEngineType.PICTURE_PUZZLE,
            voiceIntroNe = "चित्र पजल खेल! टुक्राहरू साटासाट गरेर पूरा चित्र मिलाउनुहोस्।"
        ),
        PlayZoneGame(
            id = "fun_drag_drop",
            titleNe = "तानौँ र राखौँ (Drag & Drop)",
            titleEn = "Drag & Drop Sorting",
            subtitleNe = "सही बाकसमा वस्तु राखौँ",
            emoji = "🧺",
            category = GameCategory.FUN,
            engineType = GameEngineType.MATCH_PAIRS,
            voiceIntroNe = "तानौँ र राखौँ खेल! प्रत्येक वस्तुलाई मिल्ने समूहसँग जोड्नुहोस्।"
        ),
        PlayZoneGame(
            id = "fun_gk_quiz",
            titleNe = "सामान्य ज्ञान हाजिरीजवाफ",
            titleEn = "General Knowledge Quiz",
            subtitleNe = "नेपाल र विश्वका रमाइला कुरा",
            emoji = "🌍",
            category = GameCategory.FUN,
            engineType = GameEngineType.QUIZ,
            voiceIntroNe = "सामान्य ज्ञान खेल! रमाइला प्रश्नहरूको सही उत्तर दिनुहोस्।"
        ),
    )

    val badges: List<AchievementBadge> = listOf(
        AchievementBadge("first_star", "पहिलो तारा", "First Star", "पहिलो स्टार जित्नुभयो!", "⭐"),
        AchievementBadge("first_game", "खेल सुरुवात", "First Game", "पहिलो खेल सफलतापूर्वक पूरा गर्नुभयो।", "🎮"),
        AchievementBadge("arcade_champ", "आर्केड च्याम्पियन", "Arcade Champ", "सर्प वा आर्केड खेल खेलेर अंक जित्नुभयो।", "🐍"),
        AchievementBadge("perfect_score", "शतप्रतिशत सही!", "Perfect Score", "कुनै खेलमा सबै उत्तर सही दिनुभयो।", "🏆"),
        AchievementBadge("daily_champion", "दैनिक विजेता", "Daily Champion", "आजको दैनिक चुनौती (३ खेल) पूरा गर्नुभयो।", "🔥"),
        AchievementBadge("nepali_hero", "नेपाली नायक", "Nepali Hero", "नेपाली सिकाइको खेल पूरा गर्नुभयो।", "🇳🇵"),
        AchievementBadge("abc_explorer", "ABC खोजकर्ता", "ABC Explorer", "अङ्ग्रेजी सिकाइको खेल पूरा गर्नुभयो।", "🔤"),
        AchievementBadge("math_wizard", "गणित जादुगर", "Math Wizard", "गणित खेलमा उत्कृष्ट प्रदर्शन गर्नुभयो।", "🧮"),
        AchievementBadge("smart_reader", "मेधावी पाठक", "Smart Reader", "स्मार्ट किड्स गेमको पाठ पूरा गर्नुभयो।", "📚"),
        AchievementBadge("star_collector_25", "२५ स्टार संग्रहकर्ता", "25 Stars Club", "जम्मा २५ स्टार जम्मा गर्नुभयो।", "🌟"),
        AchievementBadge("super_scholar_75", "महान विद्यार्थी", "Super Scholar", "जम्मा ७५ स्टार पार गर्नुभयो।", "👑"),
        AchievementBadge("legend_150", "सुपर लेजेन्ड १५०", "Super Legend", "जम्मा १५० स्टार पार गर्नुभयो!", "💎"),
        AchievementBadge("all_rounder", "सर्वोत्कृष्ट खेलाडी", "All Rounder", "८ भन्दा बढी फरक खेलहरू पूरा गर्नुभयो।", "🚀"),
    )

    val schoolLessons: List<SchoolLesson> = listOf(
        SchoolLesson(
            id = "lesson_nepali_1",
            subjectNe = "नेपाली",
            titleNe = "पाठ १: स्वर वर्ण (अ – अः)",
            titleEn = "Lesson 1: Nepali Vowels",
            emoji = "📕",
            summaryNe = "नेपाली भाषामा अ, आ, इ, ई, उ, ऊ, ऋ, ए, ऐ, ओ, औ, अं, अः स्वर वर्ण हुन्। यिनको सहायताले शुद्ध उच्चारण गरिन्छ।",
            keyPointsNe = listOf(
                "अ बाट अनार 🍎 र आ बाट आमा ❤️",
                "इ बाट इँटा 🧱 र ई बाट ईश्वर ✨",
                "उ बाट उल्लू 🦉 र ऊ बाट ऊन 🧶"
            ),
            linkedGameId = "nepali_swar_vyanjan"
        ),
        SchoolLesson(
            id = "lesson_english_1",
            subjectNe = "English",
            titleNe = "Lesson 2: Vowels & Alphabet",
            titleEn = "A, E, I, O, U & ABC",
            emoji = "📘",
            summaryNe = "अङ्ग्रेजी वर्णमालामा २६ अक्षर हुन्छन्। तीमध्ये A, E, I, O, U पाँचवटा Vowels हुन्।",
            keyPointsNe = listOf(
                "Capital Letters: A B C D E F G...",
                "Small Letters: a b c d e f g...",
                "5 Vowels: A, E, I, O, U"
            ),
            linkedGameId = "english_abc"
        ),
        SchoolLesson(
            id = "lesson_math_1",
            subjectNe = "गणित",
            titleNe = "पाठ ३: संख्या र जोड-घटाउ",
            titleEn = "Numbers, Addition & Subtraction",
            emoji = "📗",
            summaryNe = "वस्तुहरू गनेर संख्या चिनिन्छ। दुई संख्या मिलाउँदा जोड (+) र कम गर्दा घटाउ (−) हुन्छ।",
            keyPointsNe = listOf(
                "गन्ती: १, २, ३, ४, ५ ... १००",
                "जोड उदाहरण: ३ + २ = ५",
                "घटाउ उदाहरण: ५ − २ = ३"
            ),
            linkedGameId = "arcade_fruit_snake"
        ),
        SchoolLesson(
            id = "lesson_science_1",
            subjectNe = "हाम्रो सेरोफेरो",
            titleNe = "पाठ ४: जनावर र फलफूल",
            titleEn = "Animals & Healthy Fruits",
            emoji = "📙",
            summaryNe = "हाम्रो वरिपरि घरपालुवा र जङ्गली जनावर पाइन्छन्। ताजा फलफूल र हरियो तरकारीले हामीलाई बलियो बनाउँछ।",
            keyPointsNe = listOf(
                "घरपालुवा जनावर: गाई 🐄, कुकुर 🐶, बिरालो 🐱",
                "जङ्गली जनावर: सिंह 🦁, हात्ती 🐘, बाघ 🐯",
                "स्वस्थ फलफूल: स्याउ 🍎, केरा 🍌, आँप 🥭"
            ),
            linkedGameId = "arcade_catch_fruits"
        ),
    )

    fun findGame(id: String): PlayZoneGame? = allGames.firstOrNull { it.id == id }
    fun findBadge(id: String): AchievementBadge? = badges.firstOrNull { it.id == id }
}

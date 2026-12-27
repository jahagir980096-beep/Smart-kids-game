package com.example.games

import com.example.data.GameDifficulty
import kotlin.random.Random

object GameQuestionGenerator {

    fun generateQuiz(gameId: String, difficulty: GameDifficulty): List<QuizQuestion> {
        val count = when (difficulty) {
            GameDifficulty.EASY -> 5
            GameDifficulty.MEDIUM -> 6
            GameDifficulty.HARD -> 7
        }
        return when (gameId) {
            "nepali_swar_vyanjan" -> nepaliSwarVyanjan(difficulty).shuffled().take(count)
            "nepali_akshar_chinne" -> nepaliAksharChinne(difficulty).shuffled().take(count)
            "english_abc" -> englishAbc(difficulty).shuffled().take(count)
            "math_counting" -> generateCountingQuestions(difficulty, count)
            "math_add_sub" -> generateAddSubQuestions(difficulty, count)
            "math_multiplication" -> generateMultiplicationQuestions(difficulty, count)
            "math_shapes_patterns" -> shapesAndPatterns(difficulty).shuffled().take(count)
            "fun_animals" -> animalsQuestions(difficulty).shuffled().take(count)
            "fun_fruits_veggies" -> fruitsVeggiesQuestions(difficulty).shuffled().take(count)
            "fun_colors_shapes" -> colorsShapesQuestions(difficulty).shuffled().take(count)
            "fun_gk_quiz" -> gkQuestions(difficulty).shuffled().take(count)
            else -> nepaliSwarVyanjan(difficulty).shuffled().take(count)
        }
    }

    fun generateSpellingChallenges(gameId: String, difficulty: GameDifficulty): List<SpellingChallenge> {
        val count = when (difficulty) {
            GameDifficulty.EASY -> 4
            GameDifficulty.MEDIUM -> 5
            GameDifficulty.HARD -> 6
        }
        return when (gameId) {
            "nepali_shabda_milaune" -> nepaliWordBuilderPool(difficulty).shuffled().take(count)
            "english_spelling" -> englishSpellingPool(difficulty).shuffled().take(count)
            else -> englishSpellingPool(difficulty).shuffled().take(count)
        }
    }

    fun generateMatchPairs(gameId: String, difficulty: GameDifficulty): List<MatchPairItem> {
        val count = when (difficulty) {
            GameDifficulty.EASY -> 4
            GameDifficulty.MEDIUM -> 5
            GameDifficulty.HARD -> 6
        }
        val pool = when (gameId) {
            "nepali_chitra_akshar" -> listOf(
                MatchPairItem("m1", "आँप", "🥭", "आ"),
                MatchPairItem("m2", "हात्ती", "🐘", "ह"),
                MatchPairItem("m3", "माछा", "🐟", "म"),
                MatchPairItem("m4", "घर", "🏠", "घ"),
                MatchPairItem("m5", "कमल", "🪷", "क"),
                MatchPairItem("m6", "सूर्य", "☀️", "स"),
                MatchPairItem("m7", "तारा", "⭐", "त"),
                MatchPairItem("m8", "फूल", "🌸", "फ"),
            )
            "english_capital_small" -> listOf(
                MatchPairItem("c1", "A", "🅰️", "a"),
                MatchPairItem("c2", "B", "🅱️", "b"),
                MatchPairItem("c3", "D", "🔷", "d"),
                MatchPairItem("c4", "E", "🟣", "e"),
                MatchPairItem("c5", "G", "🟢", "g"),
                MatchPairItem("c6", "M", "🟡", "m"),
                MatchPairItem("c7", "Q", "🔶", "q"),
                MatchPairItem("c8", "R", "🔴", "r"),
            )
            "english_word_matching" -> listOf(
                MatchPairItem("w1", "स्याउ", "🍎", "Apple"),
                MatchPairItem("w2", "कुकुर", "🐶", "Dog"),
                MatchPairItem("w3", "सूर्य", "☀️", "Sun"),
                MatchPairItem("w4", "किताब", "📚", "Book"),
                MatchPairItem("w5", "माछा", "🐟", "Fish"),
                MatchPairItem("w6", "चन्द्रमा", "🌙", "Moon"),
                MatchPairItem("w7", "रूख", "🌳", "Tree"),
                MatchPairItem("w8", "तारा", "⭐", "Star"),
            )
            "fun_drag_drop" -> listOf(
                MatchPairItem("d1", "सिंह", "🦁", "जनावर (Animal)", "🐾"),
                MatchPairItem("d2", "आँप", "🥭", "फलफूल (Fruit)", "🧺"),
                MatchPairItem("d3", "गाजर", "🥕", "तरकारी (Veggie)", "🥗"),
                MatchPairItem("d4", "माछा", "🐟", "पानीमा बस्ने (Water)", "🌊"),
                MatchPairItem("d5", "चरा", "🐦", "आकाशमा उड्ने (Sky)", "☁️"),
                MatchPairItem("d6", "बस", "🚌", "सवारी (Vehicle)", "🛣️"),
            )
            else -> listOf(
                MatchPairItem("w1", "स्याउ", "🍎", "Apple"),
                MatchPairItem("w2", "कुकुर", "🐶", "Dog"),
                MatchPairItem("w3", "सूर्य", "☀️", "Sun"),
                MatchPairItem("w4", "किताब", "📚", "Book"),
            )
        }
        return pool.shuffled().take(count)
    }

    fun generateMemoryDeck(difficulty: GameDifficulty): List<MemoryCardItem> {
        val pairCount = when (difficulty) {
            GameDifficulty.EASY -> 4
            GameDifficulty.MEDIUM -> 6
            GameDifficulty.HARD -> 8
        }
        val pool = listOf(
            "lion" to ("🦁" to "सिंह"),
            "apple" to ("🍎" to "स्याउ"),
            "sun" to ("☀️" to "सूर्य"),
            "fish" to ("🐟" to "माछा"),
            "rocket" to ("🚀" to "रकेट"),
            "flower" to ("🌸" to "फूल"),
            "butterfly" to ("🦋" to "पुतली"),
            "rainbow" to ("🌈" to "इन्द्रेणी"),
            "elephant" to ("🐘" to "हात्ती"),
            "banana" to ("🍌" to "केरा"),
        ).shuffled().take(pairCount)

        var idCounter = 1
        return pool.flatMap { (key, visual) ->
            listOf(
                MemoryCardItem(idCounter++, key, visual.first, visual.second),
                MemoryCardItem(idCounter++, key, visual.first, visual.second)
            )
        }.shuffled()
    }

    fun generatePuzzleSpec(gameId: String, difficulty: GameDifficulty): PuzzleBoardSpec {
        return if (gameId == "math_number_puzzle") {
            val cols = if (difficulty == GameDifficulty.EASY) 2 else 3
            val total = cols * cols
            val start = when (difficulty) {
                GameDifficulty.EASY -> 1
                GameDifficulty.MEDIUM -> Random.nextInt(1, 15)
                GameDifficulty.HARD -> Random.nextInt(20, 70)
            }
            val step = if (difficulty == GameDifficulty.HARD) 2 else 1
            val tiles = (0 until total).map { idx ->
                val num = start + (idx * step)
                PuzzleTileItem(idx, toNepaliNumber(num), "🔢")
            }
            PuzzleBoardSpec(
                titleNe = "संख्याहरू सानोदेखि ठूलो क्रममा मिलाउनुहोस्!",
                hintNe = "दुईवटा संख्या थिचेर स्थान साटासाट गर्नुहोस्।",
                gridColumns = cols,
                orderedTiles = tiles
            )
        } else {
            val cols = if (difficulty == GameDifficulty.EASY) 2 else 3
            val scenes = if (cols == 2) {
                listOf(
                    PuzzleTileItem(0, "१. आकाश", "☀️"),
                    PuzzleTileItem(1, "२. बादल", "☁️"),
                    PuzzleTileItem(2, "३. हिमाल", "🏔️"),
                    PuzzleTileItem(3, "४. फूलबारी", "🌻"),
                )
            } else {
                listOf(
                    PuzzleTileItem(0, "१. सूर्य", "☀️"),
                    PuzzleTileItem(1, "२. इन्द्रेणी", "🌈"),
                    PuzzleTileItem(2, "३. चरा", "🐦"),
                    PuzzleTileItem(3, "४. हिमाल", "🏔️"),
                    PuzzleTileItem(4, "५. विद्यालय", "🏫"),
                    PuzzleTileItem(5, "६. रूख", "🌳"),
                    PuzzleTileItem(6, "७. नदी", "🌊"),
                    PuzzleTileItem(7, "८. माछा", "🐟"),
                    PuzzleTileItem(8, "९. फूल", "🌺"),
                )
            }
            PuzzleBoardSpec(
                titleNe = "चित्रका टुक्रा १ देखि ${toNepaliNumber(scenes.size)} क्रममा मिलाउनुहोस्!",
                hintNe = "दुईवटा चित्र टुक्रा थिचेर सही ठाउँमा राख्नुहोस्।",
                gridColumns = cols,
                orderedTiles = scenes
            )
        }
    }

    // --- QUIZ POOLS ---

    private fun nepaliSwarVyanjan(difficulty: GameDifficulty): List<QuizQuestion> {
        val base = listOf(
            QuizQuestion("‘अ’ पछि कुन स्वर वर्ण आउँछ?", "अ ➡️ ?", listOf("आ", "इ", "उ", "क"), 0),
            QuizQuestion("‘क’ कुन समूहको अक्षर हो?", "क", listOf("स्वर वर्ण", "व्यञ्जन वर्ण", "अङ्क", "रङ"), 1),
            QuizQuestion("यीमध्ये स्वर वर्ण कुन हो?", "🎵", listOf("क", "म", "इ", "र"), 2),
            QuizQuestion("‘ग’ पछि कुन व्यञ्जन आउँछ?", "क, ख, ग, __", listOf("घ", "च", "ट", "प"), 0),
            QuizQuestion("‘उ’ पछि कुन अक्षर आउँछ?", "अ, आ, इ, ई, उ, __", listOf("ऊ", "ए", "ओ", "अं"), 0),
            QuizQuestion("‘च’ कुन समूहको अक्षर हो?", "च", listOf("व्यञ्जन वर्ण", "स्वर वर्ण", "संख्या", "फलफूल"), 0),
            QuizQuestion("नेपाली वर्णमालाको पहिलो अक्षर कुन हो?", "📖", listOf("आ", "अ", "क", "ख"), 1),
            QuizQuestion("‘प, फ, ब, __’ खाली ठाउँमा के आउँछ?", "✏️", listOf("भ", "य", "ल", "स"), 0),
            QuizQuestion("‘ए’ पछि कुन स्वर आउँछ?", "ए ➡️ ?", listOf("ऐ", "ओ", "औ", "इ"), 0),
        )
        return if (difficulty == GameDifficulty.EASY) base.take(6) else base
    }

    private fun nepaliAksharChinne(difficulty: GameDifficulty): List<QuizQuestion> {
        val base = listOf(
            QuizQuestion("‘आ’ बाट सुरु हुने शब्द कुन हो?", "❤️", listOf("आमा", "घर", "कलम", "माछा"), 0),
            QuizQuestion("‘म’ बाट सुरु हुने शब्द छान्नुहोस्।", "🐟", listOf("कमल", "माछा", "घर", "फल"), 1),
            QuizQuestion("‘क’ बाट सुरु हुने फूल कुन हो?", "🪷", listOf("कमल", "गुलाब", "सूर्यमुखी", "चमेली"), 0),
            QuizQuestion("‘घ’ बाट सुरु हुने चित्र कुन हो?", "🏠", listOf("घडी / घर", "कलम", "तारा", "स्याउ"), 0),
            QuizQuestion("‘ह’ बाट सुरु हुने जनावर कुन हो?", "🐘", listOf("सिंह", "हात्ती", "कुकुर", "बिरालो"), 1),
            QuizQuestion("‘च’ बाट सुरु हुने शब्द छान्नुहोस्।", "🐦", listOf("चरा", "रूख", "पानी", "किताब"), 0),
            QuizQuestion("‘स’ बाट सुरु हुने उज्यालो वस्तु कुन हो?", "☀️", listOf("चन्द्रमा", "सूर्य", "बादल", "पहाड"), 1),
            QuizQuestion("‘प’ बाट सुरु हुने उड्ने कीरा कुन हो?", "🦋", listOf("पुतली", "कमिला", "माछा", "भ्यागुता"), 0),
        )
        return if (difficulty == GameDifficulty.EASY) base.take(6) else base
    }

    private fun englishAbc(difficulty: GameDifficulty): List<QuizQuestion> {
        val base = listOf(
            QuizQuestion("A पछि कुन अक्षर आउँछ? (After A)", "🅰️ ➡️ ?", listOf("B", "C", "D", "E"), 0),
            QuizQuestion("यीमध्ये Vowel कुन हो?", "🔤", listOf("B", "C", "A", "D"), 2),
            QuizQuestion("Apple को पहिलो अक्षर कुन हो?", "🍎", listOf("B", "A", "P", "T"), 1),
            QuizQuestion("C पछि कुन अक्षर आउँछ? (After C)", "A, B, C, __", listOf("A", "B", "D", "F"), 2),
            QuizQuestion("Ball को पहिलो अक्षर कुन हो?", "⚽", listOf("B", "D", "P", "M"), 0),
            QuizQuestion("Cat को पहिलो अक्षर कुन हो?", "🐱", listOf("K", "S", "C", "T"), 2),
            QuizQuestion("यीमध्ये कुन Vowel होइन (Consonant)?", "🔠", listOf("A", "E", "M", "O"), 2),
            QuizQuestion("Z भन्दा ठ्याक्कै अघि कुन अक्षर आउँछ?", "__ , Z", listOf("X", "Y", "W", "V"), 1),
            QuizQuestion("Sun को पहिलो अक्षर कुन हो?", "☀️", listOf("S", "C", "Z", "R"), 0),
        )
        return if (difficulty == GameDifficulty.EASY) base.take(6) else base
    }

    private fun generateCountingQuestions(difficulty: GameDifficulty, count: Int): List<QuizQuestion> {
        val (minVal, maxVal) = when (difficulty) {
            GameDifficulty.EASY -> 1 to 20
            GameDifficulty.MEDIUM -> 15 to 60
            GameDifficulty.HARD -> 50 to 99
        }
        val questions = mutableListOf<QuizQuestion>()
        repeat(count) { i ->
            when (i % 3) {
                0 -> {
                    val n = Random.nextInt(minVal, maxVal)
                    val ans = n + 1
                    val opts = buildUniqueIntOptions(ans, 1, 100)
                    questions.add(
                        QuizQuestion(
                            promptNe = "${toNepaliNumber(n)} ($n) पछि कुन संख्या आउँछ?",
                            visualEmoji = "🔢",
                            options = opts.map { "${toNepaliNumber(it)} ($it)" },
                            correctIndex = opts.indexOf(ans)
                        )
                    )
                }
                1 -> {
                    val countObj = if (difficulty == GameDifficulty.EASY) Random.nextInt(2, 9) else Random.nextInt(4, 12)
                    val emoji = listOf("🍎", "⭐", "🎈", "🦋", "🍌").random()
                    val opts = buildUniqueIntOptions(countObj, 1, 15)
                    questions.add(
                        QuizQuestion(
                            promptNe = "चित्रमा जम्मा कतिवटा छन्? गन्नुहोस्!",
                            visualEmoji = emoji.repeat(countObj),
                            options = opts.map { "${toNepaliNumber(it)} ($it)" },
                            correctIndex = opts.indexOf(countObj)
                        )
                    )
                }
                else -> {
                    val base = Random.nextInt(minVal + 1, maxVal - 1)
                    val opts = buildUniqueIntOptions(base, 1, 100)
                    questions.add(
                        QuizQuestion(
                            promptNe = "${toNepaliNumber(base - 1)}, __, ${toNepaliNumber(base + 1)} खाली ठाउँमा के आउँछ?",
                            visualEmoji = "🎯",
                            options = opts.map { "${toNepaliNumber(it)} ($it)" },
                            correctIndex = opts.indexOf(base)
                        )
                    )
                }
            }
        }
        return questions
    }

    private fun generateAddSubQuestions(difficulty: GameDifficulty, count: Int): List<QuizQuestion> {
        val maxOperand = when (difficulty) {
            GameDifficulty.EASY -> 9
            GameDifficulty.MEDIUM -> 25
            GameDifficulty.HARD -> 50
        }
        return List(count) { idx ->
            val isAddition = idx % 2 == 0
            if (isAddition) {
                val a = Random.nextInt(1, maxOperand)
                val b = Random.nextInt(1, maxOperand)
                val ans = a + b
                val opts = buildUniqueIntOptions(ans, 1, maxOperand * 2 + 5)
                QuizQuestion(
                    promptNe = "${toNepaliNumber(a)} + ${toNepaliNumber(b)} = ?  ($a + $b)",
                    visualEmoji = "➕",
                    options = opts.map { "${toNepaliNumber(it)} ($it)" },
                    correctIndex = opts.indexOf(ans)
                )
            } else {
                val b = Random.nextInt(1, maxOperand)
                val a = Random.nextInt(b, maxOperand + b)
                val ans = a - b
                val opts = buildUniqueIntOptions(ans, 0, maxOperand + 10)
                QuizQuestion(
                    promptNe = "${toNepaliNumber(a)} − ${toNepaliNumber(b)} = ?  ($a − $b)",
                    visualEmoji = "➖",
                    options = opts.map { "${toNepaliNumber(it)} ($it)" },
                    correctIndex = opts.indexOf(ans)
                )
            }
        }
    }

    private fun generateMultiplicationQuestions(difficulty: GameDifficulty, count: Int): List<QuizQuestion> {
        val (maxA, maxB) = when (difficulty) {
            GameDifficulty.EASY -> 5 to 5
            GameDifficulty.MEDIUM -> 9 to 8
            GameDifficulty.HARD -> 12 to 10
        }
        return List(count) {
            val a = Random.nextInt(2, maxA + 1)
            val b = Random.nextInt(1, maxB + 1)
            val ans = a * b
            val opts = buildUniqueIntOptions(ans, 1, maxA * maxB + 10)
            QuizQuestion(
                promptNe = "${toNepaliNumber(a)} × ${toNepaliNumber(b)} = ?  ($a × $b)",
                visualEmoji = "✖️",
                options = opts.map { "${toNepaliNumber(it)} ($it)" },
                correctIndex = opts.indexOf(ans)
            )
        }
    }

    private fun shapesAndPatterns(difficulty: GameDifficulty): List<QuizQuestion> {
        val base = listOf(
            QuizQuestion("क्रम पूरा गर्नुहोस्: 🔴 🔵 🔴 🔵 __", "🔴🔵🔴🔵❓", listOf("🔴", "🟢", "🟡", "🟣"), 0),
            QuizQuestion("त्रिभुज (Triangle) का कतिवटा कुना हुन्छन्?", "🔺", listOf("२", "३", "४", "५"), 1),
            QuizQuestion("क्रम पूरा गर्नुहोस्: ⭐ 🌙 ⭐ 🌙 __", "⭐🌙⭐🌙❓", listOf("☀️", "⭐", "☁️", "🌈"), 1),
            QuizQuestion("चक्का (Wheel) कस्तो आकारको हुन्छ?", "🛞", listOf("गोलो (Circle)", "वर्ग (Square)", "त्रिभुज", "तारा"), 0),
            QuizQuestion("वर्ग (Square) का कतिवटा बराबर भुजा हुन्छन्?", "🟦", listOf("३", "४", "५", "६"), 1),
            QuizQuestion("क्रम पूरा गर्नुहोस्: 🔺 🔺 🟦 🔺 🔺 __", "🔺🔺🟦🔺🔺❓", listOf("🔺", "🟦", "🟢", "⭐"), 1),
            QuizQuestion("किताब प्रायः कस्तो आकारको हुन्छ?", "📘", listOf("आयत (Rectangle)", "गोलो", "त्रिभुज", "शङ्कु"), 0),
        )
        return if (difficulty == GameDifficulty.EASY) base.take(5) else base
    }

    private fun animalsQuestions(difficulty: GameDifficulty): List<QuizQuestion> {
        val base = listOf(
            QuizQuestion("‘म्याउँ म्याउँ’ गर्ने जनावर कुन हो?", "🔊", listOf("🐶 कुकुर", "🐱 बिरालो", "🐄 गाई", "🐘 हात्ती"), 1),
            QuizQuestion("जङ्गलको राजा कुन जनावर हो?", "👑", listOf("🦁 सिंह", "🐐 बाख्रा", "🐰 खरायो", "🐟 माछा"), 0),
            QuizQuestion("हामीलाई दूध दिने जनावर कुन हो?", "🥛", listOf("🐄 गाई", "🦁 सिंह", "🐒 बाँदर", "🐍 सर्प"), 0),
            QuizQuestion("सबैभन्दा लामो घाँटी भएको जनावर कुन हो?", "🌿", listOf("🐘 हात्ती", "🦒 जिराफ", "🐱 बिरालो", "🐶 कुकुर"), 1),
            QuizQuestion("लामो सुँड भएको ठूलो जनावर कुन हो?", "🌳", listOf("🐘 हात्ती", "🐯 बाघ", "🐴 घोडा", "🐑 भेडा"), 0),
            QuizQuestion("पानीमा पौडिने जनावर कुन हो?", "🌊", listOf("🐟 माछा", "🐦 चरा", "🐕 कुकुर", "🐐 बाख्रा"), 0),
            QuizQuestion("नेपालको राष्ट्रिय जनावर कुन हो?", "🇳🇵", listOf("🐄 गाई", "🦁 सिंह", "🐼 पाण्डा", "🦘 कङ्गारु"), 0),
        )
        return if (difficulty == GameDifficulty.EASY) base.take(5) else base
    }

    private fun fruitsVeggiesQuestions(difficulty: GameDifficulty): List<QuizQuestion> {
        val base = listOf(
            QuizQuestion("फलफूलको राजा कुन फललाई भनिन्छ?", "👑", listOf("🥭 आँप", "🥔 आलु", "🧅 प्याज", "🥕 गाजर"), 0),
            QuizQuestion("खरायोलाई मन पर्ने सुन्तला रङको तरकारी कुन हो?", "🐰", listOf("🥕 गाजर", "🍎 स्याउ", "🍌 केरा", "🍇 अङ्गुर"), 0),
            QuizQuestion("पहेँलो लामो मीठो फल कुन हो?", "💛", listOf("🍌 केरा", "🥦 ब्रोकाउली", "🍅 गोलभेँडा", "🥒 काँक्रो"), 0),
            QuizQuestion("यीमध्ये हरियो पातदार तरकारी कुन हो?", "🥗", listOf("🥬 साग / पालुङ्गो", "🍉 तरबुजा", "🍓 स्ट्रबेरी", "🍍 भुइँकटहर"), 0),
            QuizQuestion("रातो रसिलो फल कुन हो?", "❤️", listOf("🍎 स्याउ", "🥔 आलु", "🧄 लसुन", "🌶️ खुर्सानी"), 0),
            QuizQuestion("गर्मीमा खाने बाहिर हरियो भित्र रातो फल कुन हो?", "☀️", listOf("🍉 तरबुजा", "🍌 केरा", "🥕 गाजर", "🌽 मकै"), 0),
            QuizQuestion("माटोमुनि फल्ने तरकारी कुन हो?", "🌱", listOf("🥔 आलु", "🥭 आँप", "🍊 सुन्तला", "🍇 अङ्गुर"), 0),
        )
        return if (difficulty == GameDifficulty.EASY) base.take(5) else base
    }

    private fun colorsShapesQuestions(difficulty: GameDifficulty): List<QuizQuestion> {
        val base = listOf(
            QuizQuestion("हरियो घाँसको रङ कुन हो?", "🌿", listOf("🔴 रातो", "🟢 हरियो", "🔵 नीलो", "⚫ कालो"), 1),
            QuizQuestion("सफा आकाश कस्तो रङको देखिन्छ?", "☁️", listOf("🔵 नीलो", "🟡 पहेँलो", "🟣 बैजनी", "⚫ कालो"), 0),
            QuizQuestion("सूर्यमुखी फूलको रङ कुन हो?", "🌻", listOf("🟡 पहेँलो", "🔵 नीलो", "⚫ कालो", "🟢 हरियो"), 0),
            QuizQuestion("इन्द्रेणीमा कतिवटा रङ हुन्छन्?", "🌈", listOf("५", "६", "७", "८"), 2),
            QuizQuestion("पाकेको गोलभेँडा कुन रङको हुन्छ?", "🍅", listOf("🔴 रातो", "🔵 नीलो", "⚪ सेतो", "🟣 बैजनी"), 0),
            QuizQuestion("दूधको रङ कस्तो हुन्छ?", "🥛", listOf("⚪ सेतो", "🔴 रातो", "🟢 हरियो", "🟡 पहेँलो"), 0),
            QuizQuestion("रातको आकाशमा चम्किने तारा कस्तो आकारको बनाइन्छ?", "✨", listOf("⭐ तारा", "🟦 वर्ग", "🟢 गोलो", "🔺 त्रिभुज"), 0),
        )
        return if (difficulty == GameDifficulty.EASY) base.take(5) else base
    }

    private fun gkQuestions(difficulty: GameDifficulty): List<QuizQuestion> {
        val base = listOf(
            QuizQuestion("नेपालको राजधानी सहर कुन हो?", "🇳🇵", listOf("काठमाडौँ", "पोखरा", "विराटनगर", "बुटवल"), 0),
            QuizQuestion("विश्वको सबैभन्दा अग्लो हिमाल कुन हो?", "🏔️", listOf("सगरमाथा", "माछापुच्छ्रे", "अन्नपूर्ण", "धौलागिरि"), 0),
            QuizQuestion("एक हप्तामा कति दिन हुन्छन्?", "📅", listOf("५ दिन", "६ दिन", "७ दिन", "८ दिन"), 2),
            QuizQuestion("सूर्य कुन दिशाबाट उदाउँछ?", "🌅", listOf("पूर्व", "पश्चिम", "उत्तर", "दक्षिण"), 0),
            QuizQuestion("नेपालको राष्ट्रिय फूल कुन हो?", "🌺", listOf("लालीगुराँस", "गुलाब", "सयपत्री", "कमल"), 0),
            QuizQuestion("हामी सास फेर्न कुन हावा लिन्छौँ?", "🌬️", listOf("अक्सिजन", "धुवाँ", "पानी", "माटो"), 0),
            QuizQuestion("नेपालको राष्ट्रिय पक्षी कुन हो?", "🦚", listOf("डाँफे", "काग", "परेवा", "सुगा"), 0),
        )
        return if (difficulty == GameDifficulty.EASY) base.take(5) else base
    }

    // --- SPELLING POOLS ---

    private fun nepaliWordBuilderPool(difficulty: GameDifficulty): List<SpellingChallenge> {
        val easy = listOf(
            SpellingChallenge("‘आमा’ शब्द बनाउनुहोस्", "👩‍👧", listOf("आ", "मा"), listOf("क", "ल")),
            SpellingChallenge("‘घर’ शब्द बनाउनुहोस्", "🏠", listOf("घ", "र"), listOf("म", "स")),
            SpellingChallenge("‘फल’ शब्द बनाउनुहोस्", "🍎", listOf("फ", "ल"), listOf("न", "त")),
            SpellingChallenge("‘माछा’ शब्द बनाउनुहोस्", "🐟", listOf("मा", "छा"), listOf("क", "र")),
            SpellingChallenge("‘फूल’ शब्द बनाउनुहोस्", "🌸", listOf("फू", "ल"), listOf("घ", "म")),
        )
        val mediumHard = listOf(
            SpellingChallenge("‘कमल’ शब्द बनाउनुहोस्", "🪷", listOf("क", "म", "ल"), listOf("र", "स")),
            SpellingChallenge("‘कलम’ शब्द बनाउनुहोस्", "🖊️", listOf("क", "ल", "म"), listOf("त", "न")),
            SpellingChallenge("‘किताब’ शब्द बनाउनुहोस्", "📚", listOf("कि", "ता", "ब"), listOf("म", "र")),
            SpellingChallenge("‘नेपाल’ शब्द बनाउनुहोस्", "🇳🇵", listOf("ने", "पा", "ल"), listOf("क", "स")),
            SpellingChallenge("‘हिमाल’ शब्द बनाउनुहोस्", "🏔️", listOf("हि", "मा", "ल"), listOf("ग", "न")),
            SpellingChallenge("‘सगर’ शब्द बनाउनुहोस्", "🌊", listOf("स", "ग", "र"), listOf("प", "ल")),
        )
        return when (difficulty) {
            GameDifficulty.EASY -> easy
            GameDifficulty.MEDIUM -> easy.take(2) + mediumHard
            GameDifficulty.HARD -> mediumHard
        }
    }

    private fun englishSpellingPool(difficulty: GameDifficulty): List<SpellingChallenge> {
        val easy = listOf(
            SpellingChallenge("Spell CAT (बिरालो)", "🐱", listOf("C", "A", "T"), listOf("B", "O")),
            SpellingChallenge("Spell SUN (सूर्य)", "☀️", listOf("S", "U", "N"), listOf("M", "A")),
            SpellingChallenge("Spell DOG (कुकुर)", "🐶", listOf("D", "O", "G"), listOf("P", "E")),
            SpellingChallenge("Spell BUS (बस)", "🚌", listOf("B", "U", "S"), listOf("T", "R")),
            SpellingChallenge("Spell PEN (कलम)", "🖊️", listOf("P", "E", "N"), listOf("A", "M")),
        )
        val mediumHard = listOf(
            SpellingChallenge("Spell STAR (तारा)", "⭐", listOf("S", "T", "A", "R"), listOf("M", "O")),
            SpellingChallenge("Spell FISH (माछा)", "🐟", listOf("F", "I", "S", "H"), listOf("C", "A")),
            SpellingChallenge("Spell BOOK (किताब)", "📚", listOf("B", "O", "O", "K"), listOf("L", "E")),
            SpellingChallenge("Spell APPLE (स्याउ)", "🍎", listOf("A", "P", "P", "L", "E"), listOf("S", "R")),
            SpellingChallenge("Spell TIGER (बाघ)", "🐯", listOf("T", "I", "G", "E", "R"), listOf("A", "O")),
            SpellingChallenge("Spell MANGO (आँप)", "🥭", listOf("M", "A", "N", "G", "O"), listOf("P", "E")),
        )
        return when (difficulty) {
            GameDifficulty.EASY -> easy
            GameDifficulty.MEDIUM -> easy.take(2) + mediumHard.take(4)
            GameDifficulty.HARD -> mediumHard
        }
    }

    private fun buildUniqueIntOptions(answer: Int, minVal: Int, maxVal: Int): List<Int> {
        val set = linkedSetOf(answer)
        var attempts = 0
        while (set.size < 4 && attempts < 40) {
            attempts++
            val delta = listOf(-4, -3, -2, -1, 1, 2, 3, 4, 5, -5, 6, 10).random()
            val candidate = (answer + delta).coerceIn(minVal, maxVal)
            if (candidate != answer) set.add(candidate)
        }
        var fallback = minVal
        while (set.size < 4) {
            set.add(fallback++)
        }
        return set.toList().shuffled()
    }

    fun toNepaliNumber(number: Int): String {
        val digits = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')
        return number.toString().map { ch ->
            if (ch in '0'..'9') digits[ch - '0'] else ch
        }.joinToString("")
    }
}

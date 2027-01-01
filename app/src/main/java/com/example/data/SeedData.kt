package com.example.data

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object SeedData {
    private val json = Json { prettyPrint = false; ignoreUnknownKeys = true }

    val ex01Slides = listOf(
        LessonSlide(
            id = "s1",
            kind = "hook",
            chapter = "सुरुवात · Introduction",
            heading = "वारांचे गणित",
            subtitle = "Days of the week → एक सोपी युक्ती",
            badge = "आठवड्यात 7 वार · आज: मोजायची सोपी पद्धत",
            narration = "नमस्कार मित्रांनो! आज आपण वारांचे गणित शिकूया. Days of the week. आठवड्यात सात वार असतात. हे लक्षात ठेवले, की असे प्रश्न अगदी लगेच सुटतात.",
            durationSec = 16,
            startSec = 0,
        ),
        LessonSlide(
            id = "s2",
            kind = "steps",
            chapter = "सात वार · Seven days",
            heading = "सात वार, एका क्रमाने",
            rows = listOf(
                "सोमवार — Monday (पहिला वार)",
                "मंगळवार — Tuesday",
                "बुधवार — Wednesday",
                "गुरुवार · शुक्रवार · शनिवार · रविवार",
            ),
            tip = "युक्ती: 7 दिवसांनी तोच वार परत येतो.",
            narration = "पहिला वार सोमवार. मग मंगळवार. मग बुधवार. त्यानंतर गुरुवार, शुक्रवार, शनिवार आणि रविवार. महत्त्वाची युक्ती: सात दिवसांनी, तोच वार परत येतो.",
            durationSec = 24,
            startSec = 16,
        ),
        LessonSlide(
            id = "s3",
            kind = "flow",
            chapter = "पद्धत · Method",
            heading = "पद्धत: तीन पायऱ्या",
            rows = listOf(
                "आजचा वार लिहा",
                "दिलेल्या दिवसांना 7 ने भागा, बाकी काढा",
                "आजच्या वारापासून बाकी इतके वार पुढे मोजा",
            ),
            narration = "पहिली पायरी: आजचा वार लिहा. दुसरी पायरी: दिलेल्या दिवसांना सात ने भागा, आणि बाकी काढा. तिसरी पायरी: आजच्या वारापासून, बाकी इतके वार पुढे मोजा.",
            durationSec = 20,
            startSec = 40,
        ),
        LessonSlide(
            id = "s4",
            kind = "mcq",
            chapter = "प्रश्न · Question",
            tag = "Demo key 2026-A · Q1",
            question = "आज सोमवार आहे. 3 दिवसांनंतर कोणता वार असेल?",
            options = listOf("बुधवार", "गुरुवार", "शुक्रवार", "मंगळवार"),
            answerIndex = 2,
            why = "सोमवार → मंगळवार → बुधवार → गुरुवार",
            narration = "आता एक प्रश्न. आज सोमवार आहे. तीन दिवसांनंतर कोणता वार असेल? पर्याय एक बुधवार, दोन गुरुवार, तीन शुक्रवार, चार मंगळवार. बरोबर उत्तर, पर्याय दोन, गुरुवार!",
            durationSec = 28,
            startSec = 60,
            flags = listOf("timer:5s"),
        ),
        LessonSlide(
            id = "s5",
            kind = "practice",
            chapter = "सराव · Practice",
            tag = "सराव · Practice",
            question = "आज शनिवार आहे. 10 दिवसांनंतर कोणता वार असेल?",
            options = listOf("सोमवार", "मंगळवार", "बुधवार", "रविवार"),
            answerIndex = 2,
            why = "10 = 7 + 3 → शनिवारपासून 3 वार पुढे: मंगळवार",
            narration = "आता सराव. आज शनिवार आहे. दहा दिवसांनंतर कोणता वार असेल? दहा ला सात ने भागले, की बाकी तीन. शनिवारपासून तीन वार पुढे, म्हणजे मंगळवार.",
            durationSec = 25,
            startSec = 88,
            flags = listOf("timer:5s"),
        ),
        LessonSlide(
            id = "s6",
            kind = "recap",
            chapter = "उजळणी · Recap",
            heading = "आज काय शिकलो?",
            rows = listOf(
                "आठवड्यात 7 वार",
                "दिवसांना 7 ने भागा, बाकी पाहा",
                "बाकी इतके वार पुढे मोजा",
            ),
            nextLesson = "पुढचा भाग: महिन्यांचे गणित",
            narration = "उजळणी. आठवड्यात सात वार. दिवसांना सात ने भागा, आणि बाकी पाहा. बाकी इतके वार पुढे मोजा. पुढच्या भागात, महिन्यांचे गणित.",
            durationSec = 18,
            startSec = 113,
        ),
    )

    private val placeValueSlides = listOf(
        LessonSlide(
            id = "s1",
            kind = "hook",
            chapter = "सुरुवात · Introduction",
            heading = "दर्शनी व स्थानिक किंमत",
            subtitle = "Face Value, Place Value & Expanded Form",
            badge = "संख्याज्ञान · 16% गुणभार",
            narration = "नमस्कार! आज आपण अंकांची दर्शनी किंमत, स्थानिक किंमत आणि विस्तारित मांडणी शिकूया.",
            durationSec = 18,
            startSec = 0,
        ),
        LessonSlide(
            id = "s2",
            kind = "steps",
            chapter = "संकल्पना · Concept",
            heading = "47,385 मधील प्रत्येक अंकाचे स्थान",
            rows = listOf(
                "4 → दशहजार → स्थानिक किंमत 40,000",
                "7 → हजार → स्थानिक किंमत 7,000",
                "3 → शतक → स्थानिक किंमत 300",
                "8 → दशक → 80 · 5 → एकक → 5",
            ),
            tip = "शून्याची स्थानिक आणि दर्शनी किंमत नेहमी शून्यच असते!",
            narration = "चारची स्थानिक किंमत चाळीस हजार, सातची सात हजार, तीनची तीनशे, आठची ऐंशी आणि पाचची पाच. शून्याची स्थानिक आणि दर्शनी किंमत नेहमी शून्यच असते.",
            durationSec = 26,
            startSec = 18,
        ),
        LessonSlide(
            id = "s3",
            kind = "mcq",
            chapter = "परीक्षा प्रश्न · Exam MCQ",
            tag = "MSCE Std 4 · Maths",
            question = "56,429 मधील 6 या अंकाची स्थानिक व दर्शनी किंमत यांतील फरक किती?",
            options = listOf("5,994", "6,000", "5,996", "5,940"),
            answerIndex = 1,
            why = "6,000 − 6 = 5,994",
            narration = "सहाची स्थानिक किंमत सहा हजार आणि दर्शनी किंमत सहा. सहा हजार वजा सहा बरोबर पाच हजार नऊशे चौऱ्याण्णव.",
            durationSec = 30,
            startSec = 44,
        ),
        LessonSlide(
            id = "s4",
            kind = "recap",
            chapter = "उजळणी · Recap",
            heading = "महत्त्वाचे नियम",
            rows = listOf(
                "दर्शनी किंमत = तोच अंक",
                "स्थानिक किंमत = अंक × स्थानाची किंमत",
                "विस्तारित रूप = सर्व स्थानिक किमतींची बेरीज",
            ),
            nextLesson = "पुढचा भाग: 1.4 मोठ्यात मोठी व लहानात लहान संख्या",
            narration = "उजळणी: दर्शनी किंमत म्हणजे तोच अंक, स्थानिक किंमत म्हणजे अंक गुणिले स्थानाची किंमत.",
            durationSec = 16,
            startSec = 74,
        ),
    )

    private val comprehensionSlides = listOf(
        LessonSlide(
            id = "s1",
            kind = "hook",
            chapter = "आकलन · Comprehension",
            heading = "उतारा व त्यावर आधारित प्रश्न",
            subtitle = "Passage Reading & Evidence Highlighting",
            badge = "मराठी पेपर 1 · 24% गुणभार",
            narration = "नमस्कार! आज आपण उतारा वाचून अचूक उत्तर कसे शोधायचे हे पाहूया.",
            durationSec = 18,
            startSec = 0,
        ),
        LessonSlide(
            id = "s2",
            kind = "text",
            chapter = "उतारा · Supporting Passage",
            heading = "नमुना उतारा (मूळ)",
            rows = listOf(
                "सह्याद्रीच्या कुशीत वसलेले गाव सकाळी धुक्यात हरवून जाते.",
                "गावातील मुले रोज सकाळी सूर्योदयापूर्वी शाळेसाठी निघतात.",
                "वाटेत आंब्याची आणि जांभळाची दाट झाडे लागतात.",
            ),
            tip = "युक्ती: प्रश्न आधी वाचा आणि नंतर उताऱ्यात पुरावा अधोरेखित करा.",
            narration = "आधी उतारा शांतपणे वाचा. त्यानंतर महत्त्वाची वाक्ये अधोरेखित करा.",
            durationSec = 28,
            startSec = 18,
        ),
        LessonSlide(
            id = "s3",
            kind = "mcq",
            chapter = "प्रश्न · Question",
            tag = "MSCE Std 4 · Marathi",
            question = "गावातील मुले केव्हा शाळेसाठी निघतात?",
            options = listOf("दुपारी", "सूर्योदयापूर्वी", "संध्याकाळी", "रात्री"),
            answerIndex = 2,
            why = "उताऱ्यातील पुरावा: 'रोज सकाळी सूर्योदयापूर्वी शाळेसाठी निघतात.'",
            narration = "उताऱ्यात स्पष्ट दिले आहे: रोज सकाळी सूर्योदयापूर्वी शाळेसाठी निघतात. म्हणून पर्याय दोन अचूक आहे.",
            durationSec = 24,
            startSec = 46,
        ),
    )

    val standardQaChecks = listOf(
        QaCheckItem("duration_bounds", "2m 11s (target 3–7m)", false),
        QaCheckItem("audio_loudness_lufs", "-14.2 LUFS (±1.0)", true),
        QaCheckItem("true_peak_dbtp", "-1.6 dBTP (max -1.0)", true),
        QaCheckItem("no_untransliterated_english", "0 issues", true),
        QaCheckItem("forbid_digits_in_speech_mr", "All spoken as Marathi words", true),
        QaCheckItem("font_glyph_coverage_devanagari", "Mukta Regular/Bold OK", true),
        QaCheckItem("mcq_option_order_preserved", "4/4 options intact", true),
        QaCheckItem("slide_overlap_clipping", "0 clipped regions", true),
        QaCheckItem("music_ducking_db", "-27.8 dB under speech", true),
    )

    val passedQaChecks = listOf(
        QaCheckItem("duration_bounds", "3m 48s (target 3–7m)", true),
        QaCheckItem("audio_loudness_lufs", "-14.0 LUFS (±1.0)", true),
        QaCheckItem("true_peak_dbtp", "-1.5 dBTP (max -1.0)", true),
        QaCheckItem("no_untransliterated_english", "0 issues", true),
        QaCheckItem("forbid_digits_in_speech_mr", "All spoken as Marathi words", true),
        QaCheckItem("font_glyph_coverage_devanagari", "Mukta Regular/Bold OK", true),
        QaCheckItem("mcq_option_order_preserved", "4/4 options intact", true),
        QaCheckItem("slide_overlap_clipping", "0 clipped regions", true),
        QaCheckItem("music_ducking_db", "-28.1 dB under speech", true),
    )

    fun initialSeries(): List<SeriesEntity> = listOf(
        SeriesEntity(
            seriesKey = "example",
            title = "Sample · Reasoning Demo",
            exam = "demo-exam",
            classLevel = "class-5",
            paper = "paper-1",
            subject = "reasoning",
            language = "mr",
            languageLabel = "Marathi",
            audience = "Synthetic sample lesson demonstrating VLP whiteboard pipeline",
            recommendedStyle = "iq_patterns",
            selectedTheme = "chai_hybrid",
            durationMinSec = 120,
            durationMaxSec = 300,
        ),
        SeriesEntity(
            seriesKey = "msce-scholarship-class-4-paper-1-maths",
            title = "MSCE Class 4 · Maths",
            exam = "msce-scholarship",
            classLevel = "class-4",
            paper = "paper-1",
            subject = "maths",
            language = "mr",
            languageLabel = "Marathi",
            audience = "Class 4 students preparing for MSCE Scholarship (Std 4 PSE)",
            recommendedStyle = "visual_maths",
            selectedTheme = "light_whiteboard",
            voicePreset = "mr-gemini-kore",
            durationMinSec = 180,
            durationMaxSec = 420,
        ),
        SeriesEntity(
            seriesKey = "class4-scholarship-marathi",
            title = "MSCE Class 4 · Marathi",
            exam = "msce-scholarship",
            classLevel = "class-4",
            paper = "paper-1",
            subject = "marathi",
            language = "mr",
            languageLabel = "Marathi",
            audience = "Marathi-medium Class 4 students preparing for MSCE scholarship exam",
            recommendedStyle = "storyteller",
            selectedTheme = "editorial_cream",
            voicePreset = "mr-gemini-kore",
            durationMinSec = 180,
            durationMaxSec = 420,
        ),
        SeriesEntity(
            seriesKey = "jnvst-class-5-mental-ability",
            title = "JNVST Class 5 · Mental Ability",
            exam = "jnvst",
            classLevel = "class-5",
            paper = "single",
            subject = "mental-ability",
            language = "en",
            languageLabel = "English",
            audience = "Class 5 Navodaya Vidyalaya Entrance (JNVST)",
            recommendedStyle = "iq_patterns",
            selectedTheme = "chai_dark",
            durationMinSec = 180,
            durationMaxSec = 360,
        ),
        SeriesEntity(
            seriesKey = "nmms-class-8-mat",
            title = "NMMS Class 8 · MAT",
            exam = "nmms",
            classLevel = "class-8",
            paper = "mat",
            subject = "mental-ability",
            language = "mr",
            languageLabel = "Marathi",
            audience = "Class 8 NMMS Mental Ability Test aspirants",
            recommendedStyle = "scholarship_coach",
            selectedTheme = "masterji",
            durationMinSec = 240,
            durationMaxSec = 420,
        ),
    )

    fun initialEpisodes(): List<EpisodeEntity> {
        val list = mutableListOf<EpisodeEntity>()

        // Sample lesson ex01 from content/lessons/example/ex01.json
        list += EpisodeEntity(
            compositeKey = "example/ex01",
            seriesKey = "example",
            episodeId = "ex01",
            objectiveId = "demo-1",
            unit = "Reasoning",
            unitWeight = 100.0,
            topic = "वारांचे गणित · Days of the week",
            subtopic = "Days of the week trick",
            language = "mr",
            state = PipelineStage.QA_PASSED.key,
            hasLesson = true,
            hasVideo = true,
            openReview = 1,
            drift = false,
            previewOnly = false,
            contentHash = "a94e7c12d8b30f11",
            lessonTheme = "chai_hybrid",
            renderedTheme = "chai_hybrid",
            syllabusSource = "demo-exam/class-5/paper-1/reasoning/2026-A",
            slidesJson = json.encodeToString(ex01Slides),
            qaChecksJson = json.encodeToString(standardQaChecks),
            reviewNotesJson = json.encodeToString(
                listOf("Synthetic sample lesson — confirm rights flag before any external upload."),
            ),
            historyJson = json.encodeToString(
                listOf(
                    StateTransition(null, "planned", "2026-12-28 09:10 IST"),
                    StateTransition("planned", "scripted", "2026-12-28 09:24 IST"),
                    StateTransition("scripted", "rendered", "2026-12-28 09:38 IST"),
                    StateTransition("rendered", "qa_passed", "2026-12-28 09:42 IST"),
                ),
            ),
            fieldStatusesJson = json.encodeToString(
                mapOf(
                    "concept_explanation" to FieldPrepStatus.VERIFIED.key,
                    "worked_example" to FieldPrepStatus.VERIFIED.key,
                    "mcqs[1].question" to FieldPrepStatus.SOURCE_EXTRACTED.key,
                    "mcqs[1].explanation" to FieldPrepStatus.TEACHER_REVIEWED.key,
                    "mcqs[2].explanation" to FieldPrepStatus.NEEDS_REVIEW.key,
                ),
            ),
            youtubeTitle = "वारांचे गणित | Days of the week trick (sample lesson)",
            youtubePrivacy = "unlisted",
        )

        // Authentic episodes from content/series/msce-scholarship-class-4-paper-1-maths.yaml
        val mathsTopics = listOf(
            Triple("st-1-1", "1.1", "संख्याज्ञान") to ("1.1 आंतरराष्ट्रीय संख्याचिन्हे वाचन व लेखन" to PipelineStage.QA_PASSED.key),
            Triple("st-1-2", "1.2", "संख्याज्ञान") to ("1.2 पाच अंकांपर्यंतच्या संख्यांचे वाचन व लेखन" to PipelineStage.RENDERED.key),
            Triple("st-1-3", "1.3", "संख्याज्ञान") to ("1.3 अंकांची दर्शनी किंमत, स्थानिक किंमत, विस्तारित मांडणी" to PipelineStage.APPROVED.key),
            Triple("st-1-4", "1.4", "संख्याज्ञान") to ("1.4 मोठ्यात मोठी व लहानात लहान संख्या" to PipelineStage.SCRIPTED.key),
            Triple("st-1-5", "1.5", "संख्याज्ञान") to ("1.5 संख्यांचा चढता क्रम व उतरता क्रम, तुलना" to PipelineStage.PLANNED.key),
            Triple("st-1-6", "1.6", "संख्याज्ञान") to ("1.6 1 ते 100 संख्यावर आधारित प्रश्न" to PipelineStage.PLANNED.key),
            Triple("st-1-7", "1.7", "संख्याज्ञान") to ("1.7 सम, विषम संख्या" to PipelineStage.SCRIPTED.key),
            Triple("st-1-8", "1.8", "संख्याज्ञान") to ("1.8 मूळ, संयुक्त, त्रिकोणी व चौरस संख्या" to PipelineStage.PLANNED.key),
            Triple("st-2-1", "2.1", "संख्यांवरील क्रिया") to ("2.1 बेरीज (पाच अंकी संख्यांपर्यंत) व शाब्दिक उदाहरणे" to PipelineStage.RENDERED.key),
            Triple("st-2-2", "2.2", "संख्यांवरील क्रिया") to ("2.2 वजाबाकी (हातच्याची) व शाब्दिक उदाहरणे" to PipelineStage.QA_PASSED.key),
            Triple("st-2-3", "2.3", "संख्यांवरील क्रिया") to ("2.3 गुणाकार (तीन अंकी × दोन अंकी)" to PipelineStage.PLANNED.key),
            Triple("st-2-4", "2.4", "संख्यांवरील क्रिया") to ("2.4 भागाकार (तीन अंकी ÷ दोन अंकी)" to PipelineStage.PLANNED.key),
            Triple("st-3-1", "3.1", "अपूर्णांक") to ("3.1 अपूर्णांकाचे अर्थ, वाचन व लेखन" to PipelineStage.SCRIPTED.key),
            Triple("st-3-2", "3.2", "अपूर्णांक") to ("3.2 समच्छेद व भिन्नच्छेद अपूर्णांक, तुलना" to PipelineStage.PLANNED.key),
            Triple("st-4-2", "4.2", "मापन / महत्त्वमापन") to ("4.2 कालमापन : घड्याळ, तास, मिनिटे रुपांतर" to PipelineStage.PLANNED.key),
            Triple("st-4-3", "4.3", "मापन / महत्त्वमापन") to ("4.3 दिनदर्शिका" to PipelineStage.PLANNED.key),
            Triple("st-6-1", "6.1", "भूमिती") to ("6.1 कोन व त्यांचे प्रकार (काटकोन, लघुकोन, विशालकोन)" to PipelineStage.PLANNED.key),
            Triple("st-6-4", "6.4", "भूमिती") to ("6.4 वर्तुळ : त्रिज्या, जीवा, व्यास, केंद्र, परीघ" to PipelineStage.PLANNED.key),
            Triple("st-6-5", "6.5", "भूमिती") to ("6.5 परिमिती - त्रिकोण, आयत, चौरस" to PipelineStage.PLANNED.key),
            Triple("st-7-1", "7.1", "चित्रालेख") to ("7.1 चित्ररूप माहितीचे आकलन" to PipelineStage.PLANNED.key),
        )
        mathsTopics.forEachIndexed { idx, (meta, pair) ->
            val (id, objId, unit) = meta
            val (topic, st) = pair
            val hasVid = st in setOf(PipelineStage.RENDERED.key, PipelineStage.QA_PASSED.key, PipelineStage.APPROVED.key)
            val hasLes = st != PipelineStage.PLANNED.key
            val weight = when (unit) {
                "संख्याज्ञान" -> 16.0
                "संख्यांवरील क्रिया" -> 20.0
                "अपूर्णांक" -> 12.0
                "मापन / महत्त्वमापन" -> 20.0
                "भूमिती" -> 18.0
                else -> 6.0
            }
            list += EpisodeEntity(
                compositeKey = "msce-scholarship-class-4-paper-1-maths/$id",
                seriesKey = "msce-scholarship-class-4-paper-1-maths",
                episodeId = id,
                objectiveId = objId,
                unit = unit,
                unitWeight = weight,
                topic = topic,
                subtopic = topic.substringAfter(" "),
                language = "mr",
                state = st,
                hasLesson = hasLes,
                hasVideo = hasVid,
                openReview = if (id == "st-1-1" || id == "st-2-2") 1 else 0,
                drift = id == "st-1-2",
                previewOnly = id == "st-2-1",
                contentHash = if (hasLes) "7f3c${(1000 + idx * 37).toString(16)}ab92" else "",
                lessonTheme = if (id == "st-1-3") "light_whiteboard" else "",
                renderedTheme = if (hasVid) "light_whiteboard" else "",
                syllabusSource = "pse-std4-marathi-medium-maths-syllabus.pdf",
                slidesJson = json.encodeToString(if (id == "st-1-3" || hasLes) placeValueSlides else emptyList()),
                qaChecksJson = json.encodeToString(if (st == PipelineStage.APPROVED.key || st == PipelineStage.QA_PASSED.key) passedQaChecks else emptyList()),
                reviewNotesJson = json.encodeToString(
                    when (id) {
                        "st-1-1" -> listOf("Check international numeral pronunciation rule in slide 3.")
                        "st-2-2" -> listOf("Verify borrowing step animation speed for Class 4 pacing.")
                        else -> emptyList()
                    },
                ),
                historyJson = json.encodeToString(
                    buildList {
                        add(StateTransition(null, "planned", "2026-12-20 10:00 IST"))
                        if (hasLes) add(StateTransition("planned", "scripted", "2026-12-24 14:12 IST"))
                        if (hasVid) add(StateTransition("scripted", "rendered", "2026-12-26 17:45 IST"))
                        if (st == "qa_passed" || st == "approved") add(StateTransition("rendered", "qa_passed", "2026-12-27 11:05 IST"))
                        if (st == "approved") add(StateTransition("qa_passed", "approved", "2026-12-28 08:30 IST", "Human terminal signoff"))
                    },
                ),
                fieldStatusesJson = json.encodeToString(
                    if (hasLes) {
                        mapOf(
                            "concept_explanation" to FieldPrepStatus.DETERMINISTICALLY_PREPARED.key,
                            "worked_example" to FieldPrepStatus.VERIFIED.key,
                            "common_mistake" to if (id == "st-1-4") FieldPrepStatus.MISSING.key else FieldPrepStatus.TEACHER_REVIEWED.key,
                            "mcqs[1].question" to FieldPrepStatus.SOURCE_EXTRACTED.key,
                            "mcqs[1].answer" to FieldPrepStatus.VERIFIED.key,
                            "mcqs[1].explanation" to if (id == "st-1-4" || id == "st-1-7") FieldPrepStatus.NEEDS_REVIEW.key else FieldPrepStatus.VERIFIED.key,
                        )
                    } else {
                        mapOf(
                            "concept_explanation" to FieldPrepStatus.MISSING.key,
                            "worked_example" to FieldPrepStatus.MISSING.key,
                            "mcqs[1].question" to FieldPrepStatus.MISSING.key,
                        )
                    },
                ),
                youtubeTitle = "$topic | इ. ४ थी शिष्यवृत्ती गणित",
            )
        }

        // Authentic episodes from content/series/class4-scholarship-marathi.yaml
        val marathiTopics = listOf(
            Triple("st-1-1", "1.1", "आकलन") to ("1.1 उतारा व त्यावर आधारित प्रश्न" to PipelineStage.QA_PASSED.key),
            Triple("st-1-2", "1.2", "आकलन") to ("1.2 कविता व त्यावर आधारित प्रश्न" to PipelineStage.SCRIPTED.key),
            Triple("st-1-3", "1.3", "आकलन") to ("1.3 संवादावर आधारित प्रश्न" to PipelineStage.PLANNED.key),
            Triple("st-1-5", "1.5", "आकलन") to ("1.5 जाहिरातीवर आधारित प्रश्न" to PipelineStage.PLANNED.key),
            Triple("st-2-1", "2.1", "शब्दसंपत्ती") to ("2.1 समानार्थी शब्द" to PipelineStage.RENDERED.key),
            Triple("st-2-2", "2.2", "शब्दसंपत्ती") to ("2.2 विरुद्धार्थी शब्द" to PipelineStage.UPLOADED.key),
            Triple("st-2-11", "2.11", "शब्दसंपत्ती") to ("2.11 म्हणी" to PipelineStage.PLANNED.key),
            Triple("st-2-12", "2.12", "शब्दसंपत्ती") to ("2.12 वाक्प्रचार" to PipelineStage.PLANNED.key),
            Triple("st-3-3", "3.3", "कार्यात्मक व्याकरण") to ("3.3 शब्दांच्या जाती" to PipelineStage.PLANNED.key),
            Triple("lesson-0303", "CH-4", "बालभारती पाठ") to ("आभाळातील फरकांड्या" to PipelineStage.SCRIPTED.key),
            Triple("lesson-0304", "CH-5", "बालभारती कविता") to ("तिरंगा (कविता)" to PipelineStage.PLANNED.key),
            Triple("lesson-0307", "CH-6", "बालभारती कविता") to ("आनंदी-आनंद गडे! (कविता)" to PipelineStage.PLANNED.key),
        )
        marathiTopics.forEachIndexed { idx, (meta, pair) ->
            val (id, objId, unit) = meta
            val (topic, st) = pair
            val hasVid = st in setOf(PipelineStage.RENDERED.key, PipelineStage.QA_PASSED.key, PipelineStage.UPLOADED.key)
            val hasLes = st != PipelineStage.PLANNED.key
            val tbRef = if (id.startsWith("lesson-")) "balbharati/class-4/marathi/401060001.pdf" else ""
            list += EpisodeEntity(
                compositeKey = "class4-scholarship-marathi/$id",
                seriesKey = "class4-scholarship-marathi",
                episodeId = id,
                objectiveId = objId,
                unit = unit,
                unitWeight = if (unit == "शब्दसंपत्ती") 40.0 else 24.0,
                topic = topic,
                subtopic = topic.substringAfter(" "),
                language = "mr",
                state = st,
                hasLesson = hasLes,
                hasVideo = hasVid,
                openReview = if (id == "st-1-2") 2 else 0,
                drift = false,
                previewOnly = false,
                contentHash = if (hasLes) "4b81${(2100 + idx * 41).toString(16)}ce04" else "",
                renderedTheme = if (hasVid) "editorial_cream" else "",
                syllabusSource = if (tbRef.isNotEmpty()) tbRef else "pse-std4-marathi-medium-first-language-syllabus.pdf",
                textbookRef = tbRef,
                slidesJson = json.encodeToString(if (hasLes) comprehensionSlides else emptyList()),
                qaChecksJson = json.encodeToString(if (st == "qa_passed" || st == "uploaded") passedQaChecks else emptyList()),
                reviewNotesJson = json.encodeToString(
                    if (id == "st-1-2") listOf("Confirm stanza rights flag for Balbharati excerpt.", "Add 1 extra rhyming MCQ.") else emptyList(),
                ),
                historyJson = json.encodeToString(
                    buildList {
                        add(StateTransition(null, "planned", "2026-12-18 11:00 IST"))
                        if (hasLes) add(StateTransition("planned", "scripted", "2026-12-22 15:20 IST"))
                        if (hasVid) add(StateTransition("scripted", "rendered", "2026-12-24 18:10 IST"))
                        if (st == "qa_passed" || st == "uploaded") add(StateTransition("rendered", "qa_passed", "2026-12-25 10:15 IST"))
                        if (st == "uploaded") add(StateTransition("approved", "uploaded", "2026-12-26 12:40 IST", "Unlisted upload"))
                    },
                ),
                fieldStatusesJson = json.encodeToString(
                    if (hasLes) {
                        mapOf(
                            "supporting_passage" to FieldPrepStatus.SOURCE_EXTRACTED.key,
                            "vocabulary_bank" to FieldPrepStatus.VERIFIED.key,
                            "mcqs[1].question" to FieldPrepStatus.SOURCE_EXTRACTED.key,
                            "mcqs[1].explanation" to if (id == "st-1-2") FieldPrepStatus.NEEDS_REVIEW.key else FieldPrepStatus.TEACHER_REVIEWED.key,
                        )
                    } else {
                        mapOf("supporting_passage" to FieldPrepStatus.MISSING.key)
                    },
                ),
                youtubeTitle = "$topic | इ. ४ थी शिष्यवृत्ती मराठी",
                youtubeVideoId = if (st == "uploaded") "dQw4w9WgXcQ" else "",
            )
        }

        // JNVST & NMMS representative items
        list += EpisodeEntity(
            compositeKey = "jnvst-class-5-mental-ability/iq-1-1",
            seriesKey = "jnvst-class-5-mental-ability",
            episodeId = "iq-1-1",
            objectiveId = "MAT-1",
            unit = "Odd Man Out",
            unitWeight = 10.0,
            topic = "1.1 Odd-Man-Out Figure Classification",
            subtopic = "Visual symmetry and rotation odd one out",
            language = "en",
            state = PipelineStage.SCRIPTED.key,
            hasLesson = true,
            hasVideo = false,
            openReview = 0,
            drift = false,
            previewOnly = false,
            contentHash = "c55d1289fa01e2b3",
            syllabusSource = "jnvst-class5-prospectus-syllabus.pdf",
            slidesJson = json.encodeToString(
                listOf(
                    LessonSlide(
                        id = "s1",
                        kind = "hook",
                        chapter = "Introduction",
                        heading = "Odd-Man-Out Figures",
                        subtitle = "Spot the 1 shape that breaks the pattern",
                        badge = "JNVST · Section I · 4 Questions",
                        narration = "Welcome to JNVST Mental Ability! In Odd Man Out, three figures share a rule and one breaks it.",
                        durationSec = 18,
                        startSec = 0,
                    ),
                    LessonSlide(
                        id = "s2",
                        kind = "flow",
                        chapter = "Method",
                        heading = "3-Check Elimination Rule",
                        rows = listOf(
                            "Count outer sides and inner vertices",
                            "Check clockwise vs anti-clockwise rotation",
                            "Compare shading, symmetry and mirror axis",
                        ),
                        narration = "Always check side count first, then rotation direction, and finally shading or symmetry.",
                        durationSec = 22,
                        startSec = 18,
                    ),
                ),
            ),
            fieldStatusesJson = json.encodeToString(
                mapOf(
                    "concept_explanation" to FieldPrepStatus.VERIFIED.key,
                    "visual_diagrams" to FieldPrepStatus.NEEDS_REVIEW.key,
                ),
            ),
        )
        list += EpisodeEntity(
            compositeKey = "nmms-class-8-mat/mat-2-1",
            seriesKey = "nmms-class-8-mat",
            episodeId = "mat-2-1",
            objectiveId = "2.1",
            unit = "Number Series",
            unitWeight = 15.0,
            topic = "2.1 संख्या मालिका (Number Series & Differences)",
            subtopic = "Square, prime and alternating differences",
            language = "mr",
            state = PipelineStage.PLANNED.key,
            hasLesson = false,
            hasVideo = false,
            openReview = 0,
            drift = false,
            previewOnly = false,
            contentHash = "",
            syllabusSource = "nmms-maharashtra-mat-syllabus.pdf",
            fieldStatusesJson = json.encodeToString(
                mapOf("concept_explanation" to FieldPrepStatus.MISSING.key),
            ),
        )

        return list
    }

    fun initialResources(): List<SourceResourceEntity> = listOf(
        SourceResourceEntity(
            id = "res-maths-syl-4",
            name = "pse-std4-marathi-medium-maths-syllabus.pdf",
            kind = "syllabus",
            exam = "msce-scholarship",
            classLevel = "class-4",
            paper = "paper-1",
            subject = "maths",
            medium = "marathi",
            status = "ready",
            path = "sources/msce-scholarship/class-4/paper-1/maths/syllabus/",
            ingestionMethod = "manual_upload",
            sourceAuthority = "exam_authority",
            pagesIndexed = 12,
            visualsCount = 0,
            reviewPages = 0,
            examYear = "2026",
            createdAt = "2026-12-11",
        ),
        SourceResourceEntity(
            id = "res-marathi-syl-4",
            name = "pse-std4-marathi-medium-first-language-syllabus.pdf",
            kind = "syllabus",
            exam = "msce-scholarship",
            classLevel = "class-4",
            paper = "paper-1",
            subject = "marathi",
            medium = "marathi",
            status = "ready",
            path = "sources/msce-scholarship/class-4/paper-1/marathi/syllabus/",
            ingestionMethod = "manual_upload",
            sourceAuthority = "exam_authority",
            pagesIndexed = 9,
            visualsCount = 0,
            reviewPages = 0,
            examYear = "2026",
            createdAt = "2026-12-11",
        ),
        SourceResourceEntity(
            id = "res-balbharati-mr-4",
            name = "401060001.pdf (Balbharati Class 4 Marathi)",
            kind = "books",
            exam = "msce-scholarship",
            classLevel = "class-4",
            paper = "paper-1",
            subject = "marathi",
            medium = "marathi",
            status = "ready",
            path = "sources/boards/balbharati/class-4/marathi/401060001.pdf",
            ingestionMethod = "ebalbharati_fetch",
            sourceAuthority = "state_board",
            pagesIndexed = 96,
            visualsCount = 48,
            reviewPages = 4,
            examYear = "2026",
            createdAt = "2026-12-12",
        ),
        SourceResourceEntity(
            id = "res-paper-apr26",
            name = "0101_4th_MarathiI-P-1_26_A.pdf",
            kind = "previous-papers",
            exam = "msce-scholarship",
            classLevel = "class-4",
            paper = "paper-1",
            subject = "marathi",
            medium = "marathi",
            status = "needs_review",
            path = "sources/msce-scholarship/class-4/paper-1/marathi/previous-papers/",
            ingestionMethod = "inbox_ingest",
            sourceAuthority = "exam_authority",
            pagesIndexed = 16,
            visualsCount = 7,
            reviewPages = 2,
            examYear = "2026",
            notes = "MSCE S3 bucket PDF downloaded manually into inbox.",
            createdAt = "2026-12-15",
        ),
        SourceResourceEntity(
            id = "res-key-feb26",
            name = "4_MARATHI_1.pdf (Final Answer Key)",
            kind = "answer-keys",
            exam = "msce-scholarship",
            classLevel = "class-4",
            paper = "paper-1",
            subject = "marathi",
            medium = "marathi",
            status = "ready",
            path = "sources/msce-scholarship/class-4/paper-1/marathi/answer-keys/",
            ingestionMethod = "inbox_ingest",
            sourceAuthority = "exam_authority",
            pagesIndexed = 2,
            visualsCount = 0,
            reviewPages = 0,
            examYear = "2026",
            createdAt = "2026-12-15",
        ),
        SourceResourceEntity(
            id = "res-demo-key",
            name = "2026-A.json (Synthetic Demo Key)",
            kind = "answer-keys",
            exam = "demo-exam",
            classLevel = "class-5",
            paper = "paper-1",
            subject = "reasoning",
            medium = "marathi",
            status = "ready",
            path = "examples/demo-sources/demo-exam/class-5/paper-1/reasoning/answer-keys/",
            ingestionMethod = "bundled_fixture",
            sourceAuthority = "synthetic",
            pagesIndexed = 1,
            visualsCount = 0,
            reviewPages = 0,
            examYear = "2026",
            createdAt = "2026-12-01",
        ),
        SourceResourceEntity(
            id = "res-gap-iq-4",
            name = "Class 4 Intelligence Test Guide Book",
            kind = "missing",
            exam = "msce-scholarship",
            classLevel = "class-4",
            paper = "paper-2",
            subject = "intelligence",
            medium = "marathi",
            status = "gap",
            path = "sources/msce-scholarship/class-4/paper-2/intelligence/books/",
            ingestionMethod = "unresolved_target",
            sourceAuthority = "pending",
            pagesIndexed = 0,
            visualsCount = 0,
            reviewPages = 0,
            notes = "No Balbharati textbook exists for Intelligence; add authorized guide PDF.",
            createdAt = "2026-12-19",
        ),
        SourceResourceEntity(
            id = "res-visual-pv",
            name = "Place-Value Chart Candidates (Ch. 2)",
            kind = "visual",
            exam = "msce-scholarship",
            classLevel = "class-4",
            paper = "paper-1",
            subject = "maths",
            medium = "marathi",
            status = "needs_review",
            path = "sources/boards/balbharati/class-4/maths/crops/",
            ingestionMethod = "auto_crop",
            sourceAuthority = "state_board",
            pagesIndexed = 3,
            visualsCount = 6,
            reviewPages = 3,
            notes = "Candidate crops only. Check reuse rights before final upload.",
            createdAt = "2026-12-22",
        ),
        SourceResourceEntity(
            id = "res-fetch-msce-5-8",
            name = "msce-syllabus-5-8 (html_links)",
            kind = "history",
            exam = "msce-scholarship",
            classLevel = "class-5",
            paper = "paper-1",
            subject = "maths",
            medium = "marathi",
            status = "ready",
            path = "sources/msce-scholarship/fetch-runs/",
            ingestionMethod = "html_links",
            sourceAuthority = "exam_authority",
            pagesIndexed = 52,
            visualsCount = 0,
            reviewPages = 0,
            notes = "52/52 syllabus PDFs verified on mscepune.in.",
            createdAt = "2026-12-27",
        ),
    )

    fun initialBatchRuns(): List<BatchRunEntity> = listOf(
        BatchRunEntity(
            runId = "batch-20261228-0915",
            title = "MSCE Class 4 Maths · Unit 1 & 2",
            seriesKey = "msce-scholarship-class-4-paper-1-maths",
            exam = "msce-scholarship",
            paper = "paper-1",
            subject = "maths",
            status = "completed",
            voice = "Gemini · Kore (Firm)",
            totalCount = 4,
            doneCount = 3,
            workingCount = 0,
            waitingCount = 0,
            needsYouCount = 1,
            failedCount = 0,
            createdIst = "28 Dec 2026, 9:15 AM IST",
            episodeIdsCsv = "st-1-1,st-1-2,st-1-3,st-2-2",
        ),
        BatchRunEntity(
            runId = "batch-20261225-1840",
            title = "Marathi आकलन & शब्दसंपत्ती",
            seriesKey = "class4-scholarship-marathi",
            exam = "msce-scholarship",
            paper = "paper-1",
            subject = "marathi",
            status = "partial",
            voice = "Gemini · Kore (Firm)",
            totalCount = 3,
            doneCount = 2,
            workingCount = 0,
            waitingCount = 0,
            needsYouCount = 1,
            failedCount = 0,
            createdIst = "25 Dec 2026, 6:40 PM IST",
            episodeIdsCsv = "st-1-1,st-1-2,st-2-1",
        ),
    )
}

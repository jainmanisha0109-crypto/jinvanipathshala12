package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.floor

object SeedData {

    val pathshalaCategories = listOf(
        "All", "Tattva", "Tirthankaras", "Vrat", "Granth", "Stories", "Glossary"
    )

    val mantras = listOf(
        MantraOption(
            id = "navkar",
            title = "Navkar Mantra",
            primaryDevanagari = "णमो अरिहंताणं · नमो अरिहंताणं",
            spokenText = "णमो अरिहंताणं, णमो सिद्धाणं, णमो आयरियाणं, णमो उवज्झायाणं, णमो लोए सव्व साहूणं",
            meaning = "I bow to the Arihantas, Siddhas, Acharyas, Upadhyayas, and all Sadhus of the universe."
        ),
        MantraOption(
            id = "bhaktamar",
            title = "Bhaktamar",
            primaryDevanagari = "ॐ ह्रीं नमः",
            spokenText = "ॐ ह्रीं श्रीं अर्हं नमः। भक्तामर प्रणत मौलि मणि प्रभाणाम्।",
            meaning = "Sacred invocation of Bhaktamar Stotra composed by Acharya Manatunga in praise of Bhagwan Adinatha."
        ),
        MantraOption(
            id = "panch_parmeshthi",
            title = "Panch Parmeshthi",
            primaryDevanagari = "ॐ ह्रीं अर्हं णमो सिद्धाणं",
            spokenText = "ॐ ह्रीं अर्हं णमो सिद्धाणं",
            meaning = "Reverence to the Five Supreme Beings and liberated pure souls."
        ),
        MantraOption(
            id = "mahavira",
            title = "Mahavira Jaap",
            primaryDevanagari = "ॐ ह्रीं श्रीं वर्धमानाय नमः",
            spokenText = "ॐ ह्रीं श्रीं वर्धमानाय नमः",
            meaning = "Salutations to the 24th Tirthankara, Bhagwan Vardhamana Mahavira."
        )
    )

    val defaultSuvichars = listOf(
        Suvichar(
            id = "seed_suv_1",
            quoteHindi = "अहिंसा सबसे बड़ा धर्म है",
            quoteEnglish = "Non-violence is the highest religion.",
            author = "Bhagwan Mahavira",
            published = true
        ),
        Suvichar(
            id = "seed_suv_2",
            quoteHindi = "क्षमा वीरस्य भूषणम्",
            quoteEnglish = "Forgiveness is the true ornament of the brave.",
            author = "Jain Subhashita",
            published = true
        ),
        Suvichar(
            id = "seed_suv_3",
            quoteHindi = "परस्परोपग्रहो जीवानाम्",
            quoteEnglish = "All souls render service and support to one another.",
            author = "Acharya Umaswati · Tattvartha Sutra",
            published = true
        ),
        Suvichar(
            id = "seed_suv_4",
            quoteHindi = "अप्पा सो परमप्पा",
            quoteEnglish = "The pure soul itself is the Supreme Soul.",
            author = "Acharya Kundakunda · Samayasara",
            published = true
        ),
        Suvichar(
            id = "seed_suv_5",
            quoteHindi = "जीओ और जीने दो",
            quoteEnglish = "Live and let every living being live in peace.",
            author = "Bhagwan Mahavira",
            published = true
        ),
        Suvichar(
            id = "seed_suv_6",
            quoteHindi = "संयम ही जीवन का सच्चा सौंदर्य है",
            quoteEnglish = "Self-restraint is the truest beauty of human life.",
            author = "Uttaradhyayana Sutra",
            published = true
        ),
        Suvichar(
            id = "seed_suv_7",
            quoteHindi = "सत्य, अहिंसा और अपरिग्रह से ही शांति मिलती है",
            quoteEnglish = "Lasting peace blossoms through truth, non-violence, and non-possessiveness.",
            author = "Jin Vani",
            published = true
        )
    )

    val defaultLessons = listOf(
        PathshalaLesson(
            id = "seed_les_1",
            title = "Nav Tattva — Nine Fundamentals of Reality",
            titleHindi = "नव तत्व का परिचय",
            category = "Tattva",
            summary = "Understand the nine foundational principles that explain the soul, karma, bondage, and liberation.",
            content = "In Jain philosophy, reality and the spiritual journey are explained through the Nine Tattvas (नव तत्व):\n\n1. Jiva (जीव) — The conscious living soul.\n2. Ajiva (अजीव) — Non-living matter, space, time, motion, and rest.\n3. Punya (पुण्य) — Auspicious karma earned through compassion and pure conduct.\n4. Papa (पाप) — Inauspicious karma bound by passions like anger and greed.\n5. Asrava (आस्रव) — The inflow of karmic particles toward the soul.\n6. Bandha (बंध) — The binding of karma to the soul.\n7. Samvara (संवर) — Stopping new karmic inflow through awareness and restraint.\n8. Nirjara (निर्जरा) — Shedding accumulated karma through austerity and equanimity.\n9. Moksha (मोक्ष) — Complete liberation of the soul into infinite knowledge and bliss.",
            keyTakeaway = "Every mindful breath of awareness practices Samvara—closing the doorway to new karma.",
            readMinutes = 4L,
            published = true
        ),
        PathshalaLesson(
            id = "seed_les_2",
            title = "Bhagwan Mahavira & The 24 Tirthankaras",
            titleHindi = "चौबीस तीर्थंकर एवं भगवान महावीर",
            category = "Tirthankaras",
            summary = "Discover the sacred lineage from Bhagwan Rishabhanatha (Adinatha) to Bhagwan Mahavira.",
            content = "A Tirthankara (तीर्थंकर) is a spiritual victor (Jina) who conquers inner passions—anger, pride, deceit, and greed—and establishes the fourfold Sangha of monks, nuns, laymen, and laywomen.\n\nIn the present half-cycle of time (Avasarpini), 24 Tirthankaras illuminated the path of liberation:\n• 1st Tirthankara: Bhagwan Rishabhanatha (Adinatha) — Emblem: Bull\n• 16th Tirthankara: Bhagwan Shantinatha — Emblem: Deer\n• 22nd Tirthankara: Bhagwan Neminatha — Emblem: Conch\n• 23rd Tirthankara: Bhagwan Parshvanatha — Emblem: Serpent\n• 24th Tirthankara: Bhagwan Vardhamana Mahavira — Emblem: Lion\n\nBhagwan Mahavira taught Ahimsa (non-violence), Anekantavada (many-sidedness of truth), and Aparigraha (non-attachment) as universal pillars for harmony.",
            keyTakeaway = "True victory is not conquering others, but conquering one's own anger, pride, deceit, and greed.",
            readMinutes = 5L,
            published = true
        ),
        PathshalaLesson(
            id = "seed_les_3",
            title = "Panch Mahavrat & Anuvrat",
            titleHindi = "पंच महाव्रत एवं अणुव्रत",
            category = "Vrat",
            summary = "The five sacred vows practiced in complete form by ascetics and balanced form by householders.",
            content = "Jain ethical living rests on five timeless vows:\n\n1. Ahimsa (अहिंसा) — Non-violence in thought, speech, and action toward all living beings.\n2. Satya (सत्य) — Speaking truth that is gentle, beneficial, and free from harm.\n3. Asteya (अस्तेय) — Non-stealing; taking only what is rightfully given.\n4. Brahmacharya (ब्रह्मचर्य) — Purity of senses, faithfulness, and celibacy.\n5. Aparigraha (अपरिग्रह) — Limiting possessions and letting go of greed.\n\nMonks and nuns observe these as Mahavrats (Great Vows), while householders practice them thoughtfully as Anuvrats (Small Vows) alongside daily Samayik and Pratikraman.",
            keyTakeaway = "Even a small vow kept with sincerity transforms daily habits into spiritual discipline.",
            readMinutes = 4L,
            published = true
        ),
        PathshalaLesson(
            id = "seed_les_4",
            title = "Tattvartha Sutra & Bhaktamar Stotra",
            titleHindi = "तत्त्वार्थ सूत्र एवं भक्तामर स्तोत्र",
            category = "Granth",
            summary = "Explore the foundational Jain scripture revered across traditions and the luminous hymn of devotion.",
            content = "Tattvartha Sutra (तत्त्वार्थ सूत्र), composed by Acharya Umaswati, is revered by both Digambara and Shvetambara traditions. Its opening sutra encapsulates the entire path to liberation:\n\n“Samyag-darshana-jnana-charitrani moksha-margah”\n(Right Faith, Right Knowledge, and Right Conduct together constitute the path to liberation — Ratnatraya).\n\nBhaktamar Stotra (भक्तामर स्तोत्र), composed in Sanskrit by Acharya Manatunga in praise of Bhagwan Adinatha, is cherished for its poetic brilliance, meditative rhythm, and serene devotion.",
            keyTakeaway = "Knowledge without right conduct is incomplete; conduct guided by right vision leads to liberation.",
            readMinutes = 4L,
            published = true
        ),
        PathshalaLesson(
            id = "seed_les_5",
            title = "Sati Chandanbala's Pure Devotion",
            titleHindi = "सती चंदनबाला की करुणा और भक्ति",
            category = "Stories",
            summary = "How humility, patience, and pure offering broke Bhagwan Mahavira's five-month fast.",
            content = "During his intense penance, Bhagwan Mahavira took a silent vow to accept alms only under extraordinary conditions—from a princess in chains, with shaved head, weeping in humility, offering simple boiled urad beans from a winnowing basket.\n\nFor five months and twenty-five days, Mahavira walked silently without breaking his fast. At last, he reached the humble doorway of Chandanbala, a captive princess who radiated unwavering gentleness despite every hardship.\n\nSeeing the radiant sage, Chandanbala's heart overflowed with devotion. Tears of joy rolled down her cheeks as she offered simple beans with pure love. Every condition of the vow was fulfilled, and Chandanbala later became the first female head of the Sadhvi Sangha.",
            keyTakeaway = "The value of an offering lies not in wealth, but in the purity and humility of the heart.",
            readMinutes = 3L,
            published = true
        ),
        PathshalaLesson(
            id = "seed_les_6",
            title = "Anekantavada & Syadvada",
            titleHindi = "अनेकांतवाद एवं स्याद्वाद",
            category = "Glossary",
            summary = "The Jain philosophy of intellectual non-violence—honoring multiple valid perspectives of truth.",
            content = "Anekantavada (अनेकांतवाद) teaches that ultimate reality is multifaceted and cannot be completely captured from a single rigid viewpoint. Just as blindfolded observers touching different parts of an elephant each perceive a partial truth, every perspective holds a grain of insight.\n\nSyadvada (स्याद्वाद) is its expression in language—reminding us to speak with humility: 'From a certain perspective, this is true.' Together, they cultivate deep empathy, dialogue, and intellectual non-violence (Vichar Ahimsa).",
            keyTakeaway = "Listening to another's perspective with humility is non-violence of the mind.",
            readMinutes = 3L,
            published = true
        )
    )

    val defaultBhajans = listOf(
        BhajanTrack(
            id = "seed_bhj_1",
            title = "Navkar Mahamantra",
            titleHindi = "णमोकार महामंत्र",
            artist = "Traditional Jain Recitation",
            durationSeconds = 95L,
            lyrics = "णमो अरिहंताणं।\nणमो सिद्धाणं।\nणमो आयरियाणं।\nणमो उवज्झायाणं।\nणमो लोए सव्व साहूणं।\n\nएसो पंच णमुक्कारो,\nसव्व पावप्पणासणो।\nमंगलाणं च सव्वेसिं,\nपढमं हवई मंगलं॥",
            audioUrl = "",
            published = true
        ),
        BhajanTrack(
            id = "seed_bhj_2",
            title = "Meri Bhavna",
            titleHindi = "मेरी भावना",
            artist = "Jugal Kishore Mukhtar",
            durationSeconds = 135L,
            lyrics = "जिसने राग द्वेष कामादिक जीते, सब जग जान लिया।\nसब जीवों को मोक्ष मार्ग का निस्पृह हो उपदेश दिया॥\n\nमैत्री भाव जगत में मेरा, सब जीवों से नित्य रहे।\nदीन दुःखी जीवों पर मेरे, उर से करुणा स्रोत बहे॥\n\nदुर्जन क्रूर कुमार्ग रतों पर, क्षोभ नहीं मुझको आवे।\nसाम्य भाव रखूं मैं उन पर, ऐसी परिणति हो जावे॥",
            audioUrl = "",
            published = true
        ),
        BhajanTrack(
            id = "seed_bhj_3",
            title = "Bhaktamar Stotra (Opening Verses)",
            titleHindi = "भक्तामर स्तोत्र (प्रथम श्लोक)",
            artist = "Acharya Manatunga",
            durationSeconds = 120L,
            lyrics = "भक्तामर प्रणत मौलि मणि प्रभाणा,\nमुद्योतकं दलित पाप तमो वितानम्।\nसम्यक् प्रणम्य जिन पाद युगं युगादा,\nवालम्बनं भव जले पततां जनानाम्॥\n\nयः संस्तुतः सकल वाङ्मय तत्व बोधा,\nदुद्भूत बुद्धि पटुभिः सुर लोक नाथैः।\nस्तोत्रैर्जगत्त्रितय चित्त हरैरुदारैः,\nस्तोष्ये किलाहमपि तं प्रथमं जिनेन्द्रम्॥",
            audioUrl = "",
            published = true
        ),
        BhajanTrack(
            id = "seed_bhj_4",
            title = "Logassa Sutra",
            titleHindi = "लोगस्स सूत्र",
            artist = "Chaturvimshati Stava",
            durationSeconds = 110L,
            lyrics = "लोगस्स उज्जोअगरे, धम्म तित्थयरे जिणे।\nअरिहंते कित्तइस्सं, चउवीसंपि केवली॥\n\nउसभमजिअं च वंदे, संभवमभिणंदणं च सुमइं च।\nपउमप्पहं सुपासं, जिणं च चंदप्पहं वंदे॥",
            audioUrl = "",
            published = true
        ),
        BhajanTrack(
            id = "seed_bhj_5",
            title = "Kshamavani Prayer",
            titleHindi = "क्षमावाणी प्रार्थना",
            artist = "Paryushan Devotional",
            durationSeconds = 85L,
            lyrics = "खामेमि सव्वे जीवा,\nसव्वे जीवा खमंतु मे।\nमित्ती मे सव्व भूएसु,\nवेरं मज्झं न केणई॥\n\nमिच्छामि दुक्कड़म् — I forgive all living beings, may all living beings forgive me. My friendship is with all souls, and I hold enmity toward none.",
            audioUrl = "",
            published = true
        )
    )

    val defaultReels = listOf(
        SpiritualReel(
            id = "seed_reel_1",
            title = "The Essence of Ahimsa",
            quoteHindi = "अहिंसा परमो धर्मः",
            caption = "True non-violence begins in the stillness of our thoughts. Before speaking or acting, pause and ask: does this bring peace or harm?",
            author = "Bhagwan Mahavira",
            category = "Ahimsa",
            themeIndex = 0L,
            videoUrl = "",
            baseLikes = 216L,
            published = true
        ),
        SpiritualReel(
            id = "seed_reel_2",
            title = "Five Salutations of Navkar",
            quoteHindi = "एसो पंच णमुक्कारो, सव्व पावप्पणासणो",
            caption = "Navkar Mantra bows not to a single name or form, but to pure spiritual virtues—reminding us that every soul carries the seed of divinity.",
            author = "Jin Vani Pathshala",
            category = "Mantra",
            themeIndex = 1L,
            videoUrl = "",
            baseLikes = 324L,
            published = true
        ),
        SpiritualReel(
            id = "seed_reel_3",
            title = "Michhami Dukkadam",
            quoteHindi = "मित्ती मे सव्व भूएसु, वेरं मज्झं न केणई",
            caption = "Holding onto resentment weighs down only our own soul. Forgiveness is the quiet freedom that restores clarity and warmth.",
            author = "Paryushan Reflection",
            category = "Kshama",
            themeIndex = 2L,
            videoUrl = "",
            baseLikes = 189L,
            published = true
        ),
        SpiritualReel(
            id = "seed_reel_4",
            title = "Lightness of Aparigraha",
            quoteHindi = "अपरिग्रह से ही मन का विस्तार होता है",
            caption = "When we reduce attachment to things, we create space for gratitude, generosity, and calm presence in every moment.",
            author = "Acharanga Sutra",
            category = "Vrat",
            themeIndex = 3L,
            videoUrl = "",
            baseLikes = 162L,
            published = true
        ),
        SpiritualReel(
            id = "seed_reel_5",
            title = "48 Minutes of Samayik",
            quoteHindi = "समता ही सच्ची साधना है",
            caption = "Sit quietly in equanimity—neither clinging to praise nor resisting discomfort. In balance, the soul shines effortlessly.",
            author = "Samayik Sadhana",
            category = "Meditation",
            themeIndex = 4L,
            videoUrl = "",
            baseLikes = 278L,
            published = true
        )
    )

    val defaultQuizQuestions = listOf(
        QuizQuestion(
            id = "seed_q_1",
            question = "Who was the first Tirthankara of the present Avasarpini era?",
            questionHindi = "वर्तमान अवसर्पिणी काल के प्रथम तीर्थंकर कौन थे?",
            options = listOf("Bhagwan Mahavira", "Bhagwan Rishabhanatha", "Bhagwan Parshvanatha", "Bhagwan Shantinatha"),
            correctIndex = 1L,
            explanation = "Bhagwan Rishabhanatha (also revered as Adinatha) is the 1st of the 24 Tirthankaras.",
            category = "Tirthankaras",
            published = true
        ),
        QuizQuestion(
            id = "seed_q_2",
            question = "What are the Three Jewels (Ratnatraya) of Jainism?",
            questionHindi = "जैन धर्म के रत्नत्रय क्या हैं?",
            options = listOf(
                "Right Faith, Right Knowledge, Right Conduct",
                "Ahimsa, Satya, Asteya",
                "Tapas, Dhyana, Dana",
                "Jiva, Ajiva, Moksha"
            ),
            correctIndex = 0L,
            explanation = "Samyak Darshan (Right Faith), Samyak Jnana (Right Knowledge), and Samyak Charitra (Right Conduct) form Ratnatraya.",
            category = "Tattva",
            published = true
        ),
        QuizQuestion(
            id = "seed_q_3",
            question = "How many beads are counted to complete one traditional Jap Mala?",
            questionHindi = "एक पारंपरिक जप माला में कितने मनके होते हैं?",
            options = listOf("54", "72", "108", "124"),
            correctIndex = 2L,
            explanation = "108 represents the combined virtues of the Panch Parmeshthi (12 + 8 + 36 + 25 + 27 = 108).",
            category = "Mantra",
            published = true
        ),
        QuizQuestion(
            id = "seed_q_4",
            question = "What does the Jain doctrine of Anekantavada teach?",
            questionHindi = "जैन दर्शन का अनेकांतवाद सिद्धांत क्या सिखाता है?",
            options = listOf(
                "Non-stealing",
                "Reality has multiple valid perspectives",
                "Fasting during Paryushan",
                "Silence during meditation"
            ),
            correctIndex = 1L,
            explanation = "Anekantavada teaches that truth and reality are complex and have multiple viewpoints.",
            category = "Glossary",
            published = true
        ),
        QuizQuestion(
            id = "seed_q_5",
            question = "Who composed the revered Sanskrit hymn Bhaktamar Stotra?",
            questionHindi = "प्रसिद्ध भक्तामर स्तोत्र की रचना किसने की थी?",
            options = listOf("Acharya Umaswati", "Acharya Kundakunda", "Acharya Manatunga", "Acharya Hemachandra"),
            correctIndex = 2L,
            explanation = "Acharya Manatunga composed the Bhaktamar Stotra in devotion to Bhagwan Adinatha.",
            category = "Granth",
            published = true
        ),
        QuizQuestion(
            id = "seed_q_6",
            question = "Which vow means non-possessiveness and limiting material attachment?",
            questionHindi = "किस व्रत का अर्थ वस्तुओं के प्रति आसक्ति सीमित करना है?",
            options = listOf("Asteya", "Aparigraha", "Satya", "Brahmacharya"),
            correctIndex = 1L,
            explanation = "Aparigraha is the fifth vow, cultivating detachment and contentment.",
            category = "Vrat",
            published = true
        ),
        QuizQuestion(
            id = "seed_q_7",
            question = "In the Nav Tattva, what is the process of stopping new karma from entering the soul?",
            questionHindi = "नव तत्व में नए कर्मों के आगमन को रोकने की प्रक्रिया क्या कहलाती है?",
            options = listOf("Asrava", "Bandha", "Samvara", "Nirjara"),
            correctIndex = 2L,
            explanation = "Samvara means halting the inflow of new karmic particles through mindfulness and restraint.",
            category = "Tattva",
            published = true
        ),
        QuizQuestion(
            id = "seed_q_8",
            question = "What is the duration of one traditional Samayik practice of equanimity?",
            questionHindi = "एक पारंपरिक सामायिक साधना की अवधि कितनी होती है?",
            options = listOf("15 minutes", "30 minutes", "48 minutes", "90 minutes"),
            correctIndex = 2L,
            explanation = "One Muhurta equals 48 minutes, the traditional duration for serene Samayik meditation.",
            category = "Vrat",
            published = true
        ),
        QuizQuestion(
            id = "seed_q_9",
            question = "What is the emblem (Lanchhana) of Bhagwan Mahavira?",
            questionHindi = "भगवान महावीर का चिह्न (लांछन) क्या है?",
            options = listOf("Lotus", "Lion", "Deer", "Serpent"),
            correctIndex = 1L,
            explanation = "The Lion (Simha) is the emblem of the 24th Tirthankara, Bhagwan Mahavira.",
            category = "Tirthankaras",
            published = true
        ),
        QuizQuestion(
            id = "seed_q_10",
            question = "Which liberated beings are bowed to in the second line of Navkar Mantra ('Namo Siddhanam')?",
            questionHindi = "णमोकार मंत्र की दूसरी पंक्ति 'णमो सिद्धाणं' में किन्हें नमन किया जाता है?",
            options = listOf(
                "Heads of monastic orders",
                "Liberated pure souls free from all karma",
                "Scripture teachers",
                "All monks and nuns"
            ),
            correctIndex = 1L,
            explanation = "Siddhas are completely liberated, bodiless souls abiding in infinite knowledge and bliss.",
            category = "Mantra",
            published = true
        )
    )

    val defaultTambolaTerms = listOf(
        TambolaTerm(id = "seed_t_1", term = "Daya", termHindi = "दया", meaning = "Compassion and tender care for all living beings", published = true),
        TambolaTerm(id = "seed_t_2", term = "Acharya", termHindi = "आचार्य", meaning = "Spiritual head and guiding preceptor of the monastic order", published = true),
        TambolaTerm(id = "seed_t_3", term = "Samayik", termHindi = "सामायिक", meaning = "48-minute meditative practice of complete equanimity", published = true),
        TambolaTerm(id = "seed_t_4", term = "Bandh", termHindi = "बंध", meaning = "Binding of karmic particles to the soul through passions", published = true),
        TambolaTerm(id = "seed_t_5", term = "Shantinath", termHindi = "शांतिनाथ", meaning = "The 16th Tirthankara, embodiment of universal peace", published = true),
        TambolaTerm(id = "seed_t_6", term = "Pratikraman", termHindi = "प्रतिक्रमण", meaning = "Mindful self-reflection and seeking forgiveness for faults", published = true),
        TambolaTerm(id = "seed_t_7", term = "Brahmacharya", termHindi = "ब्रह्मचर्य", meaning = "Vow of purity, self-control, and inner discipline", published = true),
        TambolaTerm(id = "seed_t_8", term = "Maitri", termHindi = "मैत्री", meaning = "Universal friendship and goodwill toward every soul", published = true),
        TambolaTerm(id = "seed_t_9", term = "Siddha", termHindi = "सिद्ध", meaning = "A completely liberated soul free from the cycle of rebirth", published = true),
        TambolaTerm(id = "seed_t_10", term = "Ratnatraya", termHindi = "रत्नत्रय", meaning = "Three Jewels: Right Faith, Right Knowledge, Right Conduct", published = true),
        TambolaTerm(id = "seed_t_11", term = "Aparigraha", termHindi = "अपरिग्रह", meaning = "Non-possessiveness and freedom from material greed", published = true),
        TambolaTerm(id = "seed_t_12", term = "Anekantavada", termHindi = "अनेकांतवाद", meaning = "Doctrine of non-absolutism; truth has many viewpoints", published = true),
        TambolaTerm(id = "seed_t_13", term = "Chaityalaya", termHindi = "चैत्यालय", meaning = "Sacred Jain temple or shrine of the Jinas", published = true),
        TambolaTerm(id = "seed_t_14", term = "Kevala Jnana", termHindi = "केवल ज्ञान", meaning = "Infinite, pure, unobstructed omniscience of an enlightened soul", published = true),
        TambolaTerm(id = "seed_t_15", term = "Asteya", termHindi = "अस्तेय", meaning = "Vow of non-stealing and complete honesty", published = true),
        TambolaTerm(id = "seed_t_16", term = "Ahimsa", termHindi = "अहिंसा", meaning = "Supreme non-violence in thought, word, and deed", published = true),
        TambolaTerm(id = "seed_t_17", term = "Tirthankara", termHindi = "तीर्थंकर", meaning = "Ford-maker who illuminates the path to liberation", published = true),
        TambolaTerm(id = "seed_t_18", term = "Moksha", termHindi = "मोक्ष", meaning = "Ultimate liberation of the soul from all karma", published = true),
        TambolaTerm(id = "seed_t_19", term = "Samvara", termHindi = "संवर", meaning = "Halting the inflow of new karma through awareness", published = true),
        TambolaTerm(id = "seed_t_20", term = "Nirjara", termHindi = "निर्जरा", meaning = "Shedding past accumulated karma through austerity and calm", published = true),
        TambolaTerm(id = "seed_t_21", term = "Syadvada", termHindi = "स्याद्वाद", meaning = "Conditional predication expressing humble, nuanced truth", published = true),
        TambolaTerm(id = "seed_t_22", term = "Paryushan", termHindi = "पर्युषण", meaning = "Sacred annual festival of self-purification and forgiveness", published = true),
        TambolaTerm(id = "seed_t_23", term = "Navkar", termHindi = "णमोकार", meaning = "Supreme Jain mantra bowing to the Five Great Beings", published = true),
        TambolaTerm(id = "seed_t_24", term = "Mahavira", termHindi = "महावीर", meaning = "The 24th Tirthankara, champion of universal non-violence", published = true),
        TambolaTerm(id = "seed_t_25", term = "Parshvanatha", termHindi = "पार्श्वनाथ", meaning = "The 23rd Tirthankara known for boundless fearlessness", published = true),
        TambolaTerm(id = "seed_t_26", term = "Kshama", termHindi = "क्षमा", meaning = "Supreme forgiveness releasing all anger and resentment", published = true),
        TambolaTerm(id = "seed_t_27", term = "Tapas", termHindi = "तप", meaning = "Inner and outer spiritual austerity purifying the soul", published = true),
        TambolaTerm(id = "seed_t_28", term = "Jinavani", termHindi = "जिनवाणी", meaning = "The sacred teachings and wisdom of the enlightened Jinas", published = true)
    )

    fun computeTodayPanchang(nowMillis: Long = System.currentTimeMillis()): PanchangInfo {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val dateFormat = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH)
        val timeFormat = SimpleDateFormat("hh:mm:ss a", Locale.ENGLISH)
        val formattedDate = dateFormat.format(Date(nowMillis))
        val liveClock = timeFormat.format(Date(nowMillis)).lowercase(Locale.ENGLISH)

        // Seasonal sunrise / sunset estimate (smooth sinusoidal variation around 6:15 AM / 6:15 PM)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val shiftMin = (34.0 * cos(2.0 * Math.PI * (dayOfYear - 172) / 365.0)).toInt()
        val sunriseTotalMin = 6 * 60 + 18 - shiftMin / 2
        val sunsetTotalMin = 18 * 60 + 12 + shiftMin / 2
        val sunrise = formatHourMin(sunriseTotalMin)
        val sunset = formatHourMin(sunsetTotalMin)

        // Approximate lunar Tithi from known New Moon reference (Jan 11, 2024 11:57 UTC, synodic month 29.530588 days)
        val refNewMoonMillis = 1704974220000L
        val synodicDays = 29.530588
        val daysSinceRef = (nowMillis - refNewMoonMillis).toDouble() / 86_400_000.0
        val lunarAge = ((daysSinceRef % synodicDays) + synodicDays) % synodicDays
        val tithiIndex = (floor(lunarAge / (synodicDays / 30.0)).toInt()).coerceIn(0, 29)

        val pakshaHindi = if (tithiIndex < 15) "शुक्ल" else "कृष्ण"
        val pakshaEn = if (tithiIndex < 15) "Shukla" else "Krishna"
        val tithiNamesHindi = listOf(
            "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी",
            "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी",
            "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी",
            if (tithiIndex == 14) "पूर्णिमा" else "अमावस्या"
        )
        val tithiNamesEn = listOf(
            "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
            "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
            "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi",
            if (tithiIndex == 14) "Purnima" else "Amavasya"
        )
        val dayIdx = tithiIndex % 15
        val tithiHindi = "$pakshaHindi ${tithiNamesHindi[dayIdx]}"
        val tithiEnglish = "$pakshaEn ${tithiNamesEn[dayIdx]}"

        // Traditional Vedic daytime/nighttime Choghadiya cycle by weekday & 90-min muhurta slot
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat
        val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val isDay = currentMinutes in sunriseTotalMin until sunsetTotalMin
        val slotIndex = if (isDay) {
            val span = (sunsetTotalMin - sunriseTotalMin).coerceAtLeast(1)
            (((currentMinutes - sunriseTotalMin) * 8) / span).coerceIn(0, 7)
        } else {
            val nightOffset = if (currentMinutes >= sunsetTotalMin) {
                currentMinutes - sunsetTotalMin
            } else {
                (24 * 60 - sunsetTotalMin) + currentMinutes
            }
            val nightSpan = (24 * 60 - (sunsetTotalMin - sunriseTotalMin)).coerceAtLeast(1)
            ((nightOffset * 8) / nightSpan).coerceIn(0, 7)
        }

        val dayOrder = arrayOf("उद्वेग", "चर", "लाभ", "अमृत", "काल", "शुभ", "रोग")
        val dayStartByWeekday = mapOf(
            Calendar.SUNDAY to 0,
            Calendar.MONDAY to 3,
            Calendar.TUESDAY to 6,
            Calendar.WEDNESDAY to 2,
            Calendar.THURSDAY to 5,
            Calendar.FRIDAY to 1,
            Calendar.SATURDAY to 4
        )
        val startOffset = (dayStartByWeekday[dayOfWeek] ?: 5) + if (isDay) 0 else 2
        val choghadiyaHindi = dayOrder[(startOffset + slotIndex) % dayOrder.size]
        val (choghadiyaEnglish, auspicious) = when (choghadiyaHindi) {
            "अमृत" -> "Auspicious · Best" to true
            "शुभ" -> "Auspicious" to true
            "लाभ" -> "Auspicious · Gain" to true
            "चर" -> "Moderate · Good" to true
            else -> "Reflective" to false
        }

        return PanchangInfo(
            formattedDate = formattedDate,
            liveClock = liveClock,
            sunrise = sunrise,
            sunset = sunset,
            tithiHindi = tithiHindi,
            tithiEnglish = tithiEnglish,
            choghadiyaHindi = choghadiyaHindi,
            choghadiyaEnglish = choghadiyaEnglish,
            auspicious = auspicious
        )
    }

    private fun formatHourMin(totalMinutes: Int): String {
        val h24 = (totalMinutes / 60) % 24
        val m = totalMinutes % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.ENGLISH, "%02d:%02d %s", h12, m, amPm)
    }

    fun todayIsoDate(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date())
    }

    fun daySeed(): Long {
        val cal = Calendar.getInstance()
        return (cal.get(Calendar.YEAR) * 1000L) + cal.get(Calendar.DAY_OF_YEAR)
    }
}

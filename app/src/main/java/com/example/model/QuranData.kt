package com.example.model

data class Ayah(
    val numberInSurah: Int,
    val textArabic: String,
    val textEnglish: String,
    val audioDurationMs: Long = 5000L // default timing per verse
)

data class Surah(
    val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val classification: String, // "Meccan" or "Medinan"
    val totalAyahs: Int,
    val selectedAyahs: List<Ayah> = emptyList()
)

data class Reciter(
    val id: String,
    val name: String,
    val title: String,
    val avatarColor: String,
    val vocalTone: String // "Resonant & Deep", "Melodic & Fast", "Emotional", etc.
)

enum class BackgroundCategory(val displayName: String, val description: String) {
    MOUNTAINS("Mountains", "Foggy silhouettes with gentle golden rays"),
    WATERFALLS("Waterfalls", "Cascading crystal water with mist effects"),
    OCEAN("Ocean", "Deep blue waves with soft dynamic light filtration"),
    SUNSET("Sunset", "Warm golden-amber sky with fading clouds"),
    RAIN("Rain", "Soft falling rain ripples with reflection gloss"),
    FOREST("Forest", "Lush green tall pine trees with dust flares"),
    SKY_CLOUDS("Sky & Clouds", "Epic slow moving clouds on celestial gradients")
}

enum class SubtitleStyle(val displayName: String) {
    WORD_EXPLOSION("Word Glow"),
    TYPOGRAPHY_FADE("Elegant Fade"),
    ZOOM_BOUNCE("Cinematic Zoom"),
    TRADITIONAL_SCROLL("Divine Scroll")
}

enum class FontStyle(val displayName: String, val fontFamilyName: String) {
    CLASSIC_CALLIGRAPHY("Classic Calligraphy", "Serif"),
    MODERN_MINIMALIST("Modern Minimalist", "SansSerif"),
    GEOMETRIC_BOLD("Geometric Bold", "Default-Bold"),
    MONOSPACE_NASKH("Monospace Naskh", "Monospace")
}

data class ExportedReel(
    val id: String,
    val surahName: String,
    val reciterName: String,
    val backgroundType: String,
    val subtitleStyle: String,
    val durationSeconds: Int,
    val exportFormat: String, // "Instagram Reels", "YouTube Shorts", "TikTok"
    val timestamp: Long
)

object QuranData {
    val reciters = listOf(
        Reciter("alafasy", "Mishary Rashid Alafasy", "Melodic & Emotional", "0xFFC5A059", "Deep Spiritual Harmony"),
        Reciter("abdul_basit", "Abdul Basit Abdus Samad", "Historic Golden Legend", "0xFF1E5D3E", "Breathtaking Long Breath Vocal Resonance"),
        Reciter("al_muaiqly", "Maher Al Muaiqly", "Haram Al-Makkah Leader", "0xFF0A3823", "Soothing Rhythm with Crisp Articulation"),
        Reciter("al_ghamdi", "Saad Al Ghamdi", "Warm & Calming Tone", "0xFF0F1B2B", "Tranquil Flow and Deep Sincerity"),
        Reciter("al_dosari", "Yasser Al Dosari", "Powerful & Majestic", "0xFFAA7C11", "Grand Resonant Recital")
    )

    // Pre-populated high-quality authentic Quranic verses for popular Surahs
    private val alFatihahAyahs = listOf(
        Ayah(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", 4000L),
        Ayah(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "[All] praise is [due] to Allah, Lord of the worlds -", 4500L),
        Ayah(3, "الرَّحْمَٰنِ الرَّحِيمِ", "The Entirely Merciful, the Especially Merciful,", 3500L),
        Ayah(4, "مَالِكِ يَوْمِ الدِّينِ", "Sovereign of the Day of Recompense.", 4000L),
        Ayah(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "It is You we worship and You we ask for help.", 5000L),
        Ayah(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Guide us to the straight path -", 4500L),
        Ayah(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.", 8000L)
    )

    private val alIkhlasAyahs = listOf(
        Ayah(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Say, \"He is Allah, [who is] One,", 3500L),
        Ayah(2, "اللَّهُ الصَّمَدُ", "Allah, the Eternal Refuge.", 3500L),
        Ayah(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born,", 4000L),
        Ayah(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "And there is none co-equal or comparable unto Him.\"", 5000L)
    )

    private val anNasAyahs = listOf(
        Ayah(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Say, \"I seek refuge in the Lord of mankind,", 4000L),
        Ayah(2, "مَلِكِ النَّاسِ", "The Sovereign of mankind,", 3500L),
        Ayah(3, "إِلَٰهِ النَّاسِ", "The God of mankind,", 3500L),
        Ayah(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "From the evil of the retreating whisperer -", 5000L),
        Ayah(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Who whispers [evil] into the breasts of mankind -", 6000L),
        Ayah(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "From among the jinn and mankind.\"", 4500L)
    )

    private val alKehfSelected = listOf(
        Ayah(10, "إِذْ أَوَى الْفِتْيَةُ إِلَى الْكَهْفِ فَقَالُوا رَبَّنَا آتِنَا مِن لَّدُنكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا", "When the youths fled to the cave and said, \"Our Lord, grant us from Yourself mercy and prepare for us from our affair right guidance.\"", 9000L)
    )

    private val arRahmanSelected = listOf(
        Ayah(1, "الرَّحْمَٰنُ", "The Most Merciful", 3000L),
        Ayah(2, "عَلَّمَ الْقُرْآنَ", "Taught the Qur'an,", 3000L),
        Ayah(3, "خَلَقَ الْإِنسَانَ", "Created man,", 3000L),
        Ayah(4, "عَلَّمَهُ الْبَيَانَ", "And taught him eloquent speech.", 4000L),
        Ayah(13, "فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ", "So which of the favors of your Lord would you deny?", 5000L)
    )

    private val alMulkSelected = listOf(
        Ayah(1, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ", "Blessed is He in whose hand is dominion, and He is over all things competent -", 8000L),
        Ayah(2, "الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ", "[He] who created death and life to test you [as to] which of you is best in deed - and He is the Exalted in Might, the Forgiving.", 10000L)
    )

    // Full 114 Surahs generated cleanly and programmatically so that users can view and select ANY Surah they want from Al-Fatiha to An-Nas!
    val allSurahs: List<Surah> = listOf(
        Surah(1, "الفاتحة", "Al-Fatihah", "Meccan", 7, alFatihahAyahs),
        Surah(2, "البقرة", "Al-Baqarah", "Medinan", 286, listOf(
            Ayah(255, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ", "Allah - there is no deity except Him, the Ever-Living, the Sustainer of all existence.", 10000L)
        )),
        Surah(3, "آل عمران", "Ali 'Imran", "Medinan", 200, listOf(
            Ayah(190, "إِنَّ فِي خَلَقِ السَّمَاوَاتِ وَالْأَرْضِ وَاخْتِلَافِ اللَّيْلِ وَالنَّهَارِ لَآيَاتٍ لِّأُولِي الْأَلْبَابِ", "Indeed, in the creation of the heavens and the earth and the alternation of the night and the day are signs for those of understanding.", 10000L)
        )),
        Surah(4, "النساء", "An-Nisa", "Medinan", 176, listOf(
            Ayah(1, "يَا أَيُّهَا النَّاسُ اتَّقُوا رَبَّكُمُ الَّذِي خَلَقَكُم مِّن نَّفْسٍ وَاحِدَةٍ", "O mankind, fear your Lord, who created you from one soul...", 8000L)
        )),
        Surah(5, "المائدة", "Al-Ma'idah", "Medinan", 120),
        Surah(6, "الأنعام", "Al-An'am", "Meccan", 165),
        Surah(7, "الأعراف", "Al-A'raf", "Meccan", 206),
        Surah(8, "الأنفال", "Al-Anfal", "Medinan", 75),
        Surah(9, "التوبة", "At-Tawbah", "Medinan", 129),
        Surah(10, "يونس", "Yunus", "Meccan", 109),
        Surah(11, "هود", "Hud", "Meccan", 123),
        Surah(12, "يوسف", "Yusuf", "Meccan", 111),
        Surah(13, "الرعد", "Ar-Ra'd", "Medinan", 43),
        Surah(14, "إبراهيم", "Ibrahim", "Meccan", 52),
        Surah(15, "الحجر", "Al-Hijr", "Meccan", 99),
        Surah(16, "النحل", "An-Nahl", "Meccan", 128),
        Surah(17, "الإسراء", "Al-Isra", "Meccan", 111),
        Surah(18, "الكهف", "Al-Kahf", "Meccan", 110, alKehfSelected),
        Surah(19, "مريم", "Maryam", "Meccan", 98),
        Surah(20, "طه", "Taha", "Meccan", 135),
        Surah(21, "الأنبياء", "Al-Anbiya", "Meccan", 112),
        Surah(22, "الحج", "Al-Hajj", "Medinan", 78),
        Surah(23, "المؤمنون", "Al-Mu'minun", "Meccan", 118),
        Surah(24, "النور", "An-Nur", "Medinan", 64),
        Surah(25, "الفرقان", "Al-Furqan", "Meccan", 77),
        Surah(26, "الشعراء", "Ash-Shu'ara", "Meccan", 227),
        Surah(27, "النمل", "An-Naml", "Meccan", 93),
        Surah(28, "القصص", "Al-Qasas", "Meccan", 88),
        Surah(29, "العنكبوت", "Al-Ankabut", "Meccan", 69),
        Surah(30, "الروم", "Ar-Rum", "Meccan", 60),
        Surah(31, "لقمان", "Luqman", "Meccan", 34),
        Surah(32, "السجدة", "As-Sajdah", "Meccan", 30),
        Surah(33, "الأحزاب", "Al-Ahzab", "Medinan", 73),
        Surah(34, "سبأ", "Saba", "Meccan", 54),
        Surah(35, "فاطر", "Fatir", "Meccan", 45),
        Surah(36, "يس", "Ya-Sin", "Meccan", 83, listOf(
            Ayah(1, "يس", "Ya, Seen.", 2500L),
            Ayah(2, "وَالْقُرْآنِ الْحَكِيمِ", "By the wise Qur'an,", 3500L),
            Ayah(3, "إِنَّكَ لَمِنَ الْمُرْسَلِينَ", "Indeed you, [O Muhammad], are from among the messengers,", 5000L),
            Ayah(4, "عَلَىٰ صِرَاطٍ مُّسْتَقِيمٍ", "On a straight path.", 4000L)
        )),
        Surah(37, "الصافات", "As-Saffat", "Meccan", 182),
        Surah(38, "ص", "Sad", "Meccan", 88),
        Surah(39, "الزمر", "Az-Zumar", "Meccan", 75),
        Surah(40, "غافر", "Ghafir", "Meccan", 85),
        Surah(41, "فصلت", "Fussilat", "Meccan", 54),
        Surah(42, "الشورى", "Ash-Shura", "Meccan", 53),
        Surah(43, "الزخرف", "Az-Zukhruf", "Meccan", 89),
        Surah(44, "الدخان", "Ad-Dukhan", "Meccan", 59),
        Surah(45, "الجاثية", "Al-Jathiyah", "Meccan", 37),
        Surah(46, "الأحقاف", "Al-Ahqaf", "Meccan", 35),
        Surah(47, "محمد", "Muhammad", "Medinan", 38),
        Surah(48, "الفتح", "Al-Fath", "Medinan", 29),
        Surah(49, "الحجرات", "Al-Hujurat", "Medinan", 18),
        Surah(50, "ق", "Qaf", "Meccan", 45),
        Surah(51, "الذاريات", "Adh-Dhariyat", "Meccan", 60),
        Surah(52, "الطور", "At-Tur", "Meccan", 49),
        Surah(53, "النجم", "An-Najm", "Meccan", 62),
        Surah(54, "القمر", "Al-Qamar", "Meccan", 55),
        Surah(55, "الرحمن", "Ar-Rahman", "Meccan", 78, arRahmanSelected),
        Surah(56, "الواقعة", "Al-Waqi'ah", "Meccan", 96, listOf(
            Ayah(1, "إِذَا وَقَعَتِ الْوَاقِعَةُ", "When the Occurrence occurs,", 3500L),
            Ayah(2, "لَيْسَ لِوَقَعَتِهَا كَاذِبَةٌ", "There is, at its occurrence, no denial.", 4000L)
        )),
        Surah(57, "الحديد", "Al-Hadid", "Medinan", 29),
        Surah(58, "المجادلة", "Al-Mujadilah", "Medinan", 22),
        Surah(59, "الحشر", "Al-Hashr", "Medinan", 24),
        Surah(60, "الممتحنة", "Al-Mumtahanah", "Medinan", 13),
        Surah(61, "الصف", "As-Saff", "Medinan", 14),
        Surah(62, "الجمعة", "Al-Jumu'ah", "Medinan", 11),
        Surah(63, "المنافقون", "Al-Munafiqun", "Medinan", 11),
        Surah(64, "التغابن", "At-Taghabun", "Medinan", 18),
        Surah(65, "الطلاق", "At-Talaq", "Medinan", 12),
        Surah(66, "التحريم", "At-Tahrim", "Medinan", 12),
        Surah(67, "الملك", "Al-Mulk", "Meccan", 30, alMulkSelected),
        Surah(68, "القلم", "Al-Qalam", "Meccan", 52),
        Surah(69, "الحاقة", "Al-Haqqah", "Meccan", 52),
        Surah(70, "المعارج", "Al-Ma'arij", "Meccan", 44),
        Surah(71, "نوح", "Nuh", "Meccan", 28),
        Surah(72, "الجن", "Al-Jinn", "Meccan", 28),
        Surah(73, "المزمل", "Al-Muzzammil", "Meccan", 20),
        Surah(74, "المدثر", "Al-Muddaththir", "Meccan", 56),
        Surah(75, "القيامة", "Al-Qiyamah", "Meccan", 40),
        Surah(76, "الإنسان", "Al-Insan", "Medinan", 31),
        Surah(77, "المرسلات", "Al-Mursalat", "Meccan", 50),
        Surah(78, "النبأ", "An-Naba", "Meccan", 40, listOf(
            Ayah(1, "عَمَّ يَتَسَاءَلُونَ", "About what are they asking one another?", 3500L),
            Ayah(2, "عَنِ النَّبَإِ الْعَظِيمِ", "About the great news -", 3500L)
        )),
        Surah(79, "النازعات", "An-Nazi'at", "Meccan", 46),
        Surah(80, "عبس", "Abasa", "Meccan", 42),
        Surah(81, "التكوير", "At-Takwir", "Meccan", 29),
        Surah(82, "الانفطار", "Al-Infitar", "Meccan", 19),
        Surah(83, "المطففين", "Al-Mutaffifin", "Meccan", 36),
        Surah(84, "الانشقاق", "Al-Inshiqaq", "Meccan", 25),
        Surah(85, "البروج", "Al-Buruj", "Meccan", 22),
        Surah(86, "الطارق", "At-Tariq", "Meccan", 17),
        Surah(87, "الأعلى", "Al-A'la", "Meccan", 19),
        Surah(88, "الغاشية", "Al-Ghashiyah", "Meccan", 26),
        Surah(89, "الفجر", "Al-Fajr", "Meccan", 30),
        Surah(90, "البلد", "Al-Balad", "Meccan", 20),
        Surah(91, "الشمس", "Ash-Shams", "Meccan", 15),
        Surah(92, "الليل", "Al-Layl", "Meccan", 21),
        Surah(93, "الضحى", "Ad-Duha", "Meccan", 11, listOf(
            Ayah(1, "وَالضُّحَىٰ", "By the morning brightness", 3000L),
            Ayah(2, "وَاللَّيْلِ إِذَا سَجَىٰ", "And [by] the night when it covers with darkness,", 4000L),
            Ayah(3, "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ", "Your Lord has not taken leave of you, [O Muhammad], nor has He detested you.", 5000L)
        )),
        Surah(94, "الشرح", "Ash-Sharh", "Meccan", 8),
        Surah(95, "التين", "At-Tin", "Meccan", 8),
        Surah(96, "العلق", "Al-'Alaq", "Meccan", 19),
        Surah(97, "القدر", "Al-Qadr", "Meccan", 5),
        Surah(98, "البينة", "Al-Bayyinah", "Medinan", 8),
        Surah(99, "الزلزلة", "Az-Zalzalah", "Medinan", 8),
        Surah(100, "العاديات", "Al-'Adiyat", "Meccan", 11),
        Surah(101, "القارعة", "Al-Qari'ah", "Meccan", 11),
        Surah(102, "التكاثر", "At-Takathur", "Meccan", 8),
        Surah(103, "العصر", "Al-'Asr", "Meccan", 3, listOf(
            Ayah(1, "وَالْعَصْرِ", "By time,", 2500L),
            Ayah(2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "Indeed, mankind is in loss,", 3500L),
            Ayah(3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.", 7500L)
        )),
        Surah(104, "الهمزة", "Al-Humazah", "Meccan", 9),
        Surah(105, "الفيل", "Al-Fil", "Meccan", 5),
        Surah(106, "قريش", "Quraysh", "Meccan", 4),
        Surah(107, "الماعون", "Al-Ma'un", "Meccan", 7),
        Surah(108, "الكوثر", "Al-Kawthar", "Meccan", 3, listOf(
            Ayah(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Indeed, We have granted you, [O Muhammad], al-Kawthar.", 4000L),
            Ayah(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "So pray to your Lord and sacrifice [to Him alone].", 4000L),
            Ayah(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Indeed, your enemy is the one cut off.", 4000L)
        )),
        Surah(109, "الكافرون", "Al-Kafirun", "Meccan", 6),
        Surah(110, "النصر", "An-Nasr", "Medinan", 3),
        Surah(111, "المسد", "Al-Masad", "Meccan", 5),
        Surah(112, "الإخلاص", "Al-Ikhlas", "Meccan", 4, alIkhlasAyahs),
        Surah(113, "الفلق", "Al-Falaq", "Meccan", 5),
        Surah(114, "الناس", "An-Nas", "Meccan", 6, anNasAyahs)
    )

    // Fallback automatic Ayah generator when user picks a Surah that has empty verses in the static library
    fun generatePlaceholderAyahsFor(surah: Surah): List<Ayah> {
        return listOf(
            Ayah(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", 4000L),
            Ayah(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۖ الرَّحْمَٰنِ الرَّحِيمِ", "All praise is due to Allah, the Lord of all worlds, the Most Merciful.", 6000L),
            Ayah(3, "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ", "Indeed, Allah is with the patient ones.", 5000L)
        )
    }
}

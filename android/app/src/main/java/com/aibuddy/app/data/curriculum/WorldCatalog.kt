package com.aibuddy.app.data.curriculum

import com.aibuddy.app.data.model.ConceptCard
import com.aibuddy.app.data.model.DifficultyLevel
import com.aibuddy.app.data.model.Exercise
import com.aibuddy.app.data.model.Lesson
import com.aibuddy.app.data.model.WorldInfo
import com.aibuddy.app.ui.theme.BuddyPurple
import com.aibuddy.app.ui.theme.DeepForestGreen
import com.aibuddy.app.ui.theme.DiamondCyan
import com.aibuddy.app.ui.theme.EmeraldTeal
import com.aibuddy.app.ui.theme.InfoBlue
import com.aibuddy.app.ui.theme.PrimaryGreen
import com.aibuddy.app.ui.theme.RewardGold
import com.aibuddy.app.ui.theme.RubyRed
import com.aibuddy.app.ui.theme.SapphireBlue
import com.aibuddy.app.ui.theme.StreakOrange

object WorldCatalog {
    val worlds: List<WorldInfo> = listOf(
        WorldInfo(
            id = 1,
            titleFa = "مبانی هوش مصنوعی",
            subtitleFa = "شروع سفر از صفر مطلق",
            descriptionFa = "درک ساده و شفاف مفاهیم پایه هوش مصنوعی، یادگیری ماشین، شبکه‌های عصبی و مدل‌های زبانی بزرگ.",
            accentColor = PrimaryGreen,
            badgeEmoji = "🌱",
            requiredXpToUnlock = 0
        ),
        WorldInfo(
            id = 2,
            titleFa = "مهندسی پرامپت",
            subtitleFa = "هنر گفتگو و دستورنویسی دقیق",
            descriptionFa = "یاد بگیرید چگونه با دادن نقش، زمینه و قالب خروجی، پاسخ‌های فوق‌العاده دقیق از هوش مصنوعی بگیرید.",
            accentColor = BuddyPurple,
            badgeEmoji = "✨",
            requiredXpToUnlock = 100
        ),
        WorldInfo(
            id = 3,
            titleFa = "چت‌جی‌پی‌تی و دستیارهای هوشمند",
            subtitleFa = "همکار همه‌کاره روزمره",
            descriptionFa = "تسلط بر خلاصه‌سازی، تحلیل اسناد، راستی‌آزمایی، دستورالعمل‌های سفارشی و پنجره زمینه.",
            accentColor = InfoBlue,
            badgeEmoji = "💬",
            requiredXpToUnlock = 220
        ),
        WorldInfo(
            id = 4,
            titleFa = "تولید تصویر با هوش مصنوعی",
            subtitleFa = "تبدیل ایده به آثار بصری",
            descriptionFa = "ساخت پرامپت‌های تصویری حرفه‌ای با کنترل نورپردازی، زاویه دوربین، سبک هنری و نسبت تصویر.",
            accentColor = RubyRed,
            badgeEmoji = "🎨",
            requiredXpToUnlock = 350
        ),
        WorldInfo(
            id = 5,
            titleFa = "ویدئو و صدای هوشمند",
            subtitleFa = "داستان‌سرایی چندرسانه‌ای",
            descriptionFa = "تولید گفتار طبیعی فارسی، طراحی صدا، ساخت کلیپ‌های ویدئویی و اخلاق استفاده از صدای مصنوعی.",
            accentColor = StreakOrange,
            badgeEmoji = "🎬",
            requiredXpToUnlock = 500
        ),
        WorldInfo(
            id = 6,
            titleFa = "ابزارهای بهره‌وری هوش مصنوعی",
            subtitleFa = "انجام کارهای روزانه در نصف زمان",
            descriptionFa = "مدیریت ایمیل، صورت‌جلسه خودکار، فرمول‌های اکسل، ساخت اسلاید و یادداشت‌برداری هوشمند.",
            accentColor = EmeraldTeal,
            badgeEmoji = "⚡",
            requiredXpToUnlock = 660
        ),
        WorldInfo(
            id = 7,
            titleFa = "هوش مصنوعی در کسب‌وکار و کار",
            subtitleFa = "رشد درآمد و تصمیم‌گیری داده‌محور",
            descriptionFa = "تحلیل بازار، کپی‌رایتینگ، پشتیبانی مشتری، سئو، داشبورد شاخص‌ها و محاسبه بازگشت سرمایه AI.",
            accentColor = RewardGold,
            badgeEmoji = "💼",
            requiredXpToUnlock = 840
        ),
        WorldInfo(
            id = 8,
            titleFa = "کدنویسی و ساخت اپلیکیشن",
            subtitleFa = "برنامه‌نویسی هوشمند با دستیار کد",
            descriptionFa = "تولید کد تمیز، خطایابی سریع، نوشتن تست، طراحی API و امنیت کلیدهای محرمانه.",
            accentColor = SapphireBlue,
            badgeEmoji = "💻",
            requiredXpToUnlock = 1020
        ),
        WorldInfo(
            id = 9,
            titleFa = "اتوماسیون و ایجنت‌های هوشمند",
            subtitleFa = "سیستم‌های خودکار و متصل به ابزار",
            descriptionFa = "ساخت جریان‌های کاری، فراخوانی ابزارها، RAG، حافظه ایجنت‌ها و تایید انسانی.",
            accentColor = DeepForestGreen,
            badgeEmoji = "🤖",
            requiredXpToUnlock = 1220
        ),
        WorldInfo(
            id = 10,
            titleFa = "پروژه‌های پیشرفته و چالش‌های تخصصی",
            subtitleFa = "معماری محصول واقعی و آزمون نهایی",
            descriptionFa = "ارزیابی مدل‌ها، دفاع در برابر تزریق پرامپت، معماری مقیاس‌پذیر و پروژه نهایی.",
            accentColor = DiamondCyan,
            badgeEmoji = "🏆",
            requiredXpToUnlock = 1450
        )
    )

    fun stageTitlesForWorld(worldId: Int): List<Pair<String, String>> = when (worldId) {
        1 -> listOf(
            "آشنایی با دنیای هوش مصنوعی" to "مفاهیم پایه و تفاوت هوش مصنوعی با برنامه‌های سنتی",
            "یادگیری ماشین و داده‌ها" to "نحوه یادگیری مدل‌ها از الگوها و داده‌های آموزشی",
            "شبکه‌های عصبی و مدل‌های زبانی" to "توکن‌ها، پیش‌بینی کلمه بعدی و معماری ترنسفورمر",
            "توهم مدل، اخلاق و حریم خصوصی" to "تشخیص خطاهای هوش مصنوعی و استفاده امن",
            "درخت‌های تصمیم و رده‌بندی" to "چگونه ماشین‌ها دسته‌بندی می‌کنند",
            "یادگیری بدون ناظر و خوشه‌بندی" to "کشف الگوهای پنهان در داده‌ها",
            "بینایی ماشین مقدماتی" to "چگونه کامپیوتر تصویر را می‌فهمد",
            "پردازش زبان طبیعی" to "فهم ساختار زبان انسانی و زبان فارسی",
            "ارزیابی دقت مدل‌ها" to "آشنایی با معیارهای صحت و خطا",
            "جمع‌بندی مبانی هوش مصنوعی" to "مرور جامع مفاهیم جهان اول"
        )
        2 -> listOf(
            "کالبدشکافی یک پرامپت عالی" to "اجزای کلیدی دستور: نقش، زمینه، هدف و قالب",
            "تکنیک‌های حرفه‌ای پرامپت" to "یادگیری چندنمونه‌ای، زنجیره تفکر و اصلاح تدریجی",
            "ساختاردهی خروجی JSON و جدول" to "دریافت خروجی منظم برای کارهای دقیق",
            "کنترل لحن و مخاطب" to "تنظیم لحن رسمی، آموزشی یا خلاقانه",
            "پرامپت‌های تحلیلی و مقایسه" to "تصمیم‌گیری و نقد ساختارمند",
            "محدودیت‌ها و قیود منفی" to "جلوگیری از پاسخ‌های حاشیه‌ای",
            "الگوهای آماده برای کارهای تکراری" to "ساخت کتابخانه پرامپت شخصی",
            "پرامپت‌های چندمرحله‌ای" to "شکستن کارهای بزرگ به گام‌های کوچک",
            "عیب‌یابی پرامپت‌های ضعیف" to "تبدیل پرامپت مبهم به دستور دقیق",
            "آزمون جامع مهندسی پرامپت" to "چالش نهایی پرامپت‌نویسی"
        )
        else -> listOf(
            "مبانی و مفاهیم کلیدی" to "آشنایی اصولی با ابزارها و ساختار این جهان",
            "کاربردهای عملی و پیشرفته" to "اجرای سناریوهای واقعی و آزمون پایان مرحله",
            "بهینه‌سازی جریان کار" to "افزایش کیفیت و سرعت در پروژه‌های روزمره",
            "الگوهای حرفه‌ای" to "تکنیک‌های استاندارد صنعت",
            "خطایابی و کنترل کیفیت" to "تشخیص نقاط ضعف و بهبود خروجی",
            "یکپارچه‌سازی با ابزارهای دیگر" to "اتصال هوشمند به فرآیندهای واقعی",
            "مقیاس‌پذیری و سرعت" to "کاهش هزینه و زمان اجرا",
            "امنیت و نکات اخلاقی" to "رعایت اصول حرفه‌ای و حریم خصوصی",
            "مطالعه موردی واقعی" to "بررسی پروژه‌های موفق",
            "چالش جامع پایان جهان" to "ارزیابی نهایی مهارت‌های این جهان"
        )
    }
}

internal fun authoredLesson(
    worldId: Int,
    stage: Int,
    num: Int,
    titleFa: String,
    summaryFa: String,
    difficulty: DifficultyLevel,
    minutes: Int = 4,
    xp: Int = 20 + (worldId * 3),
    coins: Int = 12 + worldId,
    isExam: Boolean = (num == 5),
    concepts: List<ConceptCard>,
    exercises: List<Exercise>
): Lesson {
    val id = "w${worldId}_s${stage}_l${num}"
    return Lesson(
        id = id,
        worldId = worldId,
        stageNumber = stage,
        lessonNumber = num,
        titleFa = titleFa,
        summaryFa = summaryFa,
        difficulty = difficulty,
        estimatedMinutes = minutes,
        xpReward = if (isExam) xp + 25 else xp,
        coinReward = if (isExam) coins + 20 else coins,
        isStageExam = isExam,
        isAuthored = true,
        conceptCards = concepts,
        exercises = exercises
    )
}

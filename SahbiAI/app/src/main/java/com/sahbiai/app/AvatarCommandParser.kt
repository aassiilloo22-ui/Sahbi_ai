package com.sahbiai.app

/**
 * Turns short Tunisian-Arabic avatar instructions into typed actions.
 * The 3D renderer will consume these actions; this parser does not pretend
 * to animate the reference PNG by itself.
 */
enum class AvatarMotion {
    IDLE, SMILE, LAUGH, WAVE, SIT, STAND, WALK, DANCE,
    TURN_AROUND, TURN_LEFT, TURN_RIGHT, CHANGE_OUTFIT
}

data class OutfitSpec(
    val garment: String? = null,
    val color: String? = null
)

data class AvatarCommand(
    val motion: AvatarMotion,
    val outfit: OutfitSpec? = null,
    val reply: String
)

object AvatarCommandParser {
    fun parse(text: String): AvatarCommand? {
        val value = normalize(text)
        if (value.isBlank()) return null

        if (has(value, "بدل", "غير", "البس", "البسي", "لبس", "لبسي") &&
            has(value, "دبش", "لبسه", "ملابس", "فستان", "تنوره", "سروال", "قميص", "جاكيت")) {
            val garment = when {
                has(value, "فستان") -> "فستان"
                has(value, "تنوره") -> "تنورة"
                has(value, "سروال") -> "سروال"
                has(value, "قميص") -> "قميص"
                has(value, "جاكيت") -> "جاكيت"
                else -> null
            }
            val color = when {
                has(value, "احمر", "حمراء") -> "أحمر"
                has(value, "ازرق", "زرقاء") -> "أزرق"
                has(value, "اسود", "سوداء") -> "أسود"
                has(value, "ابيض", "بيضاء") -> "أبيض"
                has(value, "وردي", "زهري") -> "وردي"
                has(value, "اخضر", "خضراء") -> "أخضر"
                else -> null
            }
            return AvatarCommand(
                AvatarMotion.CHANGE_OUTFIT,
                OutfitSpec(garment, color),
                "حاضر، نبدّل اللبسة كيما طلبت."
            )
        }

        return when {
            has(value, "اضحك", "اضحكي", "ضحك", "تضحك") ->
                AvatarCommand(AvatarMotion.LAUGH, reply = "هههه، ضحّكتني!")
            has(value, "ابتسم", "ابتسمي", "بسم", "ابتسامه") ->
                AvatarCommand(AvatarMotion.SMILE, reply = "أكيد، ابتسامة ليك.")
            has(value, "اقعد", "اقعدي", "اجلس", "اجلسي") ->
                AvatarCommand(AvatarMotion.SIT, reply = "حاضر، نقعد.")
            has(value, "قوم", "قومي", "انهض", "انهضي", "واقف", "واقفه") ->
                AvatarCommand(AvatarMotion.STAND, reply = "حاضر، نوقف.")
            has(value, "امشي", "امشيلي", "تمشي", "امشي شوي") ->
                AvatarCommand(AvatarMotion.WALK, reply = "نمشي شوية.")
            has(value, "ارقص", "ارقصي", "رقص") ->
                AvatarCommand(AvatarMotion.DANCE, reply = "يلا نرقص!")
            has(value, "دوري", "دور", "استديري", "لفي", "لف") ->
                AvatarCommand(AvatarMotion.TURN_AROUND, reply = "حاضر، ندور.")
            has(value, "لوحي", "لوح", "سلمي", "سلم", "حييني") ->
                AvatarCommand(AvatarMotion.WAVE, reply = "أهلا بيك!")
            else -> null
        }
    }

    private fun has(value: String, vararg words: String): Boolean =
        words.any { value.contains(normalize(it)) }

    private fun normalize(input: String): String = input
        .lowercase()
        .replace("ـ", "")
        .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ى', 'ي')
        .replace('ة', 'ه')
        .trim()
}

package com.example.data

import androidx.annotation.ColorLong

/**
 * Supported mobile networks in Egypt and their GSM call-forwarding presets.
 *
 * Unconditional call forwarding (*21*TARGET# / **21*TARGET#) and cancellation
 * (##002# / ##21#) follow the GSM standard across all carriers; only the
 * short target number differs by operator.
 */
enum class EgyptianCarrier(
    val id: String,
    val displayNameAr: String,
    val shortNameAr: String,
    @param:ColorLong val brandColorHex: Long,
    val codes: List<UssdPreset>,
) {
    VODAFONE(
        id = "vodafone",
        displayNameAr = "فودافون",
        shortNameAr = "فودافون",
        brandColorHex = 0xFFE60000L,
        codes = listOf(
            UssdPreset(
                id = "vf_777",
                code = "*21*777#",
                label = "غير متاح / خدمة مغلق",
                note = "الكود الأشهر على فودافون (من صورتك)",
                isRecommended = true,
            ),
            UssdPreset(
                id = "vf_787",
                code = "*21*787#",
                label = "خدمة غير متاح — بديل ٢",
                note = "خيار بديل فعال (من صورتك)",
            ),
            UssdPreset(
                id = "vf_825",
                code = "*21*825#",
                label = "خدمة غير متاح — بديل ٣",
                note = "خيار بديل فعال (من صورتك)",
            ),
            UssdPreset(
                id = "vf_0200",
                code = "*21*0200#",
                label = "الرقم غير صحيح / خارج الخدمة",
                note = "بديل احتياطي إذا لم يعمل الرقم المختصر",
            ),
        ),
    ),
    ORANGE(
        id = "orange",
        displayNameAr = "أورنج",
        shortNameAr = "أورنج",
        brandColorHex = 0xFFFF6600L,
        codes = listOf(
            UssdPreset(
                id = "or_0200",
                code = "*21*0200#",
                label = "تحويل لكل المكالمات (غير صحيح)",
                note = "يجعل المتصل يسمع أن الرقم خارج الخدمة",
                isRecommended = true,
            ),
            UssdPreset(
                id = "or_gsm_21",
                code = "**21*0200#",
                label = "صيغة GSM الرسمية",
                note = "إذا لم يستجب الكود بنجمة واحدة",
            ),
            UssdPreset(
                id = "or_62",
                code = "**62*0200#",
                label = "غير متاح عند انقطاع الشبكة فقط",
                note = "يُفعّل فقط عندما يكون الهاتف مغلقاً أو بلا تغطية",
                cancelOverride = "##62#",
            ),
        ),
    ),
    E_AND(
        id = "etisalat",
        displayNameAr = "إي آند",
        shortNameAr = "إي آند",
        brandColorHex = 0xFF719E19L,
        codes = listOf(
            UssdPreset(
                id = "et_787",
                code = "*21*787#",
                label = "خدمة غير متاح المباشرة",
                note = "الكود المعروف لشبكة اتصالات / إي آند",
                isRecommended = true,
            ),
            UssdPreset(
                id = "et_0200",
                code = "*21*0200#",
                label = "الرقم غير صحيح / خارج الخدمة",
                note = "خيار بديل يوقف استقبال المكالمات",
            ),
            UssdPreset(
                id = "et_gsm_787",
                code = "**21*787#",
                label = "صيغة GSM الرسمية",
                note = "بديل إذا تطلب هاتفك نجمتين في البداية",
            ),
        ),
    ),
    WE(
        id = "we",
        displayNameAr = "وي",
        shortNameAr = "وي",
        brandColorHex = 0xFF6A2C91L,
        codes = listOf(
            UssdPreset(
                id = "we_0200",
                code = "*21*0200#",
                label = "الرقم غير صحيح / خارج الخدمة",
                note = "الأنسب لتفعيل عدم إتاحة خط WE",
                isRecommended = true,
            ),
            UssdPreset(
                id = "we_gsm_0200",
                code = "**21*0200#",
                label = "صيغة GSM الرسمية",
                note = "بديل بصيغة نجمتين لمعظم الهواتف",
            ),
            UssdPreset(
                id = "we_777",
                code = "*21*777#",
                label = "تجربة الرقم المختصر 777",
                note = "خيار بديل للتجربة حسب نوع الباقة والخط",
            ),
        ),
    );

    companion object {
        fun fromId(id: String?): EgyptianCarrier =
            entries.firstOrNull { it.id == id } ?: VODAFONE
    }
}

data class UssdPreset(
    val id: String,
    val code: String,
    val label: String,
    val note: String,
    val isRecommended: Boolean = false,
    val isCustom: Boolean = false,
    val cancelOverride: String? = null,
)

enum class CancelMode(val code: String, val labelAr: String) {
    CANCEL_ALL("##002#", "كل التحويلات"),
    CANCEL_UNCONDITIONAL("##21#", "تحويل الكل فقط");

    companion object {
        fun fromCode(code: String?): CancelMode =
            entries.firstOrNull { it.code == code } ?: CANCEL_ALL
    }
}

object UssdCodes {
    const val CHECK_STATUS = "*#21#"
    const val CANCEL_ALL = "##002#"
    const val CANCEL_21 = "##21#"

    /**
     * Converts either a plain target number (e.g., "0200", "777") or a full MMI code
     * (e.g., "*21*777#") into a validated, normalized MMI string, or returns null if invalid.
     */
    fun normalizeCustomCode(raw: String): String? {
        val cleaned = raw.trim().replace(" ", "")
        if (cleaned.isEmpty()) return null

        val validFullMmi = Regex("^[\\*#]{1,2}[0-9\\*#]+#$")
        val validDigitsOnly = Regex("^[0-9]{2,15}$")

        return when {
            validFullMmi.matches(cleaned) -> cleaned
            validDigitsOnly.matches(cleaned) -> "*21*$cleaned#"
            else -> null
        }
    }
}

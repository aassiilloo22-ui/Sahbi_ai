package com.sahbiai.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import java.text.Normalizer

/**
 * Executes only explicit, local phone commands.
 * Calls and messages open Android's confirmation UI; nothing is sent silently.
 */
object PhoneCommandRouter {
    fun handle(context: Context, raw: String): String? {
        val command = normalize(raw)
        if (command.isBlank()) return null

        when {
            containsAny(command, "افتح الواي فاي", "حل الواي فاي", "اعدادات الواي فاي", "wifi") ->
                return launchSettings(context, Settings.ACTION_WIFI_SETTINGS, "حلّيتلك إعدادات الواي فاي.")
            containsAny(command, "افتح البلوتوث", "حل البلوتوث", "اعدادات البلوتوث", "bluetooth") ->
                return launchSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS, "حلّيتلك إعدادات البلوتوث.")
            containsAny(command, "افتح الاعدادات", "حل الاعدادات", "اعدادات الهاتف", "settings") ->
                return launchSettings(context, Settings.ACTION_SETTINGS, "تفضل، إعدادات الهاتف.")
            containsAny(command, "افتح الكاميرا", "حل الكاميرا", "شغل الكاميرا") ->
                return launchIntent(context, Intent("android.media.action.IMAGE_CAPTURE"), "حلّيتلك الكاميرا.")
            containsAny(command, "اتصل", "عيط", "اعمل مكالمه", "مكالمة") -> {
                val number = Regex("[+0-9][0-9 +()-]{5,}").find(raw)?.value?.trim()
                if (number.isNullOrBlank()) return "قلّي الرقم اللي تحب تتصل بيه."
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(number)))
                return launchIntent(context, intent, "حضّرتلك الرقم في شاشة الاتصال. أكّد المكالمة من غادي.")
            }
            containsAny(command, "ابعث مساج", "ابعث رسالة", "اكتب مساج", "اكتب رسالة", "sms") -> {
                val number = Regex("[+0-9][0-9 +()-]{5,}").find(raw)?.value?.trim()
                val uri = if (number.isNullOrBlank()) Uri.parse("smsto:")
                    else Uri.parse("smsto:" + Uri.encode(number))
                return launchIntent(context, Intent(Intent.ACTION_SENDTO, uri), "حلّيتلك تطبيق الرسائل. راجع المحتوى واضغط إرسال بنفسك.")
            }
            containsAny(command, "افتح", "حل", "شغل", "وريني") -> {
                val requested = command
                    .replace(Regex("^(يا صاحبي|assiliano)\\s*"), "")
                    .replace(Regex("^(افتح|حل|شغل|وريني)\\s*"), "")
                    .trim()
                if (requested.isBlank()) return null
                val app = findApp(context, requested) ?: return null
                return try {
                    context.startActivity(app.second.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    "حاضر، حلّيتلك ${app.first}."
                } catch (_: Exception) {
                    "ما نجمتش نحلّ التطبيق هذا."
                }
            }
        }
        return null
    }

    private fun launchSettings(context: Context, action: String, success: String): String =
        launchIntent(context, Intent(action), success)

    private fun launchIntent(context: Context, intent: Intent, success: String): String = try {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (intent.resolveActivity(context.packageManager) == null) "التطبيق أو الإعداد هذا موش متوفر في الهاتف."
        else {
            context.startActivity(intent)
            success
        }
    } catch (_: Exception) {
        "ما نجمتش نفتح الصفحة المطلوبة."
    }

    private fun findApp(context: Context, requested: String): Pair<String, Intent>? {
        val aliases = mapOf(
            "واتساب" to listOf("whatsapp"), "واتس اب" to listOf("whatsapp"),
            "فيسبوك" to listOf("facebook"), "فايسبوك" to listOf("facebook"),
            "انستغرام" to listOf("instagram"), "انستا" to listOf("instagram"),
            "يوتيوب" to listOf("youtube"), "تيكتوك" to listOf("tiktok"),
            "تيك توك" to listOf("tiktok"), "كروم" to listOf("chrome"),
            "جوجل" to listOf("google"), "تيليغرام" to listOf("telegram"),
            "تلغرام" to listOf("telegram"), "خرائط" to listOf("maps")
        )
        val candidates = aliases[requested] ?: listOf(requested)
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        val matches = context.packageManager.queryIntentActivities(query, 0)
        for (candidate in candidates) {
            val found = matches.firstOrNull {
                normalize(it.loadLabel(context.packageManager).toString()).contains(candidate) ||
                    it.activityInfo.packageName.lowercase().contains(candidate.replace(" ", ""))
            }
            if (found != null) {
                val launch = context.packageManager.getLaunchIntentForPackage(found.activityInfo.packageName)
                if (launch != null) return found.loadLabel(context.packageManager).toString() to launch
            }
        }
        return null
    }

    private fun containsAny(value: String, vararg words: String): Boolean =
        words.any { value.contains(normalize(it)) }

    private fun normalize(input: String): String {
        val stripped = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
            .replace("ـ", "")
            .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
            .replace('ى', 'ي').replace('ة', 'ه')
        return stripped.replace(Regex("\\s+"), " ").trim()
    }
}

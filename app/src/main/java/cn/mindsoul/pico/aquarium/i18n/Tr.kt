package cn.mindsoul.pico.aquarium.i18n

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** "system" follows the device locale (non-Chinese falls back to English); "zh" / "en" are manual overrides. */
object AppLang {
    var mode by mutableStateOf("system")
}

val isZh: Boolean
    get() = when (AppLang.mode) {
        "zh" -> true
        "en" -> false
        else -> Locale.getDefault().language == "zh"
    }

fun tr(zh: String, en: String): String = if (isZh) zh else en

private const val PREFS = "app_lang"
private const val KEY = "mode"

fun initAppLang(context: Context) {
    val saved = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "system") ?: "system"
    AppLang.mode = if (saved in listOf("system", "zh", "en")) saved else "system"
}

fun setAppLang(context: Context, mode: String) {
    val value = if (mode in listOf("system", "zh", "en")) mode else "system"
    context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, value).apply()
    AppLang.mode = value
}

private val cjk = Regex("[\\u4e00-\\u9fff]")

/** Server-provided text may be Chinese only; in English mode replace it with a generic message. */
fun trServer(message: String?, zhFallback: String, enFallback: String): String {
    val text = message?.takeIf { it.isNotBlank() } ?: return tr(zhFallback, enFallback)
    return if (!isZh && cjk.containsMatchIn(text)) enFallback else text
}

package com.example.i18n

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.games.GameQuestionGenerator.toNepaliNumber
import com.example.ui.theme.SunYellow

enum class AppLanguage(val code: String, val shortLabel: String, val fullLabel: String) {
    NE("ne", "ने", "नेपाली"),
    EN("en", "EN", "English");

    fun toggled(): AppLanguage = if (this == NE) EN else NE

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NE
    }
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.NE }

@Composable
fun tr(ne: String, en: String): String =
    if (LocalAppLanguage.current == AppLanguage.EN) en else ne

fun tr(lang: AppLanguage, ne: String, en: String): String =
    if (lang == AppLanguage.EN) en else ne

@Composable
fun localizedNumber(value: Int): String =
    if (LocalAppLanguage.current == AppLanguage.EN) value.toString() else toNepaliNumber(value)

object LanguagePreferenceStore {
    private const val PREFS_NAME = "smart_school_prefs"
    private const val KEY_LANGUAGE = "app_language"

    fun load(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.NE.code))
    }

    fun save(context: Context, language: AppLanguage) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language.code)
            .apply()
    }
}

/**
 * Compact 48.dp-accessible top header pill to switch instantly between Nepali and English.
 */
@Composable
fun LanguageToggleChip(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onDarkHeader: Boolean = true,
) {
    val bgColor = if (onDarkHeader) Color.White.copy(alpha = 0.22f)
    else MaterialTheme.colorScheme.primaryContainer
    val borderColor = if (onDarkHeader) Color.White.copy(alpha = 0.50f)
    else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    val contentDesc = if (language == AppLanguage.NE) "Switch language to English" else "भाषा नेपालीमा बदल्नुहोस्"

    Box(
        modifier = modifier
            .height(48.dp)
            .testTag("header_language_toggle")
            .semantics { contentDescription = contentDesc }
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = bgColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = if (onDarkHeader) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
                SegmentText("ने", selected = language == AppLanguage.NE, onDarkHeader = onDarkHeader)
                Text(
                    text = "|",
                    style = MaterialTheme.typography.labelSmall,
                    color = (if (onDarkHeader) Color.White else MaterialTheme.colorScheme.onPrimaryContainer)
                        .copy(alpha = 0.55f)
                )
                SegmentText("EN", selected = language == AppLanguage.EN, onDarkHeader = onDarkHeader)
            }
        }
    }
}

@Composable
private fun SegmentText(label: String, selected: Boolean, onDarkHeader: Boolean) {
    val textColor = when {
        selected -> Color(0xFF3A2400)
        onDarkHeader -> Color.White.copy(alpha = 0.88f)
        else -> MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) SunYellow else Color.Transparent)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = textColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

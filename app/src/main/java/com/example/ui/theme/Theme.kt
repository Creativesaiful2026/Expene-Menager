package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class ThemeMode(val wireValue: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromWire(value: String?): ThemeMode =
            entries.firstOrNull { it.wireValue == value } ?: SYSTEM
    }
}

enum class AppThemePalette(
    val wire: String,
    val swatchColor: Color,
    val accentGradientEnd: Color,
    val nameBn: String,
    val nameEn: String
) {
    EMERALD("emerald", Color(0xFF0B6E4F), Color(0xFF14966D), "সবুজ", "Emerald"),
    ROYAL_INDIGO("indigo", Color(0xFF4338CA), Color(0xFF6366F1), "নীল-ইন্ডিগো", "Royal Indigo"),
    SUNSET_CORAL("coral", Color(0xFFE11D48), Color(0xFFF97316), "সানসেট প্রবাল", "Sunset Coral"),
    OCEAN_TEAL("ocean", Color(0xFF0284C7), Color(0xFF06B6D4), "সমুদ্র নীল", "Ocean Sky"),
    BERRY_PLUM("plum", Color(0xFF9333EA), Color(0xFFEC4899), "বেরি প্লাম", "Berry Plum"),
    AMBER_GOLD("amber", Color(0xFFD97706), Color(0xFFF59E0B), "সোনালী অ্যাম্বার", "Golden Amber");

    companion object {
        fun fromWire(value: String?): AppThemePalette =
            entries.firstOrNull { it.wire == value } ?: EMERALD
    }
}

enum class HeroCardStyle(
    val wire: String,
    val nameBn: String,
    val nameEn: String
) {
    GRADIENT_WAVE("gradient_wave", "সিল্ক গ্রেডিয়েন্ট", "Silk Gradient"),
    MIDNIGHT_GLASS("midnight_glass", "মিডনাইট গ্লাস", "Midnight Glass"),
    AURORA_MESH("aurora_mesh", "অরোরা মেশ", "Aurora Mesh"),
    MINIMAL_LEDGER("minimal_ledger", "মিনিমাল লেজার", "Minimal Ledger"),
    ROYAL_GOLD("royal_gold", "রয়্যাল গোল্ড", "Royal Gold"),
    SPLIT_DUOTONE("split_duotone", "ডুওটোন স্প্লিট", "Split Duotone");

    companion object {
        fun fromWire(value: String?): HeroCardStyle =
            entries.firstOrNull { it.wire == value } ?: GRADIENT_WAVE
    }
}

enum class BottomNavStyle(
    val wire: String,
    val nameBn: String,
    val nameEn: String
) {
    CLASSIC_M3("classic_m3", "ক্লাসিক পিল", "Classic M3 Pill"),
    SPOTLIGHT_GLOW("spotlight_glow", "স্পটলাইট গ্লো", "Spotlight Glow"),
    FLOATING_CAPSULE("floating_capsule", "ফ্লোটিং ক্যাপসুল", "Floating Capsule"),
    NEON_BUBBLE_FLOAT("neon_bubble", "ফ্লোটিং বাবল", "Floating Bubble"),
    GRADIENT_UNDERLINE_DOCK("gradient_underline", "গ্লো আন্ডারলাইন", "Glow Underline"),
    DUAL_TONE_ISLAND("dynamic_island", "ডাইনামিক আইল্যান্ড", "Dynamic Island"),
    MINIMAL_DOT_STRIP("minimal_dot", "মিনিমাল ডট বার", "Minimal Dot Strip");

    companion object {
        fun fromWire(value: String?): BottomNavStyle =
            entries.firstOrNull { it.wire == value } ?: SPOTLIGHT_GLOW
    }
}

private fun buildLightScheme(palette: AppThemePalette): ColorScheme = when (palette) {
    AppThemePalette.EMERALD -> lightColorScheme(
        primary = EmeraldPrimary,
        onPrimary = Color.White,
        primaryContainer = EmeraldContainer,
        onPrimaryContainer = OnEmeraldContainer,
        secondary = TealSecondary,
        onSecondary = Color.White,
        secondaryContainer = TealContainer,
        onSecondaryContainer = OnTealContainer,
        tertiary = AmberAccent,
        onTertiary = Color.White,
        tertiaryContainer = AmberContainer,
        onTertiaryContainer = OnAmberContainer,
        background = LightBackground,
        onBackground = Color(0xFF111C18),
        surface = LightSurface,
        onSurface = Color(0xFF111C18),
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = Color(0xFF475751),
        outline = LightOutline,
        error = ExpenseCoral,
        onError = Color.White
    )
    AppThemePalette.ROYAL_INDIGO -> lightColorScheme(
        primary = Color(0xFF4338CA),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE0E7FF),
        onPrimaryContainer = Color(0xFF1E1B4B),
        secondary = Color(0xFF6366F1),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFEDE9FE),
        onSecondaryContainer = Color(0xFF2E1065),
        tertiary = Color(0xFF0EA5E9),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFE0F2FE),
        onTertiaryContainer = Color(0xFF0C4A6E),
        background = Color(0xFFF6F7FB),
        onBackground = Color(0xFF141628),
        surface = Color.White,
        onSurface = Color(0xFF141628),
        surfaceVariant = Color(0xFFEAECEF),
        onSurfaceVariant = Color(0xFF4B5066),
        outline = Color(0xFFD0D5E4),
        error = ExpenseCoral,
        onError = Color.White
    )
    AppThemePalette.SUNSET_CORAL -> lightColorScheme(
        primary = Color(0xFFE11D48),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE4E6),
        onPrimaryContainer = Color(0xFF4C0519),
        secondary = Color(0xFFEA580C),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFEDD5),
        onSecondaryContainer = Color(0xFF431407),
        tertiary = Color(0xFFF59E0B),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFEF3C7),
        onTertiaryContainer = Color(0xFF451A03),
        background = Color(0xFFFCF7F7),
        onBackground = Color(0xFF261316),
        surface = Color.White,
        onSurface = Color(0xFF261316),
        surfaceVariant = Color(0xFFF4E9EA),
        onSurfaceVariant = Color(0xFF63484C),
        outline = Color(0xFFE5CFD2),
        error = Color(0xFFB91C1C),
        onError = Color.White
    )
    AppThemePalette.OCEAN_TEAL -> lightColorScheme(
        primary = Color(0xFF0284C7),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE0F2FE),
        onPrimaryContainer = Color(0xFF082F49),
        secondary = Color(0xFF0891B2),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFCFFAFE),
        onSecondaryContainer = Color(0xFF083344),
        tertiary = Color(0xFF10B981),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD1FAE5),
        onTertiaryContainer = Color(0xFF022C22),
        background = Color(0xFFF4F9FC),
        onBackground = Color(0xFF0E1D26),
        surface = Color.White,
        onSurface = Color(0xFF0E1D26),
        surfaceVariant = Color(0xFFE5EFF5),
        onSurfaceVariant = Color(0xFF445966),
        outline = Color(0xFFCADBE6),
        error = ExpenseCoral,
        onError = Color.White
    )
    AppThemePalette.BERRY_PLUM -> lightColorScheme(
        primary = Color(0xFF9333EA),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF3E8FF),
        onPrimaryContainer = Color(0xFF3B0764),
        secondary = Color(0xFFDB2777),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFCE7F3),
        onSecondaryContainer = Color(0xFF500724),
        tertiary = Color(0xFF6366F1),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFE0E7FF),
        onTertiaryContainer = Color(0xFF1E1B4B),
        background = Color(0xFFFAF6FC),
        onBackground = Color(0xFF211229),
        surface = Color.White,
        onSurface = Color(0xFF211229),
        surfaceVariant = Color(0xFFF1E8F6),
        onSurfaceVariant = Color(0xFF5A4566),
        outline = Color(0xFFDECDE8),
        error = ExpenseCoral,
        onError = Color.White
    )
    AppThemePalette.AMBER_GOLD -> lightColorScheme(
        primary = Color(0xFFB45309),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFEF3C7),
        onPrimaryContainer = Color(0xFF451A03),
        secondary = Color(0xFFD97706),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFEDD5),
        onSecondaryContainer = Color(0xFF431407),
        tertiary = Color(0xFF0D9488),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFCCFBF1),
        onTertiaryContainer = Color(0xFF042F2E),
        background = Color(0xFFFDFBF5),
        onBackground = Color(0xFF231A0C),
        surface = Color.White,
        onSurface = Color(0xFF231A0C),
        surfaceVariant = Color(0xFFF4EFE4),
        onSurfaceVariant = Color(0xFF5E513F),
        outline = Color(0xFFE5DAC4),
        error = ExpenseCoral,
        onError = Color.White
    )
}

private fun buildDarkScheme(palette: AppThemePalette): ColorScheme = when (palette) {
    AppThemePalette.EMERALD -> darkColorScheme(
        primary = EmeraldLight,
        onPrimary = Color(0xFF003827),
        primaryContainer = Color(0xFF064E3B),
        onPrimaryContainer = Color(0xFFD1FAE5),
        secondary = Color(0xFF5EEAD4),
        onSecondary = Color(0xFF003733),
        secondaryContainer = Color(0xFF115E59),
        onSecondaryContainer = Color(0xFFCCFBF1),
        tertiary = Color(0xFFFBBF24),
        onTertiary = Color(0xFF451A03),
        tertiaryContainer = Color(0xFF78350F),
        onTertiaryContainer = Color(0xFFFEF3C7),
        background = DarkBackground,
        onBackground = Color(0xFFE6ECE9),
        surface = DarkSurface,
        onSurface = Color(0xFFE6ECE9),
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = Color(0xFFB3C3BC),
        outline = DarkOutline,
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A)
    )
    AppThemePalette.ROYAL_INDIGO -> darkColorScheme(
        primary = Color(0xFF818CF8),
        onPrimary = Color(0xFF1E1B4B),
        primaryContainer = Color(0xFF312E81),
        onPrimaryContainer = Color(0xFFE0E7FF),
        secondary = Color(0xFFA5B4FC),
        onSecondary = Color(0xFF1E1B4B),
        secondaryContainer = Color(0xFF3730A3),
        onSecondaryContainer = Color(0xFFE0E7FF),
        tertiary = Color(0xFF38BDF8),
        onTertiary = Color(0xFF082F49),
        tertiaryContainer = Color(0xFF075985),
        onTertiaryContainer = Color(0xFFE0F2FE),
        background = Color(0xFF0D0F1A),
        onBackground = Color(0xFFE7E9F4),
        surface = Color(0xFF151828),
        onSurface = Color(0xFFE7E9F4),
        surfaceVariant = Color(0xFF20253B),
        onSurfaceVariant = Color(0xFFB4B9D1),
        outline = Color(0xFF333A5C),
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A)
    )
    AppThemePalette.SUNSET_CORAL -> darkColorScheme(
        primary = Color(0xFFFB7185),
        onPrimary = Color(0xFF4C0519),
        primaryContainer = Color(0xFF881337),
        onPrimaryContainer = Color(0xFFFFE4E6),
        secondary = Color(0xFFFB923C),
        onSecondary = Color(0xFF431407),
        secondaryContainer = Color(0xFF7C2D12),
        onSecondaryContainer = Color(0xFFFFEDD5),
        tertiary = Color(0xFFFBBF24),
        onTertiary = Color(0xFF451A03),
        tertiaryContainer = Color(0xFF78350F),
        onTertiaryContainer = Color(0xFFFEF3C7),
        background = Color(0xFF160D0F),
        onBackground = Color(0xFFF5E7E9),
        surface = Color(0xFF211417),
        onSurface = Color(0xFFF5E7E9),
        surfaceVariant = Color(0xFF301E22),
        onSurfaceVariant = Color(0xFFD1B3B8),
        outline = Color(0xFF4D3238),
        error = Color(0xFFFCA5A5),
        onError = Color(0xFF450A0A)
    )
    AppThemePalette.OCEAN_TEAL -> darkColorScheme(
        primary = Color(0xFF38BDF8),
        onPrimary = Color(0xFF082F49),
        primaryContainer = Color(0xFF075985),
        onPrimaryContainer = Color(0xFFE0F2FE),
        secondary = Color(0xFF22D3EE),
        onSecondary = Color(0xFF083344),
        secondaryContainer = Color(0xFF155E75),
        onSecondaryContainer = Color(0xFFCFFAFE),
        tertiary = Color(0xFF34D399),
        onTertiary = Color(0xFF022C22),
        tertiaryContainer = Color(0xFF065F46),
        onTertiaryContainer = Color(0xFFD1FAE5),
        background = Color(0xFF0A1318),
        onBackground = Color(0xFFE5EFF5),
        surface = Color(0xFF111E26),
        onSurface = Color(0xFFE5EFF5),
        surfaceVariant = Color(0xFF1B2E3A),
        onSurfaceVariant = Color(0xFFAEC5D4),
        outline = Color(0xFF2B4657),
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A)
    )
    AppThemePalette.BERRY_PLUM -> darkColorScheme(
        primary = Color(0xFFC084FC),
        onPrimary = Color(0xFF3B0764),
        primaryContainer = Color(0xFF581C87),
        onPrimaryContainer = Color(0xFFF3E8FF),
        secondary = Color(0xFFF472B6),
        onSecondary = Color(0xFF500724),
        secondaryContainer = Color(0xFF831843),
        onSecondaryContainer = Color(0xFFFCE7F3),
        tertiary = Color(0xFF818CF8),
        onTertiary = Color(0xFF1E1B4B),
        tertiaryContainer = Color(0xFF312E81),
        onTertiaryContainer = Color(0xFFE0E7FF),
        background = Color(0xFF140D1A),
        onBackground = Color(0xFFF1E7F6),
        surface = Color(0xFF1E1426),
        onSurface = Color(0xFFF1E7F6),
        surfaceVariant = Color(0xFF2B1D36),
        onSurfaceVariant = Color(0xFFC8B3D6),
        outline = Color(0xFF463157),
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A)
    )
    AppThemePalette.AMBER_GOLD -> darkColorScheme(
        primary = Color(0xFFFBBF24),
        onPrimary = Color(0xFF451A03),
        primaryContainer = Color(0xFF78350F),
        onPrimaryContainer = Color(0xFFFEF3C7),
        secondary = Color(0xFFFB923C),
        onSecondary = Color(0xFF431407),
        secondaryContainer = Color(0xFF7C2D12),
        onSecondaryContainer = Color(0xFFFFEDD5),
        tertiary = Color(0xFF2DD4BF),
        onTertiary = Color(0xFF042F2E),
        tertiaryContainer = Color(0xFF115E59),
        onTertiaryContainer = Color(0xFFCCFBF1),
        background = Color(0xFF15110A),
        onBackground = Color(0xFFF4EDE0),
        surface = Color(0xFF201A10),
        onSurface = Color(0xFFF4EDE0),
        surfaceVariant = Color(0xFF2F2617),
        onSurfaceVariant = Color(0xFFCFC2AD),
        outline = Color(0xFF4B3D27),
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A)
    )
}

@Composable
fun ExpenseManagerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    themePalette: AppThemePalette = AppThemePalette.EMERALD,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> buildDarkScheme(themePalette)
        else -> buildLightScheme(themePalette)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

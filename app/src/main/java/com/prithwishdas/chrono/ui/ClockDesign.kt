package com.prithwishdas.chrono.ui

import androidx.compose.ui.graphics.Color

enum class ClockStylePreset(
    val storageKey: String,
    val title: String,
    val summary: String
) {
    Minimal(
        storageKey = "minimal",
        title = "Minimal card",
        summary = "Soft centered numerals on a calm panel."
    ),
    Focused(
        storageKey = "focused",
        title = "Focused bold",
        summary = "Large hour and minute with strong contrast."
    ),
    SplitFlap(
        storageKey = "split_flap",
        title = "Split flap",
        summary = "Segmented tiles inspired by flip clocks."
    ),
    Studio(
        storageKey = "studio",
        title = "Studio thin",
        summary = "Thin editorial numerals over a color field."
    ),
    RetroRadio(
        storageKey = "retro_radio",
        title = "Retro radio",
        summary = "Vintage bedside display with an inset dial."
    );

    companion object {
        fun fromKey(key: String): ClockStylePreset {
            return entries.firstOrNull { it.storageKey == key } ?: Focused
        }
    }
}

enum class ClockThemePreset(
    val storageKey: String,
    val title: String,
    val summary: String
) {
    Midnight(
        storageKey = "midnight",
        title = "Midnight",
        summary = "Dark contrast with a bright accent."
    ),
    Mint(
        storageKey = "mint",
        title = "Mint",
        summary = "Pale green tones with soft light surfaces."
    ),
    Cloud(
        storageKey = "cloud",
        title = "Cloud",
        summary = "Airy whites and pale blue greys."
    ),
    Cobalt(
        storageKey = "cobalt",
        title = "Cobalt",
        summary = "Blue card styling with crisp white numerals."
    ),
    Radio(
        storageKey = "radio",
        title = "Radio",
        summary = "Cream, teal, and amber inspired by retro clocks."
    );

    companion object {
        fun fromKey(key: String): ClockThemePreset {
            return entries.firstOrNull { it.storageKey == key } ?: Midnight
        }
    }
}

data class ClockPalette(
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val panel: Color,
    val panelSecondary: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accent: Color,
    val accentSoft: Color,
    val sheetSurface: Color,
    val sheetText: Color,
    val sheetMuted: Color
)

fun ClockThemePreset.toPalette(): ClockPalette {
    return when (this) {
        ClockThemePreset.Midnight -> ClockPalette(
            backgroundTop = Color(0xFF0B0B0E),
            backgroundBottom = Color(0xFF191B22),
            panel = Color(0xFF13151A),
            panelSecondary = Color(0xFF242833),
            primaryText = Color(0xFFF5F7FA),
            secondaryText = Color(0xFFB8C0CC),
            accent = Color(0xFFFF7A2F),
            accentSoft = Color(0xFF383D48),
            sheetSurface = Color(0xFFF4EFE8),
            sheetText = Color(0xFF17191F),
            sheetMuted = Color(0xFF66707F)
        )

        ClockThemePreset.Mint -> ClockPalette(
            backgroundTop = Color(0xFFE7F6C9),
            backgroundBottom = Color(0xFFF8FBF1),
            panel = Color(0xFFF0F6DE),
            panelSecondary = Color(0xFFDDE9C2),
            primaryText = Color(0xFF171A17),
            secondaryText = Color(0xFF677565),
            accent = Color(0xFF9AC45D),
            accentSoft = Color(0xFFC7D9AA),
            sheetSurface = Color(0xFFFAFCF3),
            sheetText = Color(0xFF233025),
            sheetMuted = Color(0xFF6A7C6E)
        )

        ClockThemePreset.Cloud -> ClockPalette(
            backgroundTop = Color(0xFFF8FAFD),
            backgroundBottom = Color(0xFFE9EEF5),
            panel = Color(0xFFF5F7FB),
            panelSecondary = Color(0xFFE1E8F2),
            primaryText = Color(0xFF47556A),
            secondaryText = Color(0xFF7B8797),
            accent = Color(0xFF9EACC8),
            accentSoft = Color(0xFFD7DFEB),
            sheetSurface = Color(0xFFFCFDFF),
            sheetText = Color(0xFF334155),
            sheetMuted = Color(0xFF7A8798)
        )

        ClockThemePreset.Cobalt -> ClockPalette(
            backgroundTop = Color(0xFF4A739A),
            backgroundBottom = Color(0xFF355A7B),
            panel = Color(0xFF40688C),
            panelSecondary = Color(0xFF28445E),
            primaryText = Color(0xFFF9FCFF),
            secondaryText = Color(0xFFD8E5EF),
            accent = Color(0xFFB5E3FB),
            accentSoft = Color(0xFF6388AA),
            sheetSurface = Color(0xFFF1F6FB),
            sheetText = Color(0xFF1F3348),
            sheetMuted = Color(0xFF5B7590)
        )

        ClockThemePreset.Radio -> ClockPalette(
            backgroundTop = Color(0xFF7AD8C0),
            backgroundBottom = Color(0xFF5BCAB1),
            panel = Color(0xFFF5EDD5),
            panelSecondary = Color(0xFF4B3259),
            primaryText = Color(0xFF1C2120),
            secondaryText = Color(0xFF59625E),
            accent = Color(0xFFFFBC1C),
            accentSoft = Color(0xFF8DE7D7),
            sheetSurface = Color(0xFFFFFAEC),
            sheetText = Color(0xFF25302F),
            sheetMuted = Color(0xFF67716E)
        )
    }
}
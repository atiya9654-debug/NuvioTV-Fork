package com.nuvio.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

@Immutable
data class NuvioSurfaceColors(
    val background: Color,
    val raised: Color,
    val card: Color,
    val default: Color,
    val variant: Color,
    val panel: Color,
    val overlay: Color,
    val field: Color,
    val menu: Color,
    val modal: Color,
    val playerOverlay: Color,
    val divider: Color
)

@Immutable
data class NuvioTextColors(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val disabled: Color,
    val inverse: Color,
    val onAccent: Color,
    val onOverlay: Color,
    val metadata: Color
)

@Immutable
data class NuvioFocusColors(
    val ring: Color,
    val background: Color,
    val content: Color,
    val accent: Color,
    val scrim: Color
)

@Immutable
data class NuvioSelectionColors(
    val background: Color,
    val foreground: Color,
    val border: Color,
    val mutedBackground: Color,
    val mutedForeground: Color
)

@Immutable
data class NuvioMediaColors(
    val heroScrim: Color,
    val imageScrim: Color,
    val posterFallback: Color,
    val videoControlsScrim: Color,
    val glassPanelTop: Color,
    val glassPanelMiddle: Color,
    val glassPanelBottom: Color,
    val glow: Color
)

@Immutable
data class NuvioStatusColors(
    val rating: Color,
    val error: Color,
    val warning: Color,
    val success: Color,
    val info: Color,
    val watched: Color,
    val unwatched: Color,
    val cached: Color,
    val torrent: Color,
    val premium: Color
)

@Immutable
data class NuvioDisabledColors(
    val container: Color,
    val content: Color,
    val border: Color,
    val overlay: Color
)

@Immutable
data class NuvioSourceColors(
    val trakt: Color,
    val tmdb: Color,
    val imdb: Color,
    val mdblist: Color
)

@Immutable
data class NuvioContrastPair(
    val foreground: Color,
    val background: Color
)

// פלטת HBO Max בסגנון Apple tvOS:
// עומק כחול-לילה אצילי + זכוכית חלבית קרירה + הילת פוקוס לבנה-כסופה נקייה
private val AppleMaxMidnight = Color(0xFF060913)
private val AppleMaxDeepSurface = Color(0xFF0B1021)
private val AppleMaxGlassCard = Color(0xCC121A33)
private val AppleMaxGlassElevated = Color(0xE01A2547)
private val AppleMaxRoyalBlue = Color(0xFF1E5EFF)
private val AppleMaxIndigoTint = Color(0xFF4F6BFF)
private val AppleMaxFrostWhite = Color(0xFFF5F7FA)
private val AppleMaxSecondaryLabel = Color(0xFFD1D9E6)
private val AppleMaxTertiaryLabel = Color(0xFF8E9BB3)
private val AppleMaxHairline = Color(0x33DCE6FF)

class NuvioColorScheme(
    palette: ThemeColorPalette,
    amoledMode: Boolean = false,
    amoledSurfacesMode: Boolean = false,
    glassPresentation: Boolean = false
) {
    private val pureBlack = NuvioPrimitives.black
    private val pureBlackSurfaces = amoledMode && amoledSurfacesMode

    val Background = if (amoledMode) pureBlack else AppleMaxMidnight
    val BackgroundElevated = if (pureBlackSurfaces) pureBlack else AppleMaxGlassElevated
    val BackgroundCard = if (pureBlackSurfaces) pureBlack else AppleMaxGlassCard
    val Surface = if (pureBlackSurfaces) pureBlack else AppleMaxDeepSurface
    val SurfaceVariant = if (pureBlackSurfaces) pureBlack else Color(0xB8141E3B)
    val Panel = if (pureBlackSurfaces) pureBlack else Color(0xD90D1429)
    val Overlay = Color(0xA6050811)
    val Field = if (pureBlackSurfaces) pureBlack else Color(0xCC131C38)
    val Menu = if (pureBlackSurfaces) pureBlack else Color(0xE60D142B)
    val Modal = if (pureBlackSurfaces) pureBlack else Color(0xEB0E1630)
    val PlayerOverlay = Color(0xBF050811)
    val Divider = AppleMaxHairline

    // כפתורים ראשיים בהשראת Apple TV (לבן נקי או כחול-Max אלגנטי)
    val Primary = AppleMaxFrostWhite
    val PrimaryVariant = AppleMaxRoyalBlue
    val OnPrimary = AppleMaxMidnight
    val Secondary = AppleMaxRoyalBlue
    val SecondaryVariant = AppleMaxIndigoTint
    val OnSecondary = AppleMaxFrostWhite
    val OnSecondaryVariant = AppleMaxFrostWhite

    val TextPrimary = AppleMaxFrostWhite
    val TextSecondary = if (glassPresentation) Color(0xFFE5ECF5) else AppleMaxSecondaryLabel
    val TextTertiary = if (glassPresentation) Color(0xFFB8C4D9) else AppleMaxTertiaryLabel
    val TextDisabled = NuvioPrimitives.neutral700
    val TextInverse = AppleMaxMidnight

    // מסגרת פוקוס נקייה בסגנון tvOS (זוהר לבן-כחלחל עדין)
    val FocusRing = Color(0xE6F8FAFC)
    val FocusBackground = Color(0x2E5C85FF)
    val FocusContent = AppleMaxFrostWhite
    val FocusScrim = AppleMaxMidnight.copy(alpha = 0.28f)

    val Rating = NuvioPrimitives.rating
    val Error = NuvioPrimitives.error
    val Warning = NuvioPrimitives.warning
    val Success = NuvioPrimitives.success
    val Info = AppleMaxIndigoTint
    val Watched = NuvioPrimitives.success
    val Unwatched = AppleMaxTertiaryLabel
    val Cached = AppleMaxIndigoTint
    val Torrent = NuvioPrimitives.torrent
    val Premium = AppleMaxRoyalBlue

    val Border = AppleMaxHairline
    val BorderFocused = FocusRing
    val BorderMuted = Color(0x1FDCE6FF)

    val Scrim = AppleMaxMidnight.copy(alpha = 0.65f)
    val ImageScrim = AppleMaxMidnight.copy(alpha = 0.52f)
    val VideoControlsScrim = AppleMaxMidnight.copy(alpha = 0.72f)
    val PosterFallback = BackgroundCard

    val DisabledContainer = SurfaceVariant.copy(alpha = 0.42f)
    val DisabledContent = TextDisabled
    val DisabledBorder = Border.copy(alpha = 0.48f)
    val DisabledOverlay = AppleMaxMidnight.copy(alpha = 0.45f)

    val surfaces = NuvioSurfaceColors(
        background = Background,
        raised = BackgroundElevated,
        card = BackgroundCard,
        default = Surface,
        variant = SurfaceVariant,
        panel = Panel,
        overlay = Overlay,
        field = Field,
        menu = Menu,
        modal = Modal,
        playerOverlay = PlayerOverlay,
        divider = Divider
    )

    val text = NuvioTextColors(
        primary = TextPrimary,
        secondary = TextSecondary,
        tertiary = TextTertiary,
        disabled = TextDisabled,
        inverse = TextInverse,
        onAccent = OnSecondary,
        onOverlay = AppleMaxFrostWhite,
        metadata = TextSecondary
    )

    val focus = NuvioFocusColors(
        ring = FocusRing,
        background = FocusBackground,
        content = FocusContent,
        accent = Secondary,
        scrim = FocusScrim
    )

    val selection = NuvioSelectionColors(
        background = Primary,
        foreground = OnPrimary,
        border = FocusRing,
        mutedBackground = FocusBackground,
        mutedForeground = TextPrimary
    )

    // שכבות זכוכית חלבית (Liquid Glass) לתפריט הצד ולכרטיסי המדיה
    val media = NuvioMediaColors(
        heroScrim = Scrim,
        imageScrim = ImageScrim,
        posterFallback = PosterFallback,
        videoControlsScrim = VideoControlsScrim,
        glassPanelTop = Color(0xCC182342),
        glassPanelMiddle = Color(0xBF111933),
        glassPanelBottom = Color(0xB80B1124),
        glow = Color(0x337AA2FF)
    )

    val status = NuvioStatusColors(
        rating = Rating,
        error = Error,
        warning = Warning,
        success = Success,
        info = Info,
        watched = Watched,
        unwatched = Unwatched,
        cached = Cached,
        torrent = Torrent,
        premium = Premium
    )

    val disabled = NuvioDisabledColors(
        container = DisabledContainer,
        content = DisabledContent,
        border = DisabledBorder,
        overlay = DisabledOverlay
    )

    val source = NuvioSourceColors(
        trakt = NuvioPrimitives.trakt,
        tmdb = NuvioPrimitives.tmdb,
        imdb = NuvioPrimitives.imdb,
        mdblist = NuvioPrimitives.mdblist
    )

    val contrastPairs = listOf(
        NuvioContrastPair(TextPrimary, Background),
        NuvioContrastPair(TextPrimary, BackgroundCard),
        NuvioContrastPair(TextSecondary, Background),
        NuvioContrastPair(OnSecondary, Secondary),
        NuvioContrastPair(FocusContent, FocusBackground),
        NuvioContrastPair(AppleMaxFrostWhite, PlayerOverlay)
    )
}

object NuvioColors {
    val Background: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.Background

    val BackgroundElevated: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.BackgroundElevated

    val BackgroundCard: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.BackgroundCard

    val Surface: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.Surface

    val SurfaceVariant: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.SurfaceVariant

    val Primary: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.Primary

    val PrimaryVariant: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.PrimaryVariant

    val OnPrimary: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.OnPrimary

    val TextPrimary: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.TextPrimary

    val TextSecondary: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.TextSecondary

    val TextTertiary: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.TextTertiary

    val TextDisabled = NuvioPrimitives.neutral700
    val Rating = NuvioPrimitives.rating
    val Error = NuvioPrimitives.error
    val Success = NuvioPrimitives.success
    val Warning = NuvioPrimitives.warning
    val Info: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.Info
    val Border: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.Border

    val Secondary: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.Secondary

    val SecondaryVariant: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.SecondaryVariant

    val OnSecondary: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.OnSecondary

    val OnSecondaryVariant: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.OnSecondaryVariant

    val FocusRing: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.FocusRing

    val FocusBackground: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.FocusBackground

    val BorderFocused: Color
        @Composable
        @ReadOnlyComposable
        get() = NuvioTheme.colors.BorderFocused
}

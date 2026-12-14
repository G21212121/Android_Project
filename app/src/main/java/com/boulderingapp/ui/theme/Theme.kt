package com.boulderingapp.ui.theme

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class WaveColors(
    val dark: Color,
    val med: Color,
    val light: Color,
    val background: Color
)

@Immutable
data class BoulderingColors(
    val wave: WaveColors,
    val authWave: WaveColors,
    val cardContainer: Color,
    val innerSurface: Color,
    val dialogContainer: Color,
    val dialogBorder: Color,
    val popupContainer: Color,
    val tagChipContainer: Color,
    val divider: Color,
    val avatarRing: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textUsername: Color,
    val textHint: Color,
    val disabledIcon: Color,
    val primaryButtonContainer: Color,
    val primaryButtonContent: Color,
    val secondaryButtonContainer: Color,
    val secondaryButtonContent: Color,
    val secondaryButtonDisabledContainer: Color,
    val secondaryButtonDisabledContent: Color,
    val surfaceButtonContainer: Color,
    val surfaceButtonContent: Color,
    val dangerContainer: Color,
    val dangerContent: Color,
    val themeToggleContainer: Color,
    val themeToggleContent: Color,
    val gradeBadgeContainer: Color,
    val gradeBadgeContent: Color,
    val sendFlashBadge: Color,
    val sendTopBadge: Color,
    val sendAttemptBadge: Color,
    val sendBadgeContent: Color,
    val pyramidBar: Color,
    val sliderActive: Color,
    val sliderInactive: Color,
    val successContainer: Color,
    val successBorder: Color,
    val successText: Color,
    val errorText: Color,
    val authAccent: Color,
    val authBodyText: Color,
    val authLogoBorder: Color,
    val authTextOutline: Color,
    val authButtonContainer: Color,
    val authButtonContent: Color,
    val authInputContainer: Color,
    val authInputText: Color,
    val authInputPlaceholder: Color,
    val navBarContainer: Color,
    val navItemContainer: Color,
    val navItemBorder: Color,
    val navItemIcon: Color,
    val navAddContainer: Color,
    val navAddIcon: Color
)

private val AuthWavePalette = WaveColors(
    dark = AuthWaveDark,
    med = AuthWaveMed,
    light = AuthWaveLight,
    background = AuthWaveBackground
)

private val DarkBoulderingColors = BoulderingColors(
    wave = WaveColors(
        dark = DarkWaveDark,
        med = DarkWaveMed,
        light = DarkWaveLight,
        background = DarkWaveBg
    ),
    authWave = AuthWavePalette,
    cardContainer = DarkCardBg,
    innerSurface = DarkInnerSurface,
    dialogContainer = DarkDialogBg,
    dialogBorder = DarkDialogBorder,
    popupContainer = DarkPopupBg,
    tagChipContainer = DarkTagChipBg,
    divider = DarkDivider,
    avatarRing = White,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textMuted = DarkTextMuted,
    textUsername = DarkTextUsername,
    textHint = DarkTextHint,
    disabledIcon = DarkDisabledIcon,
    primaryButtonContainer = DarkPrimaryButtonBg,
    primaryButtonContent = DarkPrimaryButtonText,
    secondaryButtonContainer = DarkSecondaryButtonBg,
    secondaryButtonContent = DarkSecondaryButtonText,
    secondaryButtonDisabledContainer = DarkSecondaryButtonDisabledBg,
    secondaryButtonDisabledContent = DarkSecondaryButtonDisabledText,
    surfaceButtonContainer = DarkInnerSurface,
    surfaceButtonContent = DarkTextMuted,
    dangerContainer = DangerRed,
    dangerContent = White,
    themeToggleContainer = White,
    themeToggleContent = ThemeAccentBlue,
    gradeBadgeContainer = GradeBadgeRed,
    gradeBadgeContent = White,
    sendFlashBadge = SendFlashYellow,
    sendTopBadge = SendTopGreen,
    sendAttemptBadge = SendAttemptBlue,
    sendBadgeContent = White,
    pyramidBar = PyramidBarRed,
    sliderActive = White,
    sliderInactive = DarkDialogBorder,
    successContainer = DarkSuccessBg,
    successBorder = DarkSuccessBorder,
    successText = DarkSuccessText,
    errorText = DarkErrorRed,
    authAccent = AuthPrimaryPurple,
    authBodyText = AuthBodyText,
    authLogoBorder = LightWaveLight,
    authTextOutline = White,
    authButtonContainer = White,
    authButtonContent = AuthPrimaryPurple,
    authInputContainer = AuthInputBg,
    authInputText = AuthInputText,
    authInputPlaceholder = AuthInputPlaceholder,
    navBarContainer = DarkNavBarBg,
    navItemContainer = DarkNavItemBg,
    navItemBorder = Color.Transparent,
    navItemIcon = White,
    navAddContainer = DarkNavAddBg,
    navAddIcon = White
)

private val LightBoulderingColors = BoulderingColors(
    wave = WaveColors(
        dark = LightWaveDark,
        med = LightWaveMed,
        light = LightWaveLight,
        background = LightWaveBg
    ),
    authWave = AuthWavePalette,
    cardContainer = LightCardBg,
    innerSurface = LightInnerSurface,
    dialogContainer = LightDialogBg,
    dialogBorder = LightDialogBorder,
    popupContainer = LightPopupBg,
    tagChipContainer = LightTagChipBg,
    divider = LightDivider,
    avatarRing = White,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = LightTextMuted,
    textUsername = LightTextUsername,
    textHint = LightTextHint,
    disabledIcon = LightDisabledIcon,
    primaryButtonContainer = LightPrimaryButtonBg,
    primaryButtonContent = LightPrimaryButtonText,
    secondaryButtonContainer = LightSecondaryButtonBg,
    secondaryButtonContent = LightSecondaryButtonText,
    secondaryButtonDisabledContainer = LightSecondaryButtonDisabledBg,
    secondaryButtonDisabledContent = LightSecondaryButtonDisabledText,
    surfaceButtonContainer = LightInnerSurface,
    surfaceButtonContent = LightTextSecondary,
    dangerContainer = DangerRed,
    dangerContent = White,
    themeToggleContainer = LightThemeToggleBg,
    themeToggleContent = ThemeAccentBlue,
    gradeBadgeContainer = GradeBadgeRed,
    gradeBadgeContent = White,
    sendFlashBadge = SendFlashYellow,
    sendTopBadge = SendTopGreen,
    sendAttemptBadge = SendAttemptBlue,
    sendBadgeContent = White,
    pyramidBar = PyramidBarRed,
    sliderActive = LightPrimaryButtonBg,
    sliderInactive = LightDialogBorder,
    successContainer = LightSuccessBg,
    successBorder = LightSuccessBorder,
    successText = LightSuccessText,
    errorText = LightErrorRed,
    authAccent = AuthPrimaryPurple,
    authBodyText = AuthBodyText,
    authLogoBorder = LightWaveLight,
    authTextOutline = White,
    authButtonContainer = White,
    authButtonContent = AuthPrimaryPurple,
    authInputContainer = AuthInputBg,
    authInputText = AuthInputText,
    authInputPlaceholder = AuthInputPlaceholder,
    navBarContainer = LightNavBarBg,
    navItemContainer = LightNavItemBg,
    navItemBorder = LightNavItemBorder,
    navItemIcon = LightNavItemIcon,
    navAddContainer = LightNavAddBg,
    navAddIcon = White
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryButtonBg,
    onPrimary = DarkPrimaryButtonText,
    secondary = DarkInnerSurface,
    onSecondary = DarkTextPrimary,
    background = DarkWaveBg,
    onBackground = DarkTextPrimary,
    surface = DarkDialogBg,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkInnerSurface,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkDialogBorder,
    error = DarkErrorRed,
    onError = White
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimaryButtonBg,
    onPrimary = LightPrimaryButtonText,
    secondary = LightInnerSurface,
    onSecondary = LightTextPrimary,
    background = LightWaveBg,
    onBackground = LightTextPrimary,
    surface = LightDialogBg,
    onSurface = LightTextPrimary,
    surfaceVariant = LightInnerSurface,
    onSurfaceVariant = LightTextMuted,
    outline = LightDialogBorder,
    error = LightErrorRed,
    onError = White
)

private val LocalBoulderingColors = staticCompositionLocalOf { DarkBoulderingColors }
private val LocalBoulderingTextStyles = staticCompositionLocalOf { BoulderingTextStyles() }
private val LocalBackgroundAnimationFps = staticCompositionLocalOf { BackgroundAnimationFps.FPS_60 }
val LocalScreenAnimationsEnabled = staticCompositionLocalOf { true }

enum class BackgroundAnimationFps(val label: String, val fps: Int?) {
    OFF("Off", null),
    FPS_30("30 FPS", 30),
    FPS_60("60 FPS", 60),
    FPS_120("120 FPS", 120)
}

object BoulderingTheme {
    val colors: BoulderingColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBoulderingColors.current

    val textStyles: BoulderingTextStyles
        @Composable
        @ReadOnlyComposable
        get() = LocalBoulderingTextStyles.current

    val animationFps: BackgroundAnimationFps
        @Composable
        @ReadOnlyComposable
        get() = LocalBackgroundAnimationFps.current
}

object BoulderingButtonDefaults {
    @Composable
    fun primaryActionColors(): ButtonColors = ButtonDefaults.buttonColors(
        containerColor = BoulderingTheme.colors.primaryButtonContainer,
        contentColor = BoulderingTheme.colors.primaryButtonContent
    )

    @Composable
    fun secondaryActionColors(): ButtonColors = ButtonDefaults.buttonColors(
        containerColor = BoulderingTheme.colors.secondaryButtonContainer,
        contentColor = BoulderingTheme.colors.secondaryButtonContent,
        disabledContainerColor = BoulderingTheme.colors.secondaryButtonDisabledContainer,
        disabledContentColor = BoulderingTheme.colors.secondaryButtonDisabledContent
    )

    @Composable
    fun surfaceActionColors(): ButtonColors = ButtonDefaults.buttonColors(
        containerColor = BoulderingTheme.colors.surfaceButtonContainer,
        contentColor = BoulderingTheme.colors.surfaceButtonContent
    )

    @Composable
    fun dangerActionColors(): ButtonColors = ButtonDefaults.buttonColors(
        containerColor = BoulderingTheme.colors.dangerContainer,
        contentColor = BoulderingTheme.colors.dangerContent
    )

    @Composable
    fun themeToggleColors(): ButtonColors = ButtonDefaults.buttonColors(
        containerColor = BoulderingTheme.colors.themeToggleContainer,
        contentColor = BoulderingTheme.colors.themeToggleContent
    )

    @Composable
    fun authColors(): ButtonColors = ButtonDefaults.buttonColors(
        containerColor = BoulderingTheme.colors.authButtonContainer,
        contentColor = BoulderingTheme.colors.authButtonContent
    )
}

@Composable
fun BoulderingAppTheme(
    darkTheme: Boolean = true,
    backgroundAnimationFps: BackgroundAnimationFps = BackgroundAnimationFps.FPS_60,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val appColors = if (darkTheme) DarkBoulderingColors else LightBoulderingColors

    CompositionLocalProvider(
        LocalBoulderingColors provides appColors,
        LocalBoulderingTextStyles provides BoulderingTextStyles(),
        LocalBackgroundAnimationFps provides backgroundAnimationFps
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BoulderingTypography,
            content = content
        )
    }
}

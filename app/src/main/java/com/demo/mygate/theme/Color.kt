package com.demo.mygate.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Light Mode Colours (Matched to Target Reference)
val WarmHomeBgLight = Color(0xFFEBE8DF)
val SurfaceCardLight = Color(0xFFFFFFFF)
val SectionGapBgLight = Color(0xFFF2F2F2)
val PlanStripBgLight = Color(0xFFF5F5F5)
val TextPrimaryLight = Color(0xFF1A1A1A)
val TextStrongBlackLight = Color(0xFF111111)
val TextSecondaryLight = Color(0xFF555555)
val SectionHeaderGreyLight = Color(0xFF7A7A7A)
val ViewMoreYellowLight = Color(0xFFF5C71A)
val BadgeBlueLight = Color(0xFF1976D2)
val BadgeRedLight = Color(0xFFC94A4A)
val EntryTileTintLight = Color(0xFFECF6FD)
val IdPillBlueLight = Color(0xFFC5E4F3)
val IdPillGreyLight = Color(0xFFF4F4F4)
val PetsCardBgLight = Color(0xFFF4F6F8)
val PetsBadgeBgLight = Color(0xFFE6EBEF)
val PetsDashedBorderLight = Color(0xFFC8CED4)
val ActiveGreenBgLight = Color(0xFFE6F4EA)
val ActiveGreenTextLight = Color(0xFF1E7E34)
val CallGreenLight = Color(0xFF5BB974)
val ProfileCoverStartLight = Color(0xFFF7B794)
val ProfileCoverEndLight = Color(0xFFF48A8A)
val ToggleDarkTealLight = Color(0xFF123539)
val NoticeBeigeLight = Color(0xFFE9EBE5)
val BorderLight = Color(0xFFE0E0E0)
val HairlineDividerLight = Color(0xFFEEEEEE)
val IconCircleBgLight = Color(0xFFF4F4F4)
val ProgressRingBgLight = Color(0xFFFDF0EE)
val ProgressTrackLight = Color(0xFFF2D4D4)

// Dark Mode Colours
val WarmHomeBgDark = Color(0xFF161614)
val SurfaceCardDark = Color(0xFF1E1E1E)
val SectionGapBgDark = Color(0xFF121212)
val PlanStripBgDark = Color(0xFF1A1D1D)
val TextPrimaryDark = Color(0xFFF3F4F6)
val TextStrongBlackDark = Color(0xFFFFFFFF)
val TextSecondaryDark = Color(0xFF9CA3AF)
val SectionHeaderGreyDark = Color(0xFF9CA3AF)
val ViewMoreYellowDark = Color(0xFFE0C900)
val BadgeBlueDark = Color(0xFF4DA3FF)
val BadgeRedDark = Color(0xFFFF6B6B)
val EntryTileTintDark = Color(0xFF1A2B38)
val IdPillBlueDark = Color(0xFF1E3A4C)
val IdPillGreyDark = Color(0xFF2A2D32)
val PetsCardBgDark = Color(0xFF23272C)
val PetsBadgeBgDark = Color(0xFF2D333B)
val PetsDashedBorderDark = Color(0xFF484F58)
val ActiveGreenBgDark = Color(0xFF1B3A26)
val ActiveGreenTextDark = Color(0xFF6EE7A0)
val CallGreenDark = Color(0xFF6EE7A0)
val ProfileCoverStartDark = Color(0xFF7A483A)
val ProfileCoverEndDark = Color(0xFF73373D)
val ToggleDarkTealDark = Color(0xFF4DB6AC)
val NoticeBeigeDark = Color(0xFF2A2824)
val BorderDark = Color(0xFF2E2E2E)
val HairlineDividerDark = Color(0xFF2A2E2E)
val IconCircleBgDark = Color(0xFF2A2A2A)
val ProgressRingBgDark = Color(0xFF3A2323)
val ProgressTrackDark = Color(0xFF5A3232)

@Immutable
data class MyGateExtendedColors(
    val warmHomeBg: Color,
    val surfaceCard: Color,
    val sectionGapBg: Color,
    val planStripBg: Color,
    val textPrimary: Color,
    val textStrongBlack: Color,
    val textSecondary: Color,
    val sectionHeaderGrey: Color,
    val viewMoreYellow: Color,
    val badgeBlue: Color,
    val badgeRed: Color,
    val entryTileTint: Color,
    val idPillBlue: Color,
    val idPillGrey: Color,
    val petsCardBg: Color,
    val petsBadgeBg: Color,
    val petsDashedBorder: Color,
    val activeGreenBg: Color,
    val activeGreenText: Color,
    val callGreen: Color,
    val profileCoverStart: Color,
    val profileCoverEnd: Color,
    val toggleDarkTeal: Color,
    val noticeBeige: Color,
    val border: Color,
    val hairlineDivider: Color,
    val iconCircleBg: Color,
    val progressRingBg: Color,
    val progressTrack: Color,
)

val LightExtendedColors = MyGateExtendedColors(
    warmHomeBg = WarmHomeBgLight,
    surfaceCard = SurfaceCardLight,
    sectionGapBg = SectionGapBgLight,
    planStripBg = PlanStripBgLight,
    textPrimary = TextPrimaryLight,
    textStrongBlack = TextStrongBlackLight,
    textSecondary = TextSecondaryLight,
    sectionHeaderGrey = SectionHeaderGreyLight,
    viewMoreYellow = ViewMoreYellowLight,
    badgeBlue = BadgeBlueLight,
    badgeRed = BadgeRedLight,
    entryTileTint = EntryTileTintLight,
    idPillBlue = IdPillBlueLight,
    idPillGrey = IdPillGreyLight,
    petsCardBg = PetsCardBgLight,
    petsBadgeBg = PetsBadgeBgLight,
    petsDashedBorder = PetsDashedBorderLight,
    activeGreenBg = ActiveGreenBgLight,
    activeGreenText = ActiveGreenTextLight,
    callGreen = CallGreenLight,
    profileCoverStart = ProfileCoverStartLight,
    profileCoverEnd = ProfileCoverEndLight,
    toggleDarkTeal = ToggleDarkTealLight,
    noticeBeige = NoticeBeigeLight,
    border = BorderLight,
    hairlineDivider = HairlineDividerLight,
    iconCircleBg = IconCircleBgLight,
    progressRingBg = ProgressRingBgLight,
    progressTrack = ProgressTrackLight,
)

val DarkExtendedColors = MyGateExtendedColors(
    warmHomeBg = WarmHomeBgDark,
    surfaceCard = SurfaceCardDark,
    sectionGapBg = SectionGapBgDark,
    planStripBg = PlanStripBgDark,
    textPrimary = TextPrimaryDark,
    textStrongBlack = TextStrongBlackDark,
    textSecondary = TextSecondaryDark,
    sectionHeaderGrey = SectionHeaderGreyDark,
    viewMoreYellow = ViewMoreYellowDark,
    badgeBlue = BadgeBlueDark,
    badgeRed = BadgeRedDark,
    entryTileTint = EntryTileTintDark,
    idPillBlue = IdPillBlueDark,
    idPillGrey = IdPillGreyDark,
    petsCardBg = PetsCardBgDark,
    petsBadgeBg = PetsBadgeBgDark,
    petsDashedBorder = PetsDashedBorderDark,
    activeGreenBg = ActiveGreenBgDark,
    activeGreenText = ActiveGreenTextDark,
    callGreen = CallGreenDark,
    profileCoverStart = ProfileCoverStartDark,
    profileCoverEnd = ProfileCoverEndDark,
    toggleDarkTeal = ToggleDarkTealDark,
    noticeBeige = NoticeBeigeDark,
    border = BorderDark,
    hairlineDivider = HairlineDividerDark,
    iconCircleBg = IconCircleBgDark,
    progressRingBg = ProgressRingBgDark,
    progressTrack = ProgressTrackDark,
)
// END OF FILE
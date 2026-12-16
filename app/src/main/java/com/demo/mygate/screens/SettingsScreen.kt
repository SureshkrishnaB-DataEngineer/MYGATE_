package com.demo.mygate.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.demo.mygate.R
import com.demo.mygate.components.QrCodeVectorCanvas
import com.demo.mygate.components.SectionGapDivider
import com.demo.mygate.components.SettingsRowItem
import com.demo.mygate.components.SheetHeaderRow
import com.demo.mygate.models.DemoAppState
import com.demo.mygate.theme.MyGateThemeTokens

private enum class SettingsSheetType {
    NONE,
    NOTIF_PREFS,
    ADD_FLAT,
    INFO,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: DemoAppState,
    onBack: () -> Unit,
    onOpenViewProfile: () -> Unit,
    onOpenHousehold: () -> Unit,
    onOpenHiddenCustomizer: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateNotificationPrefs: (Boolean, Boolean, Boolean) -> Unit,
    onAddFlat: (String, String) -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    val context = LocalContext.current

    // Secret 5-tap gesture tracker on the profile photo
    var avatarTapCount by remember { mutableIntStateOf(0) }
    var lastAvatarTapMs by remember { mutableLongStateOf(0L) }

    var showQrPopup by remember { mutableStateOf(false) }
    var showSupportPopup by remember { mutableStateOf(false) }
    var activeSheet by remember { mutableStateOf(SettingsSheetType.NONE) }
    var infoTitle by remember { mutableStateOf("") }
    var infoBody by remember { mutableStateOf("") }

    var newFlatInput by remember { mutableStateOf("") }
    var newSocietyInput by remember { mutableStateOf("") }

    val shareSubject = stringResource(R.string.settings_share_address_subject)
    val notifWorkingMsg = stringResource(R.string.alert_notif_ok)
    val backDesc = stringResource(R.string.cd_back)
    val helpDesc = stringResource(R.string.cd_help_support)

    BackHandler(enabled = showQrPopup || showSupportPopup) {
        showQrPopup = false
        showSupportPopup = false
    }

    fun openInfo(title: String, body: String) {
        infoTitle = title
        infoBody = body
        activeSheet = SettingsSheetType.INFO
    }

    fun shareText(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, shareSubject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, shareSubject))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.surfaceCard),
        ) {
            // Top App Bar: thicker back arrow, wider gap, ~21sp SemiBold title, circular ? help icon on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceCard)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = backDesc,
                            onClick = onBack,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    ThickBackArrowIcon(
                        tint = colors.textPrimary,
                        contentDescription = backDesc,
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    fontSize = 21.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = helpDesc,
                            onClick = { showSupportPopup = true },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    TopRightHelpQuestionIcon(
                        tint = colors.textPrimary,
                        contentDescription = helpDesc,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                // Society Plan Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.planStripBg)
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.settings_ad_plan_banner),
                        fontSize = 13.5.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF222222),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings_learn_more),
                        fontSize = 13.5.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textStrongBlack,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            openInfo(
                                title = state.planLabel,
                                body = "${state.societyName} is currently on the ${state.planLabel} community plan.",
                            )
                        },
                    )
                }

                // Profile Header (72dp circular photo + 5-tap secret trigger, 18.5sp SemiBold name, larger ID pill & matching QR tile)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SettingsPortraitAvatar(
                        photoUri = state.avatarUri,
                        size = 72.dp,
                        modifier = Modifier.clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },
                        ) {
                            val now = System.currentTimeMillis()
                            if (now - lastAvatarTapMs > 2500L) {
                                avatarTapCount = 1
                            } else {
                                avatarTapCount += 1
                            }
                            lastAvatarTapMs = now
                            if (avatarTapCount >= 5) {
                                avatarTapCount = 0
                                onOpenHiddenCustomizer()
                            }
                        },
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.residentName,
                            fontSize = 18.5.sp,
                            lineHeight = 23.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val formattedId = state.formattedGateIdWithSpace()
                            val idAnnotatedText = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 13.5.sp,
                                        color = Color(0xFF222222),
                                    ),
                                ) {
                                    append("mygate ID ")
                                }
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = colors.textStrongBlack,
                                    ),
                                ) {
                                    append(formattedId)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(colors.idPillGrey)
                                    .clickable {
                                        openInfo(
                                            title = "MyGate Resident ID",
                                            body = "Share ID $formattedId with guards or delivery partners for quick gate verification.",
                                        )
                                    }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(text = idAnnotatedText)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = stringResource(R.string.cd_info),
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.idPillGrey)
                                    .clickable { showQrPopup = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.QrCode2,
                                    contentDescription = stringResource(R.string.cd_qr_code),
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }

                // Uninterrupted white space between Profile Header and 33% Completion Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenViewProfile)
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompletionRing(percent = state.profileCompletion)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_complete_profile_title),
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Normal,
                            color = colors.textSecondary,
                        )
                        Text(
                            text = stringResource(R.string.settings_complete_profile_sub),
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Normal,
                            color = colors.textSecondary,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.settings_view_profile),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }

                SectionGapDivider(height = 8.dp)

                // Household Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedGroupIcon(tint = colors.textPrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.settings_household),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenHousehold)
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.settings_manage),
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Family + Pets cards side-by-side
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val memberCount = state.familyMembers.size
                        val membersLabel = if (memberCount == 1) {
                            stringResource(R.string.settings_member_single, memberCount)
                        } else {
                            stringResource(R.string.settings_members_count, memberCount)
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 84.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colors.surfaceCard)
                                .border(1.dp, colors.border, RoundedCornerShape(11.dp))
                                .clickable(onClick = onOpenHousehold)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_family),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = membersLabel,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFF666666),
                                )
                            }
                            Box(
                                modifier = Modifier.padding(start = 10.dp),
                                contentAlignment = Alignment.BottomEnd,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = (-10).dp)
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFBDBDBD)),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEAEAEA)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = null,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(23.dp),
                                    )
                                }
                                YellowPlusDot()
                            }
                        }

                        val dashedColor = colors.petsDashedBorder
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 84.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colors.petsCardBg)
                                .drawBehind {
                                    drawRoundRect(
                                        color = dashedColor,
                                        cornerRadius = CornerRadius(11.dp.toPx()),
                                        style = Stroke(
                                            width = 1.2.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                                        ),
                                    )
                                }
                                .clickable(onClick = onOpenHousehold)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_pets),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (state.pets.isEmpty()) {
                                        stringResource(R.string.action_add)
                                    } else {
                                        "${state.pets.size} pet(s)"
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                )
                            }
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.petsBadgeBg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    OutlinedPawIcon(tint = colors.textPrimary)
                                }
                                YellowPlusDot()
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // My Address Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(11.dp))
                            .background(colors.surfaceCard)
                            .border(1.dp, colors.border, RoundedCornerShape(11.dp)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.settings_my_address),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { shareText(state.fullAddress) }
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_share),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                CurvedShareArrowIcon(
                                    tint = colors.textPrimary,
                                    contentDescription = stringResource(R.string.cd_share),
                                )
                            }
                        }

                        HorizontalDivider(
                            color = colors.hairlineDivider,
                            thickness = 1.dp,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Text(
                            text = state.fullAddress,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Normal,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(
                                start = 14.dp,
                                end = 14.dp,
                                top = 12.dp,
                                bottom = 16.dp,
                            ),
                        )
                    }
                }

                SectionGapDivider(height = 8.dp)

                // Security & Notifications Section
                Text(
                    text = stringResource(R.string.settings_security_notifications),
                    fontSize = 17.5.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Normal,
                    color = colors.sectionHeaderGrey,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 14.dp),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.noticeBeige)
                        .clickable {
                            openInfo(
                                title = "Notification Diagnostics",
                                body = notifWorkingMsg,
                            )
                        }
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.settings_not_getting_notif),
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Normal,
                        color = colors.textPrimary,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Test Now",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SettingsRowItem(
                    icon = Icons.Outlined.Notifications,
                    title = stringResource(R.string.settings_notif_prefs),
                    onClick = { activeSheet = SettingsSheetType.NOTIF_PREFS },
                )
                SettingsRowItem(
                    icon = Icons.Outlined.NotificationsActive,
                    title = stringResource(R.string.settings_security_alert_list),
                    onClick = {
                        openInfo(
                            title = "Security Alert List",
                            body = "Emergency alert contacts configured for ${state.flatNumber}: Main Gate Security Desk & ${state.familyMembers.size} linked family member(s).",
                        )
                    },
                )
                SettingsRowItem(
                    icon = Icons.Outlined.Description,
                    title = stringResource(R.string.settings_feed_settings),
                    onClick = {
                        openInfo(
                            title = "Feed Settings",
                            body = "Society notices, polls, and neighbour posts are enabled for ${state.societyName}.",
                        )
                    },
                )

                SectionGapDivider(height = 8.dp)

                // Purchases Section
                SettingsSectionHeader(title = stringResource(R.string.settings_purchases))
                SettingsRowItem(
                    icon = Icons.Outlined.ShoppingBag,
                    title = stringResource(R.string.settings_my_orders),
                    onClick = {
                        openInfo(
                            title = "My Orders",
                            body = "No active society store orders right now.",
                        )
                    },
                )
                SettingsRowItem(
                    icon = Icons.Outlined.WorkspacePremium,
                    title = stringResource(R.string.settings_my_plans),
                    badgeText = state.planLabel,
                    onClick = {
                        openInfo(
                            title = "My Plans",
                            body = "Active plan: ${state.planLabel} (${state.societyName}).",
                        )
                    },
                )

                SectionGapDivider(height = 8.dp)

                // Manage Flats Section
                SettingsSectionHeader(title = stringResource(R.string.settings_manage_flats))
                SettingsRowItem(
                    icon = Icons.Outlined.Home,
                    title = "${state.flatNumber}, ${state.societyName}",
                    badgeText = stringResource(R.string.settings_active),
                    badgeBg = colors.activeGreenBg,
                    badgeTextColor = colors.activeGreenText,
                    showChevron = false,
                    onClick = {},
                )
                state.extraFlats.forEach { extra ->
                    SettingsRowItem(
                        icon = Icons.Outlined.Home,
                        title = "${extra.flatNumber}, ${extra.societyName}",
                        showChevron = false,
                        onClick = {},
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeSheet = SettingsSheetType.ADD_FLAT }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.2.dp, colors.textPrimary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = stringResource(R.string.settings_add_flat),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Normal,
                        color = colors.textPrimary,
                    )
                }

                SectionGapDivider(height = 8.dp)

                // General Settings Section
                SettingsSectionHeader(title = stringResource(R.string.settings_general))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors.iconCircleBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DarkMode,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = stringResource(R.string.settings_dark_mode),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Normal,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = state.darkMode,
                        onCheckedChange = onToggleDarkMode,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = colors.toggleDarkTeal,
                            checkedThumbColor = Color.White,
                        ),
                    )
                }

                SettingsRowItem(
                    icon = Icons.Outlined.SupportAgent,
                    title = stringResource(R.string.settings_support_feedback),
                    onClick = { showSupportPopup = true },
                )
                SettingsRowItem(
                    icon = Icons.Outlined.Share,
                    title = stringResource(R.string.settings_tell_friend),
                    onClick = {
                        shareText("Check out our gated community app for ${state.societyName}!")
                    },
                )

                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // Full-Screen Dimmed Resident QR Pop-Up Overlay
        if (showQrPopup) {
            ResidentQrPopupOverlay(
                state = state,
                onDismiss = { showQrPopup = false },
            )
        }

        // Full-Screen Dimmed Support & Feedback Pop-Up Overlay
        if (showSupportPopup) {
            SupportFeedbackPopupOverlay(
                onDismiss = { showSupportPopup = false },
                onRaiseComplaint = {
                    showSupportPopup = false
                    openInfo(
                        title = "Society Helpdesk",
                        body = "Raise a plumbing, electrical, housekeeping, or security ticket directly with the ${state.societyName} facility manager for ${state.flatNumber}.",
                    )
                },
                onChatWithSupport = {
                    showSupportPopup = false
                    openInfo(
                        title = "App Support Chat",
                        body = "Help centre FAQs and live app support chat are ready for ${state.residentName}.",
                    )
                },
            )
        }
    }

    if (activeSheet != SettingsSheetType.NONE) {
        ModalBottomSheet(
            onDismissRequest = { activeSheet = SettingsSheetType.NONE },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.surfaceCard,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (activeSheet) {
                    SettingsSheetType.NOTIF_PREFS -> {
                        SheetHeaderRow(
                            title = stringResource(R.string.settings_notif_prefs),
                            subtitle = "Manage gate and community notifications.",
                        )
                        ToggleRow(
                            label = "All Push Notifications",
                            checked = state.notificationsEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateNotificationPrefs(
                                    enabled,
                                    state.visitorAlertsEnabled,
                                    state.communityUpdatesEnabled,
                                )
                            },
                        )
                        ToggleRow(
                            label = "Visitor & Delivery Gate Alerts",
                            checked = state.visitorAlertsEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateNotificationPrefs(
                                    state.notificationsEnabled,
                                    enabled,
                                    state.communityUpdatesEnabled,
                                )
                            },
                        )
                        ToggleRow(
                            label = "Society Notices & Polls",
                            checked = state.communityUpdatesEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateNotificationPrefs(
                                    state.notificationsEnabled,
                                    state.visitorAlertsEnabled,
                                    enabled,
                                )
                            },
                        )
                    }

                    SettingsSheetType.ADD_FLAT -> {
                        SheetHeaderRow(
                            title = stringResource(R.string.settings_add_flat),
                            subtitle = "Link another flat, villa, or office to your profile.",
                        )
                        OutlinedTextField(
                            value = newFlatInput,
                            onValueChange = { newFlatInput = it },
                            label = { Text("Flat / Villa Number (e.g. A 402)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = newSocietyInput,
                            onValueChange = { newSocietyInput = it },
                            label = { Text("Society / Community Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                onAddFlat(newFlatInput, newSocietyInput)
                                newFlatInput = ""
                                newSocietyInput = ""
                                activeSheet = SettingsSheetType.NONE
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(R.string.action_save))
                        }
                    }

                    SettingsSheetType.INFO -> {
                        SheetHeaderRow(title = infoTitle, subtitle = infoBody)
                        Button(
                            onClick = { activeSheet = SettingsSheetType.NONE },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(R.string.action_ok))
                        }
                    }

                    SettingsSheetType.NONE -> Unit
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SupportFeedbackPopupOverlay(
    onDismiss: () -> Unit,
    onRaiseComplaint: () -> Unit,
    onChatWithSupport: () -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    val closeDesc = stringResource(R.string.cd_close)
    val actionBlue = Color(0xFF0277BD)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2B2F36).copy(alpha = 0.78f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss,
            ),
    ) {
        // Top Header with white X on the left and centered "Support & Feedback" title
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 14.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = closeDesc,
                        onClick = onDismiss,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = closeDesc,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }

            Text(
                text = stringResource(R.string.support_popup_title),
                fontSize = 19.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        // Two stacked white rounded cards matching the attached screenshot
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .offset(y = (-16).dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Card 1: Society-related issues?
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceCard,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = {},
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TechnicianBadgeIcon(tint = colors.textPrimary)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = stringResource(R.string.support_society_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.support_society_desc),
                        fontSize = 14.5.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Normal,
                        color = colors.textPrimary,
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onRaiseComplaint)
                            .padding(vertical = 4.dp),
                    ) {
                        ComplaintBubbleIcon(tint = actionBlue)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.support_raise_complaint),
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = actionBlue,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = actionBlue,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }

            // Card 2: App-related issues?
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceCard,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = {},
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MyGateGradientBadgeIcon()
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = stringResource(R.string.support_app_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.support_app_desc),
                        fontSize = 14.5.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Normal,
                        color = colors.textPrimary,
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onChatWithSupport)
                            .padding(vertical = 4.dp),
                    ) {
                        ChatSupportSparkleIcon(tint = actionBlue)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.support_chat_support),
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = actionBlue,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = actionBlue,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResidentQrPopupOverlay(
    state: DemoAppState,
    onDismiss: () -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    val closeDesc = stringResource(R.string.cd_close)

    // Formats "H H1901" as "H1901, H" to match the card layout
    val qrFlatDisplay = remember(state.flatNumber) {
        val parts = state.flatNumber.trim().split(Regex("\\s+"))
        if (parts.size == 2) "${parts[1]}, ${parts[0]}" else state.flatNumber
    }

    val idPillBg = if (state.darkMode) colors.noticeBeige else Color(0xFFF3EFE6)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss,
            ),
    ) {
        // Floating white X close button at top-right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 12.dp, end = 16.dp)
                .size(40.dp)
                .clip(CircleShape)
                .clickable(
                    role = Role.Button,
                    onClickLabel = closeDesc,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = closeDesc,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }

        // Centered Resident QR Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.surfaceCard,
            shadowElevation = 12.dp,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.84f)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {},
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = CircleShape,
                    shadowElevation = 6.dp,
                    color = Color(0xFFECEAE6),
                ) {
                    SettingsPortraitAvatar(
                        photoUri = state.avatarUri,
                        size = 78.dp,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = state.residentName,
                    fontSize = 17.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Apartment,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = qrFlatDisplay,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = colors.textSecondary,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Home,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = state.residentRole,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = colors.textSecondary,
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Synthetic connected-dot QR in clean white box
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .padding(6.dp),
                ) {
                    QrCodeVectorCanvas(
                        code = state.compactGateId(),
                        modifier = Modifier.size(214.dp),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Bottom RESIDENT ID warm cream pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(idPillBg)
                        .padding(horizontal = 24.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stringResource(R.string.qr_resident_id_label),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.8.sp,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = state.formattedGateIdWithSpace(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun TopRightHelpQuestionIcon(
    tint: Color,
    contentDescription: String,
) {
    Canvas(
        modifier = Modifier
            .size(24.dp)
            .semantics { this.contentDescription = contentDescription },
    ) {
        val s = size.minDimension / 24f
        val stroke = Stroke(width = 1.65.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(
            color = tint,
            radius = 10.2f * s,
            center = Offset(12f * s, 12f * s),
            style = stroke,
        )
        val qMark = Path().apply {
            moveTo(9.3f * s, 9.4f * s)
            cubicTo(9.3f * s, 7.6f * s, 10.6f * s, 6.6f * s, 12.1f * s, 6.6f * s)
            cubicTo(13.8f * s, 6.6f * s, 14.8f * s, 7.7f * s, 14.8f * s, 9.1f * s)
            cubicTo(14.8f * s, 10.7f * s, 12.0f * s, 11.2f * s, 12.0f * s, 13.4f * s)
        }
        drawPath(path = qMark, color = tint, style = stroke)
        drawCircle(
            color = tint,
            radius = 1.05f * s,
            center = Offset(12f * s, 16.9f * s),
        )
    }
}

@Composable
private fun TechnicianBadgeIcon(tint: Color) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xFFEFECE6)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            val s = size.minDimension / 24f
            val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

            // Cap & head
            drawArc(
                color = tint,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(7.2f * s, 3.6f * s),
                size = Size(7.6f * s, 5.6f * s),
                style = stroke,
            )
            drawLine(
                color = tint,
                start = Offset(6.4f * s, 6.5f * s),
                end = Offset(15.6f * s, 6.5f * s),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
            drawArc(
                color = tint,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(7.6f * s, 5.8f * s),
                size = Size(6.8f * s, 6.0f * s),
                style = stroke,
            )
            // Shoulders
            val shoulders = Path().apply {
                moveTo(4.0f * s, 19.2f * s)
                quadraticTo(4.6f * s, 14.0f * s, 11.0f * s, 14.0f * s)
                quadraticTo(13.5f * s, 14.0f * s, 15.0f * s, 15.2f * s)
            }
            drawPath(path = shoulders, color = tint, style = stroke)

            // Small wrench on bottom-right
            drawLine(
                color = tint,
                start = Offset(14.5f * s, 19.8f * s),
                end = Offset(19.2f * s, 15.1f * s),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
            drawArc(
                color = tint,
                startAngle = 40f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(17.2f * s, 12.2f * s),
                size = Size(4.2f * s, 4.2f * s),
                style = stroke,
            )
        }
    }
}

@Composable
private fun MyGateGradientBadgeIcon() {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFAAD8FF), Color(0xFFFFFFFF), Color(0xFFFFE03B)),
                    start = Offset(0f, 0f),
                    end = Offset(140f, 140f),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            val u = size.minDimension / 24f
            val fg = Color(0xFF14171A)
            val r = CornerRadius(1.2f * u, 1.2f * u)

            // Top-left bar
            drawRoundRect(
                color = fg,
                topLeft = Offset(2.0f * u, 6.0f * u),
                size = Size(3.6f * u, 6.2f * u),
                cornerRadius = r,
            )
            // Top-right 'm' arch
            drawRoundRect(
                color = fg,
                topLeft = Offset(6.8f * u, 2.5f * u),
                size = Size(15.2f * u, 3.6f * u),
                cornerRadius = r,
            )
            drawRoundRect(
                color = fg,
                topLeft = Offset(11.8f * u, 4.0f * u),
                size = Size(3.6f * u, 8.2f * u),
                cornerRadius = r,
            )
            drawRoundRect(
                color = fg,
                topLeft = Offset(18.4f * u, 4.0f * u),
                size = Size(3.6f * u, 8.2f * u),
                cornerRadius = r,
            )
            // Bottom-left hollow square
            drawRoundRect(
                color = fg,
                topLeft = Offset(2.0f * u, 14.0f * u),
                size = Size(11.2f * u, 7.8f * u),
                cornerRadius = CornerRadius(1.5f * u, 1.5f * u),
            )
            drawRoundRect(
                color = Color(0xFFEFF8FF),
                topLeft = Offset(5.2f * u, 16.3f * u),
                size = Size(4.8f * u, 3.2f * u),
                cornerRadius = CornerRadius(0.6f * u, 0.6f * u),
            )
            // Bottom-right 'r' shape
            drawRoundRect(
                color = fg,
                topLeft = Offset(15.0f * u, 14.0f * u),
                size = Size(3.6f * u, 7.8f * u),
                cornerRadius = r,
            )
            drawRoundRect(
                color = fg,
                topLeft = Offset(15.0f * u, 14.0f * u),
                size = Size(7.0f * u, 3.4f * u),
                cornerRadius = r,
            )
        }
    }
}

@Composable
private fun ComplaintBubbleIcon(tint: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val s = size.minDimension / 24f
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val bubble = Path().apply {
            moveTo(4.5f * s, 4.5f * s)
            lineTo(19.5f * s, 4.5f * s)
            quadraticTo(21.2f * s, 4.5f * s, 21.2f * s, 6.2f * s)
            lineTo(21.2f * s, 15.8f * s)
            quadraticTo(21.2f * s, 17.5f * s, 19.5f * s, 17.5f * s)
            lineTo(9.0f * s, 17.5f * s)
            lineTo(4.5f * s, 20.5f * s)
            lineTo(4.5f * s, 17.5f * s)
            quadraticTo(2.8f * s, 17.5f * s, 2.8f * s, 15.8f * s)
            lineTo(2.8f * s, 6.2f * s)
            quadraticTo(2.8f * s, 4.5f * s, 4.5f * s, 4.5f * s)
            close()
        }
        drawPath(path = bubble, color = tint, style = stroke)
        drawLine(
            color = tint,
            start = Offset(8.0f * s, 9.6f * s),
            end = Offset(16.0f * s, 9.6f * s),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(8.0f * s, 13.0f * s),
            end = Offset(13.5f * s, 13.0f * s),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun ChatSupportSparkleIcon(tint: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val s = size.minDimension / 24f
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val bubble = Path().apply {
            moveTo(13.5f * s, 6.0f * s)
            lineTo(5.2f * s, 6.0f * s)
            quadraticTo(3.5f * s, 6.0f * s, 3.5f * s, 7.7f * s)
            lineTo(3.5f * s, 19.5f * s)
            lineTo(7.4f * s, 16.5f * s)
            lineTo(16.8f * s, 16.5f * s)
            quadraticTo(18.5f * s, 16.5f * s, 18.5f * s, 14.8f * s)
            lineTo(18.5f * s, 11.8f * s)
        }
        drawPath(path = bubble, color = tint, style = stroke)

        // Small 4-point sparkle at top-right
        val sparkle = Path().apply {
            moveTo(18.5f * s, 3.0f * s)
            quadraticTo(18.8f * s, 6.2f * s, 21.8f * s, 6.5f * s)
            quadraticTo(18.8f * s, 6.8f * s, 18.5f * s, 10.0f * s)
            quadraticTo(18.2f * s, 6.8f * s, 15.2f * s, 6.5f * s)
            quadraticTo(18.2f * s, 6.2f * s, 18.5f * s, 3.0f * s)
            close()
        }
        drawPath(path = sparkle, color = tint)
    }
}

@Composable
private fun ThickBackArrowIcon(
    tint: Color,
    contentDescription: String,
) {
    Canvas(
        modifier = Modifier
            .size(24.dp)
            .semantics { this.contentDescription = contentDescription },
    ) {
        val s = size.minDimension / 24f
        val stroke = Stroke(
            width = 2.2.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        drawLine(
            color = tint,
            start = Offset(20f * s, 12f * s),
            end = Offset(5f * s, 12f * s),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        val chevron = Path().apply {
            moveTo(11.5f * s, 5.5f * s)
            lineTo(5f * s, 12f * s)
            lineTo(11.5f * s, 18.5f * s)
        }
        drawPath(path = chevron, color = tint, style = stroke)
    }
}

@Composable
private fun SettingsPortraitAvatar(
    photoUri: String?,
    size: Dp = 72.dp,
    modifier: Modifier = Modifier,
) {
    val photoDesc = stringResource(R.string.cd_profile_photo)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFECEAE6)),
        contentAlignment = Alignment.Center,
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = photoDesc,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics { contentDescription = photoDesc },
            ) {
                val w = this.size.width
                val h = this.size.height

                // Studio backdrop
                drawCircle(color = Color(0xFFECEAE6))

                // Neck
                drawRect(
                    color = Color(0xFFD5A07D),
                    topLeft = Offset(w * 0.41f, h * 0.56f),
                    size = Size(w * 0.18f, h * 0.18f),
                )

                // Dark tailored jacket shoulders
                val shoulders = Path().apply {
                    moveTo(w * 0.12f, h * 1.02f)
                    quadraticTo(w * 0.16f, h * 0.72f, w * 0.38f, h * 0.70f)
                    lineTo(w * 0.50f, h * 0.86f)
                    lineTo(w * 0.62f, h * 0.70f)
                    quadraticTo(w * 0.84f, h * 0.72f, w * 0.88f, h * 1.02f)
                    close()
                }
                drawPath(path = shoulders, color = Color(0xFF1A1D21))

                // White shirt collar V-neck
                val shirt = Path().apply {
                    moveTo(w * 0.38f, h * 0.70f)
                    lineTo(w * 0.50f, h * 0.86f)
                    lineTo(w * 0.62f, h * 0.70f)
                    close()
                }
                drawPath(path = shirt, color = Color(0xFFF8FAFC))

                // Head
                drawOval(
                    color = Color(0xFFE0AC89),
                    topLeft = Offset(w * 0.33f, h * 0.25f),
                    size = Size(w * 0.34f, h * 0.38f),
                )

                // Hair
                val hair = Path().apply {
                    moveTo(w * 0.33f, h * 0.40f)
                    quadraticTo(w * 0.31f, h * 0.18f, w * 0.50f, h * 0.18f)
                    quadraticTo(w * 0.69f, h * 0.18f, w * 0.67f, h * 0.40f)
                    quadraticTo(w * 0.62f, h * 0.28f, w * 0.50f, h * 0.29f)
                    quadraticTo(w * 0.38f, h * 0.28f, w * 0.33f, h * 0.40f)
                    close()
                }
                drawPath(path = hair, color = Color(0xFF1B1B1E))

                // Beard & jawline contour
                val beard = Path().apply {
                    moveTo(w * 0.34f, h * 0.44f)
                    quadraticTo(w * 0.36f, h * 0.63f, w * 0.50f, h * 0.63f)
                    quadraticTo(w * 0.64f, h * 0.63f, w * 0.66f, h * 0.44f)
                    quadraticTo(w * 0.61f, h * 0.56f, w * 0.50f, h * 0.56f)
                    quadraticTo(w * 0.39f, h * 0.56f, w * 0.34f, h * 0.44f)
                    close()
                }
                drawPath(path = beard, color = Color(0xFF232226))
            }
        }
    }
}

@Composable
private fun OutlinedGroupIcon(tint: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val s = size.minDimension / 24f
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        drawCircle(
            color = tint,
            radius = 3.6f * s,
            center = Offset(9.5f * s, 8.2f * s),
            style = stroke,
        )
        val frontBody = Path().apply {
            moveTo(3.2f * s, 19.5f * s)
            quadraticTo(3.2f * s, 14.5f * s, 9.5f * s, 14.5f * s)
            quadraticTo(15.8f * s, 14.5f * s, 15.8f * s, 19.5f * s)
        }
        drawPath(path = frontBody, color = tint, style = stroke)

        drawArc(
            color = tint,
            startAngle = -110f,
            sweepAngle = 210f,
            useCenter = false,
            topLeft = Offset(13.2f * s, 5.4f * s),
            size = Size(6.2f * s, 6.2f * s),
            style = stroke,
        )
        val backBody = Path().apply {
            moveTo(16.6f * s, 14.8f * s)
            quadraticTo(20.8f * s, 15.2f * s, 21.2f * s, 19.5f * s)
        }
        drawPath(path = backBody, color = tint, style = stroke)
    }
}

@Composable
private fun OutlinedPawIcon(tint: Color) {
    Canvas(modifier = Modifier.size(26.dp)) {
        val s = size.minDimension / 24f
        val stroke = Stroke(width = 1.55.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        drawOval(
            color = tint,
            topLeft = Offset(4.0f * s, 8.2f * s),
            size = Size(3.2f * s, 4.2f * s),
            style = stroke,
        )
        drawOval(
            color = tint,
            topLeft = Offset(7.8f * s, 4.6f * s),
            size = Size(3.3f * s, 4.4f * s),
            style = stroke,
        )
        drawOval(
            color = tint,
            topLeft = Offset(12.9f * s, 4.6f * s),
            size = Size(3.3f * s, 4.4f * s),
            style = stroke,
        )
        drawOval(
            color = tint,
            topLeft = Offset(16.8f * s, 8.2f * s),
            size = Size(3.2f * s, 4.2f * s),
            style = stroke,
        )

        val palm = Path().apply {
            moveTo(12.0f * s, 11.4f * s)
            cubicTo(9.2f * s, 11.4f * s, 6.6f * s, 13.8f * s, 6.6f * s, 16.4f * s)
            cubicTo(6.6f * s, 18.4f * s, 8.4f * s, 19.4f * s, 10.2f * s, 18.8f * s)
            quadraticTo(12.0f * s, 18.2f * s, 13.8f * s, 18.8f * s)
            cubicTo(15.6f * s, 19.4f * s, 17.4f * s, 18.4f * s, 17.4f * s, 16.4f * s)
            cubicTo(17.4f * s, 13.8f * s, 14.8f * s, 11.4f * s, 12.0f * s, 11.4f * s)
            close()
        }
        drawPath(path = palm, color = tint, style = stroke)
    }
}

@Composable
private fun CurvedShareArrowIcon(
    tint: Color,
    contentDescription: String,
) {
    Canvas(
        modifier = Modifier
            .size(18.dp)
            .semantics { this.contentDescription = contentDescription },
    ) {
        val s = size.minDimension / 24f
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(14f * s, 5f * s)
            lineTo(21f * s, 12f * s)
            lineTo(14f * s, 19f * s)
            lineTo(14f * s, 14.8f * s)
            cubicTo(8.5f * s, 14.8f * s, 5.2f * s, 16.5f * s, 3f * s, 20f * s)
            cubicTo(4.2f * s, 13.5f * s, 7.8f * s, 9.5f * s, 14f * s, 9.2f * s)
            close()
        }
        drawPath(path = path, color = tint, style = stroke)
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    val colors = MyGateThemeTokens.colors
    Text(
        text = title,
        fontSize = 17.5.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
        color = colors.sectionHeaderGrey,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 12.dp),
    )
}

@Composable
private fun CompletionRing(percent: Int) {
    val colors = MyGateThemeTokens.colors
    val sweep = (percent.coerceIn(0, 100) / 100f) * 360f
    Box(
        modifier = Modifier.size(50.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 1.9.dp.toPx()
            val radius = (size.minDimension - strokePx) / 2f
            drawCircle(color = colors.progressRingBg, radius = radius)
            drawCircle(
                color = colors.progressTrack,
                radius = radius,
                style = Stroke(width = strokePx),
            )
            drawArc(
                color = colors.badgeRed,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
        Text(
            text = "${percent.coerceIn(0, 100)}%",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = colors.badgeRed,
        )
    }
}

@Composable
private fun YellowPlusDot() {
    val colors = MyGateThemeTokens.colors
    Box(
        modifier = Modifier
            .offset(x = 3.dp, y = 3.dp)
            .size(18.dp)
            .clip(CircleShape)
            .background(colors.viewMoreYellow),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = null,
            tint = colors.textStrongBlack,
            modifier = Modifier.size(12.dp),
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = colors.toggleDarkTeal,
                checkedThumbColor = Color.White,
            ),
        )
    }
}
// END OF FILE
package com.demo.mygate.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Pets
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.mygate.R
import com.demo.mygate.components.ProfileAvatar
import com.demo.mygate.components.QrCodeVectorCanvas
import com.demo.mygate.components.SectionGapDivider
import com.demo.mygate.components.SettingsRowItem
import com.demo.mygate.components.SheetHeaderRow
import com.demo.mygate.components.SimpleBackTopBar
import com.demo.mygate.models.DemoAppState
import com.demo.mygate.theme.MyGateThemeTokens

private enum class SettingsSheetType {
    NONE,
    QR_CODE,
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

    // Secret 5-tap gesture tracker on the profile avatar
    var avatarTapCount by remember { mutableIntStateOf(0) }
    var lastAvatarTapMs by remember { mutableLongStateOf(0L) }

    var activeSheet by remember { mutableStateOf(SettingsSheetType.NONE) }
    var infoTitle by remember { mutableStateOf("") }
    var infoBody by remember { mutableStateOf("") }

    var newFlatInput by remember { mutableStateOf("") }
    var newSocietyInput by remember { mutableStateOf("") }

    val shareSubject = stringResource(R.string.settings_share_address_subject)
    val notifWorkingMsg = stringResource(R.string.alert_notif_ok)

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceCard),
    ) {
        SimpleBackTopBar(
            title = stringResource(R.string.settings_title),
            onBack = onBack,
            trailingContent = {
                IconButton(
                    onClick = {
                        openInfo(
                            title = "Help & Support",
                            body = "Need help with ${state.societyName}? Contact the society helpdesk or gate security anytime.",
                        )
                    },
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = stringResource(R.string.settings_support_feedback),
                        tint = colors.textPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            // Ad-Supported plan strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.planStripBg)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_ad_plan_banner),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.settings_learn_more),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable {
                        openInfo(
                            title = state.planLabel,
                            body = "${state.societyName} is currently on the ${state.planLabel} community plan.",
                        )
                    },
                )
            }

            // Profile Header Row (Tap avatar 5 times quickly to open Hidden Demo Customizer)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProfileAvatar(
                    photoUri = state.avatarUri,
                    name = state.residentName,
                    size = 66.dp,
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

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.residentName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Normal,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val formattedId = state.formattedGateIdWithSpace()
                        val idAnnotatedText = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.Normal,
                                    color = colors.textPrimary,
                                ),
                            ) {
                                append("mygate ID ")
                            }
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                ),
                            ) {
                                append(formattedId)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .background(colors.idPillGrey)
                                .clickable {
                                    openInfo(
                                        title = "MyGate Resident ID",
                                        body = "Share ID $formattedId with guards or delivery partners for quick gate verification.",
                                    )
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = idAnnotatedText,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = stringResource(R.string.cd_info),
                                tint = colors.textPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.idPillGrey)
                                .clickable { activeSheet = SettingsSheetType.QR_CODE },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.QrCode2,
                                contentDescription = stringResource(R.string.cd_qr_code),
                                tint = colors.textPrimary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.hairlineDivider, thickness = 0.8.dp)

            // Profile Completion Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenViewProfile)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompletionRing(percent = state.profileCompletion)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_complete_profile_title),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                    Text(
                        text = stringResource(R.string.settings_complete_profile_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.settings_view_profile),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            SectionGapDivider()

            // Household Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Groups,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.settings_household),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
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
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp),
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
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenHousehold)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_family),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Normal,
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = membersLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(colors.iconCircleBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            YellowPlusDot()
                        }
                    }

                    val borderColor = colors.border
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .drawBehind {
                                drawRoundRect(
                                    color = borderColor,
                                    cornerRadius = CornerRadius(14.dp.toPx()),
                                    style = Stroke(
                                        width = 1.2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                                    ),
                                )
                            }
                            .clickable(onClick = onOpenHousehold)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_pets),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Normal,
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (state.pets.isEmpty()) {
                                    stringResource(R.string.action_add)
                                } else {
                                    "${state.pets.size} pet(s)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary,
                            )
                        }
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.iconCircleBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Pets,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            YellowPlusDot()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // My Address Card with hairline divider matching screenshot
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_my_address),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Normal,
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
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Normal,
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = stringResource(R.string.cd_share),
                                tint = colors.textPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = colors.hairlineDivider, thickness = 0.8.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.fullAddress,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        lineHeight = 19.sp,
                    )
                }
            }

            SectionGapDivider()

            // Security & Notifications Section
            SettingsSectionHeader(title = stringResource(R.string.settings_security_notifications))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.noticeBeige)
                    .clickable {
                        openInfo(
                            title = "Notification Diagnostics",
                            body = notifWorkingMsg,
                        )
                    }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_not_getting_notif),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Normal,
                    color = colors.textPrimary,
                )
                Text(
                    text = stringResource(R.string.settings_test_now),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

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

            SectionGapDivider()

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

            SectionGapDivider()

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

            SectionGapDivider()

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
                onClick = {
                    openInfo(
                        title = "Support & Feedback",
                        body = "Need help with ${state.societyName}? Contact the management desk anytime.",
                    )
                },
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
                    SettingsSheetType.QR_CODE -> {
                        SheetHeaderRow(
                            title = stringResource(R.string.sheet_qr_title),
                            subtitle = stringResource(R.string.sheet_qr_sub),
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                                .padding(18.dp),
                        ) {
                            QrCodeVectorCanvas(
                                code = state.compactGateId(),
                                modifier = Modifier.size(164.dp),
                            )
                        }
                        Text(
                            text = "${state.residentName} • #${state.compactGateId()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                        Text(
                            text = "${state.flatNumber}, ${state.societyName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                    }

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
private fun SettingsSectionHeader(title: String) {
    val colors = MyGateThemeTokens.colors
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Normal,
        color = colors.sectionHeaderGrey,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
    )
}

@Composable
private fun CompletionRing(percent: Int) {
    val colors = MyGateThemeTokens.colors
    val sweep = (percent.coerceIn(0, 100) / 100f) * 360f
    Box(
        modifier = Modifier.size(44.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = colors.progressRingBg)
            drawArc(
                color = colors.badgeRed,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Text(
            text = "${percent.coerceIn(0, 100)}%",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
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
            .background(colors.viewMoreYellow)
            .border(1.5.dp, colors.surfaceCard, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = null,
            tint = Color(0xFF141A1A),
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
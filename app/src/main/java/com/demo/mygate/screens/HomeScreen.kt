package com.demo.mygate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ContactPage
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.demo.mygate.R
import com.demo.mygate.components.ProfileAvatar
import com.demo.mygate.components.SheetHeaderRow
import com.demo.mygate.models.DemoAppState
import com.demo.mygate.theme.MyGateThemeTokens

private enum class HomeSheetType {
    NONE,
    FLAT_SWITCHER,
    PRE_APPROVE,
    INFO_POPUP,
    ALL_ENTRIES,
}

private data class QuickActionSpec(
    val labelRes: Int,
    val icon: ImageVector? = null,
    val topBadgeRes: Int? = null,
    val isYellowTile: Boolean = false,
    val isBrandAdTile: Boolean = false,
    val actionKey: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: DemoAppState,
    activePasscode: String,
    onOpenSettings: () -> Unit,
    onGeneratePasscode: () -> Unit,
    onAddEntry: (visitorName: String, category: String) -> Unit,
    onSelectFlat: (flatNumber: String, societyName: String) -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    var activeSheet by remember { mutableStateOf(HomeSheetType.NONE) }
    var infoTitle by remember { mutableStateOf("") }
    var infoBody by remember { mutableStateOf("") }
    var visitorInput by remember { mutableStateOf("") }

    val quickActionsRow1 = listOf(
        QuickActionSpec(R.string.qa_pre_approve, Icons.Outlined.PersonAdd, actionKey = "pre_approve"),
        QuickActionSpec(R.string.qa_payments, Icons.Outlined.AccountBalanceWallet, actionKey = "payments"),
        QuickActionSpec(R.string.qa_helpdesk, Icons.Outlined.SupportAgent, actionKey = "helpdesk"),
        QuickActionSpec(
            R.string.qa_bills_recharge,
            Icons.Outlined.ReceiptLong,
            topBadgeRes = R.string.badge_new_caps,
            actionKey = "bills",
        ),
    )

    val quickActionsRow2 = listOf(
        QuickActionSpec(R.string.qa_know_more, isBrandAdTile = true, actionKey = "know_more"),
        QuickActionSpec(
            R.string.qa_carpool,
            Icons.Outlined.DirectionsCar,
            topBadgeRes = R.string.badge_new,
            actionKey = "carpool",
        ),
        QuickActionSpec(R.string.qa_directory, Icons.Outlined.ContactPage, actionKey = "directory"),
        QuickActionSpec(R.string.qa_view_more, Icons.Outlined.Add, isYellowTile = true, actionKey = "view_more"),
    )

    fun openInfo(title: String, body: String) {
        infoTitle = title
        infoBody = body
        activeSheet = HomeSheetType.INFO_POPUP
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmHomeBg)
            .verticalScroll(rememberScrollState()),
    ) {
        // 1. Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(0.8.dp, colors.border, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.home_sponsor_badge),
                    color = Color(0xFFB91C1C),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { activeSheet = HomeSheetType.FLAT_SWITCHER }
                    .padding(vertical = 2.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = state.flatNumber,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = state.planLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }

            IconButton(
                onClick = {
                    openInfo(
                        title = "Society Search",
                        body = "Quickly find residents, daily help, notices, or society services in ${state.societyName}.",
                    )
                },
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.cd_search),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }

            IconButton(
                onClick = {
                    openInfo(
                        title = "Society Messages",
                        body = "No unread guard or neighbour messages for ${state.flatNumber}.",
                    )
                },
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = stringResource(R.string.cd_messages),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(23.dp),
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            ProfileAvatar(
                photoUri = state.avatarUri,
                name = state.residentName,
                size = 34.dp,
                borderColor = Color.White,
                borderWidth = 1.5.dp,
                modifier = Modifier.clickable(onClick = onOpenSettings),
            )
        }

        // 2. Hero Promo Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(174.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFF3D5B5), Color(0xFFE7BC91), Color(0xFFD4A276)),
                    ),
                )
                .clickable {
                    openInfo(
                        title = "Featured Society Offer",
                        body = "You can replace this banner with any custom client image inside the Hidden Demo Customizer.",
                    )
                },
        ) {
            if (!state.heroBannerUri.isNullOrBlank()) {
                AsyncImage(
                    model = state.heroBannerUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.home_hero_eyebrow),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF5C3A21),
                        fontWeight = FontWeight.Medium,
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.home_hero_brand),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3E1F13),
                            letterSpacing = 0.8.sp,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.home_hero_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF5C3A21),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF3E1F13))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "UP TO 20% OFF",
                                color = Color(0xFFFFF3E0),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White.copy(alpha = 0.78f))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "100% EXCHANGE",
                                color = Color(0xFF3E1F13),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. Quick Actions Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.home_quick_actions),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        openInfo(
                            title = "Customise Quick Actions",
                            body = "Pin your most-used gate shortcuts here for ${state.flatNumber}.",
                        )
                    }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.home_customise),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Quick Actions 2x4 Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            listOf(quickActionsRow1, quickActionsRow2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowItems.forEach { item ->
                        QuickActionTile(
                            spec = item,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                when (item.actionKey) {
                                    "pre_approve" -> activeSheet = HomeSheetType.PRE_APPROVE
                                    "payments" -> openInfo(
                                        "Society Payments",
                                        "All society maintenance dues for ${state.flatNumber} are cleared.",
                                    )
                                    "helpdesk" -> openInfo(
                                        "Society Helpdesk",
                                        "Raise plumbing, electrical, or housekeeping requests with ${state.societyName} facility desk.",
                                    )
                                    "bills" -> openInfo(
                                        "Bills & Recharges",
                                        "Pay electricity, broadband, piped gas, and FASTag bills inside the app.",
                                    )
                                    "know_more" -> openInfo(
                                        "Partner Offer",
                                        "Special sponsored promotion card for ${state.planLabel} communities.",
                                    )
                                    "carpool" -> openInfo(
                                        "Society Carpool",
                                        "Share daily office rides with verified neighbours in ${state.societyName}.",
                                    )
                                    "directory" -> openInfo(
                                        "Resident Directory",
                                        "View committee contacts, security desk, and verified emergency numbers.",
                                    )
                                    else -> openInfo(
                                        "More Services",
                                        "Amenities, Notice Board, Clubhouse Booking, and Move-In/Out Gatepass.",
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 5. Wi-Fi Ad Strip Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFDFEAFF), Color(0xFFF3E8FF)),
                    ),
                )
                .clickable {
                    openInfo(
                        title = "Broadband Offer",
                        body = "Replace this strip with your own image from the Hidden Demo Customizer.",
                    )
                },
        ) {
            if (!state.wifiBannerUri.isNullOrBlank()) {
                AsyncImage(
                    model = state.wifiBannerUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Router,
                            contentDescription = null,
                            tint = Color(0xFF1D4ED8),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.home_wifi_eyebrow),
                            fontSize = 11.sp,
                            color = Color(0xFF1E293B),
                        )
                        Text(
                            text = stringResource(R.string.home_wifi_headline),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(R.string.badge_ad),
                            fontSize = 9.sp,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFD81B60))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.home_wifi_cta),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 6. Updates Tray & Today's Entry Updates Card
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = colors.sectionGapBg,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(colors.textSecondary.copy(alpha = 0.4f)),
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (state.entryUpdates.isEmpty()) {
                        stringResource(R.string.home_no_new_updates)
                    } else {
                        "${state.entryUpdates.size} gate update(s) today"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceCard,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.home_todays_entry_updates),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = stringResource(R.string.home_view_all),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.badgeBlue,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { activeSheet = HomeSheetType.ALL_ENTRIES }
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            EntryCircleAction(
                                label = stringResource(R.string.entry_daily_help),
                                icon = Icons.Outlined.CleaningServices,
                                iconTint = colors.badgeBlue,
                                circleBg = colors.entryTileTint,
                                showPlusBadge = true,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    openInfo(
                                        "Daily Help Entry",
                                        if (state.dailyHelpers.isEmpty()) {
                                            "No daily helpers added yet. Open Household or Hidden Customizer to add helpers."
                                        } else {
                                            state.dailyHelpers.joinToString("\n") {
                                                "• ${it.name} (${it.role}) — ${it.timings}"
                                            }
                                        },
                                    )
                                },
                            )
                            EntryCircleAction(
                                label = stringResource(R.string.entry_gatepass),
                                icon = Icons.Outlined.Badge,
                                iconTint = colors.badgeBlue,
                                circleBg = colors.entryTileTint,
                                showPlusBadge = true,
                                modifier = Modifier.weight(1f),
                                onClick = { activeSheet = HomeSheetType.PRE_APPROVE },
                            )
                            EntryCircleAction(
                                label = stringResource(R.string.entry_raise_alert),
                                icon = Icons.Outlined.NotificationsActive,
                                iconTint = colors.badgeRed,
                                circleBg = colors.surfaceCard,
                                showBorder = true,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    openInfo(
                                        "Emergency Security Alert",
                                        "Instant alert option for Fire, Medical, Lift Stuck, or Security Desk at ${state.societyName}.",
                                    )
                                },
                            )
                            EntryCircleAction(
                                label = stringResource(R.string.entry_carpool),
                                icon = Icons.Outlined.DirectionsCar,
                                iconTint = colors.badgeBlue,
                                circleBg = colors.entryTileTint,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    openInfo(
                                        "Carpool Check-In",
                                        "Share your vehicle entry with verified neighbours from ${state.societyName}.",
                                    )
                                },
                            )
                        }

                        if (state.entryUpdates.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = colors.border)
                            Spacer(modifier = Modifier.height(10.dp))
                            state.entryUpdates.take(2).forEach { entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.visitorName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary,
                                        )
                                        Text(
                                            text = "${entry.category} • ${entry.timeLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (entry.status == "Denied") {
                                                    colors.badgeRed.copy(alpha = 0.14f)
                                                } else {
                                                    colors.activeGreenBg
                                                },
                                            )
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = entry.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (entry.status == "Denied") {
                                                colors.badgeRed
                                            } else {
                                                colors.activeGreenText
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Bottom Sheets
    if (activeSheet != HomeSheetType.NONE) {
        ModalBottomSheet(
            onDismissRequest = { activeSheet = HomeSheetType.NONE },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.surfaceCard,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (activeSheet) {
                    HomeSheetType.FLAT_SWITCHER -> {
                        SheetHeaderRow(
                            title = "Select Active Flat",
                            subtitle = "Switch between flats linked to your profile.",
                        )
                        FlatOptionCard(
                            flatNumber = state.flatNumber,
                            societyName = state.societyName,
                            isActive = true,
                            onClick = { activeSheet = HomeSheetType.NONE },
                        )
                        state.extraFlats.forEach { extra ->
                            FlatOptionCard(
                                flatNumber = extra.flatNumber,
                                societyName = extra.societyName,
                                isActive = false,
                                onClick = {
                                    onSelectFlat(extra.flatNumber, extra.societyName)
                                    activeSheet = HomeSheetType.NONE
                                },
                            )
                        }
                    }

                    HomeSheetType.PRE_APPROVE -> {
                        SheetHeaderRow(
                            title = stringResource(R.string.sheet_gatepass_title),
                            subtitle = stringResource(R.string.sheet_gatepass_sub),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.idPillBlue)
                                .padding(vertical = 18.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = activePasscode.chunked(3).joinToString(" "),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary,
                                letterSpacing = 3.sp,
                            )
                        }
                        OutlinedTextField(
                            value = visitorInput,
                            onValueChange = { visitorInput = it },
                            label = { Text("Visitor / Delivery Name (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onGeneratePasscode,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(text = stringResource(R.string.sheet_generate_new_code))
                            }
                            Button(
                                onClick = {
                                    onAddEntry(
                                        visitorInput.ifBlank { "Guest Pass #$activePasscode" },
                                        "Pre-Approved",
                                    )
                                    visitorInput = ""
                                    activeSheet = HomeSheetType.NONE
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(text = stringResource(R.string.action_save))
                            }
                        }
                    }

                    HomeSheetType.ALL_ENTRIES -> {
                        SheetHeaderRow(
                            title = stringResource(R.string.home_todays_entry_updates),
                            subtitle = "${state.flatNumber}, ${state.societyName}",
                        )
                        if (state.entryUpdates.isEmpty()) {
                            Text(
                                text = stringResource(R.string.home_empty_entries),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                            )
                        } else {
                            state.entryUpdates.forEach { entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.sectionGapBg)
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            text = entry.visitorName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.textPrimary,
                                        )
                                        Text(
                                            text = "${entry.category} • ${entry.timeLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary,
                                        )
                                    }
                                    Text(
                                        text = entry.status,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (entry.status == "Denied") {
                                            colors.badgeRed
                                        } else {
                                            colors.activeGreenText
                                        },
                                    )
                                }
                            }
                        }
                    }

                    HomeSheetType.INFO_POPUP -> {
                        SheetHeaderRow(title = infoTitle, subtitle = infoBody)
                        Button(
                            onClick = { activeSheet = HomeSheetType.NONE },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(R.string.action_ok))
                        }
                    }

                    HomeSheetType.NONE -> Unit
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    spec: QuickActionSpec,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    val tileBg = if (spec.isYellowTile) colors.viewMoreYellow else colors.surfaceCard
    val labelText = stringResource(spec.labelRes)

    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.TopCenter) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = tileBg,
                shadowElevation = if (spec.isYellowTile) 0.dp else 1.5.dp,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .size(66.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (spec.isBrandAdTile) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFC62828)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "G",
                                color = Color(0xFFFFE082),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp,
                            )
                        }
                        Text(
                            text = "Ad",
                            fontSize = 8.sp,
                            color = colors.textSecondary,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 4.dp, end = 5.dp),
                        )
                    } else if (spec.icon != null) {
                        Icon(
                            imageVector = spec.icon,
                            contentDescription = labelText,
                            tint = if (spec.isYellowTile) Color(0xFF111827) else colors.textPrimary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            if (spec.topBadgeRes != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.badgeBlue)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = stringResource(spec.topBadgeRes),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = labelText,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun EntryCircleAction(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    circleBg: Color,
    modifier: Modifier = Modifier,
    showPlusBadge: Boolean = false,
    showBorder: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(circleBg)
                    .let { m ->
                        if (showBorder) m.border(1.dp, colors.border, CircleShape) else m
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp),
                )
            }

            if (showPlusBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(colors.badgeBlue)
                        .border(1.5.dp, colors.surfaceCard, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FlatOptionCard(
    flatNumber: String,
    societyName: String,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, if (isActive) colors.activeGreenText else colors.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$flatNumber, $societyName",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
            )
        }
        if (isActive) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.activeGreenBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_active),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.activeGreenText,
                )
            }
        }
    }
}
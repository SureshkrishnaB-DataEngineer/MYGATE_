package com.demo.mygate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demo.mygate.R
import com.demo.mygate.components.SheetHeaderRow
import com.demo.mygate.models.DemoAppState
import com.demo.mygate.models.SecondaryCardItem
import com.demo.mygate.theme.MyGateThemeTokens

@Composable
fun HomesTabScreen(state: DemoAppState) {
    val items = remember(state.societyName) {
        listOf(
            SecondaryCardItem(
                title = "3 BHK Semi-Furnished • Tower B",
                subtitle = "${state.societyName} • 1,420 sq.ft • East Facing",
                badge = "RENT",
                priceOrMeta = "₹28,000 / month",
            ),
            SecondaryCardItem(
                title = "2 BHK Pool View • Tower H",
                subtitle = "${state.societyName} • 1,080 sq.ft • Ready to Move",
                badge = "RENT",
                priceOrMeta = "₹21,500 / month",
            ),
            SecondaryCardItem(
                title = "3 BHK Corner Flat • 14th Floor",
                subtitle = "${state.societyName} • Covered Car Parking Included",
                badge = "RESALE",
                priceOrMeta = "₹78 Lakhs",
            ),
            SecondaryCardItem(
                title = "Move-In & Rental Agreement Support",
                subtitle = "Zero-brokerage verified society tenant onboarding",
                badge = "SERVICE",
                priceOrMeta = "Instant Gate Approval",
            ),
        )
    }

    SecondaryTabTemplate(
        title = stringResource(R.string.tab_homes),
        subtitle = stringResource(R.string.homes_subtitle),
        flatContext = "${state.flatNumber} • ${state.societyName}",
        icon = Icons.Outlined.Apartment,
        items = items,
    )
}

@Composable
fun CommunityTabScreen(state: DemoAppState) {
    val items = remember(state.societyName) {
        listOf(
            SecondaryCardItem(
                title = "Monthly Water Tank Cleaning Notice",
                subtitle = "Scheduled Sunday 10:00 AM – 1:00 PM across Towers A–H.",
                badge = "NOTICE",
                priceOrMeta = "Today • Society Office",
            ),
            SecondaryCardItem(
                title = "Clubhouse Gym & Swimming Pool",
                subtitle = "Book 1-hour resident slots with your digital MyGate ID.",
                badge = "AMENITY",
                priceOrMeta = "Open 6 AM – 10 PM",
            ),
            SecondaryCardItem(
                title = "Weekend Cricket Turf Booking",
                subtitle = "Slots open for Saturday & Sunday evening community matches.",
                badge = "EVENT",
                priceOrMeta = "12 neighbours joined",
            ),
            SecondaryCardItem(
                title = "Emergency & Security Directory",
                subtitle = "Main Gate Desk, Lift Maintenance, Electrician & Ambulance.",
                badge = "DIRECTORY",
                priceOrMeta = "24×7 Intercom Active",
            ),
        )
    }

    SecondaryTabTemplate(
        title = stringResource(R.string.tab_community),
        subtitle = stringResource(R.string.community_subtitle),
        flatContext = "${state.flatNumber} • ${state.societyName}",
        icon = Icons.Outlined.Campaign,
        items = items,
    )
}

@Composable
fun BuySellTabScreen(state: DemoAppState) {
    val items = remember(state.societyName) {
        listOf(
            SecondaryCardItem(
                title = "Study Desk & Ergonomic Chair",
                subtitle = "Posted by Tower D Resident • Gently used for 8 months",
                badge = "FURNITURE",
                priceOrMeta = "₹6,500",
            ),
            SecondaryCardItem(
                title = "26-inch Geared Bicycle",
                subtitle = "Posted by Tower A Resident • Serviced last week",
                badge = "SPORTS",
                priceOrMeta = "₹5,200",
            ),
            SecondaryCardItem(
                title = "IFB 25L Convection Microwave",
                subtitle = "Posted by Tower F Resident • Working condition with bill",
                badge = "APPLIANCE",
                priceOrMeta = "₹7,800",
            ),
            SecondaryCardItem(
                title = "Indoor Balcony Plant Set (6 Pots)",
                subtitle = "Posted by Tower H Resident • Ceramic planters included",
                badge = "HOME",
                priceOrMeta = "₹1,200",
            ),
        )
    }

    SecondaryTabTemplate(
        title = stringResource(R.string.tab_buy_sell),
        subtitle = stringResource(R.string.buysell_subtitle),
        flatContext = "${state.flatNumber} • ${state.societyName}",
        icon = Icons.Outlined.ShoppingBag,
        items = items,
    )
}

@Composable
fun StoresTabScreen(state: DemoAppState) {
    val items = remember(state.societyName) {
        listOf(
            SecondaryCardItem(
                title = "AC Deep Jet Service",
                subtitle = "Verified doorstep technician • 30-day service warranty",
                badge = "SALE",
                priceOrMeta = "₹499 (Save 30%)",
            ),
            SecondaryCardItem(
                title = "Full Home Deep Cleaning",
                subtitle = "2 BHK & 3 BHK society weekend package",
                badge = "SALE",
                priceOrMeta = "Starts at ₹2,999",
            ),
            SecondaryCardItem(
                title = "Fresh Farm Milk & Groceries",
                subtitle = "Morning 6:30 AM contactless delivery to ${state.flatNumber}",
                badge = "DAILY",
                priceOrMeta = "Free Delivery",
            ),
            SecondaryCardItem(
                title = "Car Foam Wash at Parking Slot",
                subtitle = "Weekly exterior + interior vacuum inside society basement",
                badge = "POPULAR",
                priceOrMeta = "₹650 / month",
            ),
        )
    }

    SecondaryTabTemplate(
        title = stringResource(R.string.tab_stores),
        subtitle = stringResource(R.string.stores_subtitle),
        flatContext = "${state.flatNumber} • ${state.societyName}",
        icon = Icons.Outlined.LocalOffer,
        items = items,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SecondaryTabTemplate(
    title: String,
    subtitle: String,
    flatContext: String,
    icon: ImageVector,
    items: List<SecondaryCardItem>,
) {
    val colors = MyGateThemeTokens.colors
    var selectedItem by remember { mutableStateOf<SecondaryCardItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.sectionGapBg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.warmHomeBg)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = flatContext,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.secondary_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items) { card ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceCard,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedItem = card },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.entryTileTint),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = colors.badgeBlue,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (card.badge == "SALE") {
                                                    colors.badgeRed.copy(alpha = 0.14f)
                                                } else {
                                                    colors.idPillBlue
                                                },
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = card.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (card.badge == "SALE") {
                                                colors.badgeRed
                                            } else {
                                                colors.textPrimary
                                            },
                                        )
                                    }
                                    Text(
                                        text = card.priceOrMeta,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.toggleDarkTeal,
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = card.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = card.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedItem?.let { item ->
        ModalBottomSheet(
            onDismissRequest = { selectedItem = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.surfaceCard,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SheetHeaderRow(title = item.title, subtitle = item.subtitle)
                Text(
                    text = item.priceOrMeta,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.toggleDarkTeal,
                    fontWeight = FontWeight.Bold,
                )
                Button(
                    onClick = { selectedItem = null },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.action_ok))
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}
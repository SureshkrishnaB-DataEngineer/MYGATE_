package com.demo.mygate.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.mygate.R
import com.demo.mygate.navigation.Routes
import com.demo.mygate.theme.MyGateThemeTokens

private data class BottomTabItem(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector? = null,
    val showRedDot: Boolean = false,
    val showSaleBadge: Boolean = false,
)

@Composable
fun BottomNavBar(
    currentRoute: String,
    onSelectTab: (String) -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    val tabs = listOf(
        BottomTabItem(route = Routes.SOCIAL, labelRes = R.string.tab_social),
        BottomTabItem(route = Routes.HOMES, labelRes = R.string.tab_homes, icon = Icons.Outlined.Home),
        BottomTabItem(
            route = Routes.COMMUNITY,
            labelRes = R.string.tab_community,
            icon = Icons.Outlined.Groups,
            showRedDot = true,
        ),
        BottomTabItem(
            route = Routes.BUY_SELL,
            labelRes = R.string.tab_buy_sell,
            icon = Icons.Outlined.Handshake,
        ),
        BottomTabItem(
            route = Routes.STORES,
            labelRes = R.string.tab_stores,
            icon = Icons.Outlined.Storefront,
            showSaleBadge = true,
        ),
    )

    Surface(
        color = colors.surfaceCard,
        tonalElevation = 0.dp,
        shadowElevation = 6.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 0.8.dp, color = colors.border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val tint = if (selected) colors.textPrimary else colors.textSecondary
                    val label = stringResource(tab.labelRes)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                role = Role.Tab,
                                onClickLabel = label,
                            ) { onSelectTab(tab.route) }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (tab.route == Routes.SOCIAL) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_social_logo),
                                    contentDescription = label,
                                    tint = tint,
                                    modifier = Modifier.size(23.dp),
                                )
                            } else if (tab.icon != null) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = label,
                                    tint = tint,
                                    modifier = Modifier.size(24.dp),
                                )
                            }

                            if (tab.showRedDot) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 6.dp, y = (-3).dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(colors.badgeRed),
                                )
                            }

                            if (tab.showSaleBadge) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 18.dp, y = (-6).dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(colors.badgeRed)
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.badge_sale),
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 9.sp,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
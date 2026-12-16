package com.demo.mygate.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.demo.mygate.R
import com.demo.mygate.components.BottomNavBar
import com.demo.mygate.screens.BuySellTabScreen
import com.demo.mygate.screens.CommunityTabScreen
import com.demo.mygate.screens.HiddenCustomizerScreen
import com.demo.mygate.screens.HomeScreen
import com.demo.mygate.screens.HomesTabScreen
import com.demo.mygate.screens.HouseholdScreen
import com.demo.mygate.screens.SettingsScreen
import com.demo.mygate.screens.StoresTabScreen
import com.demo.mygate.screens.ViewProfileScreen
import com.demo.mygate.theme.MyGateThemeTokens
import com.demo.mygate.viewmodels.MainViewModel

object Routes {
    const val SOCIAL = "social"
    const val HOMES = "homes"
    const val COMMUNITY = "community"
    const val BUY_SELL = "buy_sell"
    const val STORES = "stores"
    const val SETTINGS = "settings"
    const val VIEW_PROFILE = "view_profile"
    const val HOUSEHOLD = "household"
    const val HIDDEN_CUSTOMIZER = "hidden_customizer"

    val bottomBarRoutes = setOf(SOCIAL, HOMES, COMMUNITY, BUY_SELL, STORES)
}

@Composable
fun MyGateNavGraph(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.SOCIAL
    val colors = MyGateThemeTokens.colors

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = colors.toggleDarkTeal)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.state_loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        }
        return
    }

    if (uiState.hasError) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.state_error),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary,
                )
                Button(onClick = { viewModel.retryLoad() }) {
                    Text(text = stringResource(R.string.action_retry))
                }
            }
        }
        return
    }

    Scaffold(
        containerColor = colors.surfaceCard,
        bottomBar = {
            if (currentRoute in Routes.bottomBarRoutes) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onSelectTab = { targetRoute ->
                        navController.navigate(targetRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SOCIAL,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            composable(Routes.SOCIAL) {
                HomeScreen(
                    state = uiState.data,
                    activePasscode = uiState.activePasscode,
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onGeneratePasscode = { viewModel.generateNewPasscode() },
                    onAddEntry = { visitorName, category ->
                        viewModel.addEntryUpdate(visitorName, category)
                    },
                    onSelectFlat = { flat, society ->
                        viewModel.selectActiveFlat(flat, society)
                    },
                )
            }
            composable(Routes.HOMES) {
                HomesTabScreen(state = uiState.data)
            }
            composable(Routes.COMMUNITY) {
                CommunityTabScreen(state = uiState.data)
            }
            composable(Routes.BUY_SELL) {
                BuySellTabScreen(state = uiState.data)
            }
            composable(Routes.STORES) {
                StoresTabScreen(state = uiState.data)
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    state = uiState.data,
                    onBack = { navController.popBackStack() },
                    onOpenViewProfile = { navController.navigate(Routes.VIEW_PROFILE) },
                    onOpenHousehold = { navController.navigate(Routes.HOUSEHOLD) },
                    onOpenHiddenCustomizer = { navController.navigate(Routes.HIDDEN_CUSTOMIZER) },
                    onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                    onUpdateNotificationPrefs = { notif, visitor, community ->
                        viewModel.updateNotificationPrefs(notif, visitor, community)
                    },
                    onAddFlat = { flat, society -> viewModel.addExtraFlat(flat, society) },
                )
            }
            composable(Routes.VIEW_PROFILE) {
                ViewProfileScreen(
                    state = uiState.data,
                    onBack = { navController.popBackStack() },
                    onToggleCalling = { viewModel.toggleCalling(it) },
                    onUpdateProfileDetails = { bio, work, hometown, interests ->
                        viewModel.updateProfileDetails(bio, work, hometown, interests)
                    },
                    onOpenHiddenCustomizer = { navController.navigate(Routes.HIDDEN_CUSTOMIZER) },
                )
            }
            composable(Routes.HOUSEHOLD) {
                HouseholdScreen(
                    state = uiState.data,
                    onBack = { navController.popBackStack() },
                    onAddFamily = { name, gateId, phone ->
                        viewModel.addFamilyMember(name, gateId, phone)
                    },
                    onAddPet = { name, breed -> viewModel.addPet(name, breed) },
                    onAddHelper = { name, role -> viewModel.addDailyHelper(name, role) },
                )
            }
            composable(Routes.HIDDEN_CUSTOMIZER) {
                HiddenCustomizerScreen(
                    state = uiState.data,
                    onBack = { navController.popBackStack() },
                    viewModel = viewModel,
                )
            }
        }
    }

    if (uiState.showIncomingVisitorDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.respondToIncomingVisitor(approved = false) },
            containerColor = colors.surfaceCard,
            title = {
                Text(
                    text = stringResource(R.string.alert_visitor_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.alert_visitor_body, uiState.data.flatNumber),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.respondToIncomingVisitor(approved = true) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.callGreen),
                ) {
                    Text(
                        text = stringResource(R.string.alert_visitor_approve),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { viewModel.respondToIncomingVisitor(approved = false) },
                ) {
                    Text(
                        text = stringResource(R.string.alert_visitor_deny),
                        color = colors.badgeRed,
                    )
                }
            },
        )
    }
}
package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.UGymBottomNav
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.Client360Screen
import com.example.ui.screens.ClientsScreen
import com.example.ui.screens.CreateCompanyScreen
import com.example.ui.screens.KioskQrScreen
import com.example.ui.screens.ManagementScreen
import com.example.ui.screens.PosScreen
import com.example.ui.screens.ReceptionScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.StaffBroadcastsScreen
import com.example.ui.screens.StorefrontScreen
import com.example.ui.screens.TariffsScreen
import com.example.ui.screens.TrainerModeScreen
import com.example.ui.theme.UGymTheme

@Composable
fun UGymApp(vm: UGymViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    val showBusinessBottomNav = currentRoute != null &&
        currentRoute != Routes.AUTH &&
        currentRoute != Routes.CREATE_COMPANY &&
        currentRoute != Routes.KIOSK_QR &&
        currentRoute != Routes.TRAINER_MODE

    UGymTheme(darkTheme = state.isDarkTheme) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBusinessBottomNav) {
                    UGymBottomNav(
                        currentRoute = currentRoute,
                        onNavigate = { target ->
                            navController.navigate(target) {
                                popUpTo(Routes.RECEPTION) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.RECEPTION,
                ) {
                    composable(Routes.AUTH) {
                        AuthScreen(
                            language = state.language,
                            pendingOtpEmail = state.pendingOtpEmail,
                            onToggleLanguage = vm::toggleLanguage,
                            onAuthenticated = {
                                vm.completeAuth()
                                navController.navigate(Routes.RECEPTION) {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            onGoCreateCompany = {
                                navController.navigate(Routes.CREATE_COMPANY)
                            },
                            onRegisterEmail = vm::setPendingOtpEmail,
                            onNotify = vm::showMessage,
                        )
                    }

                    composable(Routes.CREATE_COMPANY) {
                        CreateCompanyScreen(
                            onCreateTrial = { company, branch, addr ->
                                vm.createCompanyTrial(company, branch, addr)
                                navController.navigate(Routes.RECEPTION) {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            onOpenUGym = {
                                navController.navigate(Routes.AUTH)
                            },
                        )
                    }

                    composable(Routes.KIOSK_QR) {
                        KioskQrScreen(
                            branchName = state.selectedBranch.name,
                            expectedPin = state.kioskPin,
                            onExitKiosk = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.RECEPTION) {
                        ReceptionScreen(
                            state = state,
                            onSelectBranch = vm::selectBranch,
                            onOpenKiosk = { navController.navigate(Routes.KIOSK_QR) },
                            onAcceptPayment = vm::acceptPaymentRequest,
                            onMarkVisit = vm::markVisit,
                            onOpenClient = { id -> navController.navigate(Routes.client360(id)) },
                        )
                    }

                    composable(Routes.CLIENTS) {
                        ClientsScreen(
                            state = state,
                            onSelectBranch = vm::selectBranch,
                            onOpenKiosk = { navController.navigate(Routes.KIOSK_QR) },
                            onOpenClient360 = { id -> navController.navigate(Routes.client360(id)) },
                            onAddClient = vm::addClient,
                        )
                    }

                    composable(
                        route = Routes.CLIENT_360,
                        arguments = listOf(navArgument("clientId") { type = NavType.StringType }),
                    ) { entry ->
                        val clientId = entry.arguments?.getString("clientId") ?: "c1"
                        Client360Screen(
                            clientId = clientId,
                            state = state,
                            onBack = { navController.popBackStack() },
                            onSellInPos = { id ->
                                vm.selectPosClient(id)
                                navController.navigate(Routes.POS) {
                                    popUpTo(Routes.RECEPTION) { saveState = true }
                                    launchSingleTop = true
                                }
                            },
                            onMarkVisit = { id -> vm.markVisit(id, "Отмечен вручную") },
                            onToggleFreeze = vm::toggleFreezeClientMembership,
                            onCancelMembership = vm::cancelClientMembership,
                            onCancelVisit = vm::cancelVisit,
                        )
                    }

                    composable(Routes.POS) {
                        PosScreen(
                            state = state,
                            onSelectBranch = vm::selectBranch,
                            onOpenKiosk = { navController.navigate(Routes.KIOSK_QR) },
                            onSelectClient = vm::selectPosClient,
                            onAddProduct = vm::addProductToCart,
                            onAddTariff = vm::addTariffToCart,
                            onUpdateQuantity = vm::updateCartQuantity,
                            onSelectPaymentMethod = vm::selectPaymentMethod,
                            onCompleteSale = vm::completeSale,
                        )
                    }

                    composable(Routes.SCHEDULE) {
                        ScheduleScreen(
                            state = state,
                            onSelectBranch = vm::selectBranch,
                            onOpenKiosk = { navController.navigate(Routes.KIOSK_QR) },
                            onSelectDay = vm::selectScheduleDay,
                            onGenerateSlots = vm::generateSlots,
                            onToggleCancelSlot = vm::toggleCancelSlot,
                            onToggleRosterAttendance = vm::toggleRosterAttendance,
                            onOpenTrainerMode = { navController.navigate(Routes.TRAINER_MODE) },
                        )
                    }

                    composable(Routes.TRAINER_MODE) {
                        TrainerModeScreen(
                            state = state,
                            onToggleAttendance = vm::toggleRosterAttendance,
                            onExitTrainerMode = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.MORE) {
                        ManagementScreen(
                            state = state,
                            onSelectBranch = vm::selectBranch,
                            onOpenKiosk = { navController.navigate(Routes.KIOSK_QR) },
                            onOpenAnalytics = { navController.navigate(Routes.ANALYTICS) },
                            onOpenStorefront = { navController.navigate(Routes.STOREFRONT) },
                            onOpenTariffs = { navController.navigate(Routes.TARIFFS) },
                            onOpenStaff = { tab -> navController.navigate(Routes.staffBroadcasts(tab)) },
                            onOpenTrainerMode = { navController.navigate(Routes.TRAINER_MODE) },
                            onOpenCreateCompany = { navController.navigate(Routes.CREATE_COMPANY) },
                            onToggleDarkTheme = vm::toggleDarkTheme,
                            onToggleLanguage = vm::toggleLanguage,
                            onSignOut = {
                                vm.signOut()
                                navController.navigate(Routes.AUTH)
                            },
                        )
                    }

                    composable(Routes.ANALYTICS) {
                        AnalyticsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onSelectPeriod = vm::selectAnalyticsPeriod,
                            onOpenBroadcasts = { navController.navigate(Routes.staffBroadcasts(1)) },
                            onOpenClients = {
                                navController.navigate(Routes.CLIENTS) {
                                    popUpTo(Routes.RECEPTION) { saveState = true }
                                    launchSingleTop = true
                                }
                            },
                        )
                    }

                    composable(Routes.STOREFRONT) {
                        StorefrontScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onUpdateStorefront = vm::updateStorefront,
                            onAddPhotoUri = vm::addStorefrontPhotoUri,
                            onSendToModeration = vm::sendStorefrontToModeration,
                        )
                    }

                    composable(Routes.TARIFFS) {
                        TariffsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onCreateTariff = vm::createTariff,
                            onToggleArchiveTariff = vm::toggleArchiveTariff,
                            onRestockItem = vm::restockItem,
                        )
                    }

                    composable(
                        route = Routes.STAFF_BROADCASTS,
                        arguments = listOf(navArgument("initialTab") { type = NavType.IntType }),
                    ) { entry ->
                        val tab = entry.arguments?.getInt("initialTab") ?: 0
                        StaffBroadcastsScreen(
                            initialTab = tab,
                            state = state,
                            onBack = { navController.popBackStack() },
                            onInviteStaff = vm::inviteStaff,
                            onSendBroadcast = vm::sendBroadcast,
                        )
                    }
                }
            }
        }
    }
}

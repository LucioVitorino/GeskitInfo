package ao.co.isptec.aplm.geskitinfo.presentation.home.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ao.co.isptec.aplm.geskitinfo.core.ui.components.BottomNavigationBar
import ao.co.isptec.aplm.geskitinfo.domain.model.UserRole
import ao.co.isptec.aplm.geskitinfo.domain.model.UserSession
import ao.co.isptec.aplm.geskitinfo.presentation.account.AlertsScreen
import ao.co.isptec.aplm.geskitinfo.presentation.account.ProfileScreen
import ao.co.isptec.aplm.geskitinfo.presentation.home.dashboard.DashboardScreen
import ao.co.isptec.aplm.geskitinfo.presentation.inventory.category.CategoryManagementScreen
import ao.co.isptec.aplm.geskitinfo.presentation.inventory.equipment.EquipmentInventoryScreen
import ao.co.isptec.aplm.geskitinfo.presentation.inventory.equipment.create.EquipmentCreateScreen
import ao.co.isptec.aplm.geskitinfo.presentation.inventory.equipment.detail.EquipmentDetailScreen
import ao.co.isptec.aplm.geskitinfo.presentation.inventory.equipment.edit.EquipmentUpdateScreen
import ao.co.isptec.aplm.geskitinfo.presentation.location.create.CreateLocationScreen
import ao.co.isptec.aplm.geskitinfo.presentation.location.detail.LocationDetailScreen
import ao.co.isptec.aplm.geskitinfo.presentation.location.list.LocationListScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.code.RequestCodeScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.compose.ComposeRequestScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.confirm.PickupConfirmedRequesterScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.detail.RequestDetailScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.equipment.EquipmentDetailScreen as LoanEquipmentDetailScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.help.HelpRequestCodeScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.help.RequestHelpScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.help.SharedRequestsScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.history.EventHistoryScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.issue.ReportIssueScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.list.RequestListScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.receipt.PickupReceiptTechnicianScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.receive.ReceiveReturnScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.receive.ReturnReceiptSuccessScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.return_qr.ReturnQrScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.scan.ScanCodeScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.transfer.TransferCodeScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.transfer.TransferModeScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.transfer.ValidateTransferScreen
import ao.co.isptec.aplm.geskitinfo.presentation.request.transfer.WifiDirectScreen

@Composable
fun HomeNavigation(
    userSession: UserSession,
    onLogout: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val technicianRoutes = setOf(
        HomeRoutes.TECHNICIAN_REQUESTS,
        HomeRoutes.TECHNICIAN_LOCATIONS,
        HomeRoutes.TECHNICIAN_REPORTS,
        HomeRoutes.EQUIPMENT_CREATE,
        HomeRoutes.EQUIPMENT_EDIT,
        HomeRoutes.COMPOSE_REQUEST
    )

    val onNavigate: (String) -> Unit = { route ->
        if (
            route !in technicianRoutes ||
            userSession.role == UserRole.TECHNICIAN
        ) {
            navController.navigate(route)
        } else {
            navController.navigate(HomeRoutes.DASHBOARD)
        }
    }

    Scaffold(
        bottomBar = {
            if (
                currentRoute == HomeRoutes.DASHBOARD ||
                currentRoute == HomeRoutes.REQUESTS ||
                currentRoute == HomeRoutes.LOCATIONS ||
                currentRoute == HomeRoutes.EQUIPMENT_INVENTORY ||
                currentRoute == HomeRoutes.ACCOUNT
            ) {
                BottomNavigationBar(
                    currentRoute = currentRoute.orEmpty(),
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(HomeRoutes.DASHBOARD) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = HomeRoutes.DASHBOARD,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(HomeRoutes.DASHBOARD) {
                DashboardScreen(
                    userSession = userSession,
                    onNavigate = onNavigate
                )
            }

            composable(HomeRoutes.REQUESTS) {
                RequestListScreen(
                    onRequestClick = { req ->
                        navController.navigate("request_detail/${req.code}")
                    },
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            composable(HomeRoutes.LOCATIONS) {
                LocationListScreen(
                    onLocationClick = { loc ->
                        navController.navigate("location_detail/${loc.id}")
                    },
                    onCreateLocation = {
                        navController.navigate(HomeRoutes.CREATE_LOCATION)
                    },
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            composable(HomeRoutes.ACCOUNT) {
                ProfileScreen(
                    userSession = userSession,
                    onNavigateToAlerts = { navController.navigate(HomeRoutes.ALERTS) },
                    onLogout = onLogout,
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            composable(HomeRoutes.SHARED_REQUESTS) {
                SharedRequestsScreen(
                    onRequestClick = { req ->
                        navController.navigate("request_detail/${req.code}")
                    },
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            composable(HomeRoutes.ALERTS) {
                AlertsScreen(
                    onRequestClick = { code ->
                        navController.navigate("request_detail/$code")
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HomeRoutes.PICKUP) {
                PlaceholderScreen(title = "Levantar pedido")
            }

            composable(HomeRoutes.PICKUP_BY_CODE) {
                navController.navigate(HomeRoutes.SCAN_CODE)
            }

            composable(HomeRoutes.PICKUP_BY_QR) {
                navController.navigate(HomeRoutes.SCAN_CODE)
            }

            // --- FLUXO F3a: Empréstimo em duas fases ---
            composable(HomeRoutes.COMPOSE_REQUEST) {
                ComposeRequestScreen(
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) },
                    onGenerateCode = { items ->
                        navController.navigate("request_code/GKI-2026-0042")
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HomeRoutes.EQUIPMENT_DETAIL) {
                LoanEquipmentDetailScreen(
                    onReportIssue = { navController.navigate("report_issue") },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HomeRoutes.REPORT_ISSUE) {
                ReportIssueScreen(
                    onSubmitIssue = { _, _ -> navController.popBackStack() },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HomeRoutes.REQUEST_CODE) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: "GKI-2026-0042"
                RequestCodeScreen(
                    requestCode = code,
                    onAddMore = { navController.popBackStack() },
                    onPickupSelf = { navController.navigate("request_detail/$code") },
                    onCancelRequest = { navController.navigate(HomeRoutes.DASHBOARD) },
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            composable(HomeRoutes.SCAN_CODE) {
                ScanCodeScreen(
                    onCodeValidated = { code ->
                        navController.navigate("request_detail/$code")
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HomeRoutes.REQUEST_DETAIL) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: "GKI-2026-0042"
                RequestDetailScreen(
                    isTechnician = userSession.role == UserRole.TECHNICIAN,
                    onConfirmPickup = {
                        if (userSession.role == UserRole.TECHNICIAN) {
                            navController.navigate("pickup_receipt_technician/$code")
                        } else {
                            navController.navigate("pickup_confirmed/$code")
                        }
                    },
                    onReturnRequest = {
                        if (userSession.role == UserRole.TECHNICIAN) {
                            navController.navigate("receive_return/$code")
                        } else {
                            navController.navigate("return_qr/$code")
                        }
                    },
                    onTransferRequest = {
                        navController.navigate("transfer_mode/$code")
                    },
                    onRequestHelp = {
                        navController.navigate("request_help/$code")
                    },
                    onViewHistory = {
                        navController.navigate("event_history/$code")
                    },
                    onEquipmentClick = { navController.navigate(HomeRoutes.EQUIPMENT_DETAIL) },
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            composable(HomeRoutes.EVENT_HISTORY) {
                EventHistoryScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HomeRoutes.PICKUP_CONFIRMED) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: "GKI-2026-0042"
                PickupConfirmedRequesterScreen(
                    requestCode = code,
                    onViewDetail = { navController.navigate("request_detail/$code") },
                    onFinish = {
                        navController.navigate(HomeRoutes.DASHBOARD) {
                            popUpTo(HomeRoutes.DASHBOARD) { inclusive = true }
                        }
                    }
                )
            }

            composable(HomeRoutes.PICKUP_RECEIPT_TECHNICIAN) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: "GKI-2026-0042"
                PickupReceiptTechnicianScreen(
                    requestCode = code,
                    onViewDetail = { navController.navigate("request_detail/$code") },
                    onNavigateHome = {
                        navController.navigate(HomeRoutes.DASHBOARD) {
                            popUpTo(HomeRoutes.DASHBOARD) { inclusive = true }
                        }
                    },
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            // --- FLUXO F3b: Devolução presencial ---
            composable(HomeRoutes.RETURN_QR) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: "GKI-2026-0042"
                ReturnQrScreen(
                    requestCode = code,
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            composable(HomeRoutes.RECEIVE_RETURN) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: "GKI-2026-0042"
                ReceiveReturnScreen(
                    onConfirmReceipt = {
                        navController.navigate("return_receipt_success/$code")
                    },
                    onReportEquipmentIssue = { _, _ -> },
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            composable(HomeRoutes.RETURN_RECEIPT_SUCCESS) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: "GKI-2026-0042"
                ReturnReceiptSuccessScreen(
                    requestCode = code,
                    onViewDetail = { navController.navigate("request_detail/$code") },
                    onNavigateHome = {
                        navController.navigate(HomeRoutes.DASHBOARD) {
                            popUpTo(HomeRoutes.DASHBOARD) { inclusive = true }
                        }
                    }
                )
            }

            // --- FLUXO F5: Repasse ---
            composable(HomeRoutes.TRANSFER_MODE) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: "GKI-2026-0042"
                TransferModeScreen(
                    requestCode = code,
                    onSelectOnline = { navController.navigate("transfer_code/$code") },
                    onSelectOffline = { navController.navigate(HomeRoutes.WIFI_DIRECT) },
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            composable(HomeRoutes.WIFI_DIRECT) {
                WifiDirectScreen(
                    onContinue = { navController.navigate("transfer_code/GKI-2026-0042") },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HomeRoutes.TRANSFER_CODE) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: "GKI-2026-0042"
                TransferCodeScreen(
                    requestCode = code,
                    onCancelTransfer = { navController.popBackStack() },
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            composable(HomeRoutes.VALIDATE_TRANSFER) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: "GKI-2026-0042"
                ValidateTransferScreen(
                    onConfirmTransfer = {
                        navController.navigate("request_detail/$code")
                    },
                    onCancelTransfer = { navController.popBackStack() },
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            // --- FLUXO F-Ajuda: Retransmissão ---
            composable(HomeRoutes.REQUEST_HELP) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: "GKI-2026-0042"
                RequestHelpScreen(
                    onGenerateHelpCode = { helperEmail ->
                        navController.navigate("help_request_code/$code")
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HomeRoutes.HELP_REQUEST_CODE) { backStackEntry ->
                val code = backStackEntry.arguments?.getString("code") ?: "GKI-2026-0042"
                HelpRequestCodeScreen(
                    requestCode = code,
                    onCancelHelp = { navController.popBackStack() },
                    onNavigateToScanQr = { navController.navigate(HomeRoutes.SCAN_CODE) }
                )
            }

            // --- FLUXO F8: Gestão de Locais ---
            composable(HomeRoutes.LOCATION_DETAIL) {
                LocationDetailScreen(
                    onDeleteLocation = { navController.popBackStack() },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HomeRoutes.CREATE_LOCATION) {
                CreateLocationScreen(
                    onSaveLocation = { navController.popBackStack() },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // --- Consulta de Inventário e Categorias (Disponível para Solicitante e Técnico) ---
            composable(HomeRoutes.EQUIPMENT_INVENTORY) {
                EquipmentInventoryScreen(
                    userRole = userSession.role,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCategories = { navController.navigate(HomeRoutes.CATEGORY_MANAGEMENT) },
                    onNavigateToCreateEquipment = { navController.navigate(HomeRoutes.EQUIPMENT_CREATE) },
                    onEquipmentClick = { equipment ->
                        equipment.id?.let { navController.navigate("inventory_equipment_detail/$it") }
                    }
                )
            }

            composable(HomeRoutes.INVENTORY_EQUIPMENT_DETAIL) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")?.toIntOrNull() ?: 0
                EquipmentDetailScreen(
                    equipmentId = id,
                    userRole = userSession.role,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = { eqId -> navController.navigate("equipment_edit/$eqId") }
                )
            }

            composable(HomeRoutes.CATEGORY_MANAGEMENT) {
                CategoryManagementScreen(
                    userRole = userSession.role,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(HomeRoutes.EQUIPMENT_CREATE) {
                if (userSession.role == UserRole.TECHNICIAN) {
                    EquipmentCreateScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                } else {
                    navController.popBackStack()
                }
            }

            composable(HomeRoutes.EQUIPMENT_EDIT) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")?.toIntOrNull() ?: 0
                if (userSession.role == UserRole.TECHNICIAN) {
                    EquipmentUpdateScreen(
                        equipmentId = id,
                        onNavigateBack = { navController.popBackStack() }
                    )
                } else {
                    navController.popBackStack()
                }
            }

            // Destinos exclusivos do Técnico.
            if (userSession.role == UserRole.TECHNICIAN) {
                composable(HomeRoutes.TECHNICIAN_REQUESTS) {
                    PlaceholderScreen(title = "Gestão de pedidos")
                }

                composable(HomeRoutes.TECHNICIAN_LOCATIONS) {
                    PlaceholderScreen(title = "Gestão de locais")
                }

                composable(HomeRoutes.TECHNICIAN_REPORTS) {
                    PlaceholderScreen(title = "Relatórios")
                }
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium
        )
    }
}

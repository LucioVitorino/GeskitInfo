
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
import ao.co.isptec.aplm.geskitinfo.presentation.home.dashboard.DashboardScreen

@Composable
fun HomeNavigation(
    userSession: UserSession,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val technicianRoutes = setOf(
        HomeRoutes.TECHNICIAN_EQUIPMENT,
        HomeRoutes.TECHNICIAN_REQUESTS,
        HomeRoutes.TECHNICIAN_LOCATIONS,
        HomeRoutes.TECHNICIAN_REPORTS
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
                PlaceholderScreen(title = "Lista de pedidos")
            }

            composable(HomeRoutes.LOCATIONS) {
                PlaceholderScreen(title = "Locais")
            }

            composable(HomeRoutes.ACCOUNT) {
                PlaceholderScreen(title = "Conta")
            }

            composable(HomeRoutes.SHARED_REQUESTS) {
                PlaceholderScreen(title = "Pedidos que ajudo")
            }

            composable(HomeRoutes.ALERTS) {
                PlaceholderScreen(title = "Alertas")
            }

            composable(HomeRoutes.PICKUP) {
                PlaceholderScreen(title = "Levantar pedido")
            }

            composable(HomeRoutes.PICKUP_BY_CODE) {
                PlaceholderScreen(title = "Levantar por código")
            }

            composable(HomeRoutes.PICKUP_BY_QR) {
                PlaceholderScreen(title = "Levantar por QR Code")
            }

            // Destinos exclusivos do Técnico.
            if (userSession.role == UserRole.TECHNICIAN) {

                composable(HomeRoutes.TECHNICIAN_EQUIPMENT) {
                    PlaceholderScreen(title = "Equipamentos")
                }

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

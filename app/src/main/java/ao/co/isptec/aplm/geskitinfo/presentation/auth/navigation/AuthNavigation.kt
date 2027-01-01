package ao.co.isptec.aplm.geskitinfo.presentation.auth.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ao.co.isptec.aplm.geskitinfo.domain.model.UserSession
import ao.co.isptec.aplm.geskitinfo.presentation.auth.splash.SplashScreen
import ao.co.isptec.aplm.geskitinfo.presentation.auth.login.LoginScreen
import ao.co.isptec.aplm.geskitinfo.presentation.auth.register.RegisterScreen
import ao.co.isptec.aplm.geskitinfo.presentation.home.navigation.HomeNavigation

object AuthRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
}

@Composable
fun AuthNavigation(
    navController: NavHostController = rememberNavController()
) {
    var userSession by remember {
        mutableStateOf<UserSession?>(null)
    }

    if (userSession != null) {
        HomeNavigation(
            userSession = userSession!!,
            onLogout = {
                userSession = null
            }
        )
    } else {
        NavHost(
            navController = navController,
            startDestination = AuthRoutes.SPLASH
        ) {
            composable(AuthRoutes.SPLASH) {
                SplashScreen(
                    onSplashFinished = {
                        navController.navigate(AuthRoutes.LOGIN) {
                            popUpTo(AuthRoutes.SPLASH) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(AuthRoutes.LOGIN) {
                LoginScreen(
                    onNavigateToRegister = {
                        navController.navigate(AuthRoutes.REGISTER)
                    },
                    onLoginSuccess = { session ->
                        userSession = session
                    }
                )
            }

            composable(AuthRoutes.REGISTER) {
                RegisterScreen(
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

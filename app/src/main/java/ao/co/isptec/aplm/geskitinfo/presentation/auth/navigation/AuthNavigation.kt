
package ao.co.isptec.aplm.geskitinfo.presentation.auth.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ao.co.isptec.aplm.geskitinfo.presentation.auth.login.LoginScreen
import ao.co.isptec.aplm.geskitinfo.presentation.auth.register.RegisterScreen
import ao.co.isptec.aplm.geskitinfo.presentation.auth.splash.SplashScreen

object AuthRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
}

@Composable
fun AuthNavigation(
    navController: NavHostController = rememberNavController()
) {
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

package com.example.ucp2.ui.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.ui.screen.DetailScreen
import com.example.ucp2.ui.screen.FormScreen
import com.example.ucp2.ui.screen.HomeScreen
import com.example.ucp2.ui.screen.LoginScreen
import com.example.ucp2.ui.screen.RegisterScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DETAIL = "detail/{id}"
    const val FORM_ADD = "form"
    const val FORM_EDIT = "form/{id}"

    fun detail(id: Int) = "detail/$id"
    fun formEdit(id: Int) = "form/$id"
}

@Composable
fun TernakNavHost(
    navController: NavHostController,
    tokenManager: TokenManager,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Sudah punya token -> langsung Home, kalau belum -> Login
    val startDestination = remember {
        if (tokenManager.isLoggedIn()) Routes.HOME else Routes.LOGIN
    }

    // Token ditolak server (kedaluwarsa / tidak valid) -> paksa kembali ke Login
    LaunchedEffect(Unit) {
        tokenManager.sessionExpired.collect {
            if (navController.currentDestination?.route != Routes.LOGIN) {
                Toast.makeText(context, "Sesi berakhir, silakan login kembali", Toast.LENGTH_SHORT).show()
                navController.navigate(Routes.LOGIN) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        }
    }

    val idArgument = listOf(navArgument("id") { type = NavType.IntType })

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onAdd = { navController.navigate(Routes.FORM_ADD) },
                onOpenDetail = { id -> navController.navigate(Routes.detail(id)) },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.DETAIL, arguments = idArgument) {
            DetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.formEdit(id)) },
                onDeleted = { navController.popBackStack() }
            )
        }

        composable(Routes.FORM_ADD) {
            FormScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(Routes.FORM_EDIT, arguments = idArgument) {
            FormScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
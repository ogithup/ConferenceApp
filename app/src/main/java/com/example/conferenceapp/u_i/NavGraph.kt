package com.example.conferenceapp.u_i

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.conferenceapp.viewmodel.AppViewModelFactory
import com.example.conferenceapp.viewmodel.RegisterViewModel
import com.example.conferenceapp.viewmodel.VerifyViewModel

object Routes {
    const val REGISTER = "register"
    const val VERIFY = "verify"
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    factory: AppViewModelFactory
) {
    val registerVm: RegisterViewModel = viewModel(factory = factory)
    val verifyVm: VerifyViewModel = viewModel(factory = factory)

    NavHost(navController = navController, startDestination = Routes.REGISTER) {
        composable(Routes.REGISTER) {
            RegisterScreen(
                vm = registerVm,
                onGoVerify = { navController.navigate(Routes.VERIFY) }
            )
        }
        composable(Routes.VERIFY) {
            VerifyScreen(
                vm = verifyVm,
                onGoRegister = { navController.popBackStack() }
            )
        }
    }
}

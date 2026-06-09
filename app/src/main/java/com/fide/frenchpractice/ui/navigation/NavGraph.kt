package com.fide.frenchpractice.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fide.frenchpractice.AppContainer
import com.fide.frenchpractice.ui.SessionViewModel
import com.fide.frenchpractice.ui.ViewModelFactory
import com.fide.frenchpractice.ui.screens.HomeScreen
import com.fide.frenchpractice.ui.screens.HomeViewModel
import com.fide.frenchpractice.ui.screens.ResultScreen
import com.fide.frenchpractice.ui.screens.SettingsScreen
import com.fide.frenchpractice.ui.screens.SettingsViewModel
import com.fide.frenchpractice.ui.screens.TaskScreen
import com.fide.frenchpractice.ui.screens.TaskViewModel

object Routes {
    const val HOME = "home"
    const val TASK = "task/{taskId}"
    const val RESULT = "result"
    const val SETTINGS = "settings"

    fun task(taskId: Int) = "task/$taskId"
}

@Composable
fun AppNavGraph(container: AppContainer) {
    val navController = rememberNavController()
    val factory = ViewModelFactory(container)

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            val vm: HomeViewModel = viewModel(factory = factory)
            HomeScreen(
                viewModel = vm,
                onOpenTask = { navController.navigate(Routes.task(it)) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(
            route = Routes.TASK,
            arguments = listOf(navArgument("taskId") { type = NavType.IntType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getInt("taskId") ?: return@composable
            val vm: TaskViewModel = viewModel(factory = factory)
            // SessionViewModel is scoped to the HOME entry so it survives the Task -> Result hop.
            val homeEntry = navController.getBackStackEntry(Routes.HOME)
            val session: SessionViewModel = viewModel(viewModelStoreOwner = homeEntry, factory = factory)

            TaskScreen(
                taskId = taskId,
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onEvaluated = { result, mustInclude ->
                    session.publish(result, vm.input.value, mustInclude)
                    navController.navigate(Routes.RESULT)
                }
            )
        }

        composable(Routes.RESULT) {
            val homeEntry = navController.getBackStackEntry(Routes.HOME)
            val session: SessionViewModel = viewModel(viewModelStoreOwner = homeEntry, factory = factory)
            ResultScreen(
                result = session.lastResult,
                mustInclude = session.lastMustInclude,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            val vm: SettingsViewModel = viewModel(factory = factory)
            SettingsScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }
    }
}

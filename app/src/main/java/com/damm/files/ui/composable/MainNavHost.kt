package com.damm.files.ui.composable

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.damm.files.ui.data.TopAppBarState
import org.koin.androidx.compose.koinViewModel
import java.net.URLEncoder

@Composable
fun MainNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    onShowSnackBar: (String) -> Unit,
    onConfigureTopAppBar: (TopAppBarState) -> Unit
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = "browser"
    ) {

        composable("browser") {
            FileBrowserScreen(
                viewModel = koinViewModel(),
                onNavigateToViewer = { filePath ->
                    val encodedPath = URLEncoder.encode(filePath, "UTF-8")
                    navController.navigate("viewer/$encodedPath")
                },
                onConfigureTopAppBar = onConfigureTopAppBar,
                onNavigateToEditor = { filePath ->
                    val encodedPath = URLEncoder.encode(filePath, "UTF-8")
                    navController.navigate("editor/$encodedPath")
                },
            )
        }

        composable(
            route = "viewer/{filePath}",
            arguments = listOf(navArgument("filePath") { type = NavType.StringType })
        ) { backStackEntry ->
            FileViewerScreen(
                viewModel = koinViewModel(),
                onNavigateBack = { navController.popBackStack() },
                onConfigureTopAppBar = onConfigureTopAppBar
            )
        }

        composable(
            route = "editor/{filePath}",
            arguments = listOf(navArgument("filePath") { type = NavType.StringType })
        ) { backStackEntry ->
            FileEditorScreen(
                viewModel = koinViewModel(),
                onNavigateBack = { navController.popBackStack() },
                onConfigureTopAppBar = onConfigureTopAppBar,
                onShowSnackBar = onShowSnackBar,
            )
        }
    }
}

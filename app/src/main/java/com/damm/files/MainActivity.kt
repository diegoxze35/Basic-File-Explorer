package com.damm.files

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.navigation.compose.rememberNavController
import com.damm.files.ui.composable.MainNavHost
import com.damm.files.ui.composable.PermissionRequestScreen
import com.damm.files.ui.composable.TopFilesAppBar
import com.damm.files.ui.data.PermissionManager
import com.damm.files.ui.data.TopAppBarState
import com.damm.files.ui.theme.AppTheme
import com.damm.files.ui.theme.FilesTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val selectedTheme = AppTheme.IPN
            FilesTheme(appTheme = selectedTheme) {
                val context = LocalContext.current
                val navController = rememberNavController()
                var permissionStatus by remember {
                    mutableStateOf(PermissionManager.hasStoragePermission())
                }
                var topAppBarState by remember {
                    mutableStateOf(TopAppBarState())
                }

                val snackBarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                LifecycleStartEffect(Lifecycle.State.STARTED) {
                    permissionStatus = PermissionManager.hasStoragePermission()
                    onStopOrDispose {}
                }

                Scaffold(
                    topBar = { TopFilesAppBar(topAppBarState = topAppBarState) },
                    snackbarHost = { SnackbarHost(snackBarHostState) },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    if (permissionStatus) {
                        MainNavHost(
                            modifier = Modifier.padding(innerPadding),
                            navController = navController,
                            onConfigureTopAppBar = { topAppBarState = it },
                            onShowSnackBar = { message ->
                                scope.launch {
                                    snackBarHostState.showSnackbar(message)
                                }
                            }
                        )
                    } else {
                        PermissionRequestScreen(
                            modifier = Modifier.padding(innerPadding),
                            onRequestPermission = {
                                PermissionManager.launchStoragePermissionSettings(context)
                            }
                        )
                    }
                }
            }
        }
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AlarmActiveOverlay
import com.example.ui.screens.MainHomeScreen
import com.example.ui.screens.PermissionScreen
import com.example.ui.screens.SetupAlarmScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AlarmViewModel
import com.example.viewmodel.AlarmViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup edge-to-edge transparent layout
        enableEdgeToEdge()

        // Core single-activity constructor injection
        val app = application as AlarmApplication
        val viewModel = ViewModelProvider(
            this, 
            AlarmViewModelFactory(app.repository)
        )[AlarmViewModel::class.java]

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val isPermissionGranted by viewModel.isPermissionGranted.collectAsState()
                val isRinging by viewModel.isRinging.collectAsState()

                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        
                        // Main Navigation System routing
                        NavHost(
                            navController = navController,
                            startDestination = "permission"
                        ) {
                            composable("permission") {
                                val isPermissionGrantedState by viewModel.isPermissionGranted.collectAsState()
                                androidx.compose.runtime.LaunchedEffect(isPermissionGrantedState) {
                                    if (isPermissionGrantedState) {
                                        navController.navigate("home") {
                                            popUpTo("permission") { inclusive = true }
                                        }
                                    }
                                }

                                PermissionScreen(viewModel = viewModel) {
                                    viewModel.setPermissionGranted(true)
                                }
                            }
                            
                            composable("home") {
                                MainHomeScreen(viewModel = viewModel) {
                                    navController.navigate("setup")
                                }
                            }
                            
                            composable("setup") {
                                SetupAlarmScreen(viewModel = viewModel) {
                                    navController.popBackStack()
                                }
                            }
                        }

                        // HIGH PRIORITY OVERLAY: Rings when user enters geofential radius anywhere
                        if (isRinging) {
                            AlarmActiveOverlay(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

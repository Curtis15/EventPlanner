package com.example.eventplanner

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.eventplanner.ui.screens.AddEditEventRoute
import com.example.eventplanner.ui.screens.EventListRoute
import com.example.eventplanner.ui.theme.EventPlannerTheme
import androidx.compose.runtime.remember

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = (application as EventPlannerApp).repository

        enableEdgeToEdge()
        setContent {
            EventPlannerTheme {
                val context = LocalContext.current

                val navController = rememberNavController()

                val backgroundLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { }

                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { result ->
                    val fineGranted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true
                    if (fineGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        backgroundLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    }
                }

                LaunchedEffect(Unit) {
                    val permissions = mutableListOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissions.add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    permissionLauncher.launch(permissions.toTypedArray())
                }

                NavHost(navController = navController, startDestination = "events") {
                    composable("events") {
                        EventListRoute(
                            repository = repository,
                            onAddEvent = { navController.navigate("edit") },
                            onEditEvent = { id: Long -> navController.navigate("edit?eventId=$id") },
                        )
                    }
                    composable(
                        route = "edit?eventId={eventId}",
                        arguments = listOf(navArgument("eventId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        })
                    ) { entry ->
                        val id = entry.arguments?.getLong("eventId")?.takeIf { it != -1L}
                        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                            AddEditEventRoute(
                                repository = repository,
                                eventId = id,
                                onDone = { navController.popBackStack() },
                                onCancel = { navController.popBackStack() },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
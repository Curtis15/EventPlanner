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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = (application as EventPlannerApp).repository

        enableEdgeToEdge()
        setContent {
            EventPlannerTheme {
                val context = LocalContext.current

                val navController = rememberNavController()

                val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
                LaunchedEffect(Unit) {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }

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
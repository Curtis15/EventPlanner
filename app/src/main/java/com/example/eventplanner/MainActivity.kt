package com.example.eventplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.eventplanner.data.EventDatabase
import com.example.eventplanner.ui.screens.AddEditEventRoute
import com.example.eventplanner.ui.screens.EventListRoute
import com.example.eventplanner.ui.screens.EventListScreen
import com.example.eventplanner.ui.theme.EventPlannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = (application as EventPlannerApp).repository

        enableEdgeToEdge()
        setContent {
            EventPlannerTheme {

                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "events") {
                    composable("events") {
                        EventListRoute(
                            repository = repository,
                            onAddEvent = { navController.navigate("edit") },
                            onEditEvent = { id: Long -> navController.navigate("edit?eventId=$id") },
                            modifier = Modifier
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

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    EventPlannerTheme {

    }
}
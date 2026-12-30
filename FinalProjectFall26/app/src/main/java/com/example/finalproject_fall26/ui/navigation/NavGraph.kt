package com.example.finalproject_fall26.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.finalproject_fall26.ui.screens.DetailScreen
import com.example.finalproject_fall26.ui.screens.HomeScreen
import com.example.finalproject_fall26.ui.screens.SavedPlacesScreen
import com.example.finalproject_fall26.data.model.SafePlace
import com.example.finalproject_fall26.viewmodel.SafePlaceViewModel
import com.example.finalproject_fall26.ui.screens.SafetyMapScreen


sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Detail : Screen("detail")
    object SavedPlaces: Screen ("saved_places")
    object SafetyMap: Screen ("safety_map")
    // TODO: Add additional screen destinations here as your project grows
}

@Composable
fun SetupNavGraph(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    var selectedPlace by remember {
        mutableStateOf <SafePlace?>(null)
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToDetail = {
                    place -> selectedPlace = place
                    navController.navigate(Screen.Detail.route)
                },
                    onNavigateToSavedPlaces = {
                        navController.navigate(Screen.SavedPlaces.route)

                },
                onNavigateToSafetyMap ={
                    navController.navigate(Screen.SafetyMap.route)
                }
            )
        }

        composable(Screen.Detail.route) {
            val detailViewModel: SafePlaceViewModel = viewModel()
            DetailScreen(
                place = selectedPlace,
                onSavedPlace = detailViewModel::saveSelectedPlace,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable (Screen.SavedPlaces.route){
            SavedPlacesScreen(viewModel = viewModel(),
            onBackClick= {navController.popBackStack()
            }
            )
        }
        composable(Screen.SafetyMap.route){
            SafetyMapScreen(
                viewModel =viewModel(),
                onBackClick = {navController.popBackStack()
                }
                )
        }
        // TODO: Register additional composable destinations here
    }

}

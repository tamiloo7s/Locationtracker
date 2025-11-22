package com.example.LocationTracker

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun SetupNavigation(mainActivity: MainActivity,navController: NavHostController){

    NavHost(
        navController = navController,
        startDestination = "splashscreen"
    ){
        composable("login"){
            LoginScreen(mainActivity,navController)
        }

        composable("signup"){
            SignupScreen(mainActivity,navController)
        }

        composable("home"){
            Home(mainActivity,navController)
        }

        composable("googlemap"){
            GoogleMap(mainActivity,navController)
        }

        composable("splashscreen"){
            splashscreen(mainActivity,navController)
        }
    }
}
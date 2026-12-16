package com.thomas.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.thomas.ui.home.HomeScreen
import com.thomas.ui.photo.NewPhotoScreen
import com.thomas.ui.photos.PhotoListScreen
import com.thomas.ui.weather.WeatherScreen
import kotlinx.serialization.Serializable

@Serializable
object Home

@Serializable
data class PhotoForm(val imagePath: String)

@Serializable
object PhotoList

@Serializable
data class PhotoDetail(val photoId: Long)

@Serializable
object Weather

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Home,
        modifier = modifier
    ) {
        composable<Home> {
            HomeScreen(
                onPhotoTaken = { path -> navController.navigate(PhotoForm(path)) },
                onPhotoList = { navController.navigate(PhotoList) },
                onReadRest = { navController.navigate(Weather) }
            )
        }
        composable<PhotoForm> { backStackEntry ->
            val route = backStackEntry.toRoute<PhotoForm>()
            NewPhotoScreen(
                imagePath = route.imagePath,
                onSaved = { navController.popBackStack() }
            )
        }
        composable<PhotoList> {
            PhotoListScreen(onPhotoClick = { id -> navController.navigate(PhotoDetail(id)) })
        }
        composable<PhotoDetail> { PlaceholderScreen("PhotoDetail") }
        composable<Weather> { WeatherScreen() }
    }
}

@Composable
private fun PlaceholderScreen(name: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(name)
    }
}

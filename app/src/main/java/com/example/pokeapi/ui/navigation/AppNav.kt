package com.example.pokeapi.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pokeapi.data.local.AppDatabase
import com.example.pokeapi.data.repository.PokemonRepository
import com.example.pokeapi.ui.screens.detail.PokemonDetailScreen
import com.example.pokeapi.ui.screens.pokedex.PokedexScreen
import com.example.pokeapi.ui.screens.pokedex.PokedexViewModel
import com.example.pokeapi.ui.screens.detail.PokemonDetailViewModel
import com.example.pokeapi.ui.screens.favorites.FavoritesScreen
import com.example.pokeapi.ui.screens.favorites.FavoritesViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

@Composable
fun AppNav() {
    val navController = rememberNavController()
    val context = LocalContext.current
    
    val repository = remember {
        val dao = AppDatabase.getDatabase(context).favoritePokemonDao()
        PokemonRepository(dao)
    }

    NavHost(
        navController = navController,
        startDestination = "pokedex",
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(400, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(400))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = tween(400, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(400)) + scaleOut(targetScale = 0.9f)
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = tween(400, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 0.9f)
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(400, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(400))
        }
    ) {
        composable("pokedex") {
            val viewModel: PokedexViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return PokedexViewModel(repository) as T
                    }
                }
            )
            PokedexScreen(
                onPokemonClick = { id ->
                    navController.navigate("detail/$id")
                },
                onFavoritesClick = {
                    navController.navigate("favorites")
                },
                viewModel = viewModel
            )
        }
        composable("favorites") {
            val favViewModel: FavoritesViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return FavoritesViewModel(repository) as T
                    }
                }
            )
            FavoritesScreen(
                onPokemonClick = { id ->
                    navController.navigate("detail/$id")
                },
                onBack = { navController.popBackStack() },
                viewModel = favViewModel
            )
        }
        composable(
            route = "detail/{pokemonId}",
            arguments = listOf(
                navArgument("pokemonId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val pokemonId = backStackEntry.arguments?.getInt("pokemonId") ?: 1
            val detailViewModel: PokemonDetailViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return PokemonDetailViewModel(repository) as T
                    }
                }
            )
            PokemonDetailScreen(
                pokemonId = pokemonId,
                onBack = { navController.popBackStack() },
                viewModel = detailViewModel
            )
        }
    }
}

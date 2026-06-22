package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.QuranDatabase
import com.example.data.QuranRepository
import com.example.screens.*
import com.example.ui.QuranViewModel
import com.example.ui.QuranViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge-to-Edge full immersion
        enableEdgeToEdge()

        // Setup Local Persistence SQLite Engine (Room Database)
        val database = QuranDatabase.getDatabase(this)
        val repository = QuranRepository(database.quranDao())
        val factory = QuranViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory)[QuranViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    QuranNavGraph(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun QuranNavGraph(viewModel: QuranViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash",
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Splash Screen
        composable("splash") {
            SplashScreen(onNavigateToHome = {
                navController.navigate("home") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }

        // 2. Home Dashboard
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToQuran = { navController.navigate("quran") },
                onNavigateToQuranRead = { surahId -> navController.navigate("quran_reading/$surahId") },
                onNavigateToAzkar = { navController.navigate("azkar") },
                onNavigateToDuas = { navController.navigate("duas") },
                onNavigateToTasbeeh = { navController.navigate("tasbeeh") }
            )
        }

        // 3. Quran Surahs List
        composable("quran") {
            QuranListScreen(
                viewModel = viewModel,
                onNavigateToRead = { surahId -> navController.navigate("quran_reading/$surahId") },
                onBack = { navController.popBackStack() }
            )
        }

        // 4. Quran Readings/Detail Screen
        composable(
            route = "quran_reading/{surahId}",
            arguments = listOf(navArgument("surahId") { type = NavType.IntType })
        ) { backStackEntry ->
            val surahId = backStackEntry.arguments?.getInt("surahId") ?: 1
            QuranReadingScreen(
                surahId = surahId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // 5. Azkar Categories Selector
        composable("azkar") {
            AzkarCategoriesScreen(
                onCategorySelected = { categoryName -> navController.navigate("azkar_detail/$categoryName") },
                onBack = { navController.popBackStack() }
            )
        }

        // 6. Azkar Cards Detail Screen
        composable(
            route = "azkar_detail/{category}",
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: ""
            AzkarDetailsScreen(
                category = category,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // 7. Duas List Screen
        composable("duas") {
            DuasScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // 8. Electronic Rosary (Tasbeeh) Screen
        composable("tasbeeh") {
            TasbeehScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

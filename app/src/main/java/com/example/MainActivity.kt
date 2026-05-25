package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.VietMoDatabase
import com.example.data.VietMoRepository
import com.example.ui.screens.*
import com.example.ui.theme.VietMoTheme
import com.example.viewmodel.VietMoViewModel
import com.example.viewmodel.VietMoViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Support modern Edge-to-Edge full bleeding displays
        enableEdgeToEdge()

        // Core Room components initialization
        val databaseScope = CoroutineScope(Dispatchers.IO)
        val database = VietMoDatabase.getDatabase(applicationContext, databaseScope)
        val repository = VietMoRepository(database.dao)
        
        // Instantiate modern VM with custom repository
        val viewModelFactory = VietMoViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[VietMoViewModel::class.java]

        setContent {
            VietMoTheme {
                val navController = rememberNavController()

                // Register responsive standard Toast messages on prompt alerts
                LaunchedEffect(Unit) {
                    viewModel.toastMessage.collectLatest { msg ->
                        Toast.makeText(applicationContext, msg, Toast.LENGTH_SHORT).show()
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "splash",
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Splash path
                    composable("splash") {
                        SplashScreen(navController = navController)
                    }

                    // Welcome slide flow path
                    composable("onboarding") {
                        WelcomeOnboardingScreen(navController = navController)
                    }

                    // Log portal route
                    composable("login") {
                        LoginSignupScreen(navController = navController)
                    }

                    // Onboarding user choices path
                    composable("genre_choice") {
                        GenrePreferenceScreen(navController = navController, viewModel = viewModel)
                    }

                    // Primary shell hosting the bottom nav
                    composable("main") {
                        MainShellScreen(viewModel = viewModel, rootNavController = navController)
                    }

                    // Book info bookshelf path
                    composable(
                        route = "story_detail/{storyId}",
                        arguments = listOf(navArgument("storyId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val storyId = backStackEntry.arguments?.getString("storyId") ?: ""
                        StoryDetailScreen(
                            storyId = storyId,
                            navController = navController,
                            viewModel = viewModel
                        )
                    }

                    // Cozy Reader path
                    composable(
                        route = "chapter_reader/{storyId}/{chapterId}",
                        arguments = listOf(
                            navArgument("storyId") { type = NavType.StringType },
                            navArgument("chapterId") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val storyId = backStackEntry.arguments?.getString("storyId") ?: ""
                        val chapterId = backStackEntry.arguments?.getString("chapterId") ?: ""
                        ChapterReaderScreen(
                            storyId = storyId,
                            chapterId = chapterId,
                            navController = navController,
                            viewModel = viewModel
                        )
                    }

                    // Creator: new book workspace setup route
                    composable("create_story") {
                        CreateStoryScreen(navController = navController, viewModel = viewModel)
                    }

                    // Creator bookshelf workspace manager
                    composable(
                        route = "story_workspace/{storyId}",
                        arguments = listOf(navArgument("storyId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val storyId = backStackEntry.arguments?.getString("storyId") ?: ""
                        StoryWorkspaceScreen(
                            storyId = storyId,
                            navController = navController,
                            viewModel = viewModel
                        )
                    }

                    // Creator editor route
                    composable(
                        route = "chapter_editor/{storyId}/{chapterId}/{chapterNumber}",
                        arguments = listOf(
                            navArgument("storyId") { type = NavType.StringType },
                            navArgument("chapterId") { type = NavType.StringType },
                            navArgument("chapterNumber") { type = NavType.IntType }
                        )
                    ) { backStackEntry ->
                        val storyId = backStackEntry.arguments?.getString("storyId") ?: ""
                        val chapterId = backStackEntry.arguments?.getString("chapterId") ?: ""
                        val chapterNo = backStackEntry.arguments?.getInt("chapterNumber") ?: 1
                        ChapterEditorScreen(
                            storyId = storyId,
                            chapterId = chapterId,
                            chapterNumber = chapterNo,
                            navController = navController,
                            viewModel = viewModel
                        )
                    }

                    // Custom Notifications route
                    composable("notifications") {
                        NotificationsCenterScreen(navController = navController, viewModel = viewModel)
                    }
                }
            }
        }
    }
}

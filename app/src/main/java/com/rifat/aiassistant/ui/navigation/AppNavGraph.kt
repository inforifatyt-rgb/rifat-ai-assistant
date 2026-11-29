package com.rifat.aiassistant.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rifat.aiassistant.ui.screens.AiToolsScreen
import com.rifat.aiassistant.ui.screens.ChatScreen
import com.rifat.aiassistant.ui.screens.HomeScreen
import com.rifat.aiassistant.ui.screens.MemoryScreen
import com.rifat.aiassistant.ui.screens.OnboardingScreen
import com.rifat.aiassistant.ui.screens.SettingsScreen
import com.rifat.aiassistant.ui.screens.SplashScreen
import com.rifat.aiassistant.ui.screens.ToolsScreen
import com.rifat.aiassistant.ui.screens.VoiceScreen
import com.rifat.aiassistant.ui.screens.social.ConnectAccountScreen
import com.rifat.aiassistant.ui.screens.social.CreatePostScreen
import com.rifat.aiassistant.ui.screens.social.SocialScreen

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val CHAT = "chat"
    const val SETTINGS = "settings"
    const val VOICE = "voice"
    const val MEMORY = "memory"
    const val TOOLS = "tools"
    const val AI_TOOLS = "ai_tools"
    // Social v1
    const val SOCIAL = "social"
    const val CREATE_POST = "create_post"
    const val CONNECT_ACCOUNT = "connect_account/{platform}"
    fun connectAccountRoute(platform: String) = "connect_account/$platform"
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(onDone = {
                navController.navigate(Routes.ONBOARDING) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(onDone = {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.ONBOARDING) { inclusive = true }
                }
            })
        }
        composable(Routes.HOME) {
            HomeScreen(
                onChat = { navController.navigate(Routes.CHAT) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onVoice = { navController.navigate(Routes.VOICE) },
                onMemory = { navController.navigate(Routes.MEMORY) },
                onTools = { navController.navigate(Routes.TOOLS) },
                onAiTools = { navController.navigate(Routes.AI_TOOLS) },
                onSocial = { navController.navigate(Routes.SOCIAL) }
            )
        }
        composable(Routes.SOCIAL) {
            SocialScreen(
                onCreatePost = { navController.navigate(Routes.CREATE_POST) },
                onConnect = { platform ->
                    navController.navigate(Routes.connectAccountRoute(platform))
                }
            )
        }
        composable(Routes.CREATE_POST) {
            CreatePostScreen(onDone = { navController.popBackStack() })
        }
        composable(
            route = Routes.CONNECT_ACCOUNT,
            arguments = listOf(navArgument("platform") { type = NavType.StringType })
        ) { backStackEntry ->
            val platform = backStackEntry.arguments?.getString("platform") ?: "Facebook"
            ConnectAccountScreen(
                platform = platform,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.CHAT) {
            ChatScreen()
        }
        composable(Routes.SETTINGS) {
            SettingsScreen()
        }
        composable(Routes.VOICE) {
            VoiceScreen()
        }
        composable(Routes.MEMORY) {
            MemoryScreen()
        }
        composable(Routes.TOOLS) {
            ToolsScreen()
        }
        composable(Routes.AI_TOOLS) {
            AiToolsScreen()
        }
    }
}

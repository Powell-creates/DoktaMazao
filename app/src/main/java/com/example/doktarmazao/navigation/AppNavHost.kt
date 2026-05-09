package com.example.doktamazao.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.doktamazao.ui.auth.AuthViewModel
import com.example.doktamazao.ui.auth.LoginScreen
import com.example.doktamazao.ui.auth.RegisterScreen
import com.example.doktamazao.ui.screens.camera.CameraScreen
import com.example.doktamazao.ui.screens.camera.DiagnosisScreen
import com.example.doktamazao.ui.screens.chat.ChatScreen
import com.example.doktamazao.ui.screens.community.CommunityFeedScreen
import com.example.doktamazao.ui.screens.community.CreatePostScreen
import com.example.doktamazao.ui.screens.crops.CropDetailScreen
import com.example.doktamazao.ui.screens.crops.CropListScreen
import com.example.doktamazao.ui.screens.crops.cropList
import com.example.doktamazao.ui.screens.dashboard.DashboardScreen
import com.example.doktamazao.ui.screens.maps.MapsScreen
import com.example.doktamazao.ui.screens.notes.NotesScreen
import com.example.doktamazao.ui.screens.onboarding.LanguageSelectionScreen
import com.example.doktamazao.ui.screens.payment.MpesaPaymentScreen
import com.example.doktamazao.ui.screens.profile.ProfileScreen
import com.example.doktamazao.ui.viewmodel.DiagnosisViewModel
import com.example.doktamazao.ui.screens.settings.SettingsScreen
import com.example.doktamazao.ui.screens.splash.SplashScreen
import com.example.doktamazao.ui.screens.weather.WeatherScreen
import com.example.doktamazao.ui.viewmodel.MpesaViewModel

object Routes {
    const val SPLASH = "splash"
    const val LANGUAGE = "language"
    const val LANGUAGE_CHANGE = "languageChange"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val CAMERA = "camera"
    const val DIAGNOSIS = "diagnosis"
    const val CHAT = "chat"
    const val CROP_LIST = "cropList"
    const val CROP_DETAIL = "cropDetail/{cropId}"
    const val MAPS = "maps"
    const val PAYMENT = "payment"
    const val SETTINGS = "settings"
    const val DONATION = "gift"
    const val NOTES = "notes"
    const val WEATHER = "weather"
    const val COMMUNITY_FEED = "communityFeed"
    const val CREATE_POST = "createPost"
    const val PROFILE = "profile"
}

@Composable
fun AppNavHost(navController: NavHostController, authViewModel: AuthViewModel) {
    val user by authViewModel.user.collectAsState()
    val diagnosisViewModel = remember { DiagnosisViewModel() }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(onTimeout = {
                navController.navigate(Routes.LANGUAGE) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes.LANGUAGE) {
            LanguageSelectionScreen(navToNext = { navController.navigate(Routes.LOGIN) })
        }

        composable(Routes.LANGUAGE_CHANGE) {
            LanguageSelectionScreen(
                forceShow = true,
                navToNext = { navController.popBackStack() }
            )
        }

        composable(Routes.LOGIN) {
            if (user != null) navController.navigate(Routes.DASHBOARD) {
                popUpTo(0) { inclusive = true }
            }
            else LoginScreen(
                authViewModel = authViewModel,
                onRegisterClick = { navController.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.REGISTER) {
            if (user != null) navController.navigate(Routes.DASHBOARD) {
                popUpTo(0) { inclusive = true }
            }
            else RegisterScreen(
                authViewModel = authViewModel,
                onLoginClick = { navController.popBackStack() }
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onCreatePost = { navController.navigate(Routes.CREATE_POST) }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                onCheckPlant = { navController.navigate(Routes.PAYMENT) },
                onBestCrops = { navController.navigate(Routes.CROP_LIST) },
                onTalkAI = { navController.navigate(Routes.CHAT) },
                onWeather = { navController.navigate(Routes.WEATHER) },
                onMaps = { navController.navigate(Routes.MAPS) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onNotes = { navController.navigate(Routes.NOTES) },
                onCommunity = { navController.navigate(Routes.COMMUNITY_FEED) }
            )
        }

        composable(Routes.PAYMENT) {
            val mpesaViewModel = remember { MpesaViewModel() }
            MpesaPaymentScreen(
                mpesaViewModel = mpesaViewModel,
                amount = "100",
                onPaymentSuccess = {
                    navController.navigate(Routes.CAMERA) {
                        popUpTo(Routes.DASHBOARD)
                    }
                }
            )
        }

        composable(Routes.CAMERA) {
            CameraScreen(onImageCaptured = { uri ->
                diagnosisViewModel.reset()
                diagnosisViewModel.diagnose(uri.toString())
                navController.navigate(Routes.DIAGNOSIS)
            })
        }
        composable(Routes.DIAGNOSIS) {
            DiagnosisScreen(
                diagnosisViewModel = diagnosisViewModel,
                onTalkToAI = { navController.navigate(Routes.CHAT) }
            )
        }

        composable(Routes.CHAT) {
            ChatScreen(apiKey = "AIzaSyDlKEybcyP9z7tJu4QS6VsDOS56O0tR0Zw")
        }

        composable(Routes.CROP_LIST) {
            CropListScreen(onCropClick = { crop ->
                navController.navigate("cropDetail/${crop.id}")
            })
        }
        composable(Routes.COMMUNITY_FEED) {
            CommunityFeedScreen(onCreatePost = { navController.navigate(Routes.CREATE_POST) })
        }
        composable(Routes.CREATE_POST) {
            CreatePostScreen(
                onBack = { navController.popBackStack() },
                onPostCreated = {
                    navController.navigate(Routes.COMMUNITY_FEED) {
                        popUpTo(Routes.COMMUNITY_FEED) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Routes.CROP_DETAIL,
            arguments = listOf(navArgument("cropId") { type = NavType.StringType })
        ) { backStackEntry ->
            val cropId = backStackEntry.arguments?.getString("cropId")
            val crop = cropList.find { it.id == cropId }
            if (crop != null) {
                CropDetailScreen(crop = crop)
            }
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                authViewModel = authViewModel,
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onGift = { navController.navigate(Routes.DONATION) },
                onChangeLanguage = { navController.navigate(Routes.LANGUAGE_CHANGE) },
                onProfile = { navController.navigate(Routes.PROFILE) }
            )
        }

        composable(Routes.DONATION) {
            val mpesaViewModel = remember { MpesaViewModel() }
            MpesaPaymentScreen(
                mpesaViewModel = mpesaViewModel,
                amount = "10",
                onPaymentSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.WEATHER) {
            WeatherScreen()
        }
        composable(Routes.MAPS) {
            MapsScreen()
        }

        composable(Routes.NOTES) {
            NotesScreen(onBack = { navController.popBackStack() })
        }
    }
}
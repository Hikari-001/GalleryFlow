package com.galleryflow

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.galleryflow.data.model.Exhibition
import com.galleryflow.navigation.AppRoute
import com.galleryflow.ui.components.GalleryBottomNavBar
import com.galleryflow.ui.exhibition.CreateExhibitionScreen
import com.galleryflow.ui.exhibition.CreateExhibitionViewModel
import com.galleryflow.ui.flow.FlowScreen
import com.galleryflow.ui.flow.FlowViewModel
import com.galleryflow.ui.gallery3d.Gallery3DScreen
import com.galleryflow.ui.library.LibraryScreen
import com.galleryflow.ui.onboarding.OnboardingScreen
import com.galleryflow.ui.settings.SettingsManager
import com.galleryflow.ui.settings.SettingsScreen
import com.galleryflow.ui.theme.DeepSeaBlue
import com.galleryflow.ui.theme.GalleryFlowTheme

// ═══════════════════════════════════════════
// Shared transition specs — consistent, elegant
// ═══════════════════════════════════════════

// Push to fullscreen: card expands upward
private val pushEnter = fadeIn(tween(400, easing = FastOutSlowInEasing)) +
    slideInVertically(tween(400, easing = FastOutSlowInEasing)) { it / 6 } +
    scaleIn(tween(400, easing = FastOutSlowInEasing), initialScale = 0.96f)
private val pushExit = fadeOut(tween(300, easing = FastOutSlowInEasing)) +
    slideOutVertically(tween(300, easing = FastOutSlowInEasing)) { -it / 6 } +
    scaleOut(tween(300, easing = FastOutSlowInEasing), targetScale = 0.96f)

// Pop back: reverse of push
private val popEnter = fadeIn(tween(350, easing = FastOutSlowInEasing)) +
    slideInVertically(tween(350, easing = FastOutSlowInEasing)) { -it / 6 } +
    scaleIn(tween(350, easing = FastOutSlowInEasing), initialScale = 0.96f)
private val popExit = fadeOut(tween(300, easing = FastOutSlowInEasing)) +
    slideOutVertically(tween(300, easing = FastOutSlowInEasing)) { it / 6 } +
    scaleOut(tween(300, easing = FastOutSlowInEasing), targetScale = 0.96f)

// Gallery3D: cinematic expand from card
private val galleryEnter = fadeIn(tween(500, easing = FastOutSlowInEasing)) +
    scaleIn(tween(500, easing = FastOutSlowInEasing), initialScale = 0.92f)
private val galleryExit = fadeOut(tween(350, easing = FastOutSlowInEasing)) +
    scaleOut(tween(350, easing = FastOutSlowInEasing), targetScale = 0.92f)

@Composable
fun GalleryFlowApp() {
    GalleryFlowTheme {
        val ctx = androidx.compose.ui.platform.LocalContext.current
        val settings = remember { SettingsManager.get(ctx) }
        var showOnboarding by remember { mutableStateOf(!settings.hasSeenOnboarding) }

        AnimatedContent(
            targetState = showOnboarding,
            transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(300)) },
            label = "onboarding"
        ) { showing ->
            if (showing) {
                OnboardingScreen(onDone = { showOnboarding = false })
            } else {
                MainApp()
            }
        }
    }
}

@Composable
private fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppRoute.Flow.route
    val isFullScreen = currentRoute.startsWith("gallery3d") || currentRoute.startsWith("create_exhibition") || currentRoute == "settings"
    val flowViewModel: FlowViewModel = viewModel()

    Scaffold(
        modifier = Modifier.fillMaxSize().background(DeepSeaBlue),
        containerColor = Color.Transparent,
        bottomBar = {
            AnimatedVisibility(
                visible = !isFullScreen,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(200)),
                label = "nav"
            ) {
                GalleryBottomNavBar(
                    currentRoute = currentRoute,
                    onFlowClick = {
                        navController.navigate(AppRoute.Flow.route) {
                            launchSingleTop = true
                        }
                    },
                    onLibraryClick = {
                        navController.navigate(AppRoute.Library.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(navController = navController, startDestination = AppRoute.Flow.route) {

                // ── Flow tab ──
                composable(
                    route = AppRoute.Flow.route
                ) {
                    FlowScreen(
                        onExhibitionClick = { exhibition ->
                            navController.navigate(AppRoute.Gallery3D.createRoute(exhibition.id))
                        },
                        onSettingsClick = { navController.navigate(AppRoute.Settings.route) },
                        viewModel = flowViewModel
                    )
                }

                // ── Library tab ──
                composable(
                    route = AppRoute.Library.route
                ) {
                    LibraryScreen(
                        onCreateExhibition = { photos ->
                            val ids = photos.joinToString(",") { it.id.toString() }
                            navController.navigate(AppRoute.CreateExhibition.createRoute(ids))
                        }
                    )
                }

                // ── Create Exhibition (push up) ──
                composable(
                    route = AppRoute.CreateExhibition.route,
                    arguments = listOf(navArgument("photoIds") { type = NavType.StringType }),
                    enterTransition = { pushEnter },
                    exitTransition = { popExit }
                ) { entry ->
                    val photoIdsStr = entry.arguments?.getString("photoIds") ?: ""
                    val photoIds = photoIdsStr.split(",").mapNotNull { it.toLongOrNull() }
                    val createVM: CreateExhibitionViewModel = viewModel()
                    LaunchedEffect(photoIds) { createVM.loadPhotosByIds(photoIds) }
                    CreateExhibitionScreen(
                        selectedPhotos = createVM.uiState.collectAsState().value.selectedPhotos,
                        onBack = { navController.popBackStack() },
                        onCreated = {
                            navController.navigate(AppRoute.Flow.route) {
                                popUpTo(AppRoute.Flow.route) { inclusive = true }
                            }
                        },
                        viewModel = createVM
                    )
                }

                // ── Gallery 3D (cinematic expand) ──
                composable(
                    route = AppRoute.Gallery3D.route,
                    arguments = listOf(navArgument("exhibitionId") { type = NavType.StringType }),
                    enterTransition = { galleryEnter },
                    exitTransition = { galleryExit }
                ) { entry ->
                    val exhibitionId = entry.arguments?.getString("exhibitionId") ?: return@composable
                    val exhibitions = flowViewModel.uiState.collectAsState().value.exhibitions
                    val exhibition = exhibitions.find { it.id == exhibitionId }
                    Gallery3DScreen(exhibitionId = exhibitionId, preloaded = exhibition, onBack = {
                        navController.popBackStack()
                    })
                }

                // ── Settings (push up) ──
                composable(
                    route = AppRoute.Settings.route,
                    enterTransition = { pushEnter },
                    exitTransition = { popExit }
                ) {
                    SettingsScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}

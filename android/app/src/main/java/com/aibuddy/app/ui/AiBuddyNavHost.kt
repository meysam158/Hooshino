package com.aibuddy.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aibuddy.app.data.curriculum.CurriculumRepository
import com.aibuddy.app.ui.screens.AiLabScreen
import com.aibuddy.app.ui.screens.HomeScreen
import com.aibuddy.app.ui.screens.LearnScreen
import com.aibuddy.app.ui.screens.LeagueScreen
import com.aibuddy.app.ui.screens.LessonPlayerScreen
import com.aibuddy.app.ui.screens.OnboardingScreen
import com.aibuddy.app.ui.screens.ProfileScreen
import com.aibuddy.app.ui.theme.DeepForestGreen
import com.aibuddy.app.ui.theme.LightGreenSoft
import com.aibuddy.app.ui.theme.PrimaryGreen
import com.aibuddy.app.ui.theme.PureWhite
import com.aibuddy.app.ui.theme.TextSecondary
import com.aibuddy.app.ui.theme.WarmCream

private sealed class BottomTab(val route: String, val labelFa: String, val icon: ImageVector) {
    data object Home : BottomTab("home", "خانه", Icons.Rounded.Home)
    data object Learn : BottomTab("learn", "یادگیری", Icons.Rounded.Map)
    data object League : BottomTab("league", "لیگ", Icons.Rounded.EmojiEvents)
    data object AiLab : BottomTab("ai_lab", "آزمایشگاه", Icons.Rounded.AutoAwesome)
    data object Profile : BottomTab("profile", "پروفایل", Icons.Rounded.Person)
}

@Composable
fun AiBuddyNavHost(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PrimaryGreen)
        }
        return
    }

    if (!state.profile.onboardingCompleted) {
        OnboardingScreen(
            onFinish = { name, knowledge, goal, duration ->
                viewModel.completeOnboarding(name, knowledge, goal, duration)
            }
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val tabs = listOf(BottomTab.Home, BottomTab.Learn, BottomTab.League, BottomTab.AiLab, BottomTab.Profile)
    val showBottomBar = currentRoute in tabs.map { it.route }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = WarmCream,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = PureWhite) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.labelFa) },
                            label = {
                                Text(
                                    text = tab.labelFa,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryGreen,
                                selectedTextColor = DeepForestGreen,
                                indicatorColor = LightGreenSoft,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomTab.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomTab.Home.route) {
                HomeScreen(
                    state = state,
                    onStartLesson = { lesson ->
                        navController.navigate("lesson/${lesson.id}")
                    },
                    onOpenLearnTab = { navigateToTab(BottomTab.Learn.route) },
                    onOpenAiLabTab = { navigateToTab(BottomTab.AiLab.route) },
                    onClaimMission = { viewModel.claimMission(it) },
                    onClaimChest = { viewModel.claimChest(it) },
                    onRefillHearts = { viewModel.refillHeartsWithCoins() }
                )
            }
            composable(BottomTab.Learn.route) {
                LearnScreen(
                    state = state,
                    onSelectWorld = { viewModel.selectWorld(it) },
                    onUnlockWorldWithCoins = { viewModel.unlockWorldWithCoins(it) },
                    onStartLesson = { lesson ->
                        navController.navigate("lesson/${lesson.id}")
                    },
                    onClaimChest = { viewModel.claimChest(it) }
                )
            }
            composable(BottomTab.League.route) {
                LeagueScreen(state = state)
            }
            composable(BottomTab.AiLab.route) {
                AiLabScreen(
                    state = state,
                    onSelectMode = { viewModel.setAiLabMode(it) },
                    onSendPrompt = { viewModel.sendAiLabPrompt(it) }
                )
            }
            composable(BottomTab.Profile.route) {
                ProfileScreen(
                    state = state,
                    onUpdateIdentity = { name, avatar -> viewModel.updateProfileIdentity(name, avatar) },
                    onUpdateGoal = { xp, mins -> viewModel.updateDailyXpGoal(xp, mins) },
                    onUpdateNotifications = { d, s, m, l ->
                        viewModel.updateNotificationPrefs(d, s, m, l)
                    },
                    onResetProgress = { viewModel.resetProgressForFreshStart() }
                )
            }
            composable(
                route = "lesson/{lessonId}",
                arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
            ) { entry ->
                val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                val lesson = CurriculumRepository.getLessonById(lessonId)
                if (lesson != null) {
                    LessonPlayerScreen(
                        lesson = lesson,
                        initialHearts = state.profile.hearts,
                        onLoseHeart = { viewModel.loseHeartInLesson() },
                        onFinishLesson = { score, heartsLeft ->
                            viewModel.finishLesson(lesson, score, heartsLeft)
                        },
                        onClose = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

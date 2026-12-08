package com.yadha.dharmasya.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yadha.dharmasya.domain.model.ScriptureWork
import com.yadha.dharmasya.ui.ask.AskScreen
import com.yadha.dharmasya.ui.ask.AskViewModel
import com.yadha.dharmasya.ui.components.DharmasyaTopAppBar
import com.yadha.dharmasya.ui.explore.ExploreScreen
import com.yadha.dharmasya.ui.explore.ExploreViewModel
import com.yadha.dharmasya.ui.home.HomeScreen
import com.yadha.dharmasya.ui.home.HomeViewModel
import com.yadha.dharmasya.ui.saved.SavedScreen
import com.yadha.dharmasya.ui.saved.SavedViewModel
import com.yadha.dharmasya.ui.settings.SettingsScreen
import com.yadha.dharmasya.ui.settings.SettingsViewModel
import com.yadha.dharmasya.ui.theme.CharcoalBackground
import com.yadha.dharmasya.ui.theme.CharcoalSurface
import com.yadha.dharmasya.ui.theme.MutedIvoryText
import com.yadha.dharmasya.ui.theme.MutedSaffron
import com.yadha.dharmasya.ui.theme.WarmIvoryText

@Composable
fun MainAppContainer(
    homeViewModel: HomeViewModel,
    askViewModel: AskViewModel,
    exploreViewModel: ExploreViewModel,
    savedViewModel: SavedViewModel,
    settingsViewModel: SettingsViewModel,
    navController: NavHostController = rememberNavController()
) {
    val items = listOf(
        Screen.Home,
        Screen.Ask,
        Screen.Explore,
        Screen.Saved,
        Screen.Settings
    )

    Scaffold(
        topBar = { DharmasyaTopAppBar() },
        bottomBar = {
            NavigationBar(
                containerColor = CharcoalSurface
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MutedSaffron,
                            selectedTextColor = WarmIvoryText,
                            unselectedIconColor = MutedIvoryText,
                            unselectedTextColor = MutedIvoryText,
                            indicatorColor = CharcoalBackground
                        ),
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onNavigateToAsk = { prompt ->
                        if (!prompt.isNullOrBlank()) {
                            askViewModel.sendMessage(prompt)
                        }
                        navController.navigate(Screen.Ask.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToExplore = {
                        navController.navigate(Screen.Explore.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Screen.Ask.route) {
                AskScreen(
                    viewModel = askViewModel,
                    onNavigateToExploreVerse = { workId, chapter, verse ->
                        val matchedWork = ScriptureWork.entries.firstOrNull { it.id == workId.lowercase() }
                            ?: ScriptureWork.BHAGAVAD_GITA
                        exploreViewModel.selectWork(matchedWork)
                        exploreViewModel.selectChapter(chapter)
                        navController.navigate(Screen.Explore.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Screen.Explore.route) {
                ExploreScreen(
                    viewModel = exploreViewModel
                )
            }
            composable(Screen.Saved.route) {
                SavedScreen(
                    viewModel = savedViewModel
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    viewModel = settingsViewModel
                )
            }
        }
    }
}

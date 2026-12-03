package com.pocketos.app.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pocketos.app.core.designsystem.PocketMotion
import com.pocketos.app.feature.about.AboutScreen
import com.pocketos.app.feature.dashboard.DashboardScreen
import com.pocketos.app.feature.feedback.BugReportScreen
import com.pocketos.app.feature.feedback.FeatureRequestScreen
import com.pocketos.app.feature.notes.NoteEditorScreen
import com.pocketos.app.feature.notes.NotesScreen
import com.pocketos.app.feature.reminders.RemindersScreen
import com.pocketos.app.feature.saved.SavedItemsScreen
import com.pocketos.app.feature.search.GlobalSearchScreen
import com.pocketos.app.feature.settings.SettingsScreen
import com.pocketos.app.feature.tasks.TasksScreen

@Composable
fun PocketNavHost(
    pendingDeepLinkRoute: String?,
    onDeepLinkHandled: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val topLevelRoutes = TopLevelDestination.entries.map { it.route }.toSet()
    val showBottomBar = currentDestination?.route in topLevelRoutes

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(pendingDeepLinkRoute) {
        if (pendingDeepLinkRoute != null) {
            navigateTopLevel(pendingDeepLinkRoute)
            onDeepLinkHandled()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = PocketMotion.bottomBarEnter,
                exit = PocketMotion.bottomBarExit
            ) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { destination ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == destination.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopLevel(destination.route) },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label
                                )
                            },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())) {
            NavHost(
                navController = navController,
                startDestination = PocketRoutes.DASHBOARD,
                enterTransition = {
                    PocketMotion.navEnterTransition(
                        initialRoute = initialState.destination.route,
                        targetRoute = targetState.destination.route,
                        topLevelRoutes = topLevelRoutes
                    )
                },
                exitTransition = {
                    PocketMotion.navExitTransition(
                        initialRoute = initialState.destination.route,
                        targetRoute = targetState.destination.route,
                        topLevelRoutes = topLevelRoutes
                    )
                },
                popEnterTransition = {
                    PocketMotion.navPopEnterTransition(
                        initialRoute = initialState.destination.route,
                        targetRoute = targetState.destination.route,
                        topLevelRoutes = topLevelRoutes
                    )
                },
                popExitTransition = {
                    PocketMotion.navPopExitTransition(
                        initialRoute = initialState.destination.route,
                        targetRoute = targetState.destination.route,
                        topLevelRoutes = topLevelRoutes
                    )
                }
            ) {
                composable(PocketRoutes.DASHBOARD) {
                    DashboardScreen(
                        onNavigateToNotes = { navigateTopLevel(PocketRoutes.NOTES) },
                        onNavigateToTasks = { navigateTopLevel(PocketRoutes.TASKS) },
                        onNavigateToSaved = { navigateTopLevel(PocketRoutes.SAVED) },
                        onNavigateToReminders = { navigateTopLevel(PocketRoutes.REMINDERS) },
                        onNavigateToSearch = { navController.navigate(PocketRoutes.SEARCH) },
                        onNavigateToSettings = { navController.navigate(PocketRoutes.SETTINGS) },
                        onNavigateToAbout = { navController.navigate(PocketRoutes.ABOUT) },
                        onCreateNote = {
                            navController.navigate(PocketRoutes.noteEditorRoute("new"))
                        },
                        onOpenNote = { noteId ->
                            navController.navigate(PocketRoutes.noteEditorRoute(noteId))
                        }
                    )
                }

                composable(PocketRoutes.NOTES) {
                    NotesScreen(
                        onOpenNote = { noteId ->
                            navController.navigate(PocketRoutes.noteEditorRoute(noteId))
                        },
                        onCreateNote = {
                            navController.navigate(PocketRoutes.noteEditorRoute("new"))
                        }
                    )
                }

                composable(
                    route = PocketRoutes.NOTE_EDITOR,
                    arguments = listOf(navArgument("noteId") { type = NavType.StringType })
                ) {
                    NoteEditorScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(PocketRoutes.TASKS) {
                    TasksScreen()
                }

                composable(PocketRoutes.SAVED) {
                    SavedItemsScreen()
                }

                composable(PocketRoutes.REMINDERS) {
                    RemindersScreen()
                }

                composable(PocketRoutes.SEARCH) {
                    GlobalSearchScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onOpenNote = { noteId ->
                            navController.navigate(PocketRoutes.noteEditorRoute(noteId))
                        },
                        onNavigateToTasks = { navigateTopLevel(PocketRoutes.TASKS) },
                        onNavigateToSaved = { navigateTopLevel(PocketRoutes.SAVED) },
                        onNavigateToReminders = { navigateTopLevel(PocketRoutes.REMINDERS) }
                    )
                }

                composable(PocketRoutes.SETTINGS) {
                    SettingsScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToAbout = { navController.navigate(PocketRoutes.ABOUT) }
                    )
                }

                composable(PocketRoutes.ABOUT) {
                    AboutScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onReportBug = { navController.navigate(PocketRoutes.BUG_REPORT) },
                        onRequestFeature = { navController.navigate(PocketRoutes.FEATURE_REQUEST) }
                    )
                }

                composable(PocketRoutes.BUG_REPORT) {
                    BugReportScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(PocketRoutes.FEATURE_REQUEST) {
                    FeatureRequestScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

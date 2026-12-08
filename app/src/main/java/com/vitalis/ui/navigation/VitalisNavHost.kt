package com.vitalis.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vitalis.di.AppContainer
import com.vitalis.ui.AppViewModelFactory
import com.vitalis.ui.DocumentViewModel
import com.vitalis.ui.HomeViewModel
import com.vitalis.ui.LibraryViewModel
import com.vitalis.ui.ToolsViewModel
import com.vitalis.ui.screens.DocumentScreen
import com.vitalis.ui.screens.FavoritesScreen
import com.vitalis.ui.screens.HomeScreen
import com.vitalis.ui.screens.LibraryScreen
import com.vitalis.ui.screens.SettingsScreen
import com.vitalis.ui.screens.ToolScreen
import com.vitalis.ui.screens.ToolsScreen

object Routes {
    const val HOME = "home"
    const val TOOLS = "tools"
    const val LIBRARY = "library"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val DOCUMENT = "document/{documentId}?query={query}"
    const val TOOL = "tool/{toolId}"

    fun document(id: String, query: String = ""): String =
        "document/$id?query=${Uri.encode(query)}"

    fun tool(id: String): String = "tool/$id"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val TABS = listOf(
    Tab(Routes.HOME, "Recherche", Icons.Filled.Search),
    Tab(Routes.TOOLS, "Outils", Icons.Filled.Calculate),
    Tab(Routes.LIBRARY, "Bibliothèque", Icons.Filled.Folder),
    Tab(Routes.FAVORITES, "Favoris", Icons.Filled.Star),
)

@Composable
fun VitalisNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val factory = remember(container) { AppViewModelFactory(container) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = currentRoute in TABS.map { it.route }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (isTopLevel) {
                NavigationBar {
                    TABS.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.HOME) {
                val viewModel: HomeViewModel = viewModel(factory = factory)
                HomeScreen(
                    viewModel = viewModel,
                    onOpenDocument = { id, query -> navController.navigate(Routes.document(id, query)) },
                    onOpenTool = { navController.navigate(Routes.tool(it)) },
                    onOpenLibrary = { navController.navigate(Routes.LIBRARY) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                )
            }

            composable(Routes.TOOLS) {
                ToolsScreen(
                    registry = container.tools,
                    onOpenTool = { navController.navigate(Routes.tool(it)) },
                )
            }

            composable(Routes.LIBRARY) {
                val viewModel: LibraryViewModel = viewModel(factory = factory)
                LibraryScreen(
                    viewModel = viewModel,
                    onOpenDocument = { navController.navigate(Routes.document(it)) },
                )
            }

            composable(Routes.FAVORITES) {
                val viewModel: LibraryViewModel = viewModel(factory = factory)
                FavoritesScreen(
                    viewModel = viewModel,
                    onOpenDocument = { navController.navigate(Routes.document(it)) },
                    onOpenLibrary = { navController.navigate(Routes.LIBRARY) },
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    settings = container.settings,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(
                route = Routes.DOCUMENT,
                arguments = listOf(
                    navArgument("documentId") { type = NavType.StringType },
                    navArgument("query") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                ),
            ) { entry ->
                val documentId = entry.arguments?.getString("documentId").orEmpty()
                val query = entry.arguments?.getString("query").orEmpty()
                val viewModel: DocumentViewModel = viewModel(factory = factory)
                DocumentScreen(
                    viewModel = viewModel,
                    documentId = documentId,
                    query = query,
                    settings = container.settings,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(
                route = Routes.TOOL,
                arguments = listOf(navArgument("toolId") { type = NavType.StringType }),
            ) { entry ->
                val toolId = entry.arguments?.getString("toolId").orEmpty()
                val viewModel: ToolsViewModel = viewModel(factory = factory)
                ToolScreen(
                    viewModel = viewModel,
                    toolId = toolId,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

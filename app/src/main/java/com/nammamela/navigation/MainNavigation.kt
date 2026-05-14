package com.nammamela.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nammamela.ui.fanwall.FanWallScreen
import com.nammamela.ui.home.HomeScreen
import com.nammamela.ui.seat.SeatMapScreen
import com.nammamela.ui.theme.*

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Seats : Screen("seats", "Booking", Icons.Default.EventSeat)
    object FanWall : Screen("fanwall", "Fan Wall", Icons.Default.Star)
    object ArtistDetail : Screen("artist_detail/{artistId}", "Artist", Icons.Default.Star)
    object Ticket : Screen("ticket", "Ticket", Icons.Default.EventSeat)
}

@Composable
fun MainNavigation() {
    val navController = rememberNavController()

    val items = listOf(
        Screen.Home,
        Screen.Seats,
        Screen.FanWall
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            val showBottomBar = items.any { it.route == currentDestination?.route }

            if (showBottomBar) {
                NavigationBar(
                    containerColor = PureWhite,
                    contentColor = PrimaryBlue
                ) {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryBlue,
                                selectedTextColor = PrimaryBlue,
                                indicatorColor = Blue50,
                                unselectedIconColor = Slate500,
                                unselectedTextColor = Slate500
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues),
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            composable("home") {
                val context = androidx.compose.ui.platform.LocalContext.current
                val repository = com.nammamela.di.DatabaseProvider.getRepository(context)
                val factory = com.nammamela.ui.home.HomeViewModelFactory(repository)
                val viewModel: com.nammamela.ui.home.HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
                HomeScreen(
                    viewModel = viewModel,
                    onArtistClick = { artistId ->
                        navController.navigate("artist_detail/$artistId")
                    }
                )
            }
            composable("seats") {
                SeatMapScreen(
                    onBookingSuccess = {
                        navController.navigate("ticket")
                    }
                )
            }
            composable("fanwall") {
                FanWallScreen()
            }
            composable("artist_detail/{artistId}") { backStackEntry ->
                val artistId = backStackEntry.arguments?.getString("artistId")
                val context = androidx.compose.ui.platform.LocalContext.current
                val repository = com.nammamela.di.DatabaseProvider.getRepository(context)
                val artist = repository.getArtistById(artistId ?: "")
                if (artist != null) {
                    com.nammamela.ui.home.ArtistDetailScreen(
                        artist = artist,
                        onBack = { navController.popBackStack() }
                    )
                } else {
                    // Fallback if artist not found
                    navController.popBackStack()
                }
            }
            composable("ticket") {
                val context = androidx.compose.ui.platform.LocalContext.current
                val repository = com.nammamela.di.DatabaseProvider.getRepository(context)
                val ticket by repository.lastGeneratedTicket.collectAsState()
                ticket?.let {
                    com.nammamela.ui.seat.TicketScreen(
                        ticket = it,
                        onClose = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

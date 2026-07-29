package com.alnahrain.campus.ui.screens.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import com.alnahrain.campus.R
import com.alnahrain.campus.ui.components.sidemenu.SideMenu
import com.alnahrain.campus.ui.screens.books.BooksScreen
import com.alnahrain.campus.ui.screens.chats.ChatsScreen
import com.alnahrain.campus.ui.screens.courses.CoursesScreen
import com.alnahrain.campus.ui.screens.dashboard.DashboardScreen
import com.alnahrain.campus.ui.screens.home.HomeScreen
import com.alnahrain.campus.ui.theme.AppColors
import kotlinx.coroutines.launch

/**
 * Main navigation destinations for the app
 */
sealed class MainDestination(
    val route: String,
    val labelResId: Int,
    val icon: ImageVector
) {
    object Home : MainDestination(
        route = "home",
        labelResId = R.string.nav_home,
        icon = androidx.compose.material.icons.Icons.Filled.Home
    )
    
    object Dashboard : MainDestination(
        route = "dashboard",
        labelResId = R.string.nav_dashboard,
        icon = androidx.compose.material.icons.Icons.Filled.Dashboard
    )
    
    object Chats : MainDestination(
        route = "chats",
        labelResId = R.string.nav_chats,
        icon = androidx.compose.material.icons.Icons.Filled.Chat
    )
    
    object Books : MainDestination(
        route = "books",
        labelResId = R.string.nav_books,
        icon = androidx.compose.material.icons.Icons.Filled.MenuBook
    )
    
    object Courses : MainDestination(
        route = "courses",
        labelResId = R.string.nav_courses,
        icon = androidx.compose.material.icons.Icons.Filled.School
    )
}

/**
 * Main Screen with bottom navigation and side menu drawer
 * 
 * Implements the primary navigation pattern with:
 * - Side Menu (Modal Drawer): Profile, Navigation, Campus Services, Settings
 * - Bottom Navigation Bar: 5 tabs (Home, Dashboard, Chats, Books, Courses)
 */
@Composable
fun MainScreen() {
    var selectedDestination by rememberSaveable {
        mutableStateOf(MainDestination.Home)
    }
    
    // Hide bottom nav for certain screens if needed
    var isBottomNavVisible by rememberSaveable {
        mutableStateOf(true)
    }
    
    // Side menu drawer state
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SideMenu(
                isOpen = drawerState.isOpen,
                onClose = { scope.launch { drawerState.close() } },
                onNavigate = { route ->
                    // Handle navigation from side menu
                    when (route) {
                        "Home" -> selectedDestination = MainDestination.Home
                        "Dashboard" -> selectedDestination = MainDestination.Dashboard
                        "Courses" -> selectedDestination = MainDestination.Courses
                        "Library" -> selectedDestination = MainDestination.Books
                        "Messages" -> selectedDestination = MainDestination.Chats
                        "Clubs", "News", "Events", "CampusMap", "Achievements", 
                        "CareerCenter", "UniversityMarket" -> {
                            // TODO: Navigate to respective screens
                        }
                        "Settings" -> {
                            // TODO: Navigate to settings
                        }
                        "Help" -> {
                            // TODO: Navigate to help
                        }
                        "Saved" -> {
                            // TODO: Navigate to saved items
                        }
                        "Logout" -> {
                            // TODO: Handle logout
                        }
                    }
                },
                activeTab = selectedDestination.route,
                userName = "Mustafa Ahmed",
                userRole = "St."
            )
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                // Top app bar with menu button
                androidx.compose.material3.TopAppBar(
                    title = {
                        Text(
                            text = "Al-Nahrain Campus",
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Menu,
                                contentDescription = "Open menu"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                AnimatedVisibility(
                    visible = isBottomNavVisible,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    AlNahrainNavigationBar(
                        selectedDestination = selectedDestination,
                        onNavigateToDestination = { selectedDestination = it }
                    )
                }
            }
        ) { paddingValues ->
            MainContent(
                selectedDestination = selectedDestination,
                modifier = Modifier.padding(paddingValues),
                onShowBottomNav = { isBottomNavVisible = true },
                onHideBottomNav = { isBottomNavVisible = false }
            )
        }
    }
}

/**
 * Bottom Navigation Bar
 */
@Composable
private fun AlNahrainNavigationBar(
    selectedDestination: MainDestination,
    onNavigateToDestination: (MainDestination) -> Unit
) {
    NavigationBar(
        containerColor = AppColors.surface,
        tonalElevation = 8.dp
    ) {
        val destinations = listOf(
            MainDestination.Home,
            MainDestination.Dashboard,
            MainDestination.Chats,
            MainDestination.Books,
            MainDestination.Courses
        )
        
        destinations.forEach { destination ->
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = stringResource(destination.labelResId)
                    )
                },
                label = {
                    Text(
                        text = stringResource(destination.labelResId),
                        style = androidx.compose.material3.MaterialTheme.typography.labelMedium
                    )
                },
                selected = selectedDestination == destination,
                onClick = { onNavigateToDestination(destination) },
                colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                    selectedIconColor = AppColors.primary,
                    unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedTextColor = AppColors.primary,
                    unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = AppColors.primary.copy(alpha = 0.12f)
                )
            )
        }
    }
}

/**
 * Main content based on selected destination
 */
@Composable
private fun MainContent(
    selectedDestination: MainDestination,
    modifier: Modifier = Modifier,
    onShowBottomNav: () -> Unit = {},
    onHideBottomNav: () -> Unit = {}
) {
    when (selectedDestination) {
        MainDestination.Home -> HomeScreen(
            modifier = modifier,
            onNavigateToDetail = { onHideBottomNav() }
        )
        
        MainDestination.Dashboard -> DashboardScreen(
            modifier = modifier
        )
        
        MainDestination.Chats -> ChatsScreen(
            modifier = modifier,
            onNavigateToConversation = { onHideBottomNav() }
        )
        
        MainDestination.Books -> BooksScreen(
            modifier = modifier,
            onNavigateToReader = { onHideBottomNav() }
        )
        
        MainDestination.Courses -> CoursesScreen(
            modifier = modifier,
            onNavigateToPlayer = { onHideBottomNav() }
        )
    }
}

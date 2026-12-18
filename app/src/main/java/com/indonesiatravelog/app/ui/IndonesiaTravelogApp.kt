package com.indonesiatravelog.app.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.indonesiatravelog.app.data.ThemeMode
import com.indonesiatravelog.app.ui.screens.ActivityScreen
import com.indonesiatravelog.app.ui.screens.CompleteProfileScreen
import com.indonesiatravelog.app.ui.screens.CreateReviewScreen
import com.indonesiatravelog.app.ui.screens.DestinationDetailScreen
import com.indonesiatravelog.app.ui.screens.HomeDrawerContent
import com.indonesiatravelog.app.ui.screens.HomeScreen
import com.indonesiatravelog.app.ui.screens.IslandProvincesScreen
import com.indonesiatravelog.app.ui.screens.LoginScreen
import com.indonesiatravelog.app.ui.screens.ProfileScreen
import com.indonesiatravelog.app.ui.screens.ProvinceDetailScreen
import com.indonesiatravelog.app.ui.screens.PublicProfileScreen
import com.indonesiatravelog.app.ui.screens.SearchScreen
import com.indonesiatravelog.app.ui.screens.SendReportScreen
import com.indonesiatravelog.app.ui.screens.SettingsScreen
import com.indonesiatravelog.app.ui.screens.SignUpScreen
import com.indonesiatravelog.app.ui.screens.SplashScreen
import com.indonesiatravelog.app.ui.theme.IndonesiaTravelogTheme
import com.indonesiatravelog.app.ui.theme.TravelGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val SIGN_UP = "signup"
    const val COMPLETE_PROFILE = "complete_profile/{editing}"
    const val MAIN = "main"
    const val ISLAND = "island/{islandId}/{islandName}"
    const val PROVINCE = "province/{provinceId}"
    const val DESTINATION = "destination/{destinationId}"
    const val USER_PROFILE = "user_profile/{userId}"
    const val CREATE_REVIEW = "review/{destinationId}"
    const val SETTINGS = "settings"
    const val REPORT = "report"

    fun completeProfile(editing: Boolean) = "complete_profile/$editing"
    fun island(islandId: String, islandName: String) = "island/$islandId/${Uri.encode(islandName)}"
    fun province(provinceId: String) = "province/$provinceId"
    fun destination(destinationId: String) = "destination/$destinationId"
    fun userProfile(userId: String) = "user_profile/${Uri.encode(userId)}"
    fun createReview(destinationId: String) = "review/$destinationId"
}

private data class BottomTabItem(
    val pageIndex: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomTabItem(0, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomTabItem(1, "Search", Icons.Filled.Search, Icons.Outlined.Search),
    BottomTabItem(
        2,
        "Activity",
        Icons.AutoMirrored.Filled.Article,
        Icons.AutoMirrored.Outlined.Article
    ),
    BottomTabItem(3, "Profile", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle)
)

@Composable
fun IndonesiaTravelogApp(
    onDarkThemeChanged: (Boolean) -> Unit = {},
    viewModel: TravelViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val mainPagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
    val scope = rememberCoroutineScope()

    var splashElapsed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(650)
        splashElapsed = true
    }

    LaunchedEffect(uiState.message) {
        val msg = uiState.message
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(uiState.authState, splashElapsed) {
        if (!splashElapsed) return@LaunchedEffect
        when (val auth = uiState.authState) {
            is AuthSessionState.Initializing -> Unit
            is AuthSessionState.Unauthenticated -> {
                if (currentRoute != Routes.LOGIN && currentRoute != Routes.SIGN_UP) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            is AuthSessionState.Authenticated -> {
                if (auth.needsProfileSetup) {
                    if (currentRoute != Routes.COMPLETE_PROFILE) {
                        navController.navigate(Routes.completeProfile(editing = false)) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                } else {
                    val isOnAuthGate = currentRoute == null ||
                        currentRoute == Routes.SPLASH ||
                        currentRoute == Routes.LOGIN ||
                        currentRoute == Routes.SIGN_UP ||
                        (currentRoute == Routes.COMPLETE_PROFILE &&
                            backStackEntry?.arguments?.getBoolean("editing") == false)
                    if (isOnAuthGate) {
                        navController.navigate(Routes.MAIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            }
        }
    }

    val systemIsDark = isSystemInDarkTheme()
    val isDarkTheme = when (uiState.themeMode) {
        ThemeMode.SYSTEM -> systemIsDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    SideEffect {
        onDarkThemeChanged(isDarkTheme)
    }

    val showBottomBar = currentRoute == Routes.MAIN

    fun navigateToMainTab(pageIndex: Int, animate: Boolean = false) {
        if (currentRoute != Routes.MAIN) {
            navController.popBackStack(Routes.MAIN, inclusive = false)
        }
        scope.launch {
            if (animate) {
                mainPagerState.animateScrollToPage(pageIndex)
            } else {
                mainPagerState.scrollToPage(pageIndex)
            }
        }
    }

    LaunchedEffect(mainPagerState.currentPage, currentRoute) {
        if (currentRoute == Routes.MAIN && mainPagerState.currentPage == 3) {
            viewModel.refreshProfileMetrics()
        }
    }

    IndonesiaTravelogTheme(darkTheme = isDarkTheme) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = currentRoute == Routes.MAIN && drawerState.isOpen,
            drawerContent = {
                HomeDrawerContent(
                    themeMode = uiState.themeMode,
                    onToggleQuickTheme = { mode -> viewModel.setThemeMode(mode) },
                    onSettingsClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.SETTINGS)
                    },
                    onReportClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.REPORT)
                    },
                    onEditProfileClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.completeProfile(editing = true))
                    },
                    onLogoutClick = {
                        scope.launch { drawerState.close() }
                        viewModel.signOut()
                    }
                )
            }
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ) {
                            Text(
                                text = data.visuals.message,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                bottomBar = {
                    if (showBottomBar) {
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.background,
                                tonalElevation = 0.dp
                            ) {
                                bottomTabs.forEach { tab ->
                                    val selected = mainPagerState.currentPage == tab.pageIndex
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToMainTab(tab.pageIndex) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = TravelGreen,
                                            selectedTextColor = TravelGreen,
                                            indicatorColor = Color.Transparent,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                val tabModifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)

                NavHost(
                    navController = navController,
                    startDestination = Routes.SPLASH,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(Routes.SPLASH) {
                        Box(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
                            SplashScreen()
                        }
                    }

                    composable(Routes.LOGIN) {
                        Box(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
                            LoginScreen(
                                isBusy = uiState.isAuthBusy,
                                onLoginWithEmail = { email, pass ->
                                    viewModel.signInWithEmail(email, pass)
                                },
                                onContinueWithGoogle = { viewModel.signInWithGoogle() },
                                onNavigateToSignUp = { navController.navigate(Routes.SIGN_UP) }
                            )
                        }
                    }

                    composable(Routes.SIGN_UP) {
                        Box(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
                            SignUpScreen(
                                isBusy = uiState.isAuthBusy,
                                onSignUpWithEmail = { email, pass, confirm ->
                                    viewModel.signUpWithEmail(email, pass, confirm)
                                },
                                onContinueWithGoogle = { viewModel.signInWithGoogle() },
                                onNavigateToLogin = { navController.popBackStack() }
                            )
                        }
                    }

                    composable(
                        route = Routes.COMPLETE_PROFILE,
                        arguments = listOf(navArgument("editing") { type = NavType.BoolType })
                    ) { entry ->
                        val isEditing = entry.arguments?.getBoolean("editing") ?: false
                        CompleteProfileScreen(
                            existingProfile = uiState.profile,
                            isEditing = isEditing,
                            isLoading = uiState.isLoading,
                            onBack = if (isEditing) ({ navController.popBackStack() }) else null,
                            onSaveProfile = { fullName, username, currency, language, avatarBytes, bannerBytes ->
                                viewModel.saveProfile(
                                    fullName = fullName,
                                    username = username,
                                    preferredCurrency = currency,
                                    preferredLanguage = language,
                                    avatarBytes = avatarBytes,
                                    bannerBytes = bannerBytes
                                ) {
                                    if (isEditing) {
                                        navController.popBackStack()
                                    }
                                }
                            }
                        )
                    }

                    composable(Routes.MAIN) {
                        BackHandler(enabled = drawerState.isOpen || mainPagerState.currentPage != 0) {
                            scope.launch {
                                if (drawerState.isOpen) {
                                    drawerState.close()
                                } else {
                                    mainPagerState.scrollToPage(0)
                                }
                            }
                        }

                        HorizontalPager(
                            state = mainPagerState,
                            modifier = tabModifier,
                            beyondViewportPageCount = 1
                        ) { page ->
                            when (page) {
                                0 -> HomeScreen(
                                    profile = uiState.profile,
                                    islands = uiState.islands,
                                    popularDestinations = uiState.popularDestinations,
                                    isLoading = uiState.isLoading,
                                    isRefreshing = uiState.isRefreshing,
                                    onRefresh = { viewModel.refreshHome() },
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onAvatarClick = { navigateToMainTab(3) },
                                    onIslandClick = { island ->
                                        navController.navigate(Routes.island(island.id, island.name))
                                    },
                                    onDestinationClick = { dest ->
                                        navController.navigate(Routes.destination(dest.id))
                                    }
                                )
                                1 -> SearchScreen(
                                    query = uiState.searchQuery,
                                    searchHistory = uiState.searchHistory,
                                    searchResults = uiState.searchResults,
                                    popularDestinations = uiState.popularDestinations,
                                    isSearching = uiState.isSearching,
                                    isRefreshing = uiState.isRefreshing,
                                    onRefresh = { viewModel.refreshSearch() },
                                    onQueryChange = { q, record, method ->
                                        viewModel.updateSearchQuery(q, record, method)
                                    },
                                    onDeleteHistory = { id -> viewModel.deleteSearchHistoryItem(id) },
                                    onClearAllHistory = { viewModel.clearAllSearchHistory() },
                                    onResultClick = { res ->
                                        if (res.entityType == "province") {
                                            navController.navigate(Routes.province(res.id))
                                        } else {
                                            navController.navigate(Routes.destination(res.id))
                                        }
                                    },
                                    onDestinationClick = { dest ->
                                        navController.navigate(Routes.destination(dest.id))
                                    },
                                    onShowMessage = { viewModel.showMessage(it) }
                                )
                                2 -> ActivityScreen(
                                    trips = uiState.trips,
                                    selectedTab = uiState.selectedActivityTab,
                                    isRefreshing = uiState.isRefreshing,
                                    onRefresh = { viewModel.refreshActivity() },
                                    onSelectTab = { tab -> viewModel.selectActivityTab(tab) },
                                    onExploreClick = { navigateToMainTab(0) },
                                    onDestinationClick = { destId ->
                                        navController.navigate(Routes.destination(destId))
                                    },
                                    onAdvanceTripStatus = { trip -> viewModel.advanceTripStatus(trip) },
                                    onRescheduleTrip = { tripId, date -> viewModel.rescheduleTrip(tripId, date) },
                                    onCancelTrip = { tripId -> viewModel.cancelTrip(tripId) },
                                    onRepeatTrip = { tripId -> viewModel.repeatTrip(tripId) }
                                )
                                else -> ProfileScreen(
                                    profile = uiState.profile,
                                    summary = uiState.profileSummary,
                                    chartYears = viewModel.chartYears,
                                    statsByYear = uiState.statsByYear,
                                    wishlists = uiState.wishlists,
                                    allProvinces = uiState.allProvinces,
                                    allDestinations = uiState.allDestinations,
                                    isRefreshing = uiState.isRefreshing,
                                    onRefresh = { viewModel.refreshProfile() },
                                    onEditProfileClick = {
                                        navController.navigate(Routes.completeProfile(editing = true))
                                    },
                                    onNavigateToActivityTab = { tab ->
                                        viewModel.selectActivityTab(tab)
                                        navigateToMainTab(2)
                                    },
                                    onProvinceClick = { provId ->
                                        navController.navigate(Routes.province(provId))
                                    },
                                    onDestinationClick = { destId ->
                                        navController.navigate(Routes.destination(destId))
                                    },
                                    onRemoveWishlistProvince = { provId ->
                                        viewModel.toggleProvinceWishlist(provId)
                                    },
                                    onRemoveWishlistDestination = { destId ->
                                        viewModel.toggleDestinationWishlist(destId)
                                    }
                                )
                            }
                        }
                    }

                    composable(
                        route = Routes.ISLAND,
                        arguments = listOf(
                            navArgument("islandId") { type = NavType.StringType },
                            navArgument("islandName") { type = NavType.StringType }
                        )
                    ) { entry ->
                        val islandId = entry.arguments?.getString("islandId").orEmpty()
                        val islandName = Uri.decode(entry.arguments?.getString("islandName").orEmpty())
                        LaunchedEffect(islandId) {
                            viewModel.loadProvincesForIsland(islandId)
                        }
                        IslandProvincesScreen(
                            islandName = islandName,
                            provinces = uiState.provincesByIsland[islandId].orEmpty(),
                            isLoading = uiState.isLoading,
                            isRefreshing = uiState.isRefreshing,
                            onRefresh = { viewModel.loadProvincesForIsland(islandId, forceRefresh = true) },
                            onBack = { navController.popBackStack() },
                            onProvinceClick = { province ->
                                navController.navigate(Routes.province(province.id))
                            }
                        )
                    }

                    composable(
                        route = Routes.PROVINCE,
                        arguments = listOf(navArgument("provinceId") { type = NavType.StringType })
                    ) { entry ->
                        val provinceId = entry.arguments?.getString("provinceId").orEmpty()
                        LaunchedEffect(provinceId) {
                            viewModel.loadProvinceDetail(provinceId)
                        }
                        ProvinceDetailScreen(
                            bundle = uiState.selectedProvinceDetail,
                            isWishlisted = uiState.wishlistProvinceIds.contains(provinceId),
                            isLoading = uiState.isLoading,
                            isRefreshing = uiState.isRefreshing,
                            onRefresh = { viewModel.loadProvinceDetail(provinceId, isRefresh = true) },
                            onBack = { navController.popBackStack() },
                            onToggleWishlist = { viewModel.toggleProvinceWishlist(it) },
                            onAttractionClick = { dest ->
                                navController.navigate(Routes.destination(dest.id))
                            }
                        )
                    }

                    composable(
                        route = Routes.DESTINATION,
                        arguments = listOf(navArgument("destinationId") { type = NavType.StringType })
                    ) { entry ->
                        val destinationId = entry.arguments?.getString("destinationId").orEmpty()
                        LaunchedEffect(destinationId) {
                            viewModel.loadDestinationDetail(destinationId)
                        }
                        DestinationDetailScreen(
                            bundle = uiState.selectedDestinationDetail,
                            isWishlisted = uiState.wishlistDestinationIds.contains(destinationId),
                            preferredCurrency = uiState.profile?.preferredCurrency ?: "USD",
                            isLoading = uiState.isLoading,
                            isRefreshing = uiState.isRefreshing,
                            onRefresh = { viewModel.loadDestinationDetail(destinationId, isRefresh = true) },
                            onBack = { navController.popBackStack() },
                            onToggleWishlist = { viewModel.toggleDestinationWishlist(it) },
                            onCreateReviewClick = { id ->
                                navController.navigate(Routes.createReview(id))
                            },
                            onReviewerClick = { userId ->
                                navController.navigate(Routes.userProfile(userId))
                            },
                            onToggleReviewLike = { reviewId ->
                                viewModel.toggleReviewLike(reviewId)
                            },
                            onBookTrip = { dest, scheduledDate, guests, notes ->
                                viewModel.bookTrip(dest, scheduledDate, guests, notes) {
                                    navigateToMainTab(2, animate = false)
                                }
                            }
                        )
                    }

                    composable(
                        route = Routes.USER_PROFILE,
                        arguments = listOf(navArgument("userId") { type = NavType.StringType })
                    ) { entry ->
                        val userId = Uri.decode(entry.arguments?.getString("userId").orEmpty())
                        LaunchedEffect(userId) {
                            viewModel.loadPublicProfile(userId)
                        }
                        PublicProfileScreen(
                            bundle = uiState.selectedPublicProfile,
                            chartYears = viewModel.chartYears,
                            isLoading = uiState.isPublicProfileLoading,
                            isRefreshing = uiState.isRefreshing,
                            isOwnProfile = userId == uiState.profile?.id,
                            onRefresh = { viewModel.loadPublicProfile(userId, isRefresh = true) },
                            onBack = { navController.popBackStack() },
                            onDestinationClick = { destId ->
                                navController.navigate(Routes.destination(destId))
                            }
                        )
                    }

                    composable(
                        route = Routes.CREATE_REVIEW,
                        arguments = listOf(navArgument("destinationId") { type = NavType.StringType })
                    ) { entry ->
                        val destinationId = entry.arguments?.getString("destinationId").orEmpty()
                        CreateReviewScreen(
                            destinationId = destinationId,
                            isLoading = uiState.isLoading,
                            onBack = { navController.popBackStack() },
                            onSubmit = { id, rating, comment, highlights, photos ->
                                viewModel.submitReview(
                                    destinationId = id,
                                    rating = rating,
                                    comment = comment,
                                    highlights = highlights,
                                    photoBytesList = photos
                                ) {
                                    navController.popBackStack()
                                }
                            }
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            profile = uiState.profile,
                            themeMode = uiState.themeMode,
                            onBack = { navController.popBackStack() },
                            onThemeModeChange = { mode -> viewModel.setThemeMode(mode) },
                            onUpdateSettings = { notif, curr, lang ->
                                viewModel.updateSettings(notif, curr, lang)
                            },
                            onEditProfile = {
                                navController.navigate(Routes.completeProfile(editing = true))
                            },
                            onSignOut = { viewModel.signOut() }
                        )
                    }

                    composable(Routes.REPORT) {
                        LaunchedEffect(Unit) {
                            viewModel.loadUserReports()
                        }
                        SendReportScreen(
                            isLoading = uiState.isLoading,
                            recentReports = uiState.userReports,
                            onBack = { navController.popBackStack() },
                            onSubmitReport = { message, media ->
                                viewModel.submitAppReport(message, media) {
                                    navController.popBackStack()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

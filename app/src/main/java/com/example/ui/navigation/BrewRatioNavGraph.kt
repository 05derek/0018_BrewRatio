package com.example.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.components.CoffeeAtmosphereBackground
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.BrewViewModel

object NavRoutes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val OFFLINE_CALC = "offline_calc"

    const val HOME = "home"
    const val BEANS = "beans"
    const val CALCULATOR = "calculator"
    const val LOGBOOK = "logbook"
    const val PROFILE = "profile"

    const val METHODS = "methods"
    const val LOCAL_FILES = "local_files"
    const val BEAN_DETAIL = "bean_detail/{beanId}"
    const val METHOD_DETAIL = "method_detail/{methodId}"
    const val LOG_DETAIL = "log_detail/{logId}"

    fun beanDetail(id: Int) = "bean_detail/$id"
    fun methodDetail(id: Int) = "method_detail/$id"
    fun logDetail(id: Int) = "log_detail/$id"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun BrewRatioNavGraph(
    authViewModel: AuthViewModel,
    brewViewModel: BrewViewModel
) {
    val navController = rememberNavController()
    val session by authViewModel.sessionState.collectAsStateWithLifecycle()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val brewState by brewViewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    val startDestination = remember {
        if (session.isAuthenticated) NavRoutes.HOME else NavRoutes.WELCOME
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // 4 clean minimalist bottom navigation icons matching Image 1
    val bottomTabs = remember {
        listOf(
            BottomNavTab(NavRoutes.HOME, "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
            BottomNavTab(NavRoutes.BEANS, "Katalog", Icons.Filled.LocalCafe, Icons.Outlined.LocalCafe),
            BottomNavTab(NavRoutes.CALCULATOR, "Seduh", Icons.Filled.Calculate, Icons.Outlined.Calculate),
            BottomNavTab(NavRoutes.PROFILE, "Profil", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    val mainTabRoutes = remember {
        setOf(NavRoutes.HOME, NavRoutes.BEANS, NavRoutes.CALCULATOR, NavRoutes.LOGBOOK, NavRoutes.PROFILE)
    }
    val showBottomBar = session.isAuthenticated && currentRoute in mainTabRoutes

    // Role-Based Access Enforcement (REQ-6)
    LaunchedEffect(session.isAuthenticated, currentRoute) {
        val protectedRoutes = setOf(
            NavRoutes.HOME, NavRoutes.BEANS, NavRoutes.CALCULATOR,
            NavRoutes.LOGBOOK, NavRoutes.PROFILE, NavRoutes.METHODS,
            NavRoutes.BEAN_DETAIL, NavRoutes.METHOD_DETAIL, NavRoutes.LOG_DETAIL
        )
        if (!session.isAuthenticated && currentRoute in protectedRoutes) {
            navController.navigate(NavRoutes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    LaunchedEffect(session.isAuthenticated) {
        if (session.isAuthenticated) {
            brewViewModel.loadAllDashboardData()
        }
    }

    LaunchedEffect(brewState.message, brewState.error, authState.successMessage, authState.errorMessage) {
        val msg = brewState.message ?: brewState.error ?: authState.successMessage ?: authState.errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            brewViewModel.clearFeedback()
            authViewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = CreamCanvas,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = EspressoBrownEnd,
                    contentColor = Color.White,
                    actionColor = LatteWarm,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                val activeBottomRoute = if (currentRoute == NavRoutes.LOGBOOK) NavRoutes.CALCULATOR else currentRoute
                MinimalBottomNavBar(
                    tabs = bottomTabs,
                    currentRoute = activeBottomRoute,
                    onSelectTab = { route ->
                        navController.navigate(route) {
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
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 16 } },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 16 } },
            popExitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 16 } },
            modifier = Modifier.fillMaxSize()
        ) {
            // --- GUEST ROUTES ---
            composable(NavRoutes.WELCOME) {
                WelcomeScreen(
                    onNavigateToLogin = { navController.navigate(NavRoutes.LOGIN) },
                    onNavigateToRegister = { navController.navigate(NavRoutes.REGISTER) },
                    onEnterOfflineMode = {
                        authViewModel.enterOfflineMode()
                        navController.navigate(NavRoutes.OFFLINE_CALC)
                    }
                )
            }

            composable(NavRoutes.LOGIN) {
                LoginScreen(
                    uiState = authState,
                    currentBaseUrl = session.baseUrl,
                    onBack = { navController.popBackStack() },
                    onLogin = { email, password ->
                        authViewModel.login(email, password) {
                            navController.navigate(NavRoutes.HOME) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(NavRoutes.REGISTER) },
                    onUpdateServerUrl = { authViewModel.updateServerUrl(it) },
                    onClearError = { authViewModel.clearMessages() }
                )
            }

            composable(NavRoutes.REGISTER) {
                RegisterScreen(
                    uiState = authState,
                    onBack = { navController.popBackStack() },
                    onRegister = { name, email, password, bio, roast, phone ->
                        authViewModel.register(name, email, password, bio, roast, phone) { autoLoggedIn ->
                            if (autoLoggedIn) {
                                navController.navigate(NavRoutes.HOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            } else {
                                navController.navigate(NavRoutes.LOGIN) {
                                    popUpTo(NavRoutes.WELCOME)
                                }
                            }
                        }
                    },
                    onClearError = { authViewModel.clearMessages() }
                )
            }

            composable(NavRoutes.OFFLINE_CALC) {
                CoffeeAtmosphereBackground(scrimAlpha = 0.90f) {
                    CalculatorScreen(
                        uiState = brewState,
                        isOfflineGuestMode = true,
                        onBack = {
                            authViewModel.exitOfflineMode()
                            navController.popBackStack()
                        },
                        onWeightChange = brewViewModel::updateCoffeeWeight,
                        onStepWeight = brewViewModel::stepCoffeeWeight,
                        onRatioChange = brewViewModel::updateRatio,
                        onWaterTempChange = brewViewModel::updateWaterTemp,
                        onSelectBean = brewViewModel::selectBeanForCalc,
                        onSelectMethod = brewViewModel::selectMethodForCalc,
                        onRatingChange = brewViewModel::updateCalcRating,
                        onFlavorNotesChange = brewViewModel::updateCalcFlavorNotes,
                        onSaveLog = {},
                        onExportTxt = brewViewModel::exportCalculatorToTxt,
                        onOpenLocalFiles = { navController.navigate(NavRoutes.LOCAL_FILES) },
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    )
                }
            }

            // --- AUTHENTICATED ROLE_USER ROUTES ---
            composable(NavRoutes.HOME) {
                CoffeeAtmosphereBackground(scrimAlpha = 0.88f) {
                    HomeScreen(
                        uiState = brewState,
                        userName = authState.profile?.name ?: session.userName,
                        onSearchQuery = { query ->
                            brewViewModel.searchBeans(query)
                            brewViewModel.searchMethods(query)
                        },
                        onOpenCalculator = { navController.navigate(NavRoutes.CALCULATOR) },
                        onOpenBeans = { navController.navigate(NavRoutes.BEANS) },
                        onOpenMethods = { navController.navigate(NavRoutes.METHODS) },
                        onOpenLogs = { navController.navigate(NavRoutes.LOGBOOK) },
                        onOpenLocalFiles = { navController.navigate(NavRoutes.LOCAL_FILES) },
                        onSelectBeanForCalc = { bean ->
                            brewViewModel.selectBeanForCalc(bean.id)
                            navController.navigate(NavRoutes.CALCULATOR)
                        },
                        onSelectMethodForCalc = { method ->
                            brewViewModel.selectMethodForCalc(method)
                            navController.navigate(NavRoutes.CALCULATOR)
                        },
                        onBeanClick = { bean -> navController.navigate(NavRoutes.beanDetail(bean.id)) },
                        onMethodClick = { method -> navController.navigate(NavRoutes.methodDetail(method.id)) },
                        onLogClick = { log -> navController.navigate(NavRoutes.logDetail(log.id)) },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                            .windowInsetsPadding(WindowInsets.statusBars)
                    )
                }
            }

            // Catalog Hub: Beans & Methods with clean underline switcher
            composable(NavRoutes.BEANS) {
                var showMethodsTab by remember { mutableStateOf(false) }
                CoffeeAtmosphereBackground(scrimAlpha = 0.90f) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        MinimalSectionSwitchRow(
                            leftTitle = "Biji Kopi",
                            rightTitle = "Metode V60",
                            isRightSelected = showMethodsTab,
                            onSelectLeft = { showMethodsTab = false },
                            onSelectRight = { showMethodsTab = true }
                        )
                        AnimatedContent(
                            targetState = showMethodsTab,
                            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                            label = "catalog_switch"
                        ) { isMethods ->
                            if (!isMethods) {
                                BeansScreen(
                                    uiState = brewState,
                                    onSearch = brewViewModel::searchBeans,
                                    onSaveBean = brewViewModel::saveBean,
                                    onDeleteBean = { id -> brewViewModel.deleteBean(id) },
                                    onBeanClick = { bean -> navController.navigate(NavRoutes.beanDetail(bean.id)) },
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                MethodsScreen(
                                    uiState = brewState,
                                    onBack = { showMethodsTab = false },
                                    onSearch = brewViewModel::searchMethods,
                                    onSaveMethod = brewViewModel::saveMethod,
                                    onDeleteMethod = { id -> brewViewModel.deleteMethod(id) },
                                    onMethodClick = { method -> navController.navigate(NavRoutes.methodDetail(method.id)) },
                                    embeddedInTab = true,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }

            composable(
                route = NavRoutes.BEAN_DETAIL,
                arguments = listOf(navArgument("beanId") { type = NavType.IntType })
            ) { backStack ->
                val beanId = backStack.arguments?.getInt("beanId") ?: -1
                val bean = brewState.beans.find { it.id == beanId }
                if (bean != null) {
                    BeanDetailScreen(
                        bean = bean,
                        onBack = { navController.popBackStack() },
                        onUpdateBean = brewViewModel::saveBean,
                        onDeleteBean = { id, onDone -> brewViewModel.deleteBean(id, onDone) },
                        onBrewWithBean = { selected ->
                            brewViewModel.selectBeanForCalc(selected.id)
                            navController.navigate(NavRoutes.CALCULATOR) {
                                popUpTo(NavRoutes.HOME)
                            }
                        }
                    )
                } else {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                }
            }

            composable(NavRoutes.METHODS) {
                MethodsScreen(
                    uiState = brewState,
                    onBack = { navController.popBackStack() },
                    onSearch = brewViewModel::searchMethods,
                    onSaveMethod = brewViewModel::saveMethod,
                    onDeleteMethod = { id -> brewViewModel.deleteMethod(id) },
                    onMethodClick = { method -> navController.navigate(NavRoutes.methodDetail(method.id)) }
                )
            }

            composable(
                route = NavRoutes.METHOD_DETAIL,
                arguments = listOf(navArgument("methodId") { type = NavType.IntType })
            ) { backStack ->
                val methodId = backStack.arguments?.getInt("methodId") ?: -1
                val method = brewState.methods.find { it.id == methodId }
                if (method != null) {
                    MethodDetailScreen(
                        method = method,
                        onBack = { navController.popBackStack() },
                        onUpdateMethod = brewViewModel::saveMethod,
                        onDeleteMethod = { id, onDone -> brewViewModel.deleteMethod(id, onDone) },
                        onUseInCalculator = { selected ->
                            brewViewModel.selectMethodForCalc(selected)
                            navController.navigate(NavRoutes.CALCULATOR) {
                                popUpTo(NavRoutes.HOME)
                            }
                        }
                    )
                } else {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                }
            }

            // Brew Hub: Calculator & Logbook with clean underline switcher
            composable(NavRoutes.CALCULATOR) {
                CoffeeAtmosphereBackground(scrimAlpha = 0.90f) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        MinimalSectionSwitchRow(
                            leftTitle = "Kalkulator",
                            rightTitle = "Logbook",
                            isRightSelected = false,
                            onSelectLeft = {},
                            onSelectRight = { navController.navigate(NavRoutes.LOGBOOK) }
                        )
                        CalculatorScreen(
                            uiState = brewState,
                            isOfflineGuestMode = false,
                            onBack = null,
                            onWeightChange = brewViewModel::updateCoffeeWeight,
                            onStepWeight = brewViewModel::stepCoffeeWeight,
                            onRatioChange = brewViewModel::updateRatio,
                            onWaterTempChange = brewViewModel::updateWaterTemp,
                            onSelectBean = brewViewModel::selectBeanForCalc,
                            onSelectMethod = brewViewModel::selectMethodForCalc,
                            onRatingChange = brewViewModel::updateCalcRating,
                            onFlavorNotesChange = brewViewModel::updateCalcFlavorNotes,
                            onSaveLog = {
                                brewViewModel.saveBrewLogFromCalculator {
                                    navController.navigate(NavRoutes.LOGBOOK) {
                                        popUpTo(NavRoutes.HOME)
                                    }
                                }
                            },
                            onExportTxt = brewViewModel::exportCalculatorToTxt,
                            onOpenLocalFiles = { navController.navigate(NavRoutes.LOCAL_FILES) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            composable(NavRoutes.LOGBOOK) {
                CoffeeAtmosphereBackground(scrimAlpha = 0.90f) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        MinimalSectionSwitchRow(
                            leftTitle = "Kalkulator",
                            rightTitle = "Logbook",
                            isRightSelected = true,
                            onSelectLeft = {
                                navController.navigate(NavRoutes.CALCULATOR) {
                                    popUpTo(NavRoutes.HOME)
                                }
                            },
                            onSelectRight = {}
                        )
                        LogbookScreen(
                            uiState = brewState,
                            onSearch = brewViewModel::searchLogs,
                            onLogClick = { log -> navController.navigate(NavRoutes.logDetail(log.id)) },
                            onDeleteLog = { id -> brewViewModel.deleteBrewLog(id) },
                            onExportAllTxt = brewViewModel::exportAllLogsToTxt,
                            onOpenLocalFiles = { navController.navigate(NavRoutes.LOCAL_FILES) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            composable(
                route = NavRoutes.LOG_DETAIL,
                arguments = listOf(navArgument("logId") { type = NavType.IntType })
            ) { backStack ->
                val logId = backStack.arguments?.getInt("logId") ?: -1
                val log = brewState.logs.find { it.id == logId }
                if (log != null) {
                    LogDetailScreen(
                        log = log,
                        onBack = { navController.popBackStack() },
                        onUpdateLog = brewViewModel::updateBrewLog,
                        onDeleteLog = brewViewModel::deleteBrewLog
                    )
                } else {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                }
            }

            composable(NavRoutes.LOCAL_FILES) {
                LocalFilesScreen(
                    uiState = brewState,
                    onBack = { navController.popBackStack() },
                    onSearch = brewViewModel::refreshLocalFiles,
                    onExportNew = brewViewModel::exportAllLogsToTxt,
                    onUpdateFile = brewViewModel::updateLocalFileContent,
                    onDeleteFile = { name -> brewViewModel.deleteLocalFile(name) }
                )
            }

            composable(NavRoutes.PROFILE) {
                CoffeeAtmosphereBackground(scrimAlpha = 0.90f) {
                    ProfileScreen(
                        authState = authState,
                        session = session,
                        onRefreshProfile = authViewModel::loadProfile,
                        onUpdateProfile = authViewModel::updateProfile,
                        onUpdateServerUrl = authViewModel::updateServerUrl,
                        onOpenLocalFiles = { navController.navigate(NavRoutes.LOCAL_FILES) },
                        onOpenMethods = { navController.navigate(NavRoutes.METHODS) },
                        onLogout = {
                            authViewModel.logout {
                                navController.navigate(NavRoutes.WELCOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        onDeleteAccount = {
                            authViewModel.deleteAccount {
                                navController.navigate(NavRoutes.WELCOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                            .windowInsetsPadding(WindowInsets.statusBars)
                    )
                }
            }
        }
    }
}

@Composable
private fun MinimalSectionSwitchRow(
    leftTitle: String,
    rightTitle: String,
    isRightSelected: Boolean,
    onSelectLeft: () -> Unit,
    onSelectRight: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        listOf(leftTitle to !isRightSelected, rightTitle to isRightSelected).forEachIndexed { idx, (label, selected) ->
            val lineWidth by animateDpAsState(
                targetValue = if (selected) 28.dp else 0.dp,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "switch_line_$idx"
            )
            Column(
                modifier = Modifier
                    .clickable { if (idx == 0) onSelectLeft() else onSelectRight() }
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) CharcoalEspresso else MutedTaupe
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .height(3.dp)
                        .width(lineWidth)
                        .clip(CircleShape)
                        .background(CaramelGold)
                )
            }
        }
    }
}

@Composable
private fun MinimalBottomNavBar(
    tabs: List<BottomNavTab>,
    currentRoute: String?,
    onSelectTab: (String) -> Unit
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 10.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, TaupeBorder.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.12f else 1.0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "nav_scale_${tab.route}"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectTab(tab.route) }
                        .padding(vertical = 4.dp)
                        .testTag("nav_tab_${tab.route}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = if (selected) CaramelGold else SoftAsh,
                        modifier = Modifier
                            .size(24.dp)
                            .scale(iconScale)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) CaramelGoldDeep else SoftAsh,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(width = if (selected) 14.dp else 0.dp, height = 3.dp)
                            .clip(CircleShape)
                            .background(CaramelGold)
                    )
                }
            }
        }
    }
}

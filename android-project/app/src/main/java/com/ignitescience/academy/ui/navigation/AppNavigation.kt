package com.ignitescience.academy.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ignitescience.academy.R
import com.ignitescience.academy.ui.components.LiquidBackground
import com.ignitescience.academy.ui.components.LiquidGlassBottomBar
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassTopBar
import com.ignitescience.academy.ui.components.LiquidNavItem
import com.ignitescience.academy.ui.components.rememberSafeFileBitmap
import com.ignitescience.academy.ui.components.rememberSafeResourceBitmap
import com.ignitescience.academy.ui.screens.AboutEmsScreen
import com.ignitescience.academy.ui.screens.AttendanceScreen
import com.ignitescience.academy.ui.screens.ClassSubjectsScreen
import com.ignitescience.academy.ui.screens.DashboardScreen
import com.ignitescience.academy.ui.screens.ExamsResultsScreen
import com.ignitescience.academy.ui.screens.FeesScreen
import com.ignitescience.academy.ui.screens.FirstRunSetupScreen
import com.ignitescience.academy.ui.screens.LockScreen
import com.ignitescience.academy.ui.screens.NoticesScreen
import com.ignitescience.academy.ui.screens.ReportsScreen
import com.ignitescience.academy.ui.screens.SettingsScreen
import com.ignitescience.academy.ui.screens.SplashScreen
import com.ignitescience.academy.ui.screens.StaffScreen
import com.ignitescience.academy.ui.screens.StudentProfileScreen
import com.ignitescience.academy.ui.screens.StudentsScreen
import com.ignitescience.academy.ui.screens.StudyPlannerScreen
import com.ignitescience.academy.ui.screens.TimetableScreen
import com.ignitescience.academy.ui.theme.CrimsonDanger
import com.ignitescience.academy.ui.theme.LocalBrandPalette
import com.ignitescience.academy.ui.theme.LocalIsDarkTheme
import com.ignitescience.academy.ui.theme.LocalStrings
import com.ignitescience.academy.viewmodel.AcademyUiState
import com.ignitescience.academy.viewmodel.AcademyViewModel
import com.ignitescience.academy.viewmodel.AuthStage
import kotlinx.coroutines.launch

enum class AcademyRoute(val route: String, val icon: ImageVector) {
    Dashboard("dashboard", Icons.Rounded.Dashboard),
    Students("students", Icons.Rounded.Group),
    Attendance("attendance", Icons.Rounded.CheckCircle),
    Fees("fees", Icons.Rounded.Payments),
    Results("results", Icons.Rounded.Assessment),
    StudyPlanner("study_planner", Icons.Rounded.EventNote),
    ClassSubjects("class_subjects", Icons.Rounded.AutoStories),
    Timetable("timetable", Icons.Rounded.CalendarMonth),
    Notices("notices", Icons.Rounded.Campaign),
    Staff("staff", Icons.Rounded.Badge),
    Reports("reports", Icons.Rounded.PictureAsPdf),
    Settings("settings", Icons.Rounded.Settings),
    AboutEms("about_ems", Icons.Rounded.Info)
}

/**
 * Displays the EMS / custom institution logo without cropping edges using ContentScale.Fit
 * and proportional internal safe padding.
 */
@Composable
fun AcademyLogoAvatar(logoPath: String?, contentDescription: String, sizeDp: Int) {
    val reqPx = (sizeDp * 3).coerceIn(128, 384)
    val customBitmap = rememberSafeFileBitmap(logoPath, maxSizePx = reqPx)
    val defaultBitmap = rememberSafeResourceBitmap(R.drawable.ems_logo, maxSizePx = reqPx)
    val activeBitmap = customBitmap ?: defaultBitmap
    val shape = RoundedCornerShape((sizeDp * 0.26f).coerceIn(10f, 24f).dp)
    val innerPadding = (sizeDp * 0.09f).coerceIn(4f, 10f).dp
    val containerBrush = if (customBitmap != null) {
        Brush.linearGradient(listOf(Color.White, Color(0xFFF1F5F9)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF1B73F5), Color(0xFF4D2ED9)))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(shape)
            .background(containerBrush)
            .border(1.2.dp, Color.White.copy(alpha = 0.55f), shape)
            .padding(innerPadding)
    ) {
        if (activeBitmap != null) {
            Image(
                bitmap = activeBitmap.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = "EMS",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IgniteAcademyRoot(
    viewModel: AcademyViewModel,
    state: AcademyUiState
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.feedbackMessage) {
        state.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    AnimatedContent(targetState = state.authStage, label = "auth_stage") { stage ->
        when (stage) {
            AuthStage.SPLASH -> SplashScreen(
                academyName = state.activeAcademy.name,
                logoPath = state.activeAcademy.logoPath
            )
            AuthStage.FIRST_RUN_SETUP -> FirstRunSetupScreen(
                snackbarHostState = snackbarHostState,
                pendingInitialRecoveryKey = state.pendingInitialRecoveryKey,
                onCreatePin = { pin, confirm, question, answer ->
                    viewModel.setupAdminPin(pin, confirm, question, answer)
                },
                onAcknowledgeRecoveryKey = { viewModel.acknowledgeInitialRecoveryKey() }
            )
            AuthStage.LOCKED -> LockScreen(
                academyName = state.activeAcademy.name,
                logoPath = state.activeAcademy.logoPath,
                biometricLockEnabled = state.settings.biometricLockEnabled,
                recoveryQuestion = state.settings.recoveryQuestion,
                hasRecoveryQuestion = state.settings.recoveryQuestion.isNotBlank() && state.settings.recoveryAnswerHash.isNotBlank(),
                hasRecoveryKey = state.settings.recoveryKeyHash.isNotBlank(),
                recoveryVerifiedMethod = state.recoveryVerifiedMethod,
                recoveryDialogError = state.recoveryDialogError,
                snackbarHostState = snackbarHostState,
                onLogin = { pin -> viewModel.login(pin) },
                onBiometricSuccess = { viewModel.unlockWithBiometric() },
                onBiometricError = { err -> viewModel.reportBiometricError(err) },
                onVerifyRecovery = { method, secret -> viewModel.verifyRecoverySecret(method, secret) },
                onVerifyBiometricRecovery = { viewModel.markBiometricRecoveryVerified() },
                onResetPassword = { newPin, confirmPin, onSuccess ->
                    viewModel.resetPasswordViaRecovery(newPin, confirmPin, onSuccess)
                },
                onCancelRecovery = { viewModel.clearRecoveryFlow() }
            )
            AuthStage.UNLOCKED -> MainAcademyShell(
                viewModel = viewModel,
                state = state,
                snackbarHostState = snackbarHostState
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainAcademyShell(
    viewModel: AcademyViewModel,
    state: AcademyUiState,
    snackbarHostState: SnackbarHostState
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AcademyRoute.Dashboard.route

    fun labelFor(route: AcademyRoute): String = when (route) {
        AcademyRoute.Dashboard -> strings.dashboard
        AcademyRoute.Students -> strings.students
        AcademyRoute.Attendance -> strings.attendance
        AcademyRoute.Fees -> strings.fees
        AcademyRoute.Results -> strings.results
        AcademyRoute.StudyPlanner -> strings.studyPlanner
        AcademyRoute.ClassSubjects -> strings.curriculumSubjects
        AcademyRoute.Timetable -> strings.timetable
        AcademyRoute.Notices -> strings.notices
        AcademyRoute.Staff -> strings.staff
        AcademyRoute.Reports -> strings.reports
        AcademyRoute.Settings -> strings.settings
        AcademyRoute.AboutEms -> strings.aboutEms
    }

    fun bottomNavLabelFor(route: AcademyRoute): String = when (route) {
        AcademyRoute.Dashboard -> strings.navHome
        AcademyRoute.Students -> strings.students
        AcademyRoute.StudyPlanner -> strings.navPlanner
        AcademyRoute.Fees -> strings.fees
        AcademyRoute.Results -> strings.navResults
        else -> labelFor(route)
    }

    val bottomTabs = listOf(
        AcademyRoute.Dashboard,
        AcademyRoute.Students,
        AcademyRoute.StudyPlanner,
        AcademyRoute.Fees,
        AcademyRoute.Results
    )

    val academicRoutes = listOf(
        AcademyRoute.Dashboard,
        AcademyRoute.Students,
        AcademyRoute.Attendance,
        AcademyRoute.Results,
        AcademyRoute.StudyPlanner,
        AcademyRoute.ClassSubjects,
        AcademyRoute.Timetable
    )
    val operationsRoutes = listOf(
        AcademyRoute.Fees,
        AcademyRoute.Staff,
        AcademyRoute.Notices,
        AcademyRoute.Reports
    )
    val systemRoutes = listOf(
        AcademyRoute.Settings,
        AcademyRoute.AboutEms
    )

    fun navigateTo(route: String) {
        viewModel.touchActivity()
        navController.navigate(route) {
            popUpTo(AcademyRoute.Dashboard.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val isDark = LocalIsDarkTheme.current
    val drawerContainerColor = if (isDark) Color(0xFF0B1224).copy(alpha = 0.96f) else Color(0xFFF8FAFF).copy(alpha = 0.96f)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = drawerContainerColor,
                drawerContentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .width(304.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
            ) {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(20.dp),
                    accentTint = MaterialTheme.colorScheme.primary,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AcademyLogoAvatar(
                            logoPath = state.activeAcademy.logoPath,
                            contentDescription = state.activeAcademy.name,
                            sizeDp = 52
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = state.activeAcademy.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "EMS v7.0 • ${state.activeAcademy.currency}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                DrawerSectionGroup(
                    destinations = academicRoutes,
                    currentRoute = currentRoute,
                    isDark = isDark,
                    labelFor = ::labelFor,
                    onSelect = { dest ->
                        scope.launch { drawerState.close() }
                        navigateTo(dest.route)
                    }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFE2E8F0)
                )
                DrawerSectionGroup(
                    destinations = operationsRoutes,
                    currentRoute = currentRoute,
                    isDark = isDark,
                    labelFor = ::labelFor,
                    onSelect = { dest ->
                        scope.launch { drawerState.close() }
                        navigateTo(dest.route)
                    }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFE2E8F0)
                )
                DrawerSectionGroup(
                    destinations = systemRoutes,
                    currentRoute = currentRoute,
                    isDark = isDark,
                    labelFor = ::labelFor,
                    onSelect = { dest ->
                        scope.launch { drawerState.close() }
                        navigateTo(dest.route)
                    }
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFE2E8F0)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(20.dp)) },
                    label = {
                        Text(
                            strings.logout,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.logout()
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = Color.Transparent,
                        unselectedIconColor = CrimsonDanger,
                        unselectedTextColor = CrimsonDanger
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
                Spacer(Modifier.height(10.dp))
            }
        }
    ) {
        LiquidBackground {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    val activeTitle = AcademyRoute.entries
                        .firstOrNull { currentRoute.startsWith(it.route) }
                        ?.let(::labelFor) ?: state.activeAcademy.name
                    LiquidGlassTopBar(
                        title = activeTitle,
                        subtitle = state.activeAcademy.name,
                        isDarkMode = state.settings.isDarkMode,
                        isExportingPdf = state.isExportingPdf,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onToggleTheme = { viewModel.toggleDarkMode() }
                    )
                },
                bottomBar = {
                    LiquidGlassBottomBar(
                        items = bottomTabs.map { tab ->
                            LiquidNavItem(
                                route = tab.route,
                                label = bottomNavLabelFor(tab),
                                icon = tab.icon
                            )
                        },
                        currentRoute = currentRoute,
                        onSelect = ::navigateTo
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = innerPadding.calculateTopPadding())
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = AcademyRoute.Dashboard.route,
                        enterTransition = { fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 32 } },
                        exitTransition = { fadeOut(tween(150)) }
                    ) {
                        composable(AcademyRoute.Dashboard.route) {
                            DashboardScreen(
                                state = state,
                                onNavigate = ::navigateTo,
                                onOpenStudent = { id -> navigateTo("student_profile/$id") }
                            )
                        }
                        composable(AcademyRoute.Students.route) {
                            StudentsScreen(
                                state = state,
                                viewModel = viewModel,
                                onOpenProfile = { id -> navigateTo("student_profile/$id") }
                            )
                        }
                        composable(
                            route = "student_profile/{studentId}",
                            arguments = listOf(navArgument("studentId") { type = NavType.LongType })
                        ) { backStack ->
                            val studentId = backStack.arguments?.getLong("studentId") ?: 0L
                            StudentProfileScreen(
                                studentId = studentId,
                                state = state,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(AcademyRoute.Attendance.route) {
                            AttendanceScreen(state = state, viewModel = viewModel)
                        }
                        composable(AcademyRoute.Fees.route) {
                            FeesScreen(state = state, viewModel = viewModel)
                        }
                        composable(AcademyRoute.Results.route) {
                            ExamsResultsScreen(state = state, viewModel = viewModel)
                        }
                        composable(AcademyRoute.StudyPlanner.route) {
                            StudyPlannerScreen(state = state, viewModel = viewModel)
                        }
                        composable(AcademyRoute.ClassSubjects.route) {
                            ClassSubjectsScreen(state = state, viewModel = viewModel)
                        }
                        composable(AcademyRoute.Timetable.route) {
                            TimetableScreen(state = state, viewModel = viewModel)
                        }
                        composable(AcademyRoute.Notices.route) {
                            NoticesScreen(state = state, viewModel = viewModel)
                        }
                        composable(AcademyRoute.Staff.route) {
                            StaffScreen(state = state, viewModel = viewModel)
                        }
                        composable(AcademyRoute.Reports.route) {
                            ReportsScreen(state = state, viewModel = viewModel)
                        }
                        composable(AcademyRoute.Settings.route) {
                            SettingsScreen(
                                state = state,
                                viewModel = viewModel,
                                onOpenAbout = { navigateTo(AcademyRoute.AboutEms.route) }
                            )
                        }
                        composable(AcademyRoute.AboutEms.route) {
                            AboutEmsScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerSectionGroup(
    destinations: List<AcademyRoute>,
    currentRoute: String,
    isDark: Boolean,
    labelFor: (AcademyRoute) -> String,
    onSelect: (AcademyRoute) -> Unit
) {
    val brand = LocalBrandPalette.current
    val activeBrush = if (isDark) {
        Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF4F46E5)))
    } else {
        Brush.linearGradient(listOf(brand.primary, brand.secondary))
    }
    val itemShape = RoundedCornerShape(14.dp)

    destinations.forEach { dest ->
        val isSelected = currentRoute.startsWith(dest.route)
        val iconTint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        val labelColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp)
                .clip(itemShape)
                .then(
                    if (isSelected) {
                        Modifier
                            .background(activeBrush)
                            .border(1.dp, Color.White.copy(alpha = 0.35f), itemShape)
                    } else {
                        Modifier.background(Color.Transparent)
                    }
                )
                .clickable { onSelect(dest) }
                .padding(horizontal = 14.dp, vertical = 11.dp)
        ) {
            Icon(
                imageVector = dest.icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = labelFor(dest),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

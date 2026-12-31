package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.TtsSpeaker
import com.example.ui.AppDestination
import com.example.ui.VlpUiState
import com.example.ui.VlpViewModel
import com.example.ui.components.StatusBannerBar
import com.example.ui.screens.ApprovalScreen
import com.example.ui.screens.BoardScreen
import com.example.ui.screens.ChunksQaScreen
import com.example.ui.screens.HealthScreen
import com.example.ui.screens.PlannerBatchScreen
import com.example.ui.screens.PrepScreen
import com.example.ui.screens.QuotaScreen
import com.example.ui.screens.SourcesLibraryScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.StudioSettingsDialog
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VlpColors
import com.example.ui.theme.VlpTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as VlpApplication
        setContent {
            val viewModel: VlpViewModel = viewModel(
                factory = VlpViewModel.Factory(app.repository, app.preferencesRepository),
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val healthChecks by viewModel.healthChecks.collectAsStateWithLifecycle()
            val isDark = state.prefs.darkTheme

            LaunchedEffect(isDark) {
                if (isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                    )
                }
            }

            VlpTheme(darkTheme = isDark) {
                VlpStudioShell(
                    state = state,
                    healthChecks = healthChecks,
                    viewModel = viewModel,
                )
            }
        }
    }
}

private data class NavEntry(
    val destination: AppDestination,
    val icon: ImageVector,
    val section: String,
    val shortLabel: String,
)

private val AllNavEntries = listOf(
    NavEntry(AppDestination.STUDIO, Icons.Outlined.AutoAwesome, "CREATE", "Studio"),
    NavEntry(AppDestination.PREP, Icons.Outlined.EditNote, "CREATE", "Prep"),
    NavEntry(AppDestination.PLANNER, Icons.Outlined.CalendarMonth, "CREATE", "Planner"),
    NavEntry(AppDestination.BATCH, Icons.Outlined.ViewAgenda, "CREATE", "Batch"),
    NavEntry(AppDestination.BOARD, Icons.Outlined.Dashboard, "REVIEW", "Board"),
    NavEntry(AppDestination.CHUNKS, Icons.Outlined.MovieFilter, "REVIEW", "Chunks"),
    NavEntry(AppDestination.APPROVAL, Icons.AutoMirrored.Outlined.FactCheck, "REVIEW", "Approval"),
    NavEntry(AppDestination.SOURCES, Icons.Outlined.FolderOpen, "SYSTEM", "Sources"),
    NavEntry(AppDestination.QUOTA, Icons.Outlined.CloudUpload, "SYSTEM", "Quota"),
    NavEntry(AppDestination.HEALTH, Icons.Outlined.HealthAndSafety, "SYSTEM", "Health"),
)

private val BottomBarDestinations = listOf(
    AppDestination.STUDIO,
    AppDestination.BOARD,
    AppDestination.CHUNKS,
    AppDestination.APPROVAL,
    AppDestination.PREP,
)

@Composable
private fun VlpStudioShell(
    state: VlpUiState,
    healthChecks: List<com.example.data.HealthCheckItem>,
    viewModel: VlpViewModel,
) {
    val context = LocalContext.current
    val ttsSpeaker = remember(context) { TtsSpeaker(context) }
    DisposableEffect(ttsSpeaker) {
        onDispose { ttsSpeaker.release() }
    }

    var currentDestName by rememberSaveable { mutableStateOf(AppDestination.STUDIO.name) }
    val currentDest = remember(currentDestName) {
        runCatching { AppDestination.valueOf(currentDestName) }.getOrDefault(AppDestination.STUDIO)
    }
    var showSettings by remember { mutableStateOf(false) }

    val navigateTo: (AppDestination) -> Unit = { dest ->
        currentDestName = dest.name
        viewModel.clearBanner()
    }

    BackHandler(enabled = currentDest != AppDestination.STUDIO) {
        navigateTo(AppDestination.STUDIO)
    }

    val c = VlpColors.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
    ) {
        val isWide = maxWidth >= 840.dp

        val mainContent: @Composable () -> Unit = {
            Scaffold(
                containerColor = c.bg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    VlpTopBar(
                        currentDest = currentDest,
                        isDark = state.prefs.darkTheme,
                        showMenuButton = !isWide,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onToggleTheme = { viewModel.toggleTheme() },
                        onRefresh = { viewModel.refreshHealthChecks() },
                        onOpenSettings = { showSettings = true },
                    )
                },
                bottomBar = {
                    if (!isWide) {
                        VlpBottomBar(
                            currentDest = currentDest,
                            onSelect = navigateTo,
                        )
                    }
                },
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(c.bg),
                ) {
                    val banner = state.statusBanner
                    if (banner != null) {
                        StatusBannerBar(
                            message = banner,
                            isError = state.isBannerError,
                            onDismiss = { viewModel.clearBanner() },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (currentDest) {
                            AppDestination.STUDIO -> StudioScreen(
                                state = state,
                                viewModel = viewModel,
                                ttsSpeaker = ttsSpeaker,
                                onOpenPrep = { epKey ->
                                    viewModel.selectEpisode(epKey)
                                    navigateTo(AppDestination.PREP)
                                },
                                onOpenApproval = { epKey ->
                                    viewModel.selectEpisode(epKey)
                                    navigateTo(AppDestination.APPROVAL)
                                },
                            )
                            AppDestination.BOARD -> BoardScreen(
                                state = state,
                                viewModel = viewModel,
                                onOpenApproval = { epKey ->
                                    viewModel.selectEpisode(epKey)
                                    navigateTo(AppDestination.APPROVAL)
                                },
                                onOpenChunks = { epKey ->
                                    viewModel.selectEpisode(epKey)
                                    navigateTo(AppDestination.CHUNKS)
                                },
                            )
                            AppDestination.CHUNKS -> ChunksQaScreen(
                                state = state,
                                viewModel = viewModel,
                            )
                            AppDestination.APPROVAL -> ApprovalScreen(
                                state = state,
                                viewModel = viewModel,
                                ttsSpeaker = ttsSpeaker,
                            )
                            AppDestination.PREP -> PrepScreen(
                                state = state,
                                viewModel = viewModel,
                                onMakeVideo = { epKey ->
                                    viewModel.runPipelineForEpisode(epKey)
                                    navigateTo(AppDestination.STUDIO)
                                },
                            )
                            AppDestination.PLANNER -> PlannerBatchScreen(
                                state = state,
                                viewModel = viewModel,
                                initialTab = 0,
                                onOpenPrep = { epKey ->
                                    viewModel.selectEpisode(epKey)
                                    navigateTo(AppDestination.PREP)
                                },
                            )
                            AppDestination.BATCH -> PlannerBatchScreen(
                                state = state,
                                viewModel = viewModel,
                                initialTab = 2,
                                onOpenPrep = { epKey ->
                                    viewModel.selectEpisode(epKey)
                                    navigateTo(AppDestination.PREP)
                                },
                            )
                            AppDestination.SOURCES -> SourcesLibraryScreen(
                                state = state,
                                viewModel = viewModel,
                            )
                            AppDestination.QUOTA -> QuotaScreen(
                                state = state,
                                viewModel = viewModel,
                            )
                            AppDestination.HEALTH -> HealthScreen(
                                checks = healthChecks,
                                onRefresh = { viewModel.refreshHealthChecks() },
                            )
                        }
                    }
                }
            }
        }

        if (isWide) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(248.dp),
                        drawerContainerColor = c.bgSidebar,
                        drawerContentColor = c.text,
                    ) {
                        VlpSidebarContent(
                            currentDest = currentDest,
                            onSelect = navigateTo,
                        )
                    }
                },
                content = mainContent,
            )
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(276.dp),
                        drawerContainerColor = c.bgSidebar,
                        drawerContentColor = c.text,
                    ) {
                        VlpSidebarContent(
                            currentDest = currentDest,
                            onSelect = { dest ->
                                navigateTo(dest)
                                scope.launch { drawerState.close() }
                            },
                        )
                    }
                },
                content = mainContent,
            )
        }
    }

    if (showSettings) {
        StudioSettingsDialog(
            state = state,
            viewModel = viewModel,
            onDismiss = { showSettings = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VlpTopBar(
    currentDest: AppDestination,
    isDark: Boolean,
    showMenuButton: Boolean,
    onOpenDrawer: () -> Unit,
    onToggleTheme: () -> Unit,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val c = VlpColors.current
    Column(modifier = Modifier.background(c.bgSidebar)) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = c.bgSidebar,
                titleContentColor = c.text,
                navigationIconContentColor = c.text,
                actionIconContentColor = c.textMuted,
            ),
            windowInsets = WindowInsets.statusBars,
            navigationIcon = {
                if (showMenuButton) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("open_drawer_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = "Open navigation menu",
                        )
                    }
                }
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (showMenuButton) {
                        BrandBadge()
                    }
                    Column {
                        Text(
                            text = currentDest.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = c.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "VLP Studio · local-first",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            color = c.textSubtle,
                            maxLines = 1,
                        )
                    }
                }
            },
            actions = {
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("toggle_theme_btn"),
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = if (isDark) "Switch to Chai Light theme" else "Switch to Chai Dark theme",
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("refresh_health_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh status",
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("studio_settings_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Studio defaults",
                    )
                }
            },
        )
        HorizontalDivider(color = c.border, thickness = 1.dp)
    }
}

@Composable
private fun BrandBadge() {
    val c = VlpColors.current
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(c.accent),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "V",
            color = c.onAccent,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
        )
    }
}

@Composable
private fun VlpSidebarContent(
    currentDest: AppDestination,
    onSelect: (AppDestination) -> Unit,
) {
    val c = VlpColors.current
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .background(c.bgSidebar)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
        ) {
            BrandBadge()
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.text,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Chai Workspace",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSubtle,
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = c.border)
        Spacer(Modifier.height(10.dp))

        val sections = listOf("CREATE", "REVIEW", "SYSTEM")
        sections.forEach { section ->
            Text(
                text = section,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = c.textSubtle,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 10.dp, top = 8.dp, bottom = 4.dp),
            )
            AllNavEntries.filter { it.section == section }.forEach { entry ->
                val selected = currentDest == entry.destination
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) c.bgHover else c.bgSidebar,
                    border = if (selected) BorderStroke(1.dp, c.accent.copy(alpha = 0.45f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelect(entry.destination) }
                        .testTag("drawer_nav_${entry.destination.route}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = entry.icon,
                            contentDescription = null,
                            tint = if (selected) c.accent else c.textMuted,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = entry.destination.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) c.text else c.textMuted,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = c.bgElevated,
            border = BorderStroke(1.dp, c.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "Local Terminal Gate",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.warning,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Signoff, approval & upload remain locked to terminal commands.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSubtle,
                )
            }
        }
    }
}

@Composable
private fun VlpBottomBar(
    currentDest: AppDestination,
    onSelect: (AppDestination) -> Unit,
) {
    val c = VlpColors.current
    Column(modifier = Modifier.background(c.bgSidebar)) {
        HorizontalDivider(color = c.border, thickness = 1.dp)
        NavigationBar(
            containerColor = c.bgSidebar,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars,
        ) {
            BottomBarDestinations.forEach { dest ->
                val entry = AllNavEntries.first { it.destination == dest }
                val selected = currentDest == dest
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(dest) },
                    icon = {
                        Icon(
                            imageVector = entry.icon,
                            contentDescription = dest.label,
                        )
                    },
                    label = {
                        Text(
                            text = entry.shortLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = c.accent,
                        selectedTextColor = c.text,
                        unselectedIconColor = c.textMuted,
                        unselectedTextColor = c.textMuted,
                        indicatorColor = c.bgHover,
                    ),
                    modifier = Modifier.testTag("bottom_nav_${dest.route}"),
                )
            }
        }
    }
}

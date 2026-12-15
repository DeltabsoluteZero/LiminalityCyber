package com.example.ui.navigation

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.AppContainer
import com.example.R
import com.example.data.repository.VulnerabilityRepository
import com.example.ui.components.AnimatedRadarGlyph
import com.example.ui.screens.CheckScreen
import com.example.ui.screens.DossierScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.NeutralGray
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.viewmodel.CheckViewModel
import com.example.ui.viewmodel.DossierViewModel
import com.example.ui.viewmodel.WatchlistViewModel

object Routes {
    const val CHECK = "check"
    const val WATCHLIST = "watchlist"
    const val DOSSIER_PATTERN = "dossier/{vulnId}?pkg={pkg}&eco={eco}&ver={ver}"

    fun dossierRoute(
        vulnId: String,
        pkg: String? = null,
        eco: String? = null,
        ver: String? = null
    ): String {
        val encodedId = Uri.encode(vulnId)
        val encodedPkg = Uri.encode(pkg.orEmpty())
        val encodedEco = Uri.encode(eco.orEmpty())
        val encodedVer = Uri.encode(ver.orEmpty())
        return "dossier/$encodedId?pkg=$encodedPkg&eco=$encodedEco&ver=$encodedVer"
    }
}

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_DESTINATIONS = listOf(
    NavDestinationItem(
        route = Routes.CHECK,
        labelRes = R.string.nav_check,
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield,
        testTag = "nav_tab_check"
    ),
    NavDestinationItem(
        route = Routes.WATCHLIST,
        labelRes = R.string.nav_watchlist,
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_tab_watchlist"
    )
)

private data class DossierTarget(
    val vulnId: String,
    val pkg: String? = null,
    val eco: String? = null,
    val ver: String? = null
)

@Composable
fun LiminalityApp(container: AppContainer) {
    val repository = container.repository
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val checkViewModel: CheckViewModel = viewModel(
        factory = simpleFactory { CheckViewModel(repository) }
    )
    val watchlistViewModel: WatchlistViewModel = viewModel(
        factory = simpleFactory { WatchlistViewModel(repository) }
    )

    var expandedSelectedDossier by remember { mutableStateOf<DossierTarget?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        val isExpanded = maxWidth >= 840.dp
        val isMedium = maxWidth >= 600.dp

        val openDossier: (String, String?, String?, String?) -> Unit = { id, pkg, eco, ver ->
            if (isExpanded) {
                expandedSelectedDossier = DossierTarget(id, pkg, eco, ver)
            } else {
                navController.navigate(Routes.dossierRoute(id, pkg, eco, ver))
            }
        }

        val navigateTopTab: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(Routes.CHECK) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        val showTopNav = currentRoute in listOf(Routes.CHECK, Routes.WATCHLIST)

        Scaffold(
            containerColor = PureBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!isMedium && showTopNav) {
                    Column {
                        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                        NavigationBar(
                            containerColor = PureBlack,
                            tonalElevation = 0.dp
                        ) {
                            TOP_DESTINATIONS.forEach { dest ->
                                val selected = currentRoute == dest.route
                                val label = stringResource(dest.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PureBlack,
                                        selectedTextColor = PureWhite,
                                        indicatorColor = PureWhite,
                                        unselectedIconColor = NeutralGray,
                                        unselectedTextColor = NeutralGray
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isMedium && showTopNav) {
                    NavigationRail(
                        containerColor = SurfaceDark,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0))
                    ) {
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PureBlack,
                                    selectedTextColor = PureWhite,
                                    indicatorColor = PureWhite,
                                    unselectedIconColor = NeutralGray,
                                    unselectedTextColor = NeutralGray
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.CHECK
                    ) {
                        composable(Routes.CHECK) {
                            CheckScreen(
                                viewModel = checkViewModel,
                                onOpenDossier = { id, pkg, eco, ver ->
                                    openDossier(id, pkg, eco, ver)
                                }
                            )
                        }

                        composable(Routes.WATCHLIST) {
                            WatchlistScreen(
                                viewModel = watchlistViewModel,
                                onOpenDossier = { id -> openDossier(id, null, null, null) }
                            )
                        }

                        composable(
                            route = Routes.DOSSIER_PATTERN,
                            arguments = listOf(
                                navArgument("vulnId") { type = NavType.StringType },
                                navArgument("pkg") { type = NavType.StringType; nullable = true; defaultValue = "" },
                                navArgument("eco") { type = NavType.StringType; nullable = true; defaultValue = "" },
                                navArgument("ver") { type = NavType.StringType; nullable = true; defaultValue = "" }
                            )
                        ) { entry ->
                            val vulnId = entry.arguments?.getString("vulnId").orEmpty()
                            val pkg = entry.arguments?.getString("pkg")?.takeIf { it.isNotBlank() }
                            val eco = entry.arguments?.getString("eco")?.takeIf { it.isNotBlank() }
                            val ver = entry.arguments?.getString("ver")?.takeIf { it.isNotBlank() }

                            val dossierVm: DossierViewModel = viewModel(
                                key = "dossier_$vulnId",
                                factory = dossierFactory(vulnId, pkg, eco, ver, repository)
                            )

                            DossierScreen(
                                viewModel = dossierVm,
                                showBackButton = true,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }

                // Expanded Tablet / Foldable List-Detail Secondary Pane
                if (isExpanded && showTopNav) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(BorderSubtle)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                            .background(PureBlack)
                    ) {
                        val target = expandedSelectedDossier
                        if (target == null) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(32.dp),
                                color = SurfaceCard,
                                shape = MaterialTheme.shapes.large,
                                border = BorderStroke(1.dp, BorderSubtle)
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AnimatedRadarGlyph(modifier = Modifier.size(44.dp))
                                    Text(
                                        text = "Select a Vulnerability",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "Tap any vulnerability on the left to inspect its patch status, codename, and things to avoid.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeutralGray
                                    )
                                }
                            }
                        } else {
                            val dossierVm: DossierViewModel = viewModel(
                                key = "split_dossier_${target.vulnId}_${target.ver.orEmpty()}",
                                factory = dossierFactory(
                                    target.vulnId,
                                    target.pkg,
                                    target.eco,
                                    target.ver,
                                    repository
                                )
                            )
                            DossierScreen(
                                viewModel = dossierVm,
                                showBackButton = false,
                                onBack = { expandedSelectedDossier = null }
                            )
                        }
                    }
                }
            }
        }
    }
}

private inline fun <reified VM : ViewModel> simpleFactory(
    crossinline creator: () -> VM
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
}

private fun dossierFactory(
    vulnId: String,
    pkg: String?,
    eco: String?,
    ver: String?,
    repository: VulnerabilityRepository
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return DossierViewModel(
            vulnId = vulnId,
            sourcePackage = pkg,
            sourceEcosystem = eco,
            checkedVersion = ver,
            repository = repository
        ) as T
    }
}

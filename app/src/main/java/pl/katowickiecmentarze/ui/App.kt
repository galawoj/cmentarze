package pl.katowickiecmentarze.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pl.katowickiecmentarze.data.Category
import pl.katowickiecmentarze.data.Repository
import pl.katowickiecmentarze.ui.theme.Palette

object Routes {
    const val INSURGENTS = "groby/powstancy"
    const val NOTABLES = "groby/zasluzeni"
    const val CEMETERIES = "cmentarze"
    const val GRAVE = "grob/{id}"
    const val CEMETERY = "cmentarz/{id}?grob={grob}"

    fun grave(id: String) = "grob/$id"
    fun cemetery(id: String, focusGrave: String? = null) =
        "cmentarz/$id" + (focusGrave?.let { "?grob=$it" } ?: "")
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.INSURGENTS, "Powstańcy", Icons.Outlined.MilitaryTech),
    Tab(Routes.NOTABLES, "Zasłużeni", Icons.Outlined.WorkspacePremium),
    Tab(Routes.CEMETERIES, "Cmentarze", Icons.Outlined.Map),
)

@Composable
fun CmentarzeApp() {
    val context = LocalContext.current
    val data = remember { Repository.load(context) }
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBar = tabs.any { it.route == route }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { if (showBar) BottomBar(nav, route) },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.INSURGENTS,
            modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            composable(Routes.INSURGENTS) {
                GraveListScreen(data, Category.Insurgents,
                    onOpen = { nav.navigate(Routes.grave(it.id)) },
                    onShowOnMap = { nav.navigate(Routes.cemetery(it.cemetery, it.id)) })
            }
            composable(Routes.NOTABLES) {
                GraveListScreen(data, Category.Notables,
                    onOpen = { nav.navigate(Routes.grave(it.id)) },
                    onShowOnMap = { nav.navigate(Routes.cemetery(it.cemetery, it.id)) })
            }
            composable(Routes.CEMETERIES) {
                CemeteriesScreen(data, onOpen = { nav.navigate(Routes.cemetery(it.id)) })
            }
            composable(Routes.GRAVE, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                val grave = data.grave(entry.arguments!!.getString("id")!!)
                GraveDetailScreen(
                    data = data,
                    grave = grave,
                    onBack = { nav.popBackStack() },
                    onShowOnMap = { nav.navigate(Routes.cemetery(grave.cemetery, grave.id)) },
                )
            }
            composable(
                Routes.CEMETERY,
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType },
                    navArgument("grob") { type = NavType.StringType; nullable = true; defaultValue = null },
                ),
            ) { entry ->
                val cemetery = data.cemetery(entry.arguments!!.getString("id")!!)
                CemeteryMapScreen(
                    data = data,
                    cemetery = cemetery,
                    focusGraveId = entry.arguments?.getString("grob"),
                    onBack = { nav.popBackStack() },
                    onOpenGrave = { nav.navigate(Routes.grave(it.id)) },
                )
            }
        }
    }
}

@Composable
private fun BottomBar(nav: NavHostController, current: String?) {
    NavigationBar(containerColor = Palette.Slate, tonalElevation = 0.dp) {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = current == tab.route,
                onClick = {
                    nav.navigate(tab.route) {
                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Palette.Candle,
                    selectedTextColor = Palette.Candle,
                    indicatorColor = Palette.SlateRaised,
                    unselectedIconColor = Palette.StoneMuted,
                    unselectedTextColor = Palette.StoneMuted,
                ),
            )
        }
    }
}

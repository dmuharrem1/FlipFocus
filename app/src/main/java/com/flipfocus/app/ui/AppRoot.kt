package com.flipfocus.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.flipfocus.app.ui.home.HomeScreen
import com.flipfocus.app.ui.stats.StatsScreen
import com.flipfocus.app.ui.subjects.SubjectsScreen
import com.flipfocus.app.ui.theme.*

private enum class Tab(val route: String, val title: String, val icon: ImageVector) {
    Climb("climb", "Tırmanış", Icons.Filled.PlayArrow),
    Stats("stats", "İstatistik", Icons.Filled.DateRange),
    Mountains("mountains", "Dağlarım", Icons.AutoMirrored.Filled.List)
}

@Composable
fun AppRoot() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route ?: Tab.Climb.route

    Box(Modifier.fillMaxSize().background(Ground)) {
        NavHost(nav, startDestination = Tab.Climb.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.Climb.route) { HomeScreen() }
            composable(Tab.Stats.route) { StatsScreen() }
            composable(Tab.Mountains.route) { SubjectsScreen() }
        }

        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 40.dp, vertical = 12.dp)
                .fillMaxWidth()
                .clip(CircleShape)
                .background(Color(0xE61B2733))
                .border(0.8.dp, GlassBorder, CircleShape)
                .padding(6.dp)
        ) {
            Tab.entries.forEach { tab ->
                val selected = tab.route == current
                Column(
                    Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (selected) Color.White.copy(alpha = 0.12f) else Color.Transparent)
                        .clickable {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        tab.icon,
                        contentDescription = tab.title,
                        tint = if (selected) Sand else Mist,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(tab.title, color = if (selected) Sand else Mist, fontSize = 11.sp)
                }
            }
        }
    }
}
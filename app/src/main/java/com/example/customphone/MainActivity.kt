package com.example.customphone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.customphone.calculator.CalculatorScreen
import com.example.customphone.icons.IconChangerScreen
import com.example.customphone.icons.IconChangerSession
import com.example.customphone.launcher.HomeScreen
import com.example.customphone.theme.CustomPhoneTheme
import com.example.customphone.widgets.WidgetMakerScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CustomPhoneTheme {
                AppRoot()
            }
        }
    }
}

private data class NavItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val items = remember {
        listOf(
            NavItem("home", "Рабочий стол", Icons.Rounded.Home),
            NavItem("icons", "Иконки", Icons.Rounded.Palette),
            NavItem("widgets", "Виджеты", Icons.Rounded.Widgets),
            NavItem("calc", "Калькулятор", Icons.Rounded.Calculate)
        )
    }
    var selectedRoute by remember { mutableStateOf("home") }

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEach { item ->
                    NavigationBarItem(
                        selected = selectedRoute == item.route,
                        onClick = {
                            selectedRoute = item.route
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") {
                HomeScreen(onCustomizeIcon = { pkg ->
                    IconChangerSession.preselectedPackage = pkg
                    selectedRoute = "icons"
                    navController.navigate("icons")
                })
            }
            composable("icons") { IconChangerScreen() }
            composable("widgets") { WidgetMakerScreen() }
            composable("calc") { CalculatorScreen() }
        }
    }
}

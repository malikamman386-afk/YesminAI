
package com.yesmin.ai.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.yesmin.ai.ui.chat.ChatScreen
import com.yesmin.ai.ui.coding.CodingScreen
import com.yesmin.ai.ui.home.HomeScreen
import com.yesmin.ai.ui.phone.PhoneControlScreen
import com.yesmin.ai.ui.settings.SettingsScreen
import com.yesmin.ai.ui.viewmodel.YesminViewModel

enum class Dest(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home),
    CHAT("chat", "AI Chat", Icons.AutoMirrored.Filled.Chat),
    PHONE("phone", "Phone", Icons.Filled.PhoneAndroid),
    CODING("coding", "Coding", Icons.Filled.Code),
    SETTINGS("settings", "Settings", Icons.Filled.Settings)
}

@Composable
fun YesminRoot(vm: YesminViewModel) {

    val nav = rememberNavController()

    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    fun go(route: String) {
        nav.navigate(route) {
            popUpTo(nav.graph.findStartDestination().id) {
                saveState = true
            }

            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {

                Dest.entries.forEach { dest ->

                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = {
                            go(dest.route)
                        },
                        icon = {
                            Icon(
                                dest.icon,
                                contentDescription = dest.label
                            )
                        },
                        label = {
                            Text(dest.label)
                        }
                    )
                }
            }
        }
    ) { inner ->

        NavHost(
            navController = nav,
            startDestination = Dest.HOME.route,
            modifier = Modifier.padding(inner)
        ) {

            composable(Dest.HOME.route) {

                HomeScreen(
                    vm = vm,
                    onOpenChat = {
                        go(Dest.CHAT.route)
                    },
                    onOpenPhone = {
                        go(Dest.PHONE.route)
                    },
                    onOpenCoding = {
                        go(Dest.CODING.route)
                    }
                )
            }

            composable(Dest.CHAT.route) {
                ChatScreen(vm)
            }

            composable(Dest.PHONE.route) {
                PhoneControlScreen(vm)
            }

            composable(Dest.CODING.route) {
                CodingScreen()
            }

            composable(Dest.SETTINGS.route) {
                SettingsScreen(vm)
            }
        }
    }
}

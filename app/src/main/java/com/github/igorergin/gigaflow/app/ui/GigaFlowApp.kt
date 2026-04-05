package com.github.igorergin.gigaflow.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.github.igorergin.gigaflow.app.navigation.Screen
import com.github.igorergin.gigaflow.feature.auth.impl.presentation.login.LoginScreen
import com.github.igorergin.gigaflow.feature.auth.impl.presentation.login.LoginViewModel
import com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat.ChatScreen
import com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat.ChatViewModel
import com.github.igorergin.gigaflow.feature.chat.impl.presentation.chatlist.ChatListIntent
import com.github.igorergin.gigaflow.feature.chat.impl.presentation.chatlist.ChatListScreen
import com.github.igorergin.gigaflow.feature.chat.impl.presentation.chatlist.ChatListViewModel
import com.github.igorergin.gigaflow.feature.profile.impl.presentation.ProfileScreen
import com.github.igorergin.gigaflow.feature.profile.impl.presentation.ProfileViewModel
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GigaFlowApp() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val chatListViewModel: ChatListViewModel = hiltViewModel()
    val chatListState by chatListViewModel.state.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val gesturesEnabled = currentRoute != Screen.Auth.route

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = gesturesEnabled,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "GigaFlow",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = chatListState.searchQuery,
                    onValueChange = {
                        chatListViewModel.onIntent(ChatListIntent.SearchQueryChanged(it))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    placeholder = { Text("Поиск по чатам...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Поиск") },
                    trailingIcon = {
                        if (chatListState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                chatListViewModel.onIntent(ChatListIntent.SearchQueryChanged(""))
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Очистить")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large
                )

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(Modifier.height(8.dp))

                Screen.drawerItems.forEach { screen ->
                    NavigationDrawerItem(
                        icon = { Icon(screen.icon!!, contentDescription = screen.title) },
                        label = { Text(screen.title!!) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            scope.launch { drawerState.close() }
                            if (screen == Screen.NewChat) {
                                val newChatId = UUID.randomUUID().toString()
                                navController.navigate(Screen.Chat.createRoute(newChatId)) {
                                    popUpTo(Screen.ChatList.route)
                                }
                            } else {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (currentRoute != Screen.Auth.route && currentRoute?.startsWith("chat/") == false) {
                    val currentTitle =
                        Screen.drawerItems.find { it.route == currentRoute }?.title ?: "GigaFlow"
                    TopAppBar(
                        title = { Text(currentTitle) },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Открыть меню")
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Auth.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // 1. Авторизация
                composable(Screen.Auth.route) {
                    val viewModel: LoginViewModel = hiltViewModel()
                    LoginScreen(
                        viewModel = viewModel,
                        onNavigateToChats = {
                            navController.navigate(Screen.ChatList.route) {
                                popUpTo(Screen.Auth.route) {
                                    inclusive = true
                                }
                            }
                        }
                    )
                }

                // 2. Главная (Список чатов)
                composable(Screen.ChatList.route) {
                    ChatListScreen(
                        viewModel = chatListViewModel,
                        onNavigateToChat = { chatId ->
                            navController.navigate(Screen.Chat.createRoute(chatId))
                        }
                    )
                }

                // 3. Конкретный чат (принимает chatId в аргументы)
                composable(
                    route = Screen.Chat.route,
                    arguments = listOf(navArgument("chatId") { type = NavType.StringType })
                ) {
                    val viewModel: ChatViewModel = hiltViewModel()
                    ChatScreen(
                        viewModel = viewModel,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // 4. Изображения
                composable(Screen.Images.route) {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) { Text("Генерация изображений скоро появится...") }
                }

                // 5. Профиль
                composable(Screen.Profile.route) {
                    val viewModel: ProfileViewModel = hiltViewModel()
                    ProfileScreen(
                        viewModel = viewModel,
                        onNavigateToAuth = { navController.navigate(Screen.Auth.route) { popUpTo(0) } }
                    )
                }
            }
        }
    }
}
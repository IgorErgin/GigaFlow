package com.github.igorergin.gigaflow.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector


sealed class Screen(val route: String, val title: String? = null, val icon: ImageVector? = null) {

    data object Auth : Screen("auth")

    data object Chat : Screen("chat/{chatId}") {
        fun createRoute(chatId: String) = "chat/$chatId"
    }

    data object ChatList : Screen("chat_list", "Главная", Icons.Default.Home)
    data object NewChat : Screen("new_chat", "Новый чат", Icons.Default.Add)
    data object Images : Screen("images", "Изображения", Icons.Default.Image)
    data object Profile : Screen("profile", "Профиль", Icons.Default.Person)

    companion object {
        val drawerItems = listOf(ChatList, NewChat, Images, Profile)
    }
}
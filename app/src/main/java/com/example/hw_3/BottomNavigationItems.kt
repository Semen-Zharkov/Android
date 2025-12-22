package com.example.hw_3

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavigationItems (
    val route: String,
    val title: String? = null,
    val icon: ImageVector?=null
) {
    object Screen1 : BottomNavigationItems(
        route = "screen1",
        title = "Цитаты",
        icon = Icons.Filled.Message
    )
    object Screen2 : BottomNavigationItems(
        route = "screen2",
        title = "Добавить",
        icon = Icons.Outlined.AddCircle
    )
    object Favorites : BottomNavigationItems(
        route = "favorites_screen",
        title = "Избранное",
        icon = Icons.Filled.Favorite
    )
    object Profile : BottomNavigationItems(
        route = "profile",
        title = "Профиль",
        icon = Icons.Filled.Person
    )
}
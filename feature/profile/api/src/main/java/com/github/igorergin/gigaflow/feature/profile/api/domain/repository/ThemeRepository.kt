package com.github.igorergin.gigaflow.feature.profile.api.domain.repository

import kotlinx.coroutines.flow.StateFlow


interface ThemeRepository {
    val isDarkTheme: StateFlow<Boolean>
    suspend fun toggleTheme()
}
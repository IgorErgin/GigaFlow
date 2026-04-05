package com.github.igorergin.gigaflow.feature.profile.impl.data.repository

import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ThemeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeRepositoryImpl @Inject constructor() : ThemeRepository {

    private val _isDarkTheme = MutableStateFlow(false)
    override val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    override suspend fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }
}
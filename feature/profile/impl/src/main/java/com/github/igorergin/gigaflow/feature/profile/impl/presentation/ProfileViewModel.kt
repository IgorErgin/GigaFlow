package com.github.igorergin.gigaflow.feature.profile.impl.presentation

import androidx.lifecycle.viewModelScope
import com.github.igorergin.gigaflow.core.mvi.BaseViewModel
import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ThemeRepository
import com.github.igorergin.gigaflow.feature.profile.impl.domain.usecase.GetUserProfileUseCase
import com.github.igorergin.gigaflow.feature.profile.impl.domain.usecase.LogoutUseCase
import com.github.igorergin.gigaflow.feature.profile.impl.domain.usecase.UpdateUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val themeRepository: ThemeRepository,
    private val logoutUseCase: LogoutUseCase
) : BaseViewModel<ProfileState, ProfileIntent, ProfileEffect>(ProfileState()) {

    init {
        observeTheme()
        loadUserProfile()
    }

    override fun onIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.EditClicked -> updateState { copy(isEditing = true) }
            is ProfileIntent.NameChanged -> updateState { copy(name = intent.name) }
            is ProfileIntent.PhotoSelected -> updateState { copy(selectedPhotoUri = intent.uri) }
            is ProfileIntent.SaveClicked -> saveProfile()
            is ProfileIntent.LogoutClicked -> logout()
            is ProfileIntent.ThemeToggleClicked -> toggleTheme()
        }
    }

    private fun observeTheme() {
        themeRepository.isDarkTheme
            .onEach { isDark -> updateState { copy(isDarkTheme = isDark) } }
            .launchIn(viewModelScope)
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            updateState { copy(isLoading = true) }
            getUserProfileUseCase()
                .onSuccess { profile ->
                    updateState {
                        copy(
                            name = profile.name,
                            email = profile.email,
                            phone = profile.phone,
                            photoUrl = profile.photoUrl,
                            tokensCount = profile.tokensCount,
                            isLoading = false
                        )
                    }
                }
                .onFailure {
                    updateState { copy(isLoading = false) }
                    sendEffect(ProfileEffect.ShowSnackbar("Ошибка загрузки профиля"))
                }
        }
    }

    private fun saveProfile() {
        val state = currentState
        viewModelScope.launch {
            updateState { copy(isLoading = true) }
            updateUserProfileUseCase(newName = state.name, newPhotoUri = state.selectedPhotoUri)
                .onSuccess { updatedProfile ->
                    updateState {
                        copy(
                            isEditing = false,
                            isLoading = false,
                            photoUrl = updatedProfile.photoUrl,
                            selectedPhotoUri = null
                        )
                    }
                    sendEffect(ProfileEffect.ShowSnackbar("Профиль обновлен"))
                }
                .onFailure { e ->
                    updateState { copy(isLoading = false) }
                    sendEffect(ProfileEffect.ShowSnackbar("Ошибка: ${e.message}"))
                }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            sendEffect(ProfileEffect.NavigateToAuth)
        }
    }

    private fun toggleTheme() {
        viewModelScope.launch {
            themeRepository.toggleTheme()
        }
    }
}
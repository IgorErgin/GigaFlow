package com.github.igorergin.gigaflow.feature.profile.impl.presentation

import com.github.igorergin.gigaflow.core.mvi.UiEffect

sealed interface ProfileEffect : UiEffect {
    data class ShowSnackbar(val message: String) : ProfileEffect
    data object NavigateToAuth : ProfileEffect
}
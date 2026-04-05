package com.github.igorergin.gigaflow.feature.profile.impl.presentation

import android.net.Uri
import androidx.compose.runtime.Immutable
import com.github.igorergin.gigaflow.core.mvi.UiState

@Immutable
data class ProfileState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String? = null,
    val selectedPhotoUri: Uri? = null,
    val tokensCount: Int = 0,
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val isDarkTheme: Boolean = false
) : UiState

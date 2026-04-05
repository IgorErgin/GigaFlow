package com.github.igorergin.gigaflow.feature.profile.impl.presentation

import android.net.Uri
import com.github.igorergin.gigaflow.core.mvi.UiIntent

sealed interface ProfileIntent : UiIntent {
    data object EditClicked : ProfileIntent
    data object SaveClicked : ProfileIntent
    data object LogoutClicked : ProfileIntent
    data object ThemeToggleClicked : ProfileIntent
    data class NameChanged(val name: String) : ProfileIntent
    data class PhotoSelected(val uri: Uri?) : ProfileIntent
}
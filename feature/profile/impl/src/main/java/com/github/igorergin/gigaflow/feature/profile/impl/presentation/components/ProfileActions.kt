package com.github.igorergin.gigaflow.feature.profile.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.igorergin.gigaflow.feature.profile.impl.R
import com.github.igorergin.gigaflow.feature.profile.impl.presentation.ProfileIntent
import com.github.igorergin.gigaflow.feature.profile.impl.presentation.ProfileState

@Composable
fun ProfileActions(
    state: ProfileState,
    onIntent: (ProfileIntent) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.isEditing) {
            Button(
                onClick = { onIntent(ProfileIntent.SaveClicked) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(R.string.profile_button_save))
                }
            }
        } else {
            Button(
                onClick = { onIntent(ProfileIntent.EditClicked) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.profile_button_edit))
            }
        }

        OutlinedButton(
            onClick = { onIntent(ProfileIntent.LogoutClicked) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Icon(Icons.Default.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.profile_button_logout))
        }
    }
}
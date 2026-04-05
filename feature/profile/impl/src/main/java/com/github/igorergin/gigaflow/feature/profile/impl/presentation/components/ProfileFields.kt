package com.github.igorergin.gigaflow.feature.profile.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.igorergin.gigaflow.feature.profile.impl.R
import com.github.igorergin.gigaflow.feature.profile.impl.presentation.ProfileIntent
import com.github.igorergin.gigaflow.feature.profile.impl.presentation.ProfileState

@Composable
fun ProfileFields(
    state: ProfileState,
    onIntent: (ProfileIntent) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = state.name,
            onValueChange = { onIntent(ProfileIntent.NameChanged(it)) },
            label = { Text(stringResource(R.string.profile_label_name)) },
            readOnly = !state.isEditing,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) }
        )

        OutlinedTextField(
            value = state.email,
            onValueChange = { },
            label = { Text(stringResource(R.string.profile_label_email)) },
            readOnly = true,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) }
        )

        if (state.phone.isNotBlank()) {
            OutlinedTextField(
                value = state.phone,
                onValueChange = { },
                label = { Text(stringResource(R.string.profile_label_phone)) },
                readOnly = true,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) }
            )
        }
    }
}
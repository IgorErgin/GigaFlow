package com.github.igorergin.gigaflow.feature.profile.api.domain.repository

import android.net.Uri

interface ProfileImageStorage {
    suspend fun saveImage(userId: String, localUri: Uri): Result<Uri>
}
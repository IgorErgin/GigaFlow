package com.github.igorergin.gigaflow.feature.profile.api.domain.repository

import android.net.Uri
import com.github.igorergin.gigaflow.feature.profile.api.domain.model.UserProfile

interface ProfileRepository {

    suspend fun getUserProfile(): Result<UserProfile>


    suspend fun updateProfile(newName: String, newPhotoUri: Uri?): Result<UserProfile>


    suspend fun logout(): Result<Unit>
}
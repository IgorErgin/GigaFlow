package com.github.igorergin.gigaflow.feature.profile.impl.domain.usecase

import android.net.Uri
import com.github.igorergin.gigaflow.feature.profile.api.domain.model.UserProfile
import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ProfileImageStorage
import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class UpdateUserProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val imageStorage: ProfileImageStorage
) {
    suspend operator fun invoke(newName: String, newPhotoUri: Uri?): Result<UserProfile> {
        return try {
            val remoteUri = if (newPhotoUri != null) {
                val user = profileRepository.getUserProfile().getOrThrow()

                imageStorage.saveImage(userId = user.id, localUri = newPhotoUri).getOrThrow()
            } else {
                null
            }

            profileRepository.updateProfile(newName = newName, newPhotoUri = remoteUri)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }
}
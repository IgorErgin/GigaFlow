package com.github.igorergin.gigaflow.feature.profile.impl.data.repository

import android.net.Uri
import com.github.igorergin.gigaflow.core.common.dispatchers.CoroutineDispatchers
import com.github.igorergin.gigaflow.feature.profile.api.domain.model.UserProfile
import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ProfileRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val dispatchers: CoroutineDispatchers
) : ProfileRepository {

    override suspend fun getUserProfile(): Result<UserProfile> = withContext(dispatchers.io) {
        val user = firebaseAuth.currentUser
            ?: return@withContext Result.failure(Exception("Not authorized"))

        try {
            val profile = UserProfile(
                id = user.uid,
                name = user.displayName ?: "Пользователь",
                email = user.email ?: "",
                phone = user.phoneNumber ?: "",
                photoUrl = user.photoUrl?.toString(),
                tokensCount = 15000
            )
            Result.success(profile)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(newName: String, newPhotoUri: Uri?): Result<UserProfile> =
        withContext(dispatchers.io) {
            val user = firebaseAuth.currentUser
                ?: return@withContext Result.failure(Exception("Not authorized"))

            try {
                val profileUpdates = userProfileChangeRequest {
                    displayName = newName
                    newPhotoUri?.let { photoUri = it }
                }

                user.updateProfile(profileUpdates).await()
                getUserProfile()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Result.failure(e)
            }
        }

    override suspend fun logout(): Result<Unit> = withContext(dispatchers.io) {
        try {
            firebaseAuth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }
}
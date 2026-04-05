package com.github.igorergin.gigaflow.feature.profile.impl.data.repository

import android.content.Context
import android.net.Uri
import com.github.igorergin.gigaflow.core.common.dispatchers.CoroutineDispatchers
import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ProfileImageStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalProfileImageStorageImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dispatchers: CoroutineDispatchers
) : ProfileImageStorage {

    override suspend fun saveImage(userId: String, localUri: Uri): Result<Uri> = withContext(dispatchers.io) {
        try {
            val avatarsDir = File(context.filesDir, "avatars")
            if (!avatarsDir.exists()) {
                avatarsDir.mkdirs()
            }

            val avatarFile = File(avatarsDir, "avatar_$userId.jpg")

            context.contentResolver.openInputStream(localUri)?.use { input ->
                FileOutputStream(avatarFile).use { output ->
                    input.copyTo(output)
                }
            } ?: throw Exception("Не удалось открыть файл изображения")

            Result.success(Uri.fromFile(avatarFile))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }
}
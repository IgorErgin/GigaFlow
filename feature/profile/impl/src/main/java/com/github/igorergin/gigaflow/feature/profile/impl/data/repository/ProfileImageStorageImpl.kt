//package com.github.igorergin.gigaflow.feature.profile.impl.data.repository
//
//import android.net.Uri
//import com.github.igorergin.gigaflow.core.common.dispatchers.CoroutineDispatchers
//import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ProfileImageStorage
//import com.google.firebase.storage.FirebaseStorage
//import kotlinx.coroutines.CancellationException
//import kotlinx.coroutines.CoroutineDispatcher
//import kotlinx.coroutines.tasks.await
//import kotlinx.coroutines.withContext
//import javax.inject.Inject
//import javax.inject.Named
//import javax.inject.Singleton
//
//@Singleton
//class ProfileImageStorageImpl @Inject constructor(
//    private val firebaseStorage: FirebaseStorage,
//    private val dispatchers: CoroutineDispatchers
//) : ProfileImageStorage {
//
//    override suspend fun uploadImage(userId: String, localUri: Uri): Result<Uri> = withContext(dispatchers.io) {
//        try {
//            // Путь в хранилище: profile_images/{userId}/avatar.jpg
//            val storageRef = firebaseStorage.reference
//                .child("profile_images")
//                .child(userId)
//                .child("avatar.jpg")
//
//            // Загружаем файл по локальному URI
//            storageRef.putFile(localUri).await()
//
//            // Запрашиваем публичный URL загруженного файла
//            val downloadUrl = storageRef.downloadUrl.await()
//
//            Result.success(downloadUrl)
//        } catch (e: Exception) {
//            // Если корутина отменена, пробрасываем исключение дальше
//            if (e is CancellationException) throw e
//            Result.failure(e)
//        }
//    }
//}
package com.github.igorergin.gigaflow.feature.auth.impl.data.repository

import com.github.igorergin.gigaflow.core.common.dispatchers.CoroutineDispatchers
import com.github.igorergin.gigaflow.feature.auth.api.domain.model.AuthUser
import com.github.igorergin.gigaflow.feature.auth.api.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val dispatchers: CoroutineDispatchers
) : AuthRepository {

    override val authState: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.toDomain())
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }.flowOn(dispatchers.io)

    override suspend fun signIn(email: String, password: String): Result<AuthUser> =
        withContext(dispatchers.io) {
            runCatching {
                val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
                result.user?.toDomain() ?: throw Exception("User is null")
            }
        }

    override suspend fun signUp(email: String, password: String): Result<AuthUser> =
        withContext(dispatchers.io) {
            runCatching {
                val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
                result.user?.toDomain() ?: throw Exception("User is null")
            }
        }

    override suspend fun signInWithGoogle(idToken: String): Result<AuthUser> =
        withContext(dispatchers.io) {
            runCatching {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val result = firebaseAuth.signInWithCredential(credential).await()
                result.user?.toDomain() ?: throw Exception("Ошибка авторизации Google")
            }
        }

    override suspend fun signOut() {
        withContext(dispatchers.io) {
            firebaseAuth.signOut()
        }
    }

    private fun FirebaseUser.toDomain() = AuthUser(
        id = uid,
        email = email.orEmpty(),
        displayName = displayName,
        photoUrl = photoUrl?.toString()
    )
}
package com.github.igorergin.gigaflow.feature.auth.impl.domain.usecase

import com.github.igorergin.gigaflow.feature.auth.api.domain.model.AuthUser
import com.github.igorergin.gigaflow.feature.auth.api.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAuthStateUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(): Flow<AuthUser?> {
        return repository.authState
    }
}
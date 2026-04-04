package com.github.igorergin.gigaflow.feature.auth.impl.domain.usecase

import com.github.igorergin.gigaflow.feature.auth.api.domain.repository.AuthRepository
import javax.inject.Inject

class SignOutUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke() {
        repository.signOut()
    }
}
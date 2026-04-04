package com.github.igorergin.gigaflow.feature.auth.impl.domain.usecase

import com.github.igorergin.gigaflow.feature.auth.api.domain.model.AuthUser
import com.github.igorergin.gigaflow.feature.auth.api.domain.repository.AuthRepository
import javax.inject.Inject

class SignUpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthUser> {
        return repository.signUp(email, password)
    }
}
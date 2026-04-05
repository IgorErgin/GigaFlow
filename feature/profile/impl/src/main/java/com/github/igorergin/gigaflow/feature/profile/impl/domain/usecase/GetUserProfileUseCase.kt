package com.github.igorergin.gigaflow.feature.profile.impl.domain.usecase

import com.github.igorergin.gigaflow.feature.profile.api.domain.model.UserProfile
import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ProfileRepository
import javax.inject.Inject

class GetUserProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(): Result<UserProfile> = repository.getUserProfile()
}
package com.github.igorergin.gigaflow.feature.profile.impl.domain.usecase

import android.net.Uri
import com.github.igorergin.gigaflow.feature.profile.api.domain.model.UserProfile
import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ProfileImageStorage
import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ProfileRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateUserProfileUseCaseTest {

    private val profileRepository: ProfileRepository = mockk()
    private val imageStorage: ProfileImageStorage = mockk()
    private val useCase = UpdateUserProfileUseCase(profileRepository, imageStorage)

    private val mockProfile = UserProfile("user123", "Old Name", "e@m.com", "", null, 0)

    @Test
    fun `invoke with photo should upload image then update profile`() = runBlocking {
        val localUri = mockk<Uri>()
        val remoteUri = mockk<Uri>()
        val finalProfile = mockProfile.copy(name = "New Name", photoUrl = "remote_path")

        coEvery { profileRepository.getUserProfile() } returns Result.success(mockProfile)
        coEvery { imageStorage.saveImage("user123", localUri) } returns Result.success(remoteUri)
        coEvery { profileRepository.updateProfile("New Name", remoteUri) } returns Result.success(finalProfile)

        val result = useCase("New Name", localUri)

        assertTrue(result.isSuccess)
        assertEquals("remote_path", result.getOrNull()?.photoUrl)
    }

    @Test
    fun `invoke without photo should only update profile name`() = runBlocking {
        val finalProfile = mockProfile.copy(name = "New Name")

        coEvery { profileRepository.updateProfile("New Name", null) } returns Result.success(finalProfile)

        val result = useCase("New Name", null)

        assertTrue(result.isSuccess)
        assertEquals("New Name", result.getOrNull()?.name)
    }

    @Test
    fun `invoke should return failure when repository fails`() = runBlocking {
        coEvery { profileRepository.updateProfile(any(), any()) } returns Result.failure(Exception("Network Error"))

        val result = useCase("Name", null)

        assertTrue(result.isFailure)
        assertEquals("Network Error", result.exceptionOrNull()?.message)
    }
}
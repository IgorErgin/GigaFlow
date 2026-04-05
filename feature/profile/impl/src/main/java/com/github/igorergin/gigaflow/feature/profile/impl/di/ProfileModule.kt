package com.github.igorergin.gigaflow.feature.profile.impl.di

import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ProfileImageStorage
import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ProfileRepository
import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ThemeRepository
import com.github.igorergin.gigaflow.feature.profile.impl.data.repository.LocalProfileImageStorageImpl
import com.github.igorergin.gigaflow.feature.profile.impl.data.repository.ProfileRepositoryImpl
import com.github.igorergin.gigaflow.feature.profile.impl.data.repository.ThemeRepositoryImpl
import com.google.firebase.storage.FirebaseStorage
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProfileModule {

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindProfileImageStorage(impl: LocalProfileImageStorageImpl): ProfileImageStorage

    companion object {
        @Provides
        @Singleton
        fun provideFirebaseStorage(): FirebaseStorage {
            return FirebaseStorage.getInstance()
        }
    }
    @Binds
    @Singleton
    abstract fun bindThemeRepository(impl: ThemeRepositoryImpl): ThemeRepository
}
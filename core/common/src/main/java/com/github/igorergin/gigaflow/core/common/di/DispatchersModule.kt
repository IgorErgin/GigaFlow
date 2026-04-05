package com.github.igorergin.gigaflow.core.common.di

import com.github.igorergin.gigaflow.core.common.dispatchers.CoroutineDispatchers
import com.github.igorergin.gigaflow.core.common.dispatchers.RealCoroutineDispatchers
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DispatchersModule {

    @Binds
    @Singleton
    abstract fun bindCoroutineDispatchers(
        impl: RealCoroutineDispatchers
    ): CoroutineDispatchers

}
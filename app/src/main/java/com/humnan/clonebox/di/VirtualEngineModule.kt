package com.humnan.clonebox.di

import com.humnan.clonebox.virtual.BlackBoxEngineImpl
import com.humnan.clonebox.virtual.VirtualEngine
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class VirtualEngineModule {

    @Binds
    @Singleton
    abstract fun bindVirtualEngine(impl: BlackBoxEngineImpl): VirtualEngine
}

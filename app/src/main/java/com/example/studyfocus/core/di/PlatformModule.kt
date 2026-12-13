package com.example.studyfocus.core.di

import com.example.studyfocus.platform.launcher.DefaultLauncherManager
import com.example.studyfocus.platform.launcher.LauncherManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlatformModule {

    @Binds
    @Singleton
    abstract fun bindLauncherManager(
        defaultLauncherManager: DefaultLauncherManager
    ): LauncherManager
}

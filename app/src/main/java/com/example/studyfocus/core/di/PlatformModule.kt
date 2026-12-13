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

    @Binds
    @Singleton
    abstract fun bindDndManager(
        defaultDndManager: com.example.studyfocus.platform.notifications.DefaultDndManager
    ): com.example.studyfocus.platform.notifications.DndManager

    @Binds
    @Singleton
    abstract fun bindTimeProvider(
        defaultTimeProvider: com.example.studyfocus.core.common.DefaultTimeProvider
    ): com.example.studyfocus.core.common.TimeProvider

    @Binds
    @Singleton
    abstract fun bindUsageMonitorManager(
        defaultUsageMonitorManager: com.example.studyfocus.platform.usage.DefaultUsageMonitorManager
    ): com.example.studyfocus.platform.usage.UsageMonitorManager

    @Binds
    @Singleton
    abstract fun bindDistractionManager(
        distractionMonitor: com.example.studyfocus.platform.usage.DistractionMonitor
    ): com.example.studyfocus.platform.usage.DistractionManager

    @Binds
    @Singleton
    abstract fun bindScheduleManager(
        defaultScheduleManager: com.example.studyfocus.platform.schedule.DefaultScheduleManager
    ): com.example.studyfocus.platform.schedule.ScheduleManager
}

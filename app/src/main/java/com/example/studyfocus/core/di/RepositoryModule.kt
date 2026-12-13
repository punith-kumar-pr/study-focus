package com.example.studyfocus.core.di

import com.example.studyfocus.data.repository.AppRepositoryImpl
import com.example.studyfocus.domain.repository.AppRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindAppRepository(
        appRepositoryImpl: AppRepositoryImpl
    ): AppRepository

    @Binds
    abstract fun bindFocusRepository(
        focusRepositoryImpl: com.example.studyfocus.data.repository.FocusRepositoryImpl
    ): com.example.studyfocus.domain.repository.FocusRepository

    @Binds
    abstract fun bindScheduleRepository(
        scheduleRepositoryImpl: com.example.studyfocus.data.repository.ScheduleRepositoryImpl
    ): com.example.studyfocus.domain.repository.ScheduleRepository
}

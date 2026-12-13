package com.example.studyfocus.core.di

import android.content.Context
import androidx.room.Room
import com.example.studyfocus.core.database.AllowedAppDao
import com.example.studyfocus.core.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "study_focus_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideAllowedAppDao(database: AppDatabase): AllowedAppDao {
        return database.allowedAppDao()
    }

    @Provides
    fun provideFocusSessionDao(database: AppDatabase): com.example.studyfocus.core.database.FocusSessionDao {
        return database.focusSessionDao()
    }

    @Provides
    fun provideFocusEventDao(database: AppDatabase): com.example.studyfocus.core.database.FocusEventDao {
        return database.focusEventDao()
    }

    @Provides
    fun provideFocusScheduleDao(database: AppDatabase): com.example.studyfocus.core.database.FocusScheduleDao {
        return database.focusScheduleDao()
    }
}

package com.humnan.clonebox.di

import android.content.Context
import androidx.room.Room
import com.humnan.clonebox.data.local.CloneDao
import com.humnan.clonebox.data.local.CloneDatabase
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
    fun provideCloneDatabase(@ApplicationContext context: Context): CloneDatabase {
        return Room.databaseBuilder(
            context,
            CloneDatabase::class.java,
            "clonebox.db"
        ).build()
    }

    @Provides
    fun provideCloneDao(database: CloneDatabase): CloneDao = database.cloneDao()
}

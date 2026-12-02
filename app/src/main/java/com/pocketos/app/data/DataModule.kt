package com.pocketos.app.data

import com.pocketos.app.data.repository.NotesRepositoryImpl
import com.pocketos.app.data.repository.PreferencesRepositoryImpl
import com.pocketos.app.data.repository.RemindersRepositoryImpl
import com.pocketos.app.data.repository.SavedItemsRepositoryImpl
import com.pocketos.app.data.repository.SearchRepositoryImpl
import com.pocketos.app.data.repository.TasksRepositoryImpl
import com.pocketos.app.domain.repository.NotesRepository
import com.pocketos.app.domain.repository.PreferencesRepository
import com.pocketos.app.domain.repository.RemindersRepository
import com.pocketos.app.domain.repository.SavedItemsRepository
import com.pocketos.app.domain.repository.SearchRepository
import com.pocketos.app.domain.repository.TasksRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindNotesRepository(impl: NotesRepositoryImpl): NotesRepository

    @Binds
    @Singleton
    abstract fun bindTasksRepository(impl: TasksRepositoryImpl): TasksRepository

    @Binds
    @Singleton
    abstract fun bindSavedItemsRepository(impl: SavedItemsRepositoryImpl): SavedItemsRepository

    @Binds
    @Singleton
    abstract fun bindRemindersRepository(impl: RemindersRepositoryImpl): RemindersRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindSearchRepository(impl: SearchRepositoryImpl): SearchRepository
}

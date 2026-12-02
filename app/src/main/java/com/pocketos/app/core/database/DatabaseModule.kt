package com.pocketos.app.core.database

import android.content.Context
import androidx.room.Room
import com.pocketos.app.core.database.dao.NotesDao
import com.pocketos.app.core.database.dao.RemindersDao
import com.pocketos.app.core.database.dao.SavedItemsDao
import com.pocketos.app.core.database.dao.TasksDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Provides the local Room database.
     * Deliberately omits destructive migration fallback so future schema changes
     * must supply explicit Migration objects to protect user data.
     */
    @Provides
    @Singleton
    fun providePocketDatabase(@ApplicationContext context: Context): PocketDatabase {
        return Room.databaseBuilder(
            context,
            PocketDatabase::class.java,
            PocketDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideNotesDao(db: PocketDatabase): NotesDao = db.notesDao()

    @Provides
    fun provideTasksDao(db: PocketDatabase): TasksDao = db.tasksDao()

    @Provides
    fun provideSavedItemsDao(db: PocketDatabase): SavedItemsDao = db.savedItemsDao()

    @Provides
    fun provideRemindersDao(db: PocketDatabase): RemindersDao = db.remindersDao()
}

package com.pocketos.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.pocketos.app.core.database.dao.NotesDao
import com.pocketos.app.core.database.dao.RemindersDao
import com.pocketos.app.core.database.dao.SavedItemsDao
import com.pocketos.app.core.database.dao.TasksDao
import com.pocketos.app.core.database.entity.FolderEntity
import com.pocketos.app.core.database.entity.NoteEntity
import com.pocketos.app.core.database.entity.NoteTagCrossRef
import com.pocketos.app.core.database.entity.ReminderEntity
import com.pocketos.app.core.database.entity.SavedItemEntity
import com.pocketos.app.core.database.entity.TagEntity
import com.pocketos.app.core.database.entity.TaskEntity

@Database(
    entities = [
        FolderEntity::class,
        TagEntity::class,
        NoteEntity::class,
        NoteTagCrossRef::class,
        TaskEntity::class,
        SavedItemEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(PocketTypeConverters::class)
abstract class PocketDatabase : RoomDatabase() {
    abstract fun notesDao(): NotesDao
    abstract fun tasksDao(): TasksDao
    abstract fun savedItemsDao(): SavedItemsDao
    abstract fun remindersDao(): RemindersDao

    companion object {
        const val DATABASE_NAME = "pocketos.db"
    }
}

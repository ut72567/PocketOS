package com.pocketos.app.core.database

import androidx.room.TypeConverter
import com.pocketos.app.domain.model.RepeatInterval
import com.pocketos.app.domain.model.SavedItemType
import com.pocketos.app.domain.model.TaskPriority

class PocketTypeConverters {

    @TypeConverter
    fun fromTaskPriority(priority: TaskPriority): String = priority.name

    @TypeConverter
    fun toTaskPriority(value: String): TaskPriority =
        runCatching { TaskPriority.valueOf(value) }.getOrDefault(TaskPriority.MEDIUM)

    @TypeConverter
    fun fromSavedItemType(type: SavedItemType): String = type.name

    @TypeConverter
    fun toSavedItemType(value: String): SavedItemType =
        runCatching { SavedItemType.valueOf(value) }.getOrDefault(SavedItemType.LINK)

    @TypeConverter
    fun fromRepeatInterval(interval: RepeatInterval): String = interval.name

    @TypeConverter
    fun toRepeatInterval(value: String): RepeatInterval =
        runCatching { RepeatInterval.valueOf(value) }.getOrDefault(RepeatInterval.NONE)
}

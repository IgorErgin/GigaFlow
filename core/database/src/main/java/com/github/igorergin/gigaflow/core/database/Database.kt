package com.github.igorergin.gigaflow.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.github.igorergin.gigaflow.core.database.converters.DateConverter

@Database(
    entities = [],
    version = 1,
    exportSchema = false
)
@TypeConverters(DateConverter::class)
abstract class GigaDatabase : RoomDatabase() {
}
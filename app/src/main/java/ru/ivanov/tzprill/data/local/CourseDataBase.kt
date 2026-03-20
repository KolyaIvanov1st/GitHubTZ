package ru.ivanov.tzprill.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CourseDbModel::class],
    version = 3,
    exportSchema = false
)
abstract class CourseDataBase: RoomDatabase() {

    abstract fun courseDao(): CourseDao
}
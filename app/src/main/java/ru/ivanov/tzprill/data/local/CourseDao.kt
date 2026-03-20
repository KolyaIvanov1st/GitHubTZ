package ru.ivanov.tzprill.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {

    @Query("SELECT * FROM courses")
    fun getAllCourses(): Flow<List<CourseDbModel>>

    @Query("SELECT * FROM courses WHERE hasLike = 1")
    fun getFavoriteCourses(): Flow<List<CourseDbModel>>

    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseDbModel>)

    @Query("UPDATE courses SET hasLike = :isLiked WHERE id = :id")
    suspend fun updateLikeStatus(id: Int, isLiked: Boolean)
}
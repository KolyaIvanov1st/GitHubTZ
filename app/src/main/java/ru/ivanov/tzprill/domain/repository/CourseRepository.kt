package ru.ivanov.tzprill.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.ivanov.tzprill.domain.entitiy.Course

interface CourseRepository {

    fun getAllCourses(): Flow<List<Course>>

    fun getFavoriteCourses(): Flow<List<Course>>

    fun getAllCoursesSortedByDate(descending: Boolean = true): Flow<List<Course>>

    suspend fun updateLikeStatus(id: Int, isLiked: Boolean): Result<Unit>

    suspend fun syncCourseFromApi(): Result<Unit>
}
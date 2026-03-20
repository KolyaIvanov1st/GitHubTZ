package ru.ivanov.tzprill.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.ivanov.tzprill.domain.entitiy.Course
import ru.ivanov.tzprill.domain.repository.CourseRepository
import javax.inject.Inject

class GetFavoriteCourseUseCase @Inject constructor(
    private val repository: CourseRepository
) {
    operator fun invoke(): Flow<List<Course>>{
        return repository.getFavoriteCourses()
    }
}
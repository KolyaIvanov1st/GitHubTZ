package ru.ivanov.tzprill.domain.usecase

import ru.ivanov.tzprill.domain.repository.CourseRepository
import javax.inject.Inject

class SyncCoursesFromApiUseCase @Inject constructor(
    val repository: CourseRepository
) {
    suspend operator fun invoke(): Result<Unit>{
        return repository.syncCourseFromApi()
    }
}
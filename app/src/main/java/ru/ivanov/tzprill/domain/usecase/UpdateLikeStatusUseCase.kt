package ru.ivanov.tzprill.domain.usecase

import ru.ivanov.tzprill.domain.repository.CourseRepository
import javax.inject.Inject

class UpdateLikeStatusUseCase @Inject constructor(
    private val repository: CourseRepository
){
    suspend operator fun invoke(id: Int, added: Boolean): Result<Unit>{
        return repository.updateLikeStatus(id,added)
    }
}
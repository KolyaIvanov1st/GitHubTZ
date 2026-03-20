package ru.ivanov.tzprill.data.repository


import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.ivanov.tzprill.data.local.CourseDao
import ru.ivanov.tzprill.data.mapper.toDbModel
import ru.ivanov.tzprill.data.mapper.toDomain
import ru.ivanov.tzprill.data.remote.CourseApiService
import ru.ivanov.tzprill.domain.entitiy.Course
import ru.ivanov.tzprill.domain.repository.CourseRepository
import javax.inject.Inject

class CourseRepositoryImpl @Inject constructor(
    private val courseDao: CourseDao,
    private val courseApiService: CourseApiService
) : CourseRepository {

    private val COURSES_API_URL =
        "https://drive.usercontent.google.com/u/0/uc?id=15arTK7XT2b7Yv4BJsmDctA4Hg-BbS8-q&export=download"

    override fun getAllCourses(): Flow<List<Course>> {
        return courseDao.getAllCourses()
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getFavoriteCourses(): Flow<List<Course>> {
        return courseDao.getFavoriteCourses()
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getAllCoursesSortedByDate(descending: Boolean): Flow<List<Course>> {
        return courseDao.getAllCourses()
            .map { entities ->
                val courses = entities.map { it.toDomain() }
                if (descending) {
                    courses.sortedByDescending { it.publishDate }
                } else {
                    courses.sortedBy { it.publishDate }
                }
            }
    }

    override suspend fun updateLikeStatus(id: Int, isLiked: Boolean): Result<Unit> {
        return try {
            courseDao.updateLikeStatus(id, isLiked)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncCourseFromApi(): Result<Unit> {
        return try {
            println("🔥 [API] Запрос: $COURSES_API_URL")

            val response = courseApiService.getCourses(COURSES_API_URL)
            println("🔥 [API] Ответ: courses.size = ${response.courses.size}")

            response.courses.forEachIndexed { index, dto ->
                println("🔥 [Course $index] title=${dto.title}, price=${dto.price}, rate=${dto.rate}")
            }

            val dbModels = response.courses.map { dto ->
                try {
                    dto.toDbModel()
                } catch (e: Exception) {
                    println("❌ [Mapper Error] Course ${dto.id}: ${e.message}")
                    null
                }
            }.filterNotNull()

            courseDao.insertCourses(dbModels)
            println("🔥 [DB] Вставлено курсов: ${dbModels.size}")

            Result.success(Unit)
        } catch (e: Exception) {
            println("❌ [API ERROR] ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }
}
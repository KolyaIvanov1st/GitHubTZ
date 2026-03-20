package ru.ivanov.tzprill.data.remote

import retrofit2.http.GET
import retrofit2.http.Url

interface CourseApiService {
    @GET("")
    suspend fun getCourses(@Url url: String): CourseResponseDto
}
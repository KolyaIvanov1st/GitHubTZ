package ru.ivanov.tzprill.data.mapper

import ru.ivanov.tzprill.data.local.CourseDbModel
import ru.ivanov.tzprill.data.remote.CourseDto
import ru.ivanov.tzprill.domain.entitiy.Course
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun CourseDto.toDbModel(): CourseDbModel {
    return CourseDbModel(
        id = id,
        title = title,
        text = text,
        price = price.removeSpaces().toIntOrNull() ?: 0,  // ✅ "12 000" → 12000
        rate = rate.toDoubleOrNull() ?: 0.0,              // ✅ "4.9" → 4.9
        startDate = startDate.toTimestamp(),
        hasLike = hasLike,
        publishDate = publishDate.toTimestamp()
    )
}

fun CourseDbModel.toDomain(): Course {
    return Course(
        id = id,
        title = title,
        text = text,
        price = price,
        rate = rate,
        startDate = startDate,
        hasLike = hasLike,
        publishDate = publishDate
    )
}

fun String.toTimestamp(): Long {
    return try {
        val date = LocalDate.parse(this, DateTimeFormatter.ISO_LOCAL_DATE)
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    } catch (e: Exception) {
        println("❌ [DateParse] Ошибка: '$this' -> ${e.message}")
        System.currentTimeMillis()
    }
}

fun String.removeSpaces(): String = this.replace(" ", "")
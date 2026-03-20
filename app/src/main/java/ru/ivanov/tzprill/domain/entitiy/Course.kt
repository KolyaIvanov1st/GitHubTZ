package ru.ivanov.tzprill.domain.entitiy

data class Course(
    val id: Int,
    val title: String,
    val text: String,
    val price: Int,
    val rate: Double,
    val startDate: Long,
    val hasLike: Boolean,
    val publishDate: Long,
)

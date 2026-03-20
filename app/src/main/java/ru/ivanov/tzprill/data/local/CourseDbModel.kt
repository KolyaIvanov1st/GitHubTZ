package ru.ivanov.tzprill.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(
    tableName = "courses",
)
data class CourseDbModel(
    @PrimaryKey val id: Int,
    val title: String,
    val text: String,
    val price: Int,
    val rate: Double,
    val startDate: Long,
    val hasLike: Boolean,
    val publishDate: Long,
){

}

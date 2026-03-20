package ru.ivanov.tzprill.presentation.screen.corses


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.ivanov.tzprill.domain.entitiy.Course
import ru.ivanov.tzprill.domain.usecase.GetAllCoursesSortByDateUseCase
import ru.ivanov.tzprill.domain.usecase.GetAllCoursesUseCase
import ru.ivanov.tzprill.domain.usecase.GetFavoriteCourseUseCase
import ru.ivanov.tzprill.domain.usecase.SyncCoursesFromApiUseCase
import ru.ivanov.tzprill.domain.usecase.UpdateLikeStatusUseCase
import javax.inject.Inject

@HiltViewModel
class CoursesViewModel @Inject constructor(
    private val getAllCoursesUseCase: GetAllCoursesUseCase,
    private val getFavoriteCourseUseCase: GetFavoriteCourseUseCase,
    private val getAllCoursesSortByDateUseCase: GetAllCoursesSortByDateUseCase,
    private val syncCoursesFromApiUseCase: SyncCoursesFromApiUseCase,
    private val updateLikeStatusUseCase: UpdateLikeStatusUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CourseState(isLoading = true))
    val state: StateFlow<CourseState> = _state.asStateFlow()

    private val _isFavoriteTab = MutableStateFlow(false)
    private val _isSortedByDate = MutableStateFlow(false)
    private val _sortDescending = MutableStateFlow(true)

    private var collectJob: Job? = null

    init {
        loadCourses()
    }

    private fun loadCourses() {
        viewModelScope.launch {
            val syncResult = syncCoursesFromApiUseCase()
            if (syncResult.isFailure) {
                _state.update {
                    it.copy(error = syncResult.exceptionOrNull()?.message, isLoading = false)
                }
            }

            observeCourses()
        }
    }

    private fun observeCourses() {
        collectJob?.cancel()

        collectJob = viewModelScope.launch {
            when {
                _isFavoriteTab.value -> {
                    getFavoriteCourseUseCase()
                        .collectLatest { courses ->
                            _state.update {
                                it.copy(courses = courses, isLoading = false, error = null)
                            }
                        }
                }
                _isSortedByDate.value -> {
                    getAllCoursesSortByDateUseCase(_sortDescending.value)
                        .collectLatest { courses ->
                            _state.update {
                                it.copy(courses = courses, isLoading = false, error = null)
                            }
                        }
                }
                else -> {
                    getAllCoursesUseCase()
                        .collectLatest { courses ->
                            _state.update {
                                it.copy(courses = courses, isLoading = false, error = null)
                            }
                        }
                }
            }
        }
    }

    fun switchTab(showFavorites: Boolean) {
        _isFavoriteTab.value = showFavorites
        _isSortedByDate.value = false
        observeCourses()
    }

    fun toggleDateSort() {
        _isFavoriteTab.value = false
        _isSortedByDate.value = true
        _sortDescending.value = !_sortDescending.value
        observeCourses()
    }

    fun toggleLike(courseId: Int) {
        viewModelScope.launch {
            val currentLike = _state.value.courses.find { it.id == courseId }?.hasLike ?: false
            updateLikeStatusUseCase(courseId, !currentLike)
                .onFailure { error ->
                    _state.update { it.copy(error = error.message) }
                }
        }
    }
}

data class CourseState(
    val courses: List<Course> = listOf(),
    val isLoading: Boolean = false,
    val error: String? = null
)
package com.example.lr7kotlin.presentation.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lr7kotlin.domain.model.Task
import com.example.lr7kotlin.domain.usecase.AddTaskUseCase
import com.example.lr7kotlin.domain.usecase.GetTasksUseCase
import com.example.lr7kotlin.di.qualifier.IoDispatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val getTasksUseCase: GetTasksUseCase,
    private val addTaskUseCase: AddTaskUseCase,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow<TasksUiState>(TasksUiState())
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()

    init {
        loadTasks()
    }

    fun handleEvent(event: TasksEvent) {
        when (event) {
            is TasksEvent.LoadTasks -> loadTasks()
            is TasksEvent.RefreshTasks -> refreshTasks()
            is TasksEvent.AddTask -> addTask(event.title, event.description)
            is TasksEvent.DeleteTask -> deleteTask(event.taskId)
            is TasksEvent.ToggleTaskCompletion -> toggleTaskCompletion(event.taskId)
            is TasksEvent.SelectTask -> selectTask(event.taskId)
            is TasksEvent.ClearError -> clearError()
            is TasksEvent.DismissDialog -> dismissDialog()
        }
    }

    private fun loadTasks() {
        viewModelScope.launch(ioDispatcher) {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            getTasksUseCase().onSuccess { tasks ->
                _uiState.value = _uiState.value.copy(
                    tasks = tasks,
                    isLoading = false,
                    error = null
                )
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Неизвестная ошибка"
                )
            }
        }
    }

    private fun refreshTasks() {
        loadTasks()
    }

    private fun addTask(title: String, description: String) {
        if (title.isBlank()) {
            _uiState.value = _uiState.value.copy(
                error = "Заголовок не может быть пустым"
            )
            return
        }

        viewModelScope.launch(ioDispatcher) {
            val task = Task(
                id = System.currentTimeMillis().toInt(),
                title = title.trim(),
                completed = false
            )

            addTaskUseCase(task).onSuccess {
                loadTasks()
                _uiState.value = _uiState.value.copy(isAddDialogShown = false)
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    error = exception.message ?: "Ошибка при добавлении задачи"
                )
            }
        }
    }

    private fun deleteTask(taskId: Int) {
        viewModelScope.launch(ioDispatcher) {
            loadTasks()
        }
    }

    private fun toggleTaskCompletion(taskId: Int) {
        viewModelScope.launch(ioDispatcher) {
            val task = _uiState.value.tasks.find { it.id == taskId } ?: return@launch
            val updatedTask = task.copy(completed = !task.completed)

            loadTasks()
        }
    }

    private fun selectTask(taskId: Int) {
        val task = _uiState.value.tasks.find { it.id == taskId }
        _uiState.value = _uiState.value.copy(selectedTask = task)
    }

    private fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun showDialog() {
        _uiState.value = _uiState.value.copy(isAddDialogShown = true)
    }

    private fun dismissDialog() {
        _uiState.value = _uiState.value.copy(isAddDialogShown = false)
    }
}
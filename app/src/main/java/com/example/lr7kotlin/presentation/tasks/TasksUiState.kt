package com.example.lr7kotlin.presentation.tasks

import com.example.lr7kotlin.domain.model.Task

data class TasksUiState(
    val tasks: List<Task> = emptyList<Task>(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedTask: Task? = null,
    val isAddDialogShown: Boolean = false
)

sealed class TasksEvent {
    object LoadTasks : TasksEvent()
    object RefreshTasks : TasksEvent()
    data class AddTask(val title: String, val description: String) : TasksEvent()
    data class DeleteTask(val taskId: Int) : TasksEvent()
    data class ToggleTaskCompletion(val taskId: Int) : TasksEvent()
    data class SelectTask(val taskId: Int) : TasksEvent()
    object ClearError : TasksEvent()
    object DismissDialog : TasksEvent()
}
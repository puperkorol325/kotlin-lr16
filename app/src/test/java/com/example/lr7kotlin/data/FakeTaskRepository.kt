package com.example.lr7kotlin.data

import com.example.lr7kotlin.domain.model.Task
import com.example.lr7kotlin.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeTaskRepository : TaskRepository {
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    private var shouldThrowError = false
    private var errorMessage: String = "Network error"

    fun setShouldThrowError(shouldThrow: Boolean, message: String = "Network error") {
        shouldThrowError = shouldThrow
        errorMessage = message
    }

    fun setTasks(tasks: List<Task>) {
        _tasks.value = tasks
    }

    override suspend fun getTasks(): Result<List<Task>> {
        return if (shouldThrowError) {
            Result.failure(Exception(errorMessage))
        } else {
            Result.success(_tasks.value)
        }
    }

    override fun getTasksFlow(): Flow<List<Task>> = _tasks

    override suspend fun getTaskById(id: Int): Result<Task?> {
        return if (shouldThrowError) {
            Result.failure(Exception(errorMessage))
        } else {
            Result.success(_tasks.value.find { it.id == id })
        }
    }

    override suspend fun addTask(task: Task): Result<Unit> {
        return if (shouldThrowError) {
            Result.failure(Exception(errorMessage))
        } else {
            if (task.title.isBlank()) {
                Result.failure(IllegalArgumentException("Заголовок задачи не может быть пустым"))
            } else {
                val currentTasks = _tasks.value.toMutableList()
                currentTasks.add(task)
                _tasks.value = currentTasks
                Result.success(Unit)
            }
        }
    }

    override suspend fun updateTask(task: Task): Result<Unit> {
        return if (shouldThrowError) {
            Result.failure(Exception(errorMessage))
        } else {
            val currentTasks = _tasks.value.toMutableList()
            val index = currentTasks.indexOfFirst { it.id == task.id }
            if (index != -1) {
                currentTasks[index] = task
                _tasks.value = currentTasks
            }
            Result.success(Unit)
        }
    }

    override suspend fun deleteTask(id: Int): Result<Unit> {
        return if (shouldThrowError) {
            Result.failure(Exception(errorMessage))
        } else {
            val currentTasks = _tasks.value.toMutableList()
            currentTasks.removeAll { it.id == id }
            _tasks.value = currentTasks
            Result.success(Unit)
        }
    }
}
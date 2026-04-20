package com.example.lr7kotlin.domain.usecase

import com.example.lr7kotlin.data.FakeTaskRepository
import com.example.lr7kotlin.domain.model.Task
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GetTasksUseCaseTest {

    private lateinit var fakeRepository: FakeTaskRepository
    private lateinit var getTasksUseCase: GetTasksUseCase

    @Before
    fun setup() {
        fakeRepository = FakeTaskRepository()
        getTasksUseCase = GetTasksUseCase(fakeRepository)
    }

    @Test
    fun `getTasks when repository has tasks returns success with list`() = runTest {
        // Arrange
        val task1 = Task(id = 1, title = "Buy milk", completed = false)
        val task2 = Task(id = 2, title = "Call mom", completed = true)
        fakeRepository.setTasks(listOf(task1, task2))

        // Act
        val result = getTasksUseCase()

        // Assert
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        assertEquals("Buy milk", result.getOrNull()?.get(0)?.title)
        assertEquals("Call mom", result.getOrNull()?.get(1)?.title)
    }

    @Test
    fun `getTasks when repository returns empty list returns success with empty list`() = runTest {
        // Arrange
        fakeRepository.setTasks(emptyList())

        // Act
        val result = getTasksUseCase()

        // Assert
        assertTrue(result.isSuccess)
        assertTrue(result.getOrNull()?.isEmpty() == true)
    }

    @Test
    fun `getTasks when repository throws error returns failure`() = runTest {
        // Arrange
        fakeRepository.setShouldThrowError(true, "Connection failed")

        // Act
        val result = getTasksUseCase()

        // Assert
        assertTrue(result.isFailure)
        assertEquals("Connection failed", result.exceptionOrNull()?.message)
    }
}
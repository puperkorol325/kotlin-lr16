package com.example.lr7kotlin.domain.usecase

import com.example.lr7kotlin.data.FakeTaskRepository
import com.example.lr7kotlin.domain.model.Task
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddTaskUseCaseTest {

    private lateinit var fakeRepository: FakeTaskRepository
    private lateinit var addTaskUseCase: AddTaskUseCase

    @Before
    fun setup() {
        fakeRepository = FakeTaskRepository()
        addTaskUseCase = AddTaskUseCase(fakeRepository)
    }

    @Test
    fun `addTask with valid data saves task successfully`() = runTest {
        val task = Task(id = 1, title = "Valid Title", completed = false)

        val result = addTaskUseCase(task)

        assertTrue(result.isSuccess)

        val getResult = fakeRepository.getTasks()
        assertEquals(1, getResult.getOrNull()?.size)
        assertEquals("Valid Title", getResult.getOrNull()?.first()?.title)
    }

    @Test
    fun `addTask with blank title returns failure`() = runTest {
        val task = Task(id = 1, title = "   ", completed = false)

        val result = addTaskUseCase(task)

        assertTrue(result.isFailure)
        assertEquals("Заголовок задачи не может быть пустым", result.exceptionOrNull()?.message)
    }

    @Test
    fun `addTask when repository throws error returns failure`() = runTest {
        fakeRepository.setShouldThrowError(true, "Database error")
        val task = Task(id = 1, title = "Test", completed = false)

        val result = addTaskUseCase(task)

        assertTrue(result.isFailure)
        assertEquals("Database error", result.exceptionOrNull()?.message)
    }
}
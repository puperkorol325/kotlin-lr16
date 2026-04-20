package com.example.lr7kotlin.data

import com.example.lr7kotlin.data.local.LocalTaskDataSource
import com.example.lr7kotlin.data.remote.RemoteTaskDataSource
import com.example.lr7kotlin.data.repository.TaskRepositoryImpl
import com.example.lr7kotlin.domain.model.Task
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskRepositoryImplTest {

    private lateinit var mockLocalDataSource: LocalTaskDataSource
    private lateinit var mockRemoteDataSource: RemoteTaskDataSource
    private lateinit var repository: TaskRepositoryImpl

    @Before
    fun setup() {
        mockLocalDataSource = mockk()
        mockRemoteDataSource = mockk()
        repository = TaskRepositoryImpl(mockLocalDataSource, mockRemoteDataSource)
    }

    @After
    fun tearDown() {
        clearMocks(mockLocalDataSource, mockRemoteDataSource)
    }

    @Test
    fun `getTasks fetches from remote and saves to local on success`() = runTest {
        // Arrange
        val remoteTasks = listOf(
            Task(id = 1, title = "Task 1", completed = false),
            Task(id = 2, title = "Task 2", completed = true)
        )

        coEvery { mockRemoteDataSource.getAllTasks() } returns Result.success(remoteTasks)
        coEvery { mockLocalDataSource.insertTask(any()) } returns Unit

        // Act
        val result = repository.getTasks()

        // Assert
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)

        // Verify local data source was called for each task
        coVerify(exactly = 2) { mockLocalDataSource.insertTask(any()) }
    }

    @Test
    fun `getTasks when remote fails returns failure`() = runTest {
        // Arrange
        coEvery { mockRemoteDataSource.getAllTasks() } returns Result.failure(Exception("Network error"))

        // Act
        val result = repository.getTasks()

        // Assert
        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)

        // Verify local was NOT called
        coVerify(exactly = 0) { mockLocalDataSource.insertTask(any()) }
    }

    @Test
    fun `addTask saves to remote then to local on success`() = runTest {
        // Arrange
        val task = Task(id = 1, title = "New Task", completed = false)
        coEvery { mockRemoteDataSource.addTask(task) } returns Result.success(task)
        coEvery { mockLocalDataSource.insertTask(task) } returns Unit

        // Act
        val result = repository.addTask(task)

        // Assert
        assertTrue(result.isSuccess)
        coVerify { mockRemoteDataSource.addTask(task) }
        coVerify { mockLocalDataSource.insertTask(task) }
    }
}
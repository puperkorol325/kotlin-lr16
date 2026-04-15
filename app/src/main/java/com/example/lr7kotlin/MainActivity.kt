package com.example.lr7kotlin

import com.example.lr7kotlin.domain.model.Task
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lr7kotlin.presentation.tasks.TasksEvent
import com.example.lr7kotlin.presentation.tasks.TasksViewModel
import com.example.lr7kotlin.ui.theme.Lr7kotlinTheme
import com.example.lr7kotlin.ui.theme.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var themeMode by remember { mutableStateOf(ThemeMode.System) }
            val navController = rememberNavController()
            val windowSizeClass = calculateWindowSizeClass(this)

            Lr7kotlinTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.NOTES_LIST
                    ) {
                        composable(Routes.NOTES_LIST) {
                            TasksScreen(
                                windowSizeClass = windowSizeClass,
                                navController = navController
                            )
                        }

                        composable("note/{noteId}") { backStackEntry ->
                            val noteId = backStackEntry.arguments?.getString("noteId")?.toInt()
                            TaskDetailScreen(
                                taskId = noteId,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

object Routes {
    const val NOTES_LIST = "notes"
    const val NOTE_DETAIL = "note/{noteId}"

    fun noteDetail(noteId: Int) = "note/$noteId"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    viewModel: TasksViewModel = hiltViewModel(),
    windowSizeClass: WindowSizeClass,
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.handleEvent(TasksEvent.LoadTasks)
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            scope.launch {
                snackbarHostState.showSnackbar(error)
                viewModel.handleEvent(TasksEvent.ClearError)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.notes_title)) },
                actions = {
                    IconButton(onClick = { /* Search */ }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = { /* Settings */ }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    Icons.Default.AddCircle,
                    contentDescription = stringResource(R.string.fab_add)
                )
            }
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
            uiState.error != null -> {
                Text(
                    text = "Ошибка: ${uiState.error}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(innerPadding)
                )
            }
            uiState.tasks.isEmpty() -> {
                Text(
                    text = "Нет задач. Добавьте первую!",
                    modifier = Modifier.padding(innerPadding)
                )
            }
            else -> {
                TaskListContent(
                    tasks = uiState.tasks,
                    windowSizeClass = windowSizeClass,
                    contentPadding = innerPadding,
                    onTaskClick = { taskId ->
                        navController.navigate("note/$taskId")
                    },
                    onTaskLongClick = { task ->
                        viewModel.handleEvent(TasksEvent.SelectTask(task.id))
                    }
                )
            }
        }
    }

    if (showAddDialog || uiState.isAddDialogShown) {
        AddTaskDialog(
            onDismiss = {
                showAddDialog = false
                viewModel.handleEvent(TasksEvent.DismissDialog)
            },
            onConfirm = { title, description ->
                viewModel.handleEvent(TasksEvent.AddTask(title, description))
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun TaskListContent(
    tasks: List<Task>,
    windowSizeClass: WindowSizeClass,
    contentPadding: PaddingValues,
    onTaskClick: (Int) -> Unit,
    onTaskLongClick: (Task) -> Unit
) {
    val horizontalPadding = when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Compact -> 8.dp
        WindowWidthSizeClass.Medium -> 16.dp
        WindowWidthSizeClass.Expanded -> 24.dp
        else -> 8.dp
    }

    val cardPadding = when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Compact -> 8.dp
        WindowWidthSizeClass.Medium -> 12.dp
        WindowWidthSizeClass.Expanded -> 16.dp
        else -> 8.dp
    }

    val contentPaddingValue = when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Compact -> 16.dp
        WindowWidthSizeClass.Medium -> 20.dp
        WindowWidthSizeClass.Expanded -> 24.dp
        else -> 16.dp
    }

    when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Expanded -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(cardPadding),
                verticalArrangement = Arrangement.spacedBy(cardPadding),
                content = {
                    items(tasks.size) { index ->
                        TaskCard(
                            task = tasks[index],
                            contentPadding = contentPaddingValue,
                            onClick = { onTaskClick(tasks[index].id) },
                            onLongClick = { onTaskLongClick(tasks[index]) }
                        )
                    }
                }
            )
        }
        WindowWidthSizeClass.Medium -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(cardPadding),
                verticalArrangement = Arrangement.spacedBy(cardPadding),
                content = {
                    items(tasks.size) { index ->
                        TaskCard(
                            task = tasks[index],
                            contentPadding = contentPaddingValue,
                            onClick = { onTaskClick(tasks[index].id) },
                            onLongClick = { onTaskLongClick(tasks[index]) }
                        )
                    }
                }
            )
        }
        else -> {
            LazyColumn(
                contentPadding = PaddingValues(
                    horizontal = horizontalPadding,
                    vertical = cardPadding
                ),
                verticalArrangement = Arrangement.spacedBy(cardPadding)
            ) {
                items(tasks) { task ->
                    TaskCard(
                        task = task,
                        contentPadding = contentPaddingValue,
                        onClick = { onTaskClick(task.id) },
                        onLongClick = { onTaskLongClick(task) }
                    )
                }
            }
        }
    }
}

@Composable
fun TaskCard(
    task: Task,
    contentPadding: Dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(contentPadding)
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                textDecoration = if (task.completed) TextDecoration.LineThrough else null
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (task.completed) "✓ Выполнено" else "○ В ожидании",
                style = MaterialTheme.typography.bodySmall,
                color = if (task.completed)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить задачу") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Заголовок") },
                    placeholder = { Text("Введите заголовок") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание") },
                    placeholder = { Text("Введите описание") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title.trim(), description.trim())
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    taskId: Int?,
    viewModel: TasksViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val task = uiState.tasks.find { it.id == taskId }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Детали задачи") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (task == null) {
            Text(
                text = "Задача не найдена",
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (task.completed) "✓ Выполнено" else "○ В ожидании",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (task.completed)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "ID: ${task.id}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
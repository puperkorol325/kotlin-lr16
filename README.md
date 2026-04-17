# Лабораторная работа 21

  - Определён TasksUiState с полями состояния
  - Реализована TasksViewModel с StateFlow
  - Создан sealed class TasksEvent для событий
  - Compose экраны подписываются на состояние
  - Интеграция с Navigation Compose

## Ключевые моменты кода

**1. UiState (Задание 1)**

```kotlin
data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedTask: Task? = null,
    val isAddDialogShown: Boolean = false
)
```

**2. ViewModel с Hilt (Задание 2)**

```kotlin
@HiltViewModel
class TasksViewModel @Inject constructor(
    private val getTasksUseCase: GetTasksUseCase,
    private val addTaskUseCase: AddTaskUseCase,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TasksUiState())
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()
    
    fun handleEvent(event: TasksEvent) {
        when (event) {
            is TasksEvent.LoadTasks -> loadTasks()
            is TasksEvent.AddTask -> addTask(event.title, event.description)
            // ...
        }
    }
}
```

**3. Compose Screen с подпиской на состояние (Задание 3)**

```kotlin
@Composable
fun TasksScreen(
    viewModel: TasksViewModel = hiltViewModel(),
    windowSizeClass: WindowSizeClass,
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(Unit) {
        viewModel.handleEvent(TasksEvent.LoadTasks)
    }
    
    when {
        uiState.isLoading -> {
          // ...
        }
        uiState.error != null -> {
          // ...
        }
        uiState.tasks.isEmpty() -> {
          // ...
        }
        else -> {
          // ...
        }
    }
}
```

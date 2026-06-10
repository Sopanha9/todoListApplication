package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todolist.data.local.TodoDatabase
import com.example.todolist.data.repository.RepositoryModule
import com.example.todolist.data.repository.TodoRepository
import com.example.todolist.ui.TodoDetailViewModel
import com.example.todolist.ui.TodoListViewModel
import com.example.todolist.ui.navigation.TodoRoutes
import com.example.todolist.ui.screen.TodoDetailScreen
import com.example.todolist.ui.screen.TodoListScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val dao = TodoDatabase.getDatabase(applicationContext).todoDao()
        val repository = RepositoryModule.provideRepository(dao)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TodoApp(repository)
                }
            }
        }
    }
}

@Composable
fun TodoApp(repository: TodoRepository) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = TodoRoutes.TODO_LIST
    ) {
        composable(TodoRoutes.TODO_LIST) {
            val listViewModel: TodoListViewModel = viewModel(
                factory = TodoListViewModel.Factory(repository)
            )
            val uiState by listViewModel.uiState.collectAsState()

            TodoListScreen(
                uiState = uiState,
                onRefresh = { listViewModel.loadTodos() },
                onTodoClick = { todoId ->
                    navController.navigate(TodoRoutes.todoDetail(todoId))
                }
            )
        }

        composable(
            route = TodoRoutes.TODO_DETAIL,
            arguments = listOf(navArgument("todoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val todoId = backStackEntry.arguments?.getInt("todoId") ?: return@composable
            val detailViewModel: TodoDetailViewModel = viewModel(
                factory = TodoDetailViewModel.Factory(repository)
            )

            detailViewModel.loadTodo(todoId)
            val uiState by detailViewModel.uiState.collectAsState()

            TodoDetailScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

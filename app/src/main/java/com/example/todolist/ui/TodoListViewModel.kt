package com.example.todolist.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.Todo
import com.example.todolist.data.repository.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TodoListUiState {
    data class Success(val todos: List<Todo>, val isOffline: Boolean = false) : TodoListUiState
    data class Error(val message: String, val cachedTodos: List<Todo>? = null) : TodoListUiState
    object Loading : TodoListUiState
}

class TodoListViewModel(private val repository: TodoRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<TodoListUiState>(TodoListUiState.Loading)
    val uiState: StateFlow<TodoListUiState> = _uiState.asStateFlow()

    init {
        loadTodos()
    }

    fun loadTodos() {
        viewModelScope.launch {
            _uiState.value = TodoListUiState.Loading
            try {
                // Try to load cached data first for immediate display
                val cachedTodos = repository.getCachedTodos()
                if (cachedTodos.isNotEmpty()) {
                    _uiState.value = TodoListUiState.Success(cachedTodos, isOffline = false)
                }

                // Then refresh from network
                val (todos, networkSuccess) = repository.getTodos()
                if (networkSuccess) {
                    _uiState.value = TodoListUiState.Success(todos, isOffline = false)
                } else if (cachedTodos.isNotEmpty()) {
                    _uiState.value = TodoListUiState.Success(cachedTodos, isOffline = true)
                } else {
                    _uiState.value = TodoListUiState.Error(
                        "Failed to load todos. Check your internet connection."
                    )
                }
            } catch (e: Exception) {
                val cached = repository.getCachedTodos()
                if (cached.isNotEmpty()) {
                    _uiState.value = TodoListUiState.Success(cached, isOffline = true)
                } else {
                    _uiState.value = TodoListUiState.Error(
                        e.message ?: "An unexpected error occurred"
                    )
                }
            }
        }
    }

    class Factory(private val repository: TodoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodoListViewModel(repository) as T
        }
    }
}

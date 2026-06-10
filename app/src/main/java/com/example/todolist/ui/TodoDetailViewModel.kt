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

sealed interface TodoDetailUiState {
    data class Success(val todo: Todo) : TodoDetailUiState
    data class Error(val message: String) : TodoDetailUiState
    object Loading : TodoDetailUiState
}

class TodoDetailViewModel(private val repository: TodoRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<TodoDetailUiState>(TodoDetailUiState.Loading)
    val uiState: StateFlow<TodoDetailUiState> = _uiState.asStateFlow()

    fun loadTodo(id: Int) {
        viewModelScope.launch {
            _uiState.value = TodoDetailUiState.Loading
            try {
                val todo = repository.getCachedTodoById(id)
                if (todo != null) {
                    _uiState.value = TodoDetailUiState.Success(todo)
                } else {
                    _uiState.value = TodoDetailUiState.Error("Todo not found")
                }
            } catch (e: Exception) {
                _uiState.value = TodoDetailUiState.Error(
                    e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    class Factory(private val repository: TodoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodoDetailViewModel(repository) as T
        }
    }
}

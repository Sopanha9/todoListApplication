package com.example.todolist.data.repository

import com.example.todolist.data.Todo
import com.example.todolist.data.local.TodoDao
import com.example.todolist.data.local.toEntity
import com.example.todolist.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TodoRepository(private val todoDao: TodoDao) {

    suspend fun getCachedTodos(): List<Todo> = withContext(Dispatchers.IO) {
        todoDao.getAllTodos().map { it.toDomain() }
    }

    suspend fun getCachedTodoById(id: Int): Todo? = withContext(Dispatchers.IO) {
        todoDao.getTodoById(id)?.toDomain()
    }

    suspend fun refreshTodos(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.getTodos()
            todoDao.insertAll(response.todos.map { it.toEntity() })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Offline-first: return cache first, then try network
    suspend fun getTodos(): Pair<List<Todo>, Boolean> = withContext(Dispatchers.IO) {
        val cached = todoDao.getAllTodos().map { it.toDomain() }

        val networkSuccess = try {
            val response = RetrofitClient.apiService.getTodos()
            todoDao.insertAll(response.todos.map { it.toEntity() })
            true
        } catch (_: Exception) {
            false
        }

        val result = if (networkSuccess) {
            todoDao.getAllTodos().map { it.toDomain() }
        } else {
            cached
        }

        Pair(result, networkSuccess)
    }
}

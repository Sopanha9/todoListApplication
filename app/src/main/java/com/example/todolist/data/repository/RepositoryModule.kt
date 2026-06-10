package com.example.todolist.data.repository

import com.example.todolist.data.local.TodoDao
import com.example.todolist.data.local.TodoDatabase

object RepositoryModule {
    fun provideRepository(todoDao: TodoDao): TodoRepository {
        return TodoRepository(todoDao)
    }
}

package com.example.todolist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.todolist.data.Todo

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey val id: Int,
    val todo: String,
    val completed: Boolean,
    val userId: Int
) {
    fun toDomain(): Todo = Todo(
        id = id,
        todo = todo,
        completed = completed,
        userId = userId
    )
}

fun Todo.toEntity(): TodoEntity = TodoEntity(
    id = id,
    todo = todo,
    completed = completed,
    userId = userId
)

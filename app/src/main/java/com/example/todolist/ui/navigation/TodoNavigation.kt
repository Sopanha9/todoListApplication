package com.example.todolist.ui.navigation

object TodoRoutes {
    const val TODO_LIST = "todos"
    const val TODO_DETAIL = "todos/{todoId}"
    fun todoDetail(todoId: Int) = "todos/$todoId"
}

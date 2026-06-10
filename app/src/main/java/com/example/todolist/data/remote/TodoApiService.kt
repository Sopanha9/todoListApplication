package com.example.todolist.data.remote

import com.example.todolist.data.Todo
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class TodoListResponse(
    val todos: List<Todo>,
    val total: Int,
    val skip: Int,
    val limit: Int
)

interface TodoApiService {
    @GET("todos")
    suspend fun getTodos(
        @Query("limit") limit: Int = 100
    ): TodoListResponse

    @GET("todos/{id}")
    suspend fun getTodoById(@Path("id") id: Int): Todo
}

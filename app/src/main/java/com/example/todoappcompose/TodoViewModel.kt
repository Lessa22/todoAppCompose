package com.example.todoappcompose

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TodoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TodoRepository

    private val _todos = MutableStateFlow<List<Todo>>(emptyList())
    val todos: StateFlow<List<Todo>> = _todos.asStateFlow()

    init {
        val todoDao = TodoDatabase.getDatabase(application).todoDao()
        repository = TodoRepository(todoDao)

        // Observer les changements dans la DB
        viewModelScope.launch {
            repository.allTodos.collect { todoList ->
                _todos.value = todoList
            }
        }
    }

    fun addTodo(title: String, label: String, priority: Priority) {
        viewModelScope.launch {
            val newTodo = Todo(
                title = title,
                label = label,
                priority = priority,
                isCompleted = false
            )
            repository.insert(newTodo)
        }
    }

    fun toggleTodo(todo: Todo) {
        viewModelScope.launch {
            val updatedTodo = todo.copy(isCompleted = !todo.isCompleted)
            repository.update(updatedTodo)
        }
    }

    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            repository.delete(todo)
        }
    }

    fun deleteAllTodos() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }
}
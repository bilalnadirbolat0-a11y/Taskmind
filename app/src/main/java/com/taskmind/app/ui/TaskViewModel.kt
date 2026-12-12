package com.taskmind.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.taskmind.app.TaskmindApp
import com.taskmind.app.data.TaskEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as TaskmindApp).repo
    val tasks = repo.tasks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(t: TaskEntity) = viewModelScope.launch { repo.save(t) }
    fun delete(t: TaskEntity) = viewModelScope.launch { repo.delete(t) }
    fun toggle(t: TaskEntity) = viewModelScope.launch { if (t.done) repo.uncomplete(t) else repo.complete(t) }
    fun snooze(t: TaskEntity, millis: Long) = viewModelScope.launch { repo.snooze(t, millis) }
}

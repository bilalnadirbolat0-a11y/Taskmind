package com.taskmind.app

import android.app.Application
import androidx.room.Room
import com.taskmind.app.data.AppDb
import com.taskmind.app.data.TaskRepository

class TaskmindApp : Application() {
    lateinit var repo: TaskRepository
    override fun onCreate() {
        super.onCreate()
        val db = Room.databaseBuilder(this, AppDb::class.java, "taskmind.db").build()
        repo = TaskRepository(db.taskDao())
    }
}

package com.taskmind.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "Genel",
    val dueAt: Long? = null,
    val repeat: String = "NONE", // NONE, DAILY, WEEKLY
    val done: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY done ASC, dueAt IS NULL, dueAt ASC")
    fun observeAll(): Flow<List<TaskEntity>>
    @Insert suspend fun insert(t: TaskEntity): Long
    @Update suspend fun update(t: TaskEntity)
    @Delete suspend fun delete(t: TaskEntity)
}

@Database(entities = [TaskEntity::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}

class TaskRepository(private val dao: TaskDao) {
    val tasks: Flow<List<TaskEntity>> = dao.observeAll()

    suspend fun save(t: TaskEntity) { if (t.id == 0L) dao.insert(t) else dao.update(t) }
    suspend fun delete(t: TaskEntity) = dao.delete(t)

    /** Tamamlar; tekrarlayan görevse bir sonraki örneği oluşturur. */
    suspend fun complete(t: TaskEntity) {
        val now = System.currentTimeMillis()
        dao.update(t.copy(done = true, completedAt = now))
        val step = when (t.repeat) { "DAILY" -> DAY; "WEEKLY" -> 7 * DAY; else -> 0L }
        if (step > 0 && t.dueAt != null) {
            var next = t.dueAt + step
            while (next <= now) next += step
            dao.insert(t.copy(id = 0, dueAt = next, done = false, completedAt = null))
        }
    }

    suspend fun uncomplete(t: TaskEntity) = dao.update(t.copy(done = false, completedAt = null))

    suspend fun snooze(t: TaskEntity, millis: Long) {
        val base = maxOf(t.dueAt ?: 0L, System.currentTimeMillis())
        dao.update(t.copy(dueAt = base + millis))
    }

    companion object { const val DAY = 24L * 60 * 60 * 1000 }
}

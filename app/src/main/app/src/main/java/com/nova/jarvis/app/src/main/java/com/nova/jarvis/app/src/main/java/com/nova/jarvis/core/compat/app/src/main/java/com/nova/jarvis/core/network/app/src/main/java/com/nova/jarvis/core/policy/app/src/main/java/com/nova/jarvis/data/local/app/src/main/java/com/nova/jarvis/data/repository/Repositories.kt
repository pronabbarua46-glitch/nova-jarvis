package com.nova.jarvis.data.repository

import com.nova.jarvis.data.local.NoteDao
import com.nova.jarvis.data.local.TaskDao
import com.nova.jarvis.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dao: TaskDao) {
    fun observeTasks(): Flow<List<TaskEntity>> = dao.observeAll()
    fun observePendingCount(): Flow<Int> = dao.observePendingCount()
    suspend fun pendingCount(): Int = dao.pendingCount()

    suspend fun add(title: String) {
        dao.insert(TaskEntity(title = title.trim()))
    }

    suspend fun setDone(task: TaskEntity, done: Boolean) {
        dao.update(task.copy(isDone = done))
    }

    suspend fun delete(id: Long) = dao.deleteById(id)
}

class NoteRepository(private val dao: NoteDao) {
    fun observeNotes(): Flow<List<com.nova.jarvis.data.local.NoteEntity>> = dao.observeAll()
    fun observeCount(): Flow<Int> = dao.observeCount()

    suspend fun add(title: String, body: String) {
        dao.insert(com.nova.jarvis.data.local.NoteEntity(title = title.trim(), body = body.trim()))
    }

    suspend fun delete(id: Long) = dao.deleteById(id)
}

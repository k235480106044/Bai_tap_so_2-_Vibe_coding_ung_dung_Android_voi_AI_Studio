package com.example.data

import kotlinx.coroutines.flow.Flow

class AssignmentRepository(
    private val dao: AssignmentDao,
) {
    val assignments: Flow<List<AssignmentEntity>> = dao.observeAll()

    suspend fun addAssignment(
        title: String,
        subject: String,
        dueAtMillis: Long,
        note: String,
    ): Long {
        val entity = AssignmentEntity(
            title = title.trim(),
            subject = subject.trim(),
            dueAtMillis = dueAtMillis,
            note = note.trim(),
            isCompleted = false,
            createdAtMillis = System.currentTimeMillis(),
        )
        return dao.insert(entity)
    }

    suspend fun restoreAssignment(entity: AssignmentEntity): Long {
        return dao.insert(entity)
    }

    suspend fun updateAssignment(
        existing: AssignmentEntity,
        title: String,
        subject: String,
        dueAtMillis: Long,
        note: String,
    ) {
        dao.update(
            existing.copy(
                title = title.trim(),
                subject = subject.trim(),
                dueAtMillis = dueAtMillis,
                note = note.trim(),
            )
        )
    }

    suspend fun setCompleted(id: Long, isCompleted: Boolean) {
        dao.updateCompletion(id = id, isCompleted = isCompleted)
    }

    suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }
}

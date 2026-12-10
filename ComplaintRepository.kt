package com.fixit.app.data

import kotlinx.coroutines.flow.Flow

class ComplaintRepository(private val dao: ComplaintDao) {

    val complaints: Flow<List<Complaint>> = dao.observeAll()

    fun complaint(id: Long): Flow<Complaint?> = dao.observe(id)

    fun logs(id: Long): Flow<List<StatusLog>> = dao.observeLogs(id)

    suspend fun create(complaint: Complaint): Long {
        val id = dao.insert(complaint)
        dao.insertLog(
            StatusLog(
                complaintId = id,
                status = Status.PENDING,
                note = "Complaint submitted and routed to ${complaint.department.label}",
                timestamp = complaint.createdAt
            )
        )
        return id
    }

    suspend fun updateStatus(complaint: Complaint, newStatus: Status, note: String) {
        val now = System.currentTimeMillis()
        dao.update(
            complaint.copy(
                status = newStatus,
                updatedAt = now,
                staffNote = note.ifBlank { complaint.staffNote }
            )
        )
        dao.insertLog(
            StatusLog(
                complaintId = complaint.id,
                status = newStatus,
                note = note.ifBlank { "Status changed to ${newStatus.label}" },
                timestamp = now
            )
        )
    }
}

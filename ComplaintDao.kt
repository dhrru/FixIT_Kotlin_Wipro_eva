package com.fixit.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ComplaintDao {
    @Insert
    suspend fun insert(complaint: Complaint): Long

    @Update
    suspend fun update(complaint: Complaint)

    @Query("SELECT * FROM complaints ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Complaint>>

    @Query("SELECT * FROM complaints WHERE id = :id")
    fun observe(id: Long): Flow<Complaint?>

    @Insert
    suspend fun insertLog(log: StatusLog)

    @Query("SELECT * FROM status_logs WHERE complaintId = :id ORDER BY timestamp ASC")
    fun observeLogs(id: Long): Flow<List<StatusLog>>
}

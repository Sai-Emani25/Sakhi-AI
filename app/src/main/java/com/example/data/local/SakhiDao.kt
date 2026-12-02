package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SakhiDao {
    @Query("SELECT * FROM cycle_logs ORDER BY startDateEpochDay DESC, createdAtMillis DESC")
    fun observeCycleLogs(): Flow<List<CycleLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCycleLog(log: CycleLogEntity)

    @Query("DELETE FROM cycle_logs WHERE id = :id")
    suspend fun deleteCycleLog(id: Long)

    @Query("SELECT * FROM sakhi_messages ORDER BY timestampMillis ASC")
    fun observeMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("DELETE FROM sakhi_messages")
    suspend fun clearMessages()

    @Query("SELECT * FROM checkup_requests ORDER BY createdAtMillis DESC")
    fun observeCheckupRequests(): Flow<List<CheckupRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckupRequest(request: CheckupRequestEntity)

    @Query("DELETE FROM checkup_requests WHERE id = :id")
    suspend fun deleteCheckupRequest(id: Long)

    @Query("SELECT * FROM resource_orders ORDER BY createdAtMillis DESC")
    fun observeResourceOrders(): Flow<List<ResourceOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResourceOrder(order: ResourceOrderEntity)

    @Query("DELETE FROM resource_orders WHERE id = :id")
    suspend fun deleteResourceOrder(id: Long)
}

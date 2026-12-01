package dev.rcht.jist.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import dev.rcht.jist.data.db.entity.SummaryEntity

/**
 * Core summary writes and read-state management. Split out of the former
 * monolithic SummaryDao so each generated Room _Impl stays under 500 lines.
 */
@Dao
interface SummaryDao {

    @Insert
    suspend fun insert(summary: SummaryEntity): Long

    @Query("SELECT * FROM summaries WHERE id = :id")
    suspend fun getById(id: Long): SummaryEntity?

    @Query("SELECT * FROM summaries WHERE isRead = 0 ORDER BY createdAt ASC")
    suspend fun getUnread(): List<SummaryEntity>

    @Query("SELECT * FROM summaries WHERE conversationKey = :key ORDER BY createdAt DESC LIMIT 1")
    suspend fun getByConversationKey(key: String): SummaryEntity?

    @Query("UPDATE summaries SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("UPDATE summaries SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("SELECT COUNT(*) FROM summaries WHERE isRead = 0")
    suspend fun countUnread(): Int

    @Query("DELETE FROM summaries WHERE createdAt < :before")
    suspend fun deleteOlderThan(before: Long)

    @Query("DELETE FROM summaries WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Delete
    suspend fun delete(summary: SummaryEntity)
}

package dev.rcht.jist.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import dev.rcht.jist.data.db.entity.NotificationEntity

/**
 * Conversation-scoped notification reads. Split out of the former monolithic
 * NotificationDao so each generated Room _Impl stays under 500 lines.
 */
@Dao
interface NotificationConversationDao {

    @Query("SELECT * FROM notifications WHERE conversationKey = :key AND isSummarized = 0 ORDER BY timestamp ASC")
    suspend fun getUnsummarizedForKey(key: String): List<NotificationEntity>

    @Query("SELECT * FROM notifications WHERE conversationKey = :key ORDER BY timestamp ASC")
    suspend fun getByConversationKey(key: String): List<NotificationEntity>

    @Query("SELECT * FROM notifications WHERE conversationKey = :key AND timestamp >= :timeFrom AND timestamp <= :timeTo ORDER BY timestamp ASC")
    suspend fun getByConversationKeyAndTimeRange(key: String, timeFrom: Long, timeTo: Long): List<NotificationEntity>

    @Query("SELECT * FROM notifications WHERE id = :id")
    suspend fun getById(id: Long): NotificationEntity?
}

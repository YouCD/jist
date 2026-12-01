package dev.rcht.jist.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import dev.rcht.jist.data.db.entity.ConversationRow

/**
 * Aggregate/statistics queries over notifications. Split out of the former
 * monolithic NotificationDao so each generated Room _Impl stays under 500
 * lines.
 */
@Dao
interface NotificationStatsDao {

    @Query("SELECT packageName, title, conversationKey, COUNT(*) AS count, MAX(timestamp) AS lastSeen FROM notifications GROUP BY conversationKey ORDER BY lastSeen DESC")
    suspend fun listConversations(): List<ConversationRow>

    @Query("""
        SELECT DISTINCT conversationKey FROM notifications 
        WHERE isSummarized = 0 
        GROUP BY conversationKey 
        HAVING COUNT(*) >= :minCount
    """)
    suspend fun getPendingConversationKeys(minCount: Int): List<String>

    @Query("SELECT COUNT(*) FROM notifications")
    suspend fun count(): Int

    @Query("SELECT MIN(timestamp) FROM notifications")
    suspend fun oldestTimestamp(): Long?
}

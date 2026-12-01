package dev.rcht.jist.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import dev.rcht.jist.data.db.entity.SummaryEntity

/**
 * Whole-row summary queries and token usage stats. Split out of the former
 * monolithic SummaryDao so each generated Room _Impl stays under 500 lines.
 */
@Dao
interface SummaryQueryDao {

    @Query("SELECT * FROM summaries ORDER BY createdAt DESC")
    suspend fun getAll(): List<SummaryEntity>

    @Query("SELECT * FROM summaries ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getRecent(limit: Int, offset: Int): List<SummaryEntity>

    @Query("SELECT * FROM summaries WHERE conversationKey = :key ORDER BY createdAt DESC")
    suspend fun getForConversation(key: String): List<SummaryEntity>

    @Query("SELECT * FROM summaries WHERE appName = :appName ORDER BY createdAt DESC")
    suspend fun getByApp(appName: String): List<SummaryEntity>

    @Query("SELECT SUM(tokenCount) FROM summaries WHERE createdAt >= :since")
    suspend fun getTotalTokensSince(since: Long): Int?
}

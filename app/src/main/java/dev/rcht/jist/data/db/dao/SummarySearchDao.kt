package dev.rcht.jist.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import dev.rcht.jist.data.db.entity.SummaryEntity

/**
 * LIKE and FTS5 full-text search over summaries. Split out of the former
 * monolithic SummaryDao so each generated Room _Impl stays under 500 lines.
 */
@Dao
interface SummarySearchDao {

    @Query("SELECT * FROM summaries WHERE summaryText LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    suspend fun search(query: String): List<SummaryEntity>

    @Query("""
        SELECT s.* FROM summaries s
        WHERE s.id IN (
            SELECT rowid FROM summaries_fts WHERE summaries_fts MATCH :query
        )
        ORDER BY s.createdAt DESC
    """)
    suspend fun searchFts(query: String): List<SummaryEntity>

    @Query("""
        SELECT s.* FROM summaries s
        WHERE appName = :appName
        AND s.id IN (
            SELECT rowid FROM summaries_fts WHERE summaries_fts MATCH :query
        )
        ORDER BY s.createdAt DESC
    """)
    suspend fun searchFtsByApp(query: String, appName: String): List<SummaryEntity>
}

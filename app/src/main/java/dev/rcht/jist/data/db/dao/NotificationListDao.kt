package dev.rcht.jist.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import dev.rcht.jist.data.db.entity.NotificationEntity

/**
 * Bulk notification reads (whole-table, unsummarized, paged, per-app). Split
 * out of the former monolithic NotificationDao so each generated Room _Impl
 * stays under 500 lines.
 */
@Dao
interface NotificationListDao {

    @Query("SELECT * FROM notifications WHERE isSummarized = 0 ORDER BY timestamp ASC")
    suspend fun getAllUnsummarized(): List<NotificationEntity>

    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    suspend fun getAll(): List<NotificationEntity>

    @Query("SELECT * FROM notifications ORDER BY timestamp DESC LIMIT :limit OFFSET :offset")
    suspend fun getRecent(limit: Int, offset: Int): List<NotificationEntity>

    @Query("SELECT * FROM notifications WHERE packageName = :packageName ORDER BY timestamp DESC")
    suspend fun getByApp(packageName: String): List<NotificationEntity>
}

package dev.rcht.jist.data.repository

import dev.rcht.jist.data.db.dao.NotificationConversationDao
import dev.rcht.jist.data.db.dao.NotificationDao
import dev.rcht.jist.data.db.dao.NotificationListDao
import dev.rcht.jist.data.db.dao.NotificationStatsDao
import dev.rcht.jist.data.db.entity.ConversationRow
import dev.rcht.jist.data.db.entity.NotificationEntity

/**
 * Facade over the split notification DAOs (core writes, conversation reads,
 * bulk reads, stats). The public surface is unchanged so callers do not need
 * to know which DAO a call is routed to.
 */
class NotificationRepository(
    private val notificationDao: NotificationDao,
    private val conversationDao: NotificationConversationDao,
    private val listDao: NotificationListDao,
    private val statsDao: NotificationStatsDao
) {
    
    suspend fun insert(notification: NotificationEntity): Long {
        return notificationDao.insert(notification)
    }

    suspend fun insertOrUpdate(notification: NotificationEntity): Long {
        return notificationDao.insertOrUpdate(notification)
    }
    
    suspend fun insertAll(notifications: List<NotificationEntity>) {
        notificationDao.insertAll(notifications)
    }

    suspend fun update(notification: NotificationEntity) {
        notificationDao.update(notification)
    }
    
    suspend fun getUnsummarizedForKey(key: String): List<NotificationEntity> {
        return conversationDao.getUnsummarizedForKey(key)
    }

    suspend fun getUnsummarizedByConversationKey(key: String): List<NotificationEntity> {
        return conversationDao.getUnsummarizedForKey(key)
    }

    suspend fun getAllUnsummarized(): List<NotificationEntity> {
        return listDao.getAllUnsummarized()
    }

    suspend fun getAll(): List<NotificationEntity> {
        return listDao.getAll()
    }

    suspend fun deleteByIds(ids: List<Long>) {
        notificationDao.deleteByIds(ids)
    }

    suspend fun updatePendingIntentData(id: Long, data: String) {
        notificationDao.updatePendingIntentData(id, data)
    }

    suspend fun getById(id: Long): NotificationEntity? {
        return conversationDao.getById(id)
    }

    suspend fun findByNotificationKey(pkg: String, tag: String?, nid: Int): NotificationEntity? {
        return notificationDao.findByNotificationKey(pkg, tag, nid)
    }

    suspend fun findByContentDedup(pkg: String, title: String, content: String, now: Long, windowMs: Long): NotificationEntity? {
        return notificationDao.findByContentDedup(pkg, title, content, now, windowMs)
    }
    
    suspend fun getPendingConversationKeys(minCount: Int): List<String> {
        return statsDao.getPendingConversationKeys(minCount)
    }
    
    suspend fun markSummarized(ids: List<Long>, summaryId: Long) {
        notificationDao.markSummarized(ids, summaryId)
    }
    
    suspend fun getRecent(limit: Int = 50, offset: Int = 0): List<NotificationEntity> {
        return listDao.getRecent(limit, offset)
    }
    
    suspend fun getByApp(packageName: String): List<NotificationEntity> {
        return listDao.getByApp(packageName)
    }
    
    suspend fun deleteOlderThan(timestampMs: Long) {
        notificationDao.deleteOlderThan(timestampMs)
    }
    
    suspend fun count(): Int {
        return statsDao.count()
    }

    suspend fun deleteAll() {
        notificationDao.deleteAll()
    }
    
    suspend fun getByConversationKey(key: String): List<NotificationEntity> {
        return conversationDao.getByConversationKey(key)
    }

    suspend fun getByConversationKeyAndTimeRange(key: String, timeFrom: Long, timeTo: Long): List<NotificationEntity> {
        return conversationDao.getByConversationKeyAndTimeRange(key, timeFrom, timeTo)
    }

    suspend fun listConversations(): List<ConversationRow> {
        return statsDao.listConversations()
    }

    suspend fun oldestTimestamp(): Long? {
        return statsDao.oldestTimestamp()
    }
}

package dev.rcht.jist.data.repository

import dev.rcht.jist.data.db.dao.ChatMessageCountRow
import dev.rcht.jist.data.db.dao.ChatMessageDao
import dev.rcht.jist.data.db.entity.ChatMessageEntity

class ChatMessageRepository(private val dao: ChatMessageDao) {

    suspend fun insert(message: ChatMessageEntity): Long = dao.insert(message)

    suspend fun insertAll(messages: List<ChatMessageEntity>) = dao.insertAll(messages)

    suspend fun getByWatchedChat(chatId: Long): List<ChatMessageEntity> =
        dao.getByWatchedChat(chatId)

    suspend fun getRecentByChat(pkg: String, cid: String, limit: Int = 50): List<ChatMessageEntity> =
        dao.getRecentByChat(pkg, cid, limit)

    suspend fun findByMsgSeq(pkg: String, cid: String, seq: Long): ChatMessageEntity? =
        dao.findByMsgSeq(pkg, cid, seq)

    suspend fun getByChatAndTimeRange(chatAppKey: String, chatId: String, timeFrom: Long, timeTo: Long): List<ChatMessageEntity> =
        dao.getByChatAndTimeRange(chatAppKey, chatId, timeFrom, timeTo)

    suspend fun countByWatchedChat(chatId: Long): Int = dao.countByWatchedChat(chatId)

    suspend fun countAllByWatchedChat(): List<ChatMessageCountRow> = dao.countAllByWatchedChat()

    suspend fun getLatestForAllChats(): List<ChatMessageEntity> = dao.getLatestForAllChats()

    suspend fun maxTimestampByWatchedChat(chatId: Long): Long? = dao.maxTimestampByWatchedChat(chatId)

    suspend fun deleteByIds(vararg ids: Long) = dao.deleteByIds(*ids)

    suspend fun deleteByWatchedChat(chatId: Long) = dao.deleteByWatchedChat(chatId)

    suspend fun deleteOlderThan(before: Long) = dao.deleteOlderThan(before)

    /** Delete only the given chat's messages older than [before]. */
    suspend fun deleteOlderThan(chatId: Long, before: Long) =
        dao.deleteOlderThan(chatId, before)
}

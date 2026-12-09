package chat.did.model

import chat.did.common.Ids
import kotlinx.serialization.Serializable

@Serializable
public enum class ChatType {
    DIRECT,
    GROUP,
    CHANNEL,
}

/**
 * Чат (диалог, группа или канал).
 * Для direct-чатов title и avatarUrl обычно null (берутся из профиля собеседника).
 */
@Serializable
public data class Chat(
    val id: String,
    val type: ChatType,
    val title: String?,
    val avatarUrl: String?,
    val participants: List<String>,
    val createdAtMillis: Long,
    val lastMessageId: String? = null,
    val lastMessageAtMillis: Long? = null,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
) {
    public companion object {
        public fun createDirect(user1: String, user2: String, createdAtMillis: Long): Chat {
            // Сортируем ID, чтобы порядок не влиял на логику
            val participants = listOf(user1, user2).sorted()
            return Chat(
                id = Ids.newId(),
                type = ChatType.DIRECT,
                title = null,
                avatarUrl = null,
                participants = participants,
                createdAtMillis = createdAtMillis,
            )
        }
    }
}

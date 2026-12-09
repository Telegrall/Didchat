package chat.did.model

import chat.did.common.Ids
import kotlinx.serialization.Serializable

/**
 * Основное сообщение в чате.
 * Хранит контент, статус доставки и метаданные.
 */
@Serializable
public data class Message(
    val id: String,
    val chatId: String,
    val senderId: String,
    val content: MessageContent,
    val state: DeliveryState = DeliveryState.PENDING,
    val createdAtMillis: Long,
    val editedAtMillis: Long? = null,
    val replyToMessageId: String? = null,
    val isPinned: Boolean = false,
) {
    public companion object {
        public fun create(
            chatId: String,
            senderId: String,
            content: MessageContent,
            createdAtMillis: Long,
            replyToMessageId: String? = null,
        ): Message = Message(
            id = Ids.newId(),
            chatId = chatId,
            senderId = senderId,
            content = content,
            state = DeliveryState.PENDING,
            createdAtMillis = createdAtMillis,
            replyToMessageId = replyToMessageId,
        )
    }
}

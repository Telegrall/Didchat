package chat.did.model

import kotlinx.serialization.Serializable

/**
 * Статус доставки сообщения.
 * Отображается в UI как иконка: часы → одна галка → две галки → две цветные галки → ошибка.
 */
@Serializable
public enum class DeliveryState {

    /** Сообщение создано локально, ждёт отправки. В UI — часы. */
    PENDING,

    /** Сообщение передано транспорту/серверу. В UI — одна галка. */
    SENT,

    /** Все получатели подтвердили получение (ACK). В UI — две галки. */
    DELIVERED,

    /** Все получатели подтвердили прочтение. В UI — две цветные галки. */
    READ,

    /** Отправка не удалась после исчерпания повторов. В UI — восклицательный знак. */
    FAILED;

    /**
     * Проверка, что статус не ниже переданного.
     * Например, DELIVERED.isAtLeast(SENT) == true.
     */
    public fun isAtLeast(state: DeliveryState): Boolean = ordinal >= state.ordinal

    /**
     * Валидация перехода между статусами.
     * Запрещает «откат» статуса, кроме перехода в FAILED.
     */
    public fun canTransitionTo(next: DeliveryState): Boolean = when {
        next == FAILED -> true
        next == this -> false
        next.ordinal > ordinal -> true
        else -> false
    }
}

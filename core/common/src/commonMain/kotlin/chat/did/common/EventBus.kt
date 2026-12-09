package chat.did.common

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.filterIsInstance

/**
 * Шина доменных событий.
 * Нужна, чтобы feature/* не зависели друг от друга напрямую.
 * События — обычные immutable-классы из core/eventbus (появится в B6).
 */
public interface EventBus {

    /** Публикация с ожиданием, если буфер переполнен. Событие не теряется. */
    public suspend fun publish(event: Any)

    /** Быстрая публикация без ожидания. false — буфер полон, вызывающий решает сам. */
    public fun tryPublish(event: Any): Boolean

    /** Поток всех событий. Подписчики фильтруют нужные типы через eventsOf(). */
    public fun events(): Flow<Any>
}

/**
 * Реализация на SharedFlow.
 * replay = 0: новый подписчик не получает старые события (это шина, а не состояние).
 */
public class SharedFlowEventBus(
    extraBufferCapacity: Int = DEFAULT_EXTRA_BUFFER_CAPACITY,
) : EventBus {

    init {
        require(extraBufferCapacity >= 0) { "extraBufferCapacity must be >= 0" }
    }

    private val bus: MutableSharedFlow<Any> = MutableSharedFlow(
        replay = 0,
        extraBufferCapacity = extraBufferCapacity,
        onBufferOverflow = BufferOverflow.SUSPEND,
    )

    override suspend fun publish(event: Any) {
        bus.emit(event)
    }

    override fun tryPublish(event: Any): Boolean = bus.tryEmit(event)

    override fun events(): Flow<Any> = bus.asSharedFlow()

    public companion object {
        public const val DEFAULT_EXTRA_BUFFER_CAPACITY: Int = 256
    }
}

/** Типизированная подписка: bus.eventsOf<MessageDeleted>() */
public inline fun <reified T : Any> EventBus.eventsOf(): Flow<T> = events().filterIsInstance()

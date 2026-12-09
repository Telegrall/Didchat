package chat.did.common

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

/**
 * Абстракция часов для тестирования.
 * В продакшене — системное время, в тестах — фиксированное.
 */
public interface DidClock {
    /** Текущий момент времени в UTC. */
    public fun now(): Instant

    /** Текущее время в миллисекундах Unix epoch. */
    public fun nowMillis(): Long = now().toEpochMilliseconds()
}

/** Реализация по умолчанию: системные часы. */
public object SystemClock : DidClock {
    override fun now(): Instant = Clock.System.now()
}

/** Тестовая реализация с фиксированным временем. */
public class FixedClock(initial: Instant) : DidClock {

    private var current: Instant = initial

    override fun now(): Instant = current

    /** Сматывает часы вперёд. */
    public fun advance(millis: Long) {
        current = Instant.fromEpochMilliseconds(current.toEpochMilliseconds() + millis)
    }

    /** Устанавливает конкретное время. */
    public fun set(instant: Instant) {
        current = instant
    }
}

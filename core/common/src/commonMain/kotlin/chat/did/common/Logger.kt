package chat.did.common

/**
 * Логирование без платформенных зависимостей.
 * В релизе DEBUG и INFO отключаются, остаются только WARN и ERROR.
 * Платформенный вывод делегируется через LogSink (настраивается в DI).
 */
public enum class LogLevel {
    DEBUG, INFO, WARN, ERROR,
}

/**
 * Единая точка логирования.
 * Не использует println напрямую — только через sink.
 */
public object Logger {

    /** Минимальный уровень, который попадает в вывод. */
    public var minLevel: LogLevel = LogLevel.DEBUG

    /** Платформенный приёмник логов. По умолчанию — ничего не пишет. */
    public var sink: LogSink = NoOpLogSink

    /** Тег по умолчанию. Модули могут переопределять через tag(). */
    private const val DEFAULT_TAG: String = "DidChat"

    public fun debug(tag: String = DEFAULT_TAG, message: () -> String) {
        log(LogLevel.DEBUG, tag, message)
    }

    public fun info(tag: String = DEFAULT_TAG, message: () -> String) {
        log(LogLevel.INFO, tag, message)
    }

    public fun warn(tag: String = DEFAULT_TAG, message: () -> String, error: Throwable? = null) {
        log(LogLevel.WARN, tag, message, error)
    }

    public fun error(tag: String = DEFAULT_TAG, message: () -> String, error: Throwable? = null) {
        log(LogLevel.ERROR, tag, message, error)
    }

    private fun log(level: LogLevel, tag: String, message: () -> String, error: Throwable? = null) {
        if (level < minLevel) return
        // Message вычисляется лениво: если уровень отключён — не тратим ресурсы на конкатенацию.
        sink.write(level, tag, message(), error)
    }
}

/**
 * Платформенный приёмник логов.
 * На Андроиде — android.util.Log, в консоли — println, на сервере — структурированный вывод.
 */
public interface LogSink {
    public fun write(level: LogLevel, tag: String, message: String, error: Throwable?)
}

/** Заглушка: ничего не пишет. Используется до инициализации DI. */
internal object NoOpLogSink : LogSink {
    override fun write(level: LogLevel, tag: String, message: String, error: Throwable?) {
        // Намеренно пусто: логи не должны писать до явной инициализации.
    }
}

package chat.did.common

/**
 * Единый результат операции. Заменяет бросание исключений наружу из usecase.
 *
 * @param T тип успешного значения
 */
public sealed interface DidResult<out T> {
    public data class Ok<out T>(val value: T) : DidResult<T>
    public data class Err(val error: DidError) : DidResult<Nothing>
}

/**
 * Иерархия всех ошибок приложения.
 * Каждая подкатегория несёт человекочитаемое сообщение и опциональную причину.
 */
public sealed class DidError(
    public open val message: String,
    public open val cause: Throwable? = null,
) {
    /** Ошибки сети: таймауты, недоступность хоста, отказ в соединении. */
    public data class Network(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    /** Ошибки локальной БД: чтение, запись, миграции. */
    public data class Database(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    /** Ошибки криптографии: неверный ключ, повреждённый шифртекст. */
    public data class Crypto(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    /** Ошибки валидации входных данных. */
    public data class Validation(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    /** Ошибки сессии: токен истёк, устройство отозвано. */
    public data class Session(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    /** Ошибки медиа: сжатие, транскодирование, чтение файла. */
    public data class Media(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    /** Ошибки протокола: неверный формат конверта, неизвестный op. */
    public data class Protocol(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    /** Превышение лимитов: размер файла, частота запросов. */
    public data class Limit(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    /** Операция отменена пользователем или системой. */
    public data object Cancelled : DidError("Операция отменена")

    /** Неизвестная ошибка. */
    public data class Unknown(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    override fun toString(): String = "${this::class.simpleName}: $message"
}

/** Оборачивает результат функции в DidResult. Исключения не выходят наружу. */
public inline fun <T> didRunCatching(block: () -> T): DidResult<T> = try {
    DidResult.Ok(block())
} catch (t: Throwable) {
    DidResult.Err(t.toDidError())
}

/** Преобразует произвольный Throwable в DidError. */
public fun Throwable.toDidError(): DidError = when (this) {
    is kotlinx.coroutines.CancellationException -> DidError.Cancelled
    is java.net.SocketTimeoutException -> DidError.Network("Таймаут соединения", this)
    is java.net.UnknownHostException -> DidError.Network("Хост недоступен", this)
    is java.io.IOException -> DidError.Network("Сетевая ошибка", this)
    is IllegalArgumentException -> DidError.Validation(this.message ?: "Некорректный ввод", this)
    else -> DidError.Unknown(this.message ?: "Неизвестная ошибка", this)
}

/** Извлекает значение или бросает причину ошибки. Используется на самом верху (в UI-слое). */
public fun <T> DidResult<T>.getOrThrow(): T = when (this) {
    is DidResult.Ok -> value
    is DidResult.Err -> throw error.cause ?: IllegalStateException(error.message)
}

/** Извлекает значение или возвращает null. */
public fun <T> DidResult<T>.getOrNull(): T? = when (this) {
    is DidResult.Ok -> value
    is DidResult.Err -> null
}

/** Извлекает значение или возвращает дефолт. */
public fun <T> DidResult<T>.getOrDefault(default: T): T = when (this) {
    is DidResult.Ok -> value
    is DidResult.Err -> default
}

/** Применяет функцию к успешному значению, пробрасывая ошибку дальше. */
public inline fun <T, R> DidResult<T>.map(transform: (T) -> R): DidResult<R> = when (this) {
    is DidResult.Ok -> DidResult.Ok(transform(value))
    is DidResult.Err -> this
}

/** Последовательная композиция операций, возвращающих DidResult. */
public inline fun <T, R> DidResult<T>.flatMap(transform: (T) -> DidResult<R>): DidResult<R> = when (this) {
    is DidResult.Ok -> transform(value)
    is DidResult.Err -> this
}

/** Выполняет действие при успехе, возвращая исходный результат. */
public inline fun <T> DidResult<T>.onSuccess(action: (T) -> Unit): DidResult<T> {
    if (this is DidResult.Ok) action(value)
    return this
}

/** Выполняет действие при ошибке, возвращая исходный результат. */
public inline fun <T> DidResult<T>.onError(action: (DidError) -> Unit): DidResult<T> {
    if (this is DidResult.Err) action(error)
    return this
}

/** Разворачивает результат в одно значение через две функции. */
public inline fun <T, R> DidResult<T>.fold(
    onOk: (T) -> R,
    onErr: (DidError) -> R,
): R = when (this) {
    is DidResult.Ok -> onOk(value)
    is DidResult.Err -> onErr(error)
  }

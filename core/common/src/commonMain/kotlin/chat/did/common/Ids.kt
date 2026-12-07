package chat.did.common

import kotlinx.coroutines.CancellationException

/**
 * Единый результат операции.
 * Usecase возвращает DidResult, а не бросает исключения наружу.
 */
public sealed interface DidResult<out T> {
    public data class Ok<out T>(val value: T) : DidResult<T>

    public data class Err(val error: DidError) : DidResult<Nothing>
}

/**
 * Иерархия всех ошибок приложения.
 * message — для логов/разработчика, пользовательские строки будут в ресурсах.
 */
public sealed class DidError(
    public open val message: String,
    public open val cause: Throwable? = null,
) {
    public data class Network(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    public data class Database(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    public data class Crypto(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    public data class Validation(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    public data class Session(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    public data class Media(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    public data class Protocol(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    public data class Limit(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    public data object Cancelled : DidError("Операция отменена")

    public data class Unknown(
        override val message: String,
        override val cause: Throwable? = null,
    ) : DidError(message, cause)

    override fun toString(): String = "${this::class.simpleName}: $message"
}

/**
 * Оборачивает результат функции в DidResult.
 * CancellationException пробрасываем — иначе сломаем structured concurrency.
 */
public inline fun <T> didRunCatching(block: () -> T): DidResult<T> = try {
    DidResult.Ok(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (error: IllegalArgumentException) {
    DidResult.Err(DidError.Validation(error.message ?: "Некорректный ввод", error))
} catch (error: Throwable) {
    DidResult.Err(error.toDidError())
}

/** KMP-чистая классификация ошибок. Сетевые исключения уточнит core/network. */
public fun Throwable.toDidError(): DidError = when (this) {
    is CancellationException -> DidError.Cancelled
    is IllegalArgumentException -> DidError.Validation(message ?: "Некорректный ввод", this)
    else -> DidError.Unknown(message ?: "Неизвестная ошибка", this)
}

/** Извлекает значение или бросает причину ошибки. Только для верхнего слоя/тестов. */
public fun <T> DidResult<T>.getOrThrow(): T = when (this) {
    is DidResult.Ok -> value
    is DidResult.Err -> throw error.cause ?: IllegalStateException(error.message)
}

public fun <T> DidResult<T>.getOrNull(): T? = when (this) {
    is DidResult.Ok -> value
    is DidResult.Err -> null
}

public fun <T> DidResult<T>.getOrDefault(default: T): T = when (this) {
    is DidResult.Ok -> value
    is DidResult.Err -> default
}

public inline fun <T, R> DidResult<T>.map(transform: (T) -> R): DidResult<R> = when (this) {
    is DidResult.Ok -> DidResult.Ok(transform(value))
    is DidResult.Err -> this
}

public inline fun <T, R> DidResult<T>.flatMap(transform: (T) -> DidResult<R>): DidResult<R> = when (this) {
    is DidResult.Ok -> transform(value)
    is DidResult.Err -> this
}

public inline fun <T> DidResult<T>.onSuccess(action: (T) -> Unit): DidResult<T> {
    if (this is DidResult.Ok) action(value)
    return this
}

public inline fun <T> DidResult<T>.onError(action: (DidError) -> Unit): DidResult<T> {
    if (this is DidResult.Err) action(error)
    return this
}

public inline fun <T, R> DidResult<T>.fold(
    onOk: (T) -> R,
    onErr: (DidError) -> R,
): R = when (this) {
    is DidResult.Ok -> onOk(value)
    is DidResult.Err -> onErr(error)
}

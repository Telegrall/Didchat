package chat.did.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Инъектируемые корутин-диспетчеры.
 * В продакшене — реальные, в тестах — подменяются на TestDispatcher.
 * Не привязаны к платформе: на всех таргетах используют Dispatchers.Default.
 * Если нужен Main-thread диспетчер (Android UI), он подключается в DI-модуле платформы.
 */
public class DidDispatchers(
    public val main: CoroutineDispatcher = Dispatchers.Default,
    public val io: CoroutineDispatcher = Dispatchers.Default,
    public val default: CoroutineDispatcher = Dispatchers.Default,
)

/**
 * Реализация по умолчанию.
 * Можно переопределять через Koin для тестов.
 */
public object StandardDispatchers {
    public val instance: DidDispatchers = DidDispatchers()
}

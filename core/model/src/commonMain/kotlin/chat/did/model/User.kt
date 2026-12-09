package chat.did.model

import chat.did.common.Ids
import kotlinx.serialization.Serializable

/**
 * Пользователь DidChat.
 *
 * Идентификация и вход — только по подтверждённому email.
 * Телефон хранится опционально и только для поиска контактов.
 * Он не считается подтверждённым, пока пользователь отдельно не подтвердит его.
 */
@Serializable
public data class User(
    /** Внутренний идентификатор, ULID. Никогда не показываем пользователю. */
    val id: String,

    /** Подтверждённый email. Основной фактор входа. */
    val email: String,

    /** Публичное имя для поиска, без '@'. Может отсутствовать. */
    val username: String? = null,

    /** Имя, обязательное поле профиля. */
    val firstName: String,

    /** Фамилия, необязательное поле. */
    val lastName: String? = null,

    /** Короткое описание профиля, bio. */
    val bio: String? = null,

    /** URL аватара. Для анимированного аватара Premium поле останется тем же. */
    val avatarUrl: String? = null,

    /** Номер телефона в очищенном формате. Используется только для поиска. */
    val phone: String? = null,

    /** Подтверждён ли номер отдельной проверкой. По умолчанию — нет. */
    val phoneVerified: Boolean = false,

    /** Разрешает ли пользователь находить себя по номеру телефона. */
    val phoneDiscoverable: Boolean = false,

    /** Время создания профиля, Unix millis. */
    val createdAtMillis: Long,
) {
    /** Отображаемое имя: имя + фамилия, если есть. */
    val displayName: String
        get() = lastName?.let { "$firstName $it" } ?: firstName

    public companion object {
        /**
         * Фабрика нового пользователя при регистрации.
         * Не подставляет телефон: он добавляется отдельно и по умолчанию не подтверждён.
         */
        public fun create(
            email: String,
            firstName: String,
            lastName: String? = null,
            createdAtMillis: Long,
        ): User = User(
            id = Ids.newId(),
            email = email,
            username = null,
            firstName = firstName,
            lastName = lastName,
            bio = null,
            avatarUrl = null,
            phone = null,
            phoneVerified = false,
            phoneDiscoverable = false,
            createdAtMillis = createdAtMillis,
        )
    }
}

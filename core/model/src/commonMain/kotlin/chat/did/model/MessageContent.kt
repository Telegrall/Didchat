package chat.did.model

import kotlinx.serialization.Serializable

/**
 * Тип форматирования текста.
 * Покрывает все стили из ТЗ: bold, italic, strike, underline, mono, code block,
 * spoiler, ссылка, упоминание, хэштег, цитата, кастомный эмодзи.
 */
@Serializable
public enum class TextEntityType {
    BOLD,
    ITALIC,
    STRIKE,
    UNDERLINE,
    MONO,
    CODE_BLOCK,
    SPOILER,
    LINK,
    MENTION,
    HASHTAG,
    QUOTE,
    CUSTOM_EMOJI,
}

/**
 * Единица форматирования внутри текста сообщения.
 * Хранит позицию, длину и тип. Для типов с данными (ссылка, упоминание, эмодзи)
 * используется поле [data].
 */
@Serializable
public data class TextEntity(
    /** Смещение от начала текста, 0-based. */
    val offset: Int,

    /** Длина фрагмента в символах. */
    val length: Int,

    /** Тип форматирования. */
    val type: TextEntityType,

    /**
     * Дополнительные данные для типов, которым они нужны.
     * - LINK: URL
     * - MENTION: username без '@'
     * - CUSTOM_EMOJI: идентификатор эмодзи
     * - CODE_BLOCK: язык подсветки
     * Для остальных типов — null.
     */
    val data: String? = null,
) {
    /** Индекс первого символа после фрагмента. */
    val end: Int
        get() = offset + length

    /** Проверка, что сущность покрывает позицию [position]. */
    public fun covers(position: Int): Boolean = position >= offset && position < end
  }

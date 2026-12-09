package chat.did.common

/**
 * Валидация входных данных.
 * Все функции чистые, без исключений — возвращают Boolean.
 * Usecase оборачивают результат в DidResult.Validation самостоятельно.
 */
public object Validators {

    private val EMAIL_REGEX: Regex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val USERNAME_REGEX: Regex = Regex("^[a-zA-Z0-9_]{5,32}$")
    private val CODE_REGEX: Regex = Regex("^\\d{6}$")
    private val PHONE_CLEAN_REGEX: Regex = Regex("[\\s()\\-]+")

    private const val NAME_MIN_LENGTH: Int = 1
    private const val NAME_MAX_LENGTH: Int = 64

    /**
     * Проверка адреса электронной почты.
     * Простой паттерн: достаточно для мессенджера, без строгого RFC 5322.
     */
    public fun isValidEmail(email: String): Boolean {
        if (email.isBlank() || email.length > 254) return false
        return EMAIL_REGEX.matches(email.trim())
    }

    /**
     * Проверка публичного имени пользователя (без @).
     * Правила: латиница, цифры, подчёркивание, 5–32 символа, не может начинаться с цифры или заканчиваться подчёркиванием.
     */
    public fun isValidUsername(username: String): Boolean {
        val clean = username.trim()
        if (!USERNAME_REGEX.matches(clean)) return false
        if (clean.first().isDigit()) return false
        if (clean.last() == '_') return false
        return true
    }

    /**
     * Проверка имени или фамилии пользователя.
     * Требования: не пустое после обрезки, 1–64 символа, не состоит только из пробелов.
     */
    public fun isValidName(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.length < NAME_MIN_LENGTH || trimmed.length > NAME_MAX_LENGTH) return false
        return trimmed.isNotBlank()
    }

    /**
     * Проверка номера телефона в свободном формате.
     * Допускает цифры, пробелы, дефисы, скобки, опциональный + в начале.
     * После очистки должно быть 7–15 цифр.
     */
    public fun isValidPhone(phone: String): Boolean {
        val cleaned = cleanPhone(phone)
        return cleaned.length in 7..15
    }

    /**
     * Нормализация телефона: убирает пробелы, дефисы, скобки.
     * Возвращает цифры с опциональным + в начале.
     * Полная нормализация E.164 будет в core/contacts (отдельный батч).
     */
    public fun cleanPhone(phone: String): String {
        val trimmed = phone.trim()
        val hasPlus = trimmed.startsWith("+")
        val digitsOnly = PHONE_CLEAN_REGEX.replace(trimmed, "").filter { it.isDigit() }
        return if (hasPlus) "+$digitsOnly" else digitsOnly
    }

    /** Проверка кода подтверждения: ровно 6 цифр. */
    public fun isValidCode(code: String): Boolean = CODE_REGEX.matches(code.trim())
}

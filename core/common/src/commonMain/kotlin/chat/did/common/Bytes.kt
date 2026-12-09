package chat.did.common

/**
 * Утилиты для работы с байтами.
 * Все функции чистые, без платформенных зависимостей — работают на всех таргетах.
 */
public object Bytes {

    private const val HEX_ALPHABET: String = "0123456789abcdef"

    private const val BASE64_ALPHABET: String =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    private const val BASE64_URL_ALPHABET: String =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"

    private const val BASE64_PAD: Char = '='

    // -----------------------------------------------------------------
    // Базовые операции
    // -----------------------------------------------------------------

    /** Конкатенация двух массивов. */
    public fun concat(first: ByteArray, second: ByteArray): ByteArray {
        val result = ByteArray(first.size + second.size)
        first.copyInto(result, 0)
        second.copyInto(result, first.size)
        return result
    }

    /** Конкатенация нескольких массивов. */
    public fun concat(vararg parts: ByteArray): ByteArray {
        val totalSize = parts.sumOf { it.size }
        val result = ByteArray(totalSize)
        var offset = 0
        for (part in parts) {
            part.copyInto(result, offset)
            offset += part.size
        }
        return result
    }

    /**
     * Сравнение с постоянным временем.
     * Важно для криптографии: не позволяет атакующему узнать,
     * на какой позиции массивы различаются, по времени выполнения.
     */
    public fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].toInt() xor b[i].toInt())
        }
        return diff == 0
    }

    /** Заполняет массив нулями (безопасная очистка чувствительных данных). */
    public fun wipe(data: ByteArray) {
        data.fill(0)
    }

    // -----------------------------------------------------------------
    // Hex
    // -----------------------------------------------------------------

    /** Преобразует байты в hex-строку (нижний регистр). */
    public fun toHex(data: ByteArray): String {
        val sb = StringBuilder(data.size * 2)
        for (byte in data) {
            val value = byte.toInt() and 0xFF
            sb.append(HEX_ALPHABET[value shr 4])
            sb.append(HEX_ALPHABET[value and 0x0F])
        }
        return sb.toString()
    }

    /** Преобразует hex-строку в байты. Бросает исключение при невалидном вводе. */
    public fun fromHex(hex: String): ByteArray {
        require(hex.length % 2 == 0) { "Hex string must have even length" }
        return ByteArray(hex.length / 2) { index ->
            val high = hexCharToValue(hex[index * 2])
            val low = hexCharToValue(hex[index * 2 + 1])
            ((high shl 4) or low).toByte()
        }
    }

    private fun hexCharToValue(char: Char): Int = when (char) {
        in '0'..'9' -> char - '0'
        in 'a'..'f' -> char - 'a' + 10
        in 'A'..'F' -> char - 'A' + 10
        else -> throw IllegalArgumentException("Invalid hex character: $char")
    }

    // -----------------------------------------------------------------
    // Base64
    // -----------------------------------------------------------------

    /** Кодирует байты в Base64 (стандартный алфавит, с паддингом). */
    public fun toBase64(data: ByteArray, urlSafe: Boolean = false): String {
        val alphabet = if (urlSafe) BASE64_URL_ALPHABET else BASE64_ALPHABET
        val sb = StringBuilder((data.size + 2) / 3 * 4)

        var index = 0
        while (index < data.size) {
            val remaining = data.size - index
            val b0 = data[index].toInt() and 0xFF
            val b1 = if (remaining > 1) data[index + 1].toInt() and 0xFF else 0
            val b2 = if (remaining > 2) data[index + 2].toInt() and 0xFF else 0

            sb.append(alphabet[b0 shr 2])
            sb.append(alphabet[((b0 and 0x03) shl 4) or (b1 shr 4)])

            if (remaining > 1) {
                sb.append(alphabet[((b1 and 0x0F) shl 2) or (b2 shr 6)])
            } else {
                sb.append(BASE64_PAD)
            }

            if (remaining > 2) {
                sb.append(alphabet[b2 and 0x3F])
            } else {
                sb.append(BASE64_PAD)
            }

            index += 3
        }

        return sb.toString()
    }

    /** Декодирует Base64-строку в байты. Поддерживает стандартный и URL-safe алфавиты. */
    public fun fromBase64(encoded: String): ByteArray {
        // Убираем паддинг, считаем реальный размер.
        val clean = encoded.trimEnd(BASE64_PAD)
        val outputSize = clean.length * 3 / 4
        val result = ByteArray(outputSize)

        var outputIndex = 0
        var buffer = 0
        var bitsCollected = 0

        for (char in clean) {
            val value = base64CharToValue(char)
            buffer = (buffer shl 6) or value
            bitsCollected += 6

            if (bitsCollected >= 8) {
                bitsCollected -= 8
                result[outputIndex++] = ((buffer shr bitsCollected) and 0xFF).toByte()
            }
        }

        return result
    }

    private fun base64CharToValue(char: Char): Int = when (char) {
        in 'A'..'Z' -> char - 'A'
        in 'a'..'z' -> char - 'a' + 26
        in '0'..'9' -> char - '0' + 52
        '+', '-' -> 62
        '/', '_' -> 63
        else -> throw IllegalArgumentException("Invalid Base64 character: $char")
    }
}

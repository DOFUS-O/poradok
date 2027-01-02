package ru.poryadok.core.numbering

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NumberingStepTest {

    @Test
    fun `base step up to about 900 files`() {
        assertEquals(100, NumberingStep.forFileCount(0))
        assertEquals(100, NumberingStep.forFileCount(500))
        assertEquals(100, NumberingStep.forFileCount(899))
    }

    @Test
    fun `adaptive step for large folders per TZ 4_4`() {
        // Формула ТЗ: min(100, 99900/(N+1)); ориентиры в ТЗ округлены, точное значение — по формуле
        assertEquals(19, NumberingStep.forFileCount(4999))   // ровно ориентир ~5000 -> 19
        assertEquals(19, NumberingStep.forFileCount(5000))   // 99900/5001 = 19.97 -> 19
        assertEquals(9, NumberingStep.forFileCount(10_000))  // 99900/10001 = 9.98 -> 9
        assertEquals(1, NumberingStep.forFileCount(50_000))
        assertEquals(1, NumberingStep.forFileCount(200_000))
    }
}

class NameFormatTest {

    @Test
    fun `format pads to five digits and keeps original name`() {
        assertEquals("00100_IMG_2024.jpg", NameFormat.format(100, "IMG_2024.jpg"))
        assertEquals("00001_a.b", NameFormat.format(1, "a.b"))
        assertEquals("99999_файл видео.MOV", NameFormat.format(99_999, "файл видео.MOV"))
    }

    @Test
    fun `parse and strip prefix`() {
        assertEquals(100, NameFormat.parsePrefix("00100_IMG_2024.jpg"))
        assertEquals("IMG_2024.jpg", NameFormat.stripPrefix("00100_IMG_2024.jpg"))
    }

    @Test
    fun `non-prefixed names are left alone`() {
        assertNull(NameFormat.parsePrefix("IMG_2024.jpg"))
        assertNull(NameFormat.parsePrefix("1234_IMG.jpg"))      // 4 цифры — не наш формат
        assertNull(NameFormat.parsePrefix("123456_IMG.jpg"))    // 6 цифр — не наш формат
        assertEquals("IMG_2024.jpg", NameFormat.stripPrefix("IMG_2024.jpg"))
    }

    @Test
    fun `ambiguous lookalike original name is stripped by fallback parser`() {
        // Ограничение резервного разбора (ТЗ п.4.7): 12345_photo.jpg может быть
        // и исходным именем. Отличить можно только по БД — здесь фиксируем поведение regex.
        assertEquals(12345, NameFormat.parsePrefix("12345_photo.jpg"))
        assertEquals("photo.jpg", NameFormat.stripPrefix("12345_photo.jpg"))
    }
}

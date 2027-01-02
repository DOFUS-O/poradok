package ru.poryadok.core.numbering

/**
 * Адаптивный шаг нумерации (ТЗ п.4.4): step = min(100, 99900 / (N + 1)).
 */
object NumberingStep {

    const val BASE_STEP = 100
    const val RANGE = 99_900

    fun forFileCount(fileCount: Int): Int {
        require(fileCount >= 0) { "Число файлов не может быть отрицательным" }
        return minOf(BASE_STEP, RANGE / (fileCount + 1))
    }
}

package ru.poryadok.core.files

/**
 * Стратегия разрешения коллизий имён (жёсткий запрет №2: никогда не перезаписываем):
 * file.jpg -> file_1.jpg -> file_2.jpg ...
 *
 * Реализация файловых операций и write-ahead журнала — Этап 1б (см. QWEN.md).
 * Сейчас здесь только контракт, чтобы границы модуля были явны.
 */
interface CollisionResolver {
    /** Возвращает свободное имя в [dir], никогда не существующее на диске. */
    fun resolve(dir: java.io.File, desiredName: String): String
}

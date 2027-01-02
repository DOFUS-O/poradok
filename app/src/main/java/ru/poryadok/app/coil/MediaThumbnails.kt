package ru.poryadok.app.coil

import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.memory.MemoryCache
import coil3.request.CachePolicy
import coil3.size.Precision
import ru.poryadok.core.data.db.MediaType
import kotlin.math.roundToInt

/**
 * Настройка Coil 3 для миниатюр MediaStore (ТЗ п.9, QWEN.md).
 *
 * Принципы:
 * - превью берутся ТОЛЬКО системные: ContentResolver.loadThumbnail (Coil 3 умеет
 *   декодировать content://-URI коллекций MediaStore через этот механизм),
 *   свою генерацию превью не делаем;
 * - битмапы декодируются в размере ячейки (Exact-размер из сетки + Precision.INEXACT);
 * - кэш памяти ограничен [MEMORY_CACHE_BYTES] = 128 МБ (QWEN.md: 64–128 МБ на слабых
 *   устройствах, здесь верхняя граница);
 * - дисковый кэш ~500 МБ по умолчанию (ТЗ п.9) — стандартный limit Coil, не уменьшаем;
 * - сеть не используется: INTERNET в манифесте нет, сетевые fetchers не регистрируем.
 */
object MediaThumbnails {

    /** Кэш памяти миниатюр: 128 МБ (граница из ТЗ п.9 / QWEN.md). */
    val MEMORY_CACHE_BYTES: Long = 128L * 1024L * 1024L

    /** Дисковый кэш миниатюр: ~500 МБ (ТЗ п.9; настройка размера и очистка — Этап 4). */
    val DISK_CACHE_BYTES: Long = 500L * 1024L * 1024L

    fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizeBytes(context) { MEMORY_CACHE_BYTES }
                    .build()
            }
            .diskCache {
                coil3.disk.DiskCache.Builder()
                    .directory(context.cacheDir.resolve("image_cache"))
                    .maxSizeBytes(DISK_CACHE_BYTES)
                    .build()
            }
            .memoryCachePolicy(CachePolicy.ENABLED)
            // дисковый кэш только читается/дополняется локальными данными;
            // внешних загрузок нет (офлайн-приложение)
            .diskCachePolicy(CachePolicy.ENABLED)
            .respectCacheHeaders(false)
            // точное соответствие размеру ячейки: не грузим битмапы крупнее превью
            .sizePrecision(Precision.INEXACT)
            .build()

    /**
     * MemoryCache.Key для строки индекса. Ключ — mediaStoreId + тип + размер ячейки:
     * после переименования файла path меняется, а id и миниатюра — нет (cache hit),
     * а размер в ключе разделяет битмапы разных ячеек (2–5 колонок, ТЗ п.7.2).
     */
    fun cacheKey(mediaStoreId: Long, mediaType: Int, cellPx: Int): MemoryCache.Key =
        MemoryCache.Key("ms_${mediaType}_${mediaStoreId}_${cellPx}px")
}

/** content:// URI коллекции MediaStore по id и типу (только чтение). */
fun mediaUri(mediaStoreId: Long, mediaType: Int): Uri {
    val base = when (mediaType) {
        MediaType.VIDEO -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        else -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
    }
    return ContentUris.withAppendedId(base, mediaStoreId)
}

/**
 * Формат длительности видео для бейджа: «м:сс» до часа, «ч:мм:сс» дальше.
 * Чистая функция — покрыта юнит-тестом DurationBadgeTest.
 */
fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = (ms / 1000.0).roundToInt().coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

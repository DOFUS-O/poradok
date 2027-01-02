package ru.poryadok.app

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import ru.poryadok.app.coil.MediaThumbnails

/**
 * Application: единственная точка настройки загрузчика миниатюр (Coil 3).
 *
 * SingletonImageLoader отдаёт настроенный ImageLoader всем AsyncImage вCompose —
 * кэш памяти 128 МБ, дисковый кэш ~500 МБ, декодирование в размер ячейки.
 * Сетевые fetchers не регистрируются; INTERNET в манифесте нет (ТЗ п.3).
 */
class PoryadokApplication : Application(), SingletonImageLoader.Factory {

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        MediaThumbnails.newImageLoader(context)
}
